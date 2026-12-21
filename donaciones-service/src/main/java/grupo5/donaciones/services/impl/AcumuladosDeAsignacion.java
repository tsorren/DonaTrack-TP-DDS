package grupo5.donaciones.services.impl;

import grupo5.donaciones.models.algoritmos.DatosDeAsignacion;
import grupo5.donaciones.models.algoritmos.ParDescartado;
import grupo5.donaciones.models.entities.necesidades.Necesidad;
import grupo5.donaciones.models.repositories.IDonacionesIndependientesRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Lo asignado a cada necesidad, calculado con consultas sobre las donaciones independientes. Existe
 * porque la necesidad ya no guarda sus donaciones (DTI-06): los servicios le piden el acumulado acá
 * y se lo pasan a la necesidad o a los algoritmos.
 */
@Component
public class AcumuladosDeAsignacion {

  /** Ventana del algoritmo de prioridad a sub-atendidos. */
  static final int MESES_SUB_ATENDIDOS = 3;

  private final IDonacionesIndependientesRepository donacionesIndependientes;

  public AcumuladosDeAsignacion(IDonacionesIndependientesRepository donacionesIndependientes) {
    this.donacionesIndependientes = donacionesIndependientes;
  }

  /** Lo asignado a la necesidad (al período actual, si es recurrente). */
  public int asignadoA(Necesidad necesidad) {
    return donacionesIndependientes.sumarCantidadAsignada(
        necesidad.getId(), necesidad.periodoActualId());
  }

  /** Lo asignado a cada necesidad, en una sola consulta. */
  public Map<UUID, Integer> asignadoA(List<Necesidad> necesidades) {
    Map<UUID, UUID> periodoPorNecesidad = new HashMap<>();
    necesidades.forEach(n -> periodoPorNecesidad.put(n.getId(), n.periodoActualId()));
    return donacionesIndependientes.sumarCantidadAsignada(periodoPorNecesidad);
  }

  /** Lo recibido ({@code ENTREGADA}) por la necesidad, en su período actual si es recurrente. */
  public int recibidoPor(Necesidad necesidad) {
    return donacionesIndependientes.sumarCantidadRecibida(
        necesidad.getId(), necesidad.periodoActualId());
  }

  /** Lo recibido por cada necesidad, en una sola consulta. */
  public Map<UUID, Integer> recibidoPor(List<Necesidad> necesidades) {
    Map<UUID, UUID> periodoPorNecesidad = new HashMap<>();
    necesidades.forEach(n -> periodoPorNecesidad.put(n.getId(), n.periodoActualId()));
    return donacionesIndependientes.sumarCantidadRecibida(periodoPorNecesidad);
  }

  /** Lo que tiene destino en la necesidad y todavía no llegó (HG-04), en su período actual. */
  public int sinLlegarA(Necesidad necesidad) {
    return donacionesIndependientes.sumarCantidadSinLlegar(
        necesidad.getId(), necesidad.periodoActualId());
  }

  /** Lo que todavía no llegó a cada necesidad, en una sola consulta. */
  public Map<UUID, Integer> sinLlegarA(List<Necesidad> necesidades) {
    Map<UUID, UUID> periodoPorNecesidad = new HashMap<>();
    necesidades.forEach(n -> periodoPorNecesidad.put(n.getId(), n.periodoActualId()));
    return donacionesIndependientes.sumarCantidadSinLlegar(periodoPorNecesidad);
  }

  /** Lo que todavía no llegó en un período de la necesidad. */
  public int sinLlegarEn(UUID necesidadId, UUID periodoId) {
    return donacionesIndependientes.sumarCantidadSinLlegar(necesidadId, periodoId);
  }

  /** Lo asignado a un período de la necesidad. */
  public int asignadoEn(UUID necesidadId, UUID periodoId) {
    return donacionesIndependientes.sumarCantidadAsignada(necesidadId, periodoId);
  }

  /** Lo recibido en un período de la necesidad. */
  public int recibidoEn(UUID necesidadId, UUID periodoId) {
    return donacionesIndependientes.sumarCantidadRecibida(necesidadId, periodoId);
  }

  public boolean estaSatisfecha(Necesidad necesidad) {
    return necesidad.estaSatisfechaCon(asignadoA(necesidad));
  }

  public DatosDeAsignacion datosPara(List<Necesidad> necesidades) {
    return datosPara(necesidades, Set.of());
  }

  /** Con los pares (necesidad, donación) que tienen un descarte vigente (issue #1049). */
  public DatosDeAsignacion datosPara(List<Necesidad> necesidades, Set<ParDescartado> descartados) {
    Map<UUID, Integer> asignado = asignadoA(necesidades);
    LocalDateTime desde =
        LocalDateTime.now(ZoneId.systemDefault()).minusMonths(MESES_SUB_ATENDIDOS);
    return new DatosDeAsignacion(
        asignado, donacionesIndependientes.contarPorEntidadRegistradasDesde(desde), descartados);
  }
}
