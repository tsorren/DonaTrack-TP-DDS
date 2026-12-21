package grupo5.donaciones.models.entities.propuestas;

import grupo5.donaciones.models.entities.necesidades.Necesidad;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Que una donación independiente estuvo en una propuesta descartada para una necesidad, con la
 * fecha del último de esos descartes (issue #1049). La cantidad no importa: se descarta el par.
 *
 * @param necesidadId la necesidad que cubría la propuesta descartada
 * @param donacionId la donación independiente de una de sus fragmentaciones
 * @param fechaDecision cuándo se descartó (el más reciente, si hubo varios)
 */
public record DescarteDeDonacion(UUID necesidadId, UUID donacionId, LocalDateTime fechaDecision) {

  /**
   * Si el descarte sigue en pie para la necesidad: deja de estarlo si la necesidad cambió su
   * cantidad un día posterior al del descarte. El cambio se guarda por día, así que uno del mismo
   * día no lo levanta.
   */
  public boolean sigueEnPieCon(Necesidad necesidad) {
    LocalDate cambio = necesidad.getFechaUltimoCambio();
    return cambio == null || !cambio.isAfter(fechaDecision.toLocalDate());
  }
}
