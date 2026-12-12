package grupo5.logistica.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import grupo5.logistica.models.entities.entregas.Entrega;
import grupo5.logistica.models.repositories.IEntregasRepository;
import grupo5.logistica.services.AlmacenFotosRecepcion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Cuándo una foto de recepción es pública (SPEC-12): figura en la recepción de su entrega. */
class FotosRecepcionServiceTest {

  private static final UUID ENTREGA = UUID.randomUUID();
  private static final UUID FOTO = UUID.randomUUID();
  private static final String BASE = "https://demo.example.test";

  private final IEntregasRepository entregas = mock(IEntregasRepository.class);
  private final FotosRecepcionService servicio =
      new FotosRecepcionService(entregas, mock(AlmacenFotosRecepcion.class), BASE);

  private static String urlEstable(UUID entrega, UUID foto) {
    return BASE + "/api/entregas/" + entrega + "/fotos/" + foto;
  }

  private void laEntregaTieneLasFotos(String... urls) {
    Entrega entrega = mock(Entrega.class);
    when(entrega.getFotosRecepcion()).thenReturn(List.of(urls));
    when(entregas.findById(ENTREGA)).thenReturn(Optional.of(entrega));
  }

  @Test
  void laFotoEsPublicaCuandoLaEntregaSeConfirmoConElla() {
    laEntregaTieneLasFotos(urlEstable(ENTREGA, FOTO));

    assertThat(servicio.publicada(ENTREGA, FOTO)).isTrue();
  }

  @Test
  void unaFotoSubidaQueNoEstaEnLaRecepcionNoEsPublica() {
    laEntregaTieneLasFotos();

    assertThat(servicio.publicada(ENTREGA, FOTO)).isFalse();
  }

  @Test
  void laFotoDeOtraEntregaODeOtroIdNoCuenta() {
    laEntregaTieneLasFotos(
        urlEstable(UUID.randomUUID(), FOTO),
        urlEstable(ENTREGA, UUID.randomUUID()),
        "https://otro.example.test/evidencia.jpg");

    assertThat(servicio.publicada(ENTREGA, FOTO)).isFalse();
  }

  @Test
  void siLaEntregaNoExisteNoHayFotoPublica() {
    when(entregas.findById(ENTREGA)).thenReturn(Optional.empty());

    assertThat(servicio.publicada(ENTREGA, FOTO)).isFalse();
  }
}
