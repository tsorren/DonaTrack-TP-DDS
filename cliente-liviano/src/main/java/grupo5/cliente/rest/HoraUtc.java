package grupo5.cliente.rest;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/**
 * Lee una fecha y hora que la API manda en UTC y sin zona ("2026-12-11T18:22:19") y la deja en la
 * hora de Buenos Aires, que es la que se muestra. Donaciones y Notificaciones sellan casi todas sus
 * fechas con el reloj del contenedor, que corre en UTC: sin esto, la pantalla las mostraba tres
 * horas adelantadas. Se anota campo por campo ({@code @JsonDeserialize(using = HoraUtc.class)}),
 * solo en los que se comprobó que llegan en UTC; los que ya llegan en hora de Buenos Aires (la
 * actividad de la administración, los archivos, los mensajes de contacto) no lo llevan. Si el
 * servicio pasa a mandar la zona ("…Z", "…-03:00"), se respeta. Supone los servicios con el reloj
 * en UTC, como corren en sus contenedores: levantados a mano en una máquina con la hora de Buenos
 * Aires, sus fechas ya salen locales y acá se correrían de más.
 */
final class HoraUtc extends ValueDeserializer<LocalDateTime> {

  @Override
  public LocalDateTime deserialize(JsonParser lector, DeserializationContext contexto) {
    String texto = lector.getValueAsString();
    if (texto == null || texto.isBlank()) {
      return null;
    }
    return deLaApi(texto.strip());
  }

  /** La hora de Buenos Aires de un texto ISO en UTC sin zona, o con su zona escrita. */
  static LocalDateTime deLaApi(String texto) {
    try {
      return aBuenosAires(LocalDateTime.parse(texto));
    } catch (DateTimeParseException sinZonaNoEs) {
      return OffsetDateTime.parse(texto).atZoneSameInstant(Comun.ARGENTINA).toLocalDateTime();
    }
  }

  /** La misma hora UTC, dicha en Buenos Aires; sin fecha, nada. */
  static LocalDateTime aBuenosAires(LocalDateTime utc) {
    return utc == null
        ? null
        : utc.atOffset(ZoneOffset.UTC).atZoneSameInstant(Comun.ARGENTINA).toLocalDateTime();
  }

  HoraUtc() {}
}
