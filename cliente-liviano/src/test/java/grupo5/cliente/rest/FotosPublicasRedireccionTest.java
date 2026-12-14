package grupo5.cliente.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import grupo5.cliente.puertos.FotosPublicasPuerto.Foto;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/**
 * La foto pública contra un servidor de verdad: Logística responde con una redirección al almacén y
 * el cliente la sigue. {@code FotosPublicasRestTest} reemplaza la conexión y no llega a probarlo.
 */
class FotosPublicasRedireccionTest {

  private static final UUID ENTREGA = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final UUID FOTO = UUID.fromString("00000000-0000-4000-8000-000000000002");
  private static final byte[] IMAGEN = {7, 8, 9};

  private HttpServer servidor;
  private FotosPublicasRest adaptador;

  @BeforeEach
  void levantar() throws IOException {
    servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    servidor.createContext(
        "/api/entregas/" + ENTREGA + "/fotos/" + FOTO,
        pedido -> {
          pedido.getResponseHeaders().add("Location", "/almacen/foto.jpg?firma=de-prueba");
          pedido.sendResponseHeaders(302, -1);
          pedido.close();
        });
    servidor.createContext("/almacen/foto.jpg", FotosPublicasRedireccionTest::imagen);
    // Cualquier otra entrega: Logística no la deja ver sin sesión y responde 403 (SPEC-12).
    servidor.createContext(
        "/",
        pedido -> {
          pedido.sendResponseHeaders(403, -1);
          pedido.close();
        });
    servidor.start();
    String url = "http://127.0.0.1:" + servidor.getAddress().getPort();
    adaptador = new FotosPublicasRest(url, Duration.ofSeconds(2), Duration.ofSeconds(2));
  }

  @AfterEach
  void bajar() {
    servidor.stop(0);
  }

  private static void imagen(HttpExchange pedido) throws IOException {
    pedido.getResponseHeaders().add("Content-Type", MediaType.IMAGE_JPEG_VALUE);
    pedido.sendResponseHeaders(200, IMAGEN.length);
    pedido.getResponseBody().write(IMAGEN);
    pedido.close();
  }

  @Test
  void sigueLaRedireccionDeLogisticaYDevuelveLaImagenDelAlmacen() {
    Optional<Foto> foto = adaptador.leer(ENTREGA, FOTO);

    assertThat(foto).isPresent();
    assertThat(foto.get().contenido()).containsExactly(IMAGEN);
    assertThat(foto.get().tipo()).isEqualTo(MediaType.IMAGE_JPEG);
  }

  @Test
  void unaEntregaQueLogisticaNoDejaVerNoTraeFoto() {
    assertThat(adaptador.leer(UUID.fromString("00000000-0000-4000-8000-000000000009"), FOTO))
        .isEmpty();
  }
}
