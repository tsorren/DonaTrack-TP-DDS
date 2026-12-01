package grupo5.donaciones.models.repositories.listados;

import grupo5.donaciones.models.entities.necesidades.Necesidad;
import grupo5.donaciones.models.entities.necesidades.TipoNecesidad;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.UUID;

/**
 * Búsqueda de necesidades vigentes en {@code hoy} (SPEC-11, G2): activas, sin vencer y no
 * satisfechas con lo asignado a su período actual, las mismas que {@code listarPublicas}. Un campo
 * nulo no filtra; los que vienen se combinan con Y. {@code categoriaId}: las de alguna subcategoría
 * de esa categoría. El orden es fijo: por descripción sin mayúsculas ni tildes, desempata por id.
 */
public record CriterioNecesidades(
    UUID entidadId,
    UUID categoriaId,
    UUID subcategoriaId,
    TipoNecesidad tipo,
    LocalDate hoy,
    Paginado paginado) {

  /**
   * El orden de las necesidades vigentes, en memoria: el mismo que el SQL del adaptador JPA. Lo
   * usan el repositorio en memoria y {@code listarPublicas}, para que el REST y el GraphQL públicos
   * den las necesidades en el mismo orden (DTI-46, ítem 16).
   */
  public static final Comparator<Necesidad> ORDEN =
      Comparator.comparing((Necesidad n) -> TextoBuscado.normalizar(n.getDescripcion()))
          .thenComparing(n -> n.getId().toString());
}
