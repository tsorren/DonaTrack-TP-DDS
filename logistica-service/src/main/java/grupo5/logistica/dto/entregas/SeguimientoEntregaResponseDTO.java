package grupo5.logistica.dto.entregas;

import com.fasterxml.jackson.annotation.JsonFormat;
import grupo5.logistica.models.entities.entregas.EstadoEntrega;
import grupo5.logistica.models.entities.rutas.EstadoRuta;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Proyección de seguimiento de una entrega y el progreso de su ruta planificada (RF-09 y RF-14).
 *
 * <p>Distingue explícitamente {@code paradasEntregadas} (únicamente en estado {@code ENTREGADA}) de
 * {@code paradasProcesadas} (suma de {@code ENTREGADA} + {@code NO_RECIBIDA}). El campo {@code
 * ultimaActualizacion} se calcula exclusivamente a partir de marcas de tiempo reales persistidas
 * (siendo {@code null} cuando ninguna existe).
 *
 * <p>{@code posicionCamion} es la última posición conocida del camión, exacta (ADR-E6-07); es
 * {@code null} cuando la ruta no está {@code EN_TRASLADO} o la fuente todavía no informó ninguna.
 *
 * <p>{@code horaEstimadaLlegada} es la hora estimada de llegada al destino mientras la entrega va
 * en camino (HG-02), calculada desde la última posición del camión; es {@code null} cuando no se
 * puede estimar. Es aditivo y opcional.
 *
 * <p>{@code recibidoPor} es el nombre de quien recibió, si la organización lo dijo al confirmar
 * (HG-03): un dato personal, solo para estas lecturas privadas (DA-10).
 *
 * <p>{@code destino} es el punto de la sede a la que va la entrega; es {@code null} cuando el
 * destino no tiene coordenadas. Es aditivo y opcional.
 */
public record SeguimientoEntregaResponseDTO(
    UUID idEntrega,
    UUID idDonacion,
    EstadoEntrega estadoEntrega,
    boolean rutaAsignada,
    UUID idRuta,
    LocalDate fechaRuta,
    EstadoRuta estadoRuta,
    String patenteCamion,
    Integer ordenVisita,
    int totalParadas,
    int paradasEntregadas,
    int paradasProcesadas,
    @JsonFormat(shape = JsonFormat.Shape.STRING) Instant horaSalida,
    @JsonFormat(shape = JsonFormat.Shape.STRING) Instant horaArribo,
    @JsonFormat(shape = JsonFormat.Shape.STRING) Instant ultimaActualizacion,
    List<ParadaSeguimientoDTO> paradas,
    PosicionCamionDTO posicionCamion,
    @JsonFormat(shape = JsonFormat.Shape.STRING) Instant horaEstimadaLlegada,
    String recibidoPor,
    DestinoSeguimientoDTO destino) {

  /** Seguimiento sin el punto del destino. */
  @SuppressWarnings("java:S107")
  public SeguimientoEntregaResponseDTO(
      UUID idEntrega,
      UUID idDonacion,
      EstadoEntrega estadoEntrega,
      boolean rutaAsignada,
      UUID idRuta,
      LocalDate fechaRuta,
      EstadoRuta estadoRuta,
      String patenteCamion,
      Integer ordenVisita,
      int totalParadas,
      int paradasEntregadas,
      int paradasProcesadas,
      Instant horaSalida,
      Instant horaArribo,
      Instant ultimaActualizacion,
      List<ParadaSeguimientoDTO> paradas,
      PosicionCamionDTO posicionCamion,
      Instant horaEstimadaLlegada,
      String recibidoPor) {
    this(
        idEntrega,
        idDonacion,
        estadoEntrega,
        rutaAsignada,
        idRuta,
        fechaRuta,
        estadoRuta,
        patenteCamion,
        ordenVisita,
        totalParadas,
        paradasEntregadas,
        paradasProcesadas,
        horaSalida,
        horaArribo,
        ultimaActualizacion,
        paradas,
        posicionCamion,
        horaEstimadaLlegada,
        recibidoPor,
        null);
  }

  /** Seguimiento sin quien recibió (HG-02, antes de HG-03). */
  @SuppressWarnings("java:S107")
  public SeguimientoEntregaResponseDTO(
      UUID idEntrega,
      UUID idDonacion,
      EstadoEntrega estadoEntrega,
      boolean rutaAsignada,
      UUID idRuta,
      LocalDate fechaRuta,
      EstadoRuta estadoRuta,
      String patenteCamion,
      Integer ordenVisita,
      int totalParadas,
      int paradasEntregadas,
      int paradasProcesadas,
      Instant horaSalida,
      Instant horaArribo,
      Instant ultimaActualizacion,
      List<ParadaSeguimientoDTO> paradas,
      PosicionCamionDTO posicionCamion,
      Instant horaEstimadaLlegada) {
    this(
        idEntrega,
        idDonacion,
        estadoEntrega,
        rutaAsignada,
        idRuta,
        fechaRuta,
        estadoRuta,
        patenteCamion,
        ordenVisita,
        totalParadas,
        paradasEntregadas,
        paradasProcesadas,
        horaSalida,
        horaArribo,
        ultimaActualizacion,
        paradas,
        posicionCamion,
        horaEstimadaLlegada,
        (String) null);
  }

  /** Seguimiento sin hora estimada de llegada ni quien recibió. */
  @SuppressWarnings("java:S107")
  public SeguimientoEntregaResponseDTO(
      UUID idEntrega,
      UUID idDonacion,
      EstadoEntrega estadoEntrega,
      boolean rutaAsignada,
      UUID idRuta,
      LocalDate fechaRuta,
      EstadoRuta estadoRuta,
      String patenteCamion,
      Integer ordenVisita,
      int totalParadas,
      int paradasEntregadas,
      int paradasProcesadas,
      Instant horaSalida,
      Instant horaArribo,
      Instant ultimaActualizacion,
      List<ParadaSeguimientoDTO> paradas,
      PosicionCamionDTO posicionCamion) {
    this(
        idEntrega,
        idDonacion,
        estadoEntrega,
        rutaAsignada,
        idRuta,
        fechaRuta,
        estadoRuta,
        patenteCamion,
        ordenVisita,
        totalParadas,
        paradasEntregadas,
        paradasProcesadas,
        horaSalida,
        horaArribo,
        ultimaActualizacion,
        paradas,
        posicionCamion,
        null);
  }

  /** Seguimiento sin posición del camión. */
  @SuppressWarnings("java:S107")
  public SeguimientoEntregaResponseDTO(
      UUID idEntrega,
      UUID idDonacion,
      EstadoEntrega estadoEntrega,
      boolean rutaAsignada,
      UUID idRuta,
      LocalDate fechaRuta,
      EstadoRuta estadoRuta,
      String patenteCamion,
      Integer ordenVisita,
      int totalParadas,
      int paradasEntregadas,
      int paradasProcesadas,
      Instant horaSalida,
      Instant horaArribo,
      Instant ultimaActualizacion,
      List<ParadaSeguimientoDTO> paradas) {
    this(
        idEntrega,
        idDonacion,
        estadoEntrega,
        rutaAsignada,
        idRuta,
        fechaRuta,
        estadoRuta,
        patenteCamion,
        ordenVisita,
        totalParadas,
        paradasEntregadas,
        paradasProcesadas,
        horaSalida,
        horaArribo,
        ultimaActualizacion,
        paradas,
        null,
        null);
  }
}
