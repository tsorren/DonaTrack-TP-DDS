package grupo5.donaciones.models.repositories;

import grupo5.common.repositories.CrudRepository;
import grupo5.donaciones.models.entities.propuestas.DescarteDeDonacion;
import grupo5.donaciones.models.entities.propuestas.EstadoPropuesta;
import grupo5.donaciones.models.entities.propuestas.Propuesta;
import grupo5.donaciones.models.entities.propuestas.SituacionPropuesta;
import grupo5.donaciones.models.repositories.listados.CriterioPropuestas;
import grupo5.donaciones.models.repositories.listados.Paginado;
import grupo5.donaciones.models.repositories.listados.PropuestaEnListado;
import grupo5.donaciones.models.repositories.listados.StockEnPropuestas;
import grupo5.donaciones.models.repositories.listados.Tramo;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface IPropuestasRepository extends CrudRepository<Propuesta> {

  /** Cuántas propuestas están en ese estado (resumen del admin, R11-01). */
  long contarEnEstado(EstadoPropuesta estado);

  /**
   * Una página de propuestas con el filtro y el orden de {@code criterio}, cada una con su
   * situación y lo que piden las otras pendientes (R11-24), con la búsqueda de las decididas
   * (R11-35).
   */
  Tramo<PropuestaEnListado> buscar(CriterioPropuestas criterio);

  /**
   * Cuántas aprobadas o descartadas no tienen fecha de decisión guardada (las de antes de V22;
   * R11-35).
   */
  long contarDecididasSinFecha();

  /** Cuántas pendientes hay en cada situación; las tres claves siempre están (R11-24). */
  Map<SituacionPropuesta, Long> contarPendientesPorSituacion();

  /**
   * Las donaciones independientes que están en al menos una pendiente, de a una página: primero las
   * que no alcanzan, después las que más días llevan en el depósito (R11-24). {@code categoriaId}
   * nulo no filtra; {@code soloEnConflicto}: solo las que no alcanzan.
   */
  Tramo<StockEnPropuestas> buscarDonacionesEnPendientes(
      UUID categoriaId, boolean soloEnConflicto, Paginado paginado);

  /**
   * Si ya hay otra propuesta {@code PENDIENTE} que cubre la misma necesidad con los mismos pares
   * (donación, cantidad), sin importar el orden (issue #1049; ver {@link
   * Propuesta#cubreLoMismoQue}).
   */
  boolean existePendienteIgual(Propuesta propuesta);

  /**
   * Cada par (necesidad, donación independiente) de las propuestas {@code DESCARTADA} decididas
   * desde {@code desde}, con la fecha del descarte más reciente del par (issue #1049). Las
   * descartadas sin fecha de decisión no cuentan.
   */
  List<DescarteDeDonacion> descartesDesde(LocalDateTime desde);
}
