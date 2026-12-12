package grupo5.cliente.rest;

import grupo5.cliente.puertos.FotosPublicasPuerto;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Trae de Logística la foto pública de una entrega. Logística responde con una redirección a una
 * URL firmada del almacén, que solo se alcanza desde adentro de la red: este cliente la sigue y
 * devuelve la imagen, así el navegador no necesita llegar ni al gateway ni al almacén. No lleva el
 * token de nadie (la ruta es pública), pero sí la traza y la IP del navegador, como las demás
 * llamadas: el gateway le cuenta los pedidos a cada visitante.
 */
@Component
@ConditionalOnProperty(name = "cliente.datos.publico", havingValue = "rest")
class FotosPublicasRest implements FotosPublicasPuerto {

  private static final Logger log = LoggerFactory.getLogger(FotosPublicasRest.class);

  private static final List<MediaType> TIPOS = List.of(MediaType.IMAGE_JPEG, MediaType.IMAGE_PNG);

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
      ResponseEntity<byte[]> respuesta =
          logistica
              .get()
              .uri("/api/entregas/{entrega}/fotos/{foto}/publica", entrega, foto)
              .retrieve()
              .toEntity(byte[].class);
      MediaType tipo = respuesta.getHeaders().getContentType();
      byte[] contenido = respuesta.getBody();
      // Solo imágenes: lo que llegue con otro tipo no se sirve desde este dominio.
      if (!respuesta.getStatusCode().is2xxSuccessful()
          || contenido == null
          || contenido.length == 0
          || tipo == null
          || TIPOS.stream().noneMatch(tipo::equalsTypeAndSubtype)) {
        return Optional.empty();
      }
      return Optional.of(new Foto(contenido, tipo));
    } catch (HttpClientErrorException.NotFound sinFoto) {
      return Optional.empty();
    } catch (RestClientException falla) {
      // Un 429 del gateway o Logística caída: la página muestra la foto rota, que quede el rastro.
      log.warn("No se pudo traer una foto pública: {}", falla.getMessage());
      return Optional.empty();
    }
  }
}
