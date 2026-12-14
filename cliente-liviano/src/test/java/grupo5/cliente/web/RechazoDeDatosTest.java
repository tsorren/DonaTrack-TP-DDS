package grupo5.cliente.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Qué motivos saca el sitio del cuerpo de un 400 del backend. */
class RechazoDeDatosTest {

  @Test
  void juntaLosMensajesPorCampoSinRepetirlos() {
    String cuerpo =
        "{\"details\":\"Datos inválidos\",\"errors\":["
            + "{\"field\":\"cuit\",\"message\":\"El CUIT no es válido\"},"
            + "{\"field\":\"calle\",\"message\" : \"Falta la calle\"},"
            + "{\"field\":\"cuit\",\"message\":\"El CUIT no es válido\"}]}";

    assertThat(RechazoDeDatos.motivos(cuerpo))
        .containsExactly("El CUIT no es válido", "Falta la calle");
  }

  @Test
  void sinMensajesPorCampoUsaElDetalle() {
    assertThat(RechazoDeDatos.motivos("{\"details\":\"El correo ya está en uso\",\"errors\":[]}"))
        .containsExactly("El correo ya está en uso");
  }

  @Test
  void respetaLasComillasEscapadasYLosSaltosDeLinea() {
    String cuerpo = "{\"errors\":[{\"message\":\"El tipo \\\"Otro\\\" no existe\\nElegí uno\"}]}";

    assertThat(RechazoDeDatos.motivos(cuerpo))
        .containsExactly("El tipo \"Otro\" no existe Elegí uno");
  }

  @Test
  void sinCuerpoOSinNadaReconocibleNoHayMotivos() {
    assertThat(RechazoDeDatos.motivos(null)).isEmpty();
    assertThat(RechazoDeDatos.motivos("")).isEmpty();
    assertThat(RechazoDeDatos.motivos("{\"errors\":[{\"message\":\"  \"}]}")).isEmpty();
  }

  @Test
  void unMensajeMuyLargoNoDesbordaLaPila() {
    String largo = "a\\\"".repeat(200_000);

    assertThat(RechazoDeDatos.motivos("{\"errors\":[{\"message\":\"" + largo + "\"}]}"))
        .hasSize(1)
        .first()
        .asString()
        .hasSize(400_000);
  }
}
