package grupo5.donaciones.models.algoritmos;

import grupo5.common.exceptions.ErrorCatalog;
import grupo5.common.exceptions.ValidationException;
import grupo5.donaciones.models.entities.donacionesIndependientes.DonacionIndependiente;
import grupo5.donaciones.models.entities.necesidades.Necesidad;
import grupo5.donaciones.models.entities.propuestas.Propuesta;
import grupo5.donaciones.models.entities.propuestas.TipoAlgoritmo;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class AlgoritmoAsignacion {

  private static final int LIMITE_PROPUESTAS_DEFAULT = 10;
  private final int limitePropuestas;

  protected AlgoritmoAsignacion() {
    this.limitePropuestas = LIMITE_PROPUESTAS_DEFAULT;
  }

  protected AlgoritmoAsignacion(int limitePropuestas) {
    this.limitePropuestas = limitePropuestas;
  }

  public List<Propuesta> ejecutar(
      List<Necesidad> necesidades,
      List<DonacionIndependiente> donaciones,
      DatosDeAsignacion datos) {
    List<Propuesta> propuestas = new ArrayList<>();
    StockDeDonaciones stock = new StockDeDonaciones(donaciones);

    for (Necesidad necesidad : ordenarNecesidades(necesidades, datos)) {
      if (propuestas.size() >= limitePropuestas) break;

      List<DonacionIndependiente> candidatas =
          filtrarDonaciones(necesidad, sinDescartadas(necesidad, stock.disponibles(), datos));
      if (!candidatas.isEmpty()) {
        Propuesta propuesta =
            crearPropuestaDesde(necesidad, candidatas, stock, datos.asignadoA(necesidad.getId()));
        stock.registrarReservas(propuesta);
        propuestas.add(propuesta);
      }
    }
    return propuestas;
  }

  /**
   * Saca las donaciones con un descarte vigente para la necesidad (issue #1049) antes de elegir las
   * candidatas: así la necesidad puede recibir otras y, si no le queda ninguna, no ocupa un lugar
   * del tope de propuestas.
   */
  private static List<DonacionIndependiente> sinDescartadas(
      Necesidad necesidad, List<DonacionIndependiente> disponibles, DatosDeAsignacion datos) {
    return disponibles.stream()
        .filter(d -> !datos.estaDescartada(necesidad.getId(), d.getId()))
        .toList();
  }

  private static Propuesta crearPropuestaDesde(
      Necesidad necesidad,
      List<DonacionIndependiente> donacionesOrdenadas,
      StockDeDonaciones stock,
      int cantidadYaAsignada) {

    Propuesta propuesta = new Propuesta();
    propuesta.asociarNecesidad(necesidad.getId());

    int cantidadRestante = necesidad.cantidadRestante(cantidadYaAsignada);

    for (int i = 0; i < donacionesOrdenadas.size() && cantidadRestante > 0; i++) {
      DonacionIndependiente donacion = donacionesOrdenadas.get(i);
      int disponible = stock.disponibleDe(donacion);
      if (disponible > 0) {
        int aAsignar = Math.min(disponible, cantidadRestante);
        propuesta.agregarFragmentacion(donacion, aAsignar);
        cantidadRestante -= aAsignar;
      }
    }

    return propuesta;
  }

  protected boolean mismaSubcategoria(DonacionIndependiente donacion, Necesidad necesidad) {
    return donacion != null
        && necesidad != null
        && donacion.getSubcategoriaId() != null
        && Objects.equals(donacion.getSubcategoriaId(), necesidad.getSubcategoriaId());
  }

  // Gancho del Template Method: el orden por defecto no usa `datos`; AlgoritmoPrioridadSubAtendidos
  // sí (AGENTS.md §4.1: no se cambia la firma del patrón).
  @SuppressWarnings("java:S1172")
  public List<Necesidad> ordenarNecesidades(List<Necesidad> necesidades, DatosDeAsignacion datos) {
    if (necesidades == null)
      throw new ValidationException(ErrorCatalog.ALGORITMO_NECESIDADES_NULAS);
    return necesidades;
  }

  protected List<DonacionIndependiente> filtrarPorSubcategoria(
      Necesidad necesidad, List<DonacionIndependiente> donaciones) {
    if (necesidad == null) throw new ValidationException(ErrorCatalog.ALGORITMO_NECESIDAD_NULA);
    if (donaciones == null) throw new ValidationException(ErrorCatalog.ALGORITMO_DONACIONES_NULAS);
    return donaciones.stream().filter(donacion -> mismaSubcategoria(donacion, necesidad)).toList();
  }

  /** Qué algoritmo es: queda en cada propuesta que sugiere (R11-24). */
  public abstract TipoAlgoritmo tipo();

  public abstract List<DonacionIndependiente> filtrarDonaciones(
      Necesidad necesidad, List<DonacionIndependiente> donaciones);
}
