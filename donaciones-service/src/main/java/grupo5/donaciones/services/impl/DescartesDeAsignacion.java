package grupo5.donaciones.services.impl;

import grupo5.donaciones.models.algoritmos.ParDescartado;
import grupo5.donaciones.models.entities.necesidades.Necesidad;
import grupo5.donaciones.models.repositories.IPropuestasRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Los descartes que siguen vigentes para las necesidades de una corrida de asignación (issue
 * #1049). Un descarte de la donación D para la necesidad N vence a los {@code
 * asignacion.descarte.vigencia-dias} días de la decisión o cuando N cambió su cantidad después del
 * descarte.
 */
@Component
public class DescartesDeAsignacion {

  static final int VIGENCIA_DIAS_DEFAULT = 30;

  private final IPropuestasRepository propuestas;
  private final int vigenciaDias;

  public DescartesDeAsignacion(
      IPropuestasRepository propuestas,
      @Value("${asignacion.descarte.vigencia-dias:" + VIGENCIA_DIAS_DEFAULT + "}")
          int vigenciaDias) {
    this.propuestas = propuestas;
    this.vigenciaDias = vigenciaDias;
  }

  /** Los pares (necesidad, donación) bloqueados para estas necesidades, a esta hora. */
  public Set<ParDescartado> vigentesPara(List<Necesidad> necesidades) {
    return vigentesPara(necesidades, LocalDateTime.now(ZoneId.systemDefault()));
  }

  Set<ParDescartado> vigentesPara(List<Necesidad> necesidades, LocalDateTime ahora) {
    if (necesidades.isEmpty()) {
      return Set.of();
    }
    Map<UUID, Necesidad> porId = new HashMap<>();
    necesidades.forEach(n -> porId.put(n.getId(), n));
    return propuestas.descartesDesde(ahora.minusDays(vigenciaDias)).stream()
        .filter(d -> porId.containsKey(d.necesidadId()))
        .filter(d -> d.sigueEnPieCon(porId.get(d.necesidadId())))
        .map(d -> new ParDescartado(d.necesidadId(), d.donacionId()))
        .collect(Collectors.toUnmodifiableSet());
  }
}
