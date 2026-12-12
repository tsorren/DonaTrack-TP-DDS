package grupo5.cliente.rest;

import grupo5.cliente.puertos.FotosPublicasPuerto;
import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Trae de Logística la foto de una entrega confirmada, por la ruta estable que se lee sin token
 * (SPEC-12). Logística responde con una redirección a una URL firmada del almacén, que solo se
 * alcanza desde adentro de la red: este cliente la sigue y devuelve la imagen, así el navegador no
 * necesita llegar ni al gateway ni al almacén. No lleva el token de nadie (la ruta es pública),
 * pero sí la traza y la IP del navegador, como las demás llamadas: el gateway le cuenta los pedidos
 * a cada visitante. Lo que pasa el tope de tamaño no se sirve.
 */
@Component
@ConditionalOnProperty(name = "cliente.datos.publico", havingValue = "rest")
class FotosPublicasRest implements FotosPublicasPuerto {

  private static final Logger log = LoggerFactory.getLogger(FotosPublicasRest.class);

  private static final List<MediaType> TIPOS = List.of(MediaType.IMAGE_JPEG, MediaType.IMAGE_PNG);

  /** El mismo tope que Logística le pone a la foto al subirla (5 MB). */
  static final int TOPE_EN_BYTES = 5 * 1024 * 1024;

  private final RestClient logistica;

  @Autowired
  FotosPublicasRest(
      @Value("${cliente.api.logistica.url}") String url,
      @Value("${cliente.http.timeout-conexion}") Duration conexion,
      @Value("${cliente.http.timeout-lectura}") Duration lectura) {
    this(RestClient.builder().requestFactory(fabrica(conexion, lectura)), url);
  }

  /** Los tests pasan un constructor atado a {@code MockRestServiceServer}. */
  FotosPublicasRest(RestClient.Builder constructor, String url) {
    this.logistica = constructor.baseUrl(url).requestInterceptor(ClientesHttp.trazaEIp()).build();
  }

  private static JdkClientHttpRequestFactory fabrica(Duration conexion, Duration lectura) {
    HttpClient http =
        HttpClient.newBuilder()
            .connectTimeout(conexion)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(http);
    fabrica.setReadTimeout(lectura);
    return fabrica;
  }

  @Override
  public Optional<Foto> leer(UUID entrega, UUID foto) {
    try {
      return logistica
          .get()
          .uri("/api/entregas/{entrega}/fotos/{foto}", entrega, foto)
          .exchange((pedido, respuesta) -> leerRespuesta(respuesta));
    } catch (RestClientException falla) {
      // Logística o el almacén caídos: la página muestra la foto rota, que quede el rastro.
      log.warn("No se pudo traer una foto pública: {}", falla.getMessage());
      return Optional.empty();
    }
  }

  private static Optional<Foto> leerRespuesta(ClientHttpResponse respuesta) throws IOException {
    HttpStatusCode estado = respuesta.getStatusCode();
    if (!estado.is2xxSuccessful()) {
      // 404: no existe. 403: Logística no la deja ver sin sesión (SPEC-12). Las dos son "no hay
      // foto".
      if (estado.value() != HttpStatus.NOT_FOUND.value()
          && estado.value() != HttpStatus.FORBIDDEN.value()) {
        // Un 429 del gateway, por ejemplo: no es "no hay foto", es que no se pudo traer.
        log.warn("No se pudo traer una foto pública: respondió {}", estado.value());
      }
      return Optional.empty();
    }
    MediaType tipo = respuesta.getHeaders().getContentType();
    // Solo imágenes: lo que llegue con otro tipo no se sirve desde este dominio.
    if (tipo == null || TIPOS.stream().noneMatch(tipo::equalsTypeAndSubtype)) {
      return Optional.empty();
    }
    // Se lee hasta el tope y un byte más: lo que lo pasa no se termina de cargar en memoria.
    byte[] contenido = respuesta.getBody().readNBytes(TOPE_EN_BYTES + 1);
    if (contenido.length > TOPE_EN_BYTES) {
      log.warn("Una foto pública pasa el tope de {} bytes y no se sirve", TOPE_EN_BYTES);
      return Optional.empty();
    }
    return contenido.length == 0 ? Optional.empty() : Optional.of(new Foto(contenido, tipo));
  }
}
