package grupo5.cliente.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import grupo5.cliente.puertos.FotosPublicasPuerto.Foto;
import grupo5.cliente.web.TraceIdFiltro;
import java.net.URI;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/** La foto pública de una entrega contra respuestas de ejemplo de Logística. */
class FotosPublicasRestTest {

  private static final String LOGISTICA = "http://logistica";
  private static final UUID ENTREGA = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final UUID FOTO = UUID.fromString("00000000-0000-4000-8000-000000000002");
  private static final String RUTA = LOGISTICA + "/api/entregas/" + ENTREGA + "/fotos/" + FOTO;

  private MockRestServiceServer servidor;
  private FotosPublicasRest adaptador;

  @BeforeEach
  void armar() {
    RestClient.Builder constructor = RestClient.builder();
    servidor = MockRestServiceServer.bindTo(constructor).build();
    adaptador = new FotosPublicasRest(constructor, LOGISTICA);
  }

  @Test
  void devuelveLaImagenConSuTipo() {
    servidor
        .expect(requestTo(RUTA))
        .andRespond(withSuccess(new byte[] {1, 2, 3}, MediaType.IMAGE_JPEG));

    Optional<Foto> foto = adaptador.leer(ENTREGA, FOTO);

    assertThat(foto).isPresent();
    assertThat(foto.get().contenido()).containsExactly(1, 2, 3);
    assertThat(foto.get().tipo()).isEqualTo(MediaType.IMAGE_JPEG);
  }

  /** Lo que pasa el tope no se sirve: el cliente no carga en memoria una respuesta sin límite. */
  @Test
  void unaImagenQuePasaElTopeNoSeSirve() {
    servidor
        .expect(requestTo(RUTA))
        .andRespond(
            withSuccess(new byte[FotosPublicasRest.TOPE_EN_BYTES + 1], MediaType.IMAGE_JPEG));

    assertThat(adaptador.leer(ENTREGA, FOTO)).isEmpty();
  }

  @Test
  void unaImagenJustoEnElTopeSeSirve() {
    servidor
        .expect(requestTo(RUTA))
        .andRespond(withSuccess(new byte[FotosPublicasRest.TOPE_EN_BYTES], MediaType.IMAGE_JPEG));

    assertThat(adaptador.leer(ENTREGA, FOTO)).isPresent();
  }

  /** Como las demás llamadas: sin la traza se corta el seguimiento del pedido (AGENTS.md §4.2). */
  @Test
  void elPedidoLlevaLaTraza() {
    MDC.put(TraceIdFiltro.CLAVE, "traza-de-prueba");
    try {
      servidor
          .expect(requestTo(RUTA))
          .andExpect(header(TraceIdFiltro.CABECERA, "traza-de-prueba"))
          // Sin el token de nadie: el cliente no puede traer lo que Logística no da sin sesión.
          .andExpect(headerDoesNotExist(HttpHeaders.AUTHORIZATION))
          .andRespond(withSuccess(new byte[] {1}, MediaType.IMAGE_PNG));

      assertThat(adaptador.leer(ENTREGA, FOTO)).isPresent();
    } finally {
      MDC.remove(TraceIdFiltro.CLAVE);
    }
  }

  @Test
  void loQueNoEsUnaImagenNoSeSirve() {
    servidor
        .expect(requestTo(RUTA))
        .andRespond(withSuccess("<html></html>".getBytes(), MediaType.TEXT_HTML));

    assertThat(adaptador.leer(ENTREGA, FOTO)).isEmpty();
  }

  @Test
  void siLogisticaDiceQueNoExisteNoHayFoto() {
    servidor.expect(requestTo(RUTA)).andRespond(withResourceNotFound());

    assertThat(adaptador.leer(ENTREGA, FOTO)).isEmpty();
  }

  /** Sin publicar o de una entrega que no existe, Logística responde 403 sin token (SPEC-12). */
  @Test
  void siLogisticaNoLaDejaVerNoHayFoto() {
    servidor.expect(requestTo(RUTA)).andRespond(withStatus(HttpStatus.FORBIDDEN));

    assertThat(adaptador.leer(ENTREGA, FOTO)).isEmpty();
  }

  @Test
  void unaRedireccionSinSeguirNoEsUnaFoto() {
    servidor
        .expect(requestTo(RUTA))
        .andRespond(withStatus(HttpStatus.FOUND).location(URI.create("http://almacen/foto.jpg")));

    assertThat(adaptador.leer(ENTREGA, FOTO)).isEmpty();
  }
}
