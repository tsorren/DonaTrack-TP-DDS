package grupo5.cliente.rest;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PatchExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * Lo que el cliente usa de Logística (docs/arquitectura/contratos/openapi-logistica.yaml): las
 * entregas, su seguimiento y sus fotos, el mapa público y los camiones. Sin entrega, Logística
 * responde 404. Los records copian los campos de cada DTO; el resto del JSON se ignora. La declara
 * entera el esqueleto de la conexión de pantallas (SPEC-08): los frentes la usan y no la cambian.
 * Con ingreso, la llamada lleva el token del usuario (lo pone {@code ClientesHttp}, SPEC-09, F5);
 * sin ingreso va sin cabecera.
 */
interface LogisticaApi {

  // --- Entregas --------------------------------------------------------------------------------

  @GetExchange("/api/entregas/seguimiento/donaciones/{idDonacion}")
  Seguimiento seguimiento(@PathVariable UUID idDonacion);

  /** El tamaño de página más grande que acepta Logística en los seguimientos (R11-43). */
  int TOPE = 100;

  /**
   * Una página de las entregas de una entidad, en cualquier estado (R11-43): {@code filtros} lleva
   * {@code idDonacion} y {@code estado} (repetibles), {@code page} y {@code size}; el total va en
   * {@code X-Total-Count}. Quien llama pide solo las donaciones que muestra.
   */
  @GetExchange("/api/entregas/seguimiento/beneficiarios/{idBeneficiaria}")
  List<Seguimiento> seguimientoDeEntidad(
      @PathVariable UUID idBeneficiaria, @RequestParam MultiValueMap<String, String> filtros);

  /**
   * Las entregas activas de un donante (HB-16); las creadas antes de HB-16 no tienen donante. Desde
   * R11-43 Logística pagina: se pide la página más grande ({@link #TOPE}).
   */
  @GetExchange("/api/entregas/seguimiento/donantes/{donanteId}?size=" + TOPE)
  List<Seguimiento> seguimientoDeDonante(@PathVariable UUID donanteId);

  @GetExchange("/api/entregas/{id}")
  Entrega entrega(@PathVariable UUID id);

  /**
   * Las entregadas del período ({@code desde} y {@code hasta}, días inclusive en ISO, {@code
   * 2026-11-12}) con coordenadas exactas y sin datos de la donación (D24), de la más reciente a la
   * más vieja y como mucho {@code limite} (R11-19); cuántas hay sin el tope, en {@code
   * X-Total-Count}.
   */
  @GetExchange("/api/entregas/mapa")
  ResponseEntity<List<EntregaEnElMapa>> mapa(
      @RequestParam String desde, @RequestParam String hasta, @RequestParam int limite);

  /**
   * Confirmar la recepción (ENTREGADA, con fotos, remito y reporte) o decir que no llegó
   * (NO_RECIBIDA, con justificación).
   */
  @PatchExchange("/api/entregas/{id}/estado")
  Entrega cambiarEstado(@PathVariable UUID id, @RequestBody CambioDeEntrega cambio);

  /** Sube las fotos del acta: cada archivo en una parte {@code foto}; devuelve sus URL. */
  @PostExchange(
      value = "/api/entregas/{id}/fotos",
      contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
  List<FotoSubida> subirFotos(@PathVariable UUID id, @RequestBody MultiValueMap<String, ?> partes);

  // --- Camiones --------------------------------------------------------------------------------

  /**
   * Los camiones. Hoy, sin los deshabilitados; con {@code incluirDeshabilitados=true}, todos
   * (HB-23, contrato fijado en SPEC-08; mientras no esté en ENTREGA_6, el parámetro se ignora).
   */
  @GetExchange("/api/camiones")
  List<Camion> camiones(@RequestParam(required = false) Boolean incluirDeshabilitados);

  @PostExchange("/api/camiones")
  Camion agregarCamion(@RequestBody CamionNuevo camion);

  /** Las rutas, de todos los camiones (solo ADMIN). Tablero de camiones, tanda 2, 2026-12-13. */
  @GetExchange("/api/rutas")
  List<Ruta> rutas();

  /**
   * Una ruta con sus entregas en el orden de visita (solo ADMIN): destino, estado, peso y volumen
   * de cada una. El viaje en curso del tablero de camiones (tanda 2, 2026-12-13).
   */
  @GetExchange("/api/rutas/{id}/entregas")
  RutaConEntregas rutaConEntregas(@PathVariable UUID id);

  /** Los choferes (solo ADMIN). */
  @GetExchange("/api/choferes")
  List<Chofer> choferes();

  /** {@code estado}: DISPONIBLE o DESHABILITADO, con su motivo. */
  @PatchExchange("/api/camiones/{id}/estado")
  Camion cambiarEstadoDeCamion(@PathVariable UUID id, @RequestBody CambioDeCamion cambio);

  // --- Records ---------------------------------------------------------------------------------

  record Seguimiento(
      UUID idEntrega,
      UUID idDonacion,
      String estadoEntrega,
      Boolean rutaAsignada,
      UUID idRuta,
      LocalDate fechaRuta,
      String estadoRuta,
      String patenteCamion,
      Integer ordenVisita,
      Integer totalParadas,
      Integer paradasEntregadas,
      Integer paradasProcesadas,
      Instant horaSalida,
      Instant horaArribo,
      Instant ultimaActualizacion,
      List<Parada> paradas,
      Posicion posicionCamion,
      PuntoDeDestino destino) {}

  /** El punto de la sede a la que va la entrega; nulo si Logística no lo tiene. */
  record PuntoDeDestino(Double latitud, Double longitud) {}

  record Parada(
      Integer ordenVisita, String estado, Boolean esEntregaConsultada, Instant horaArribo) {}

  record Posicion(Double latitud, Double longitud, Instant registradaEn) {}

  record Entrega(
      UUID id,
      UUID idRuta,
      UUID idDonacion,
      UUID idBeneficiaria,
      Destino destino,
      String estadoActual,
      Instant horaSalida,
      Instant horaArribo,
      String fotoRecepcionUrl,
      List<String> fotosRecepcion,
      Float pesoTotalKG,
      Float volumenTotalM3,
      List<CambioDeEstado> historialEstado,
      String numeroRemito,
      Reporte reporte) {}

  record Destino(
      String calle,
      Integer altura,
      Integer piso,
      String departamento,
      String codigoPostal,
      String localidad,
      String provincia,
      String pais,
      Double latitud,
      Double longitud) {}

  record CambioDeEstado(String estadoAnterior, String estadoNuevo, Instant timestamp) {}

  /** {@code motivo}: el del reporte del contrato (cantidad incompleta, dañada u otro). */
  record Reporte(String motivo, String detalle, Double cantidadRecibida) {}

  record EntregaEnElMapa(
      UUID idEntrega,
      Double latitud,
      Double longitud,
      String localidad,
      String provincia,
      String pais,
      Instant fechaEntrega,
      Float pesoTotalKG,
      Float volumenTotalM3) {}

  /** El cuerpo de {@code PATCH .../estado}; {@code estado} con el nombre del enum del contrato. */
  record CambioDeEntrega(
      String estado,
      String actor,
      String justificacion,
      Boolean replanificable,
      List<String> fotosRecepcion,
      String fotoRecepcionUrl,
      String numeroRemito,
      Reporte reporte) {}

  record FotoSubida(UUID fotoId, String url) {}

  record Camion(
      UUID id,
      String patente,
      Float capacidadVolumen,
      Float altura,
      Float capacidadKG,
      String estado,
      UUID rutaId) {}

  /** {@code estado}: PENDIENTE, EN_TRASLADO o COMPLETADA. */
  record Ruta(
      UUID id,
      LocalDate fecha,
      List<UUID> entregaIds,
      UUID choferId,
      UUID camionId,
      String estado) {}

  /** {@code horaInicioReal}: la salida, en la hora UTC con que la guarda Logística. */
  record RutaConEntregas(
      UUID id,
      LocalDate fecha,
      List<Entrega> entregas,
      UUID choferId,
      UUID camionId,
      String estado,
      LocalDateTime horaInicioReal) {}

  record Chofer(UUID id, String nombre, String apellido, String telefonoContacto) {}

  record CamionNuevo(String patente, Float capacidadVolumen, Float altura, Float capacidadKG) {}

  record CambioDeCamion(String estado, String motivo) {}
}
