package grupo5.donaciones.models.algoritmos;

import java.util.UUID;

/**
 * Una donación independiente que el admin descartó para una necesidad y que los algoritmos no
 * vuelven a proponerle mientras el descarte siga vigente (issue #1049).
 */
public record ParDescartado(UUID necesidadId, UUID donacionId) {}
