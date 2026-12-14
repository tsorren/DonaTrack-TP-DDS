package grupo5.cliente.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.json.JsonMapper;

/**
 * Las fechas que las APIs mandan en UTC y sin zona se leen en hora de Buenos Aires; las que no
 * llevan la anotación quedan como llegan.
 */
class HoraUtcTest {

  record Ejemplo(
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime enUtc, LocalDateTime comoLlega) {}

  private final JsonMapper lector = JsonMapper.builder().build();

  @Test
  void laHoraEnUtcSeLeeTresHorasAntes() {
    Ejemplo leido =
        lector.readValue(
            """
            {"enUtc": "2026-12-11T18:22:19", "comoLlega": "2026-12-11T15:23:14"}
            """,
            Ejemplo.class);

    assertEquals(LocalDateTime.of(2026, 12, 11, 15, 22, 19), leido.enUtc());
    assertEquals(LocalDateTime.of(2026, 12, 11, 15, 23, 14), leido.comoLlega());
  }

  @Test
  void laMadrugadaEnUtcEsLaNocheDelDiaAnterior() {
    Ejemplo leido = lector.readValue("{\"enUtc\": \"2026-11-01T01:30:00\"}", Ejemplo.class);

    assertEquals(LocalDateTime.of(2026, 10, 31, 22, 30), leido.enUtc());
  }

  @Test
  void conFraccionesDeSegundoOConLaZonaEscritaTambien() {
    assertEquals(
        LocalDateTime.of(2026, 12, 11, 15, 22, 19, 123_456_000),
        HoraUtc.deLaApi("2026-12-11T18:22:19.123456"));
    assertEquals(
        LocalDateTime.of(2026, 12, 11, 15, 22, 19), HoraUtc.deLaApi("2026-12-11T18:22:19Z"));
    assertEquals(
        LocalDateTime.of(2026, 12, 11, 15, 22, 19), HoraUtc.deLaApi("2026-12-11T15:22:19-03:00"));
  }

  @Test
  void sinFechaNoInventaNada() {
    assertNull(lector.readValue("{\"enUtc\": null}", Ejemplo.class).enUtc());
    assertNull(lector.readValue("{}", Ejemplo.class).enUtc());
    assertNull(lector.readValue("{\"enUtc\": \"\"}", Ejemplo.class).enUtc());
    assertNull(HoraUtc.aBuenosAires(null));
  }
}
