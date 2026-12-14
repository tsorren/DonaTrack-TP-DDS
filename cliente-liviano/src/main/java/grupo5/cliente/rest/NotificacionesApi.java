package grupo5.cliente.rest;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PatchExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * Lo que el cliente usa de Notificaciones
 * (docs/arquitectura/contratos/openapi-notificaciones.yaml): la bandeja de una persona, su conteo
 * de sin leer, marcarlas como leídas y el formulario de contacto. {@code personaId} es el id de la
 * persona (el de la cuenta). La declara entera el esqueleto de la conexión de pantallas (SPEC-08):
 * los frentes la usan y no la cambian. Con ingreso, la llamada lleva el token del usuario (lo pone
 * {@code ClientesHttp}, SPEC-09, F5); sin ingreso va sin cabecera.
 */
interface NotificacionesApi {

  /**
   * Una página de la bandeja (R11-14, OpenAPI 1.3.0): el cuerpo, el tramo pedido; {@code
   * X-Total-Count}, cuántas cumplen los filtros. {@code filtros} lleva {@code page}, {@code size}
   * y, si hacen falta, {@code leida}, {@code q}, {@code tipo} y {@code excluirTipo} (repetibles) y
   * {@code orden}; los arma {@link Bandejas}.
   */
  @GetExchange("/api/notificaciones/persona/{personaId}")
  ResponseEntity<List<Notificacion>> bandeja(
      @PathVariable UUID personaId, @RequestParam MultiValueMap<String, String> filtros);

  @GetExchange("/api/notificaciones/persona/{personaId}/no-leidas/conteo")
  Conteo sinLeer(@PathVariable UUID personaId);

  /** {@code leida=false} la deja sin leer. */
  @PatchExchange("/api/notificaciones/{id}/leida")
  Notificacion marcarLeida(@PathVariable UUID id, @RequestParam boolean leida);

  @PatchExchange("/api/notificaciones/persona/{personaId}/marcar-todas-leidas")
  void marcarTodasLeidas(@PathVariable UUID personaId);

  /**
   * Un mensaje del formulario de contacto (HB-21, ADR {@code proposed} de Notificaciones; contrato
   * fijado en SPEC-08). Público. 201 con el número; la misma {@code claveEnvio} otra vez, 200 con
   * el número del primero; 429 si se pasa del límite. {@code ipOrigen} viaja en {@code
   * X-Forwarded-For}, para el límite por IP: la de quien le habla al cliente liviano, que sin un
   * proxy delante es la del navegador.
   */
  @PostExchange("/api/contacto")
  MensajeRecibido contacto(
      @RequestHeader("X-Forwarded-For") String ipOrigen, @RequestBody MensajeDeContacto mensaje);

  /**
   * {@code estado}: PENDIENTE, ENVIADA o FALLIDA; leída si tiene {@code fechaLectura}. {@code
   * tipoEvento} (DONACION_ASIGNADA, DONACION_EN_CAMINO, DONACION_RECIBIDA, ENTREGA_FALLIDA, etc.) y
   * {@code referenciaId}, el id de la donación, son opcionales (HB-09): vienen nulos en las
   * anteriores y cuando el emisor no los informó.
   */
  record Notificacion(
      UUID id,
      String mensaje,
      String estado,
      LocalDateTime fechaCreacion,
      LocalDateTime fechaLectura,
      String tipoEvento,
      UUID referenciaId) {
    public Notificacion {
      mensaje = Comun.prolijo(mensaje);
    }

    /**
     * Como llega de la API, con las fechas en hora de Buenos Aires. Notificaciones sella la lectura
     * con el reloj del contenedor (UTC) y crea cada aviso con la fecha de su evento, que los
     * emisores mandan en UTC; el de mensaje de contacto no nace de un evento y ya lleva la hora de
     * Buenos Aires.
     */
    @JsonCreator
    public static Notificacion deLaApi(
        @JsonProperty("id") UUID id,
        @JsonProperty("mensaje") String mensaje,
        @JsonProperty("estado") String estado,
        @JsonProperty("fechaCreacion") LocalDateTime fechaCreacion,
        @JsonProperty("fechaLectura") LocalDateTime fechaLectura,
        @JsonProperty("tipoEvento") String tipoEvento,
        @JsonProperty("referenciaId") UUID referenciaId) {
      return new Notificacion(
          id,
          mensaje,
          estado,
          CON_HORA_LOCAL.equals(tipoEvento) ? fechaCreacion : HoraUtc.aBuenosAires(fechaCreacion),
          HoraUtc.aBuenosAires(fechaLectura),
          tipoEvento,
          referenciaId);
    }
  }

  /** El único aviso que Notificaciones crea con la hora de Buenos Aires. */
  String CON_HORA_LOCAL = "MENSAJE_CONTACTO";

  record Conteo(Long noLeidas) {}

  /**
   * {@code tema}: ENTREGA, DONACION, NECESIDAD, CUENTA, SITIO u OTRO (los seis de la ficha de
   * Contacto); {@code codigoError}, opcional; {@code correo}, obligatorio sin sesión; {@code
   * claveEnvio}, el UUID que el formulario genera al abrirse.
   */
  record MensajeDeContacto(
      String tema, String texto, String codigoError, String correo, UUID claveEnvio) {}

  record MensajeRecibido(Long numero) {}
}
