package grupo5.logistica.dto.entregas;

/**
 * El punto de la sede a la que va la entrega, con coordenadas exactas (ADR-E6-07, D24 revisada): es
 * de una organización, no de una persona. Con él, quien sigue la entrega dibuja el destino al lado
 * del camión sin pedir la entrega completa, que es solo de la entidad dueña.
 */
public record DestinoSeguimientoDTO(double latitud, double longitud) {}
