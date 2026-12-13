package grupo5.cliente.vistas;

import java.util.List;

/**
 * Lo que muestra Entregas después de la barra (componente listado): {@code lista}, las entregas que
 * quedan con lo buscado y elegido, en el orden pedido; {@code cuantas}, cuántas dice la cuenta;
 * {@code periodo} ("el último mes") y {@code rango} ("del 16 de septiembre al 15 de octubre de
 * 2026"), del período traído; {@code filtrada}, si hay algo buscado o elegido además del período;
 * {@code alReves}, si van de la primera a la última; {@code nota}, la aclaración honesta de la
 * cuenta cuando la fuente trajo su tope y se filtró sobre lo que trajo (null, sin aclaración).
 */
public record PublicoEntregasFiltro(
    List<PublicoEntregas.Entrega> lista,
    int cuantas,
    String periodo,
    String rango,
    boolean filtrada,
    boolean alReves,
    String nota) {

  public PublicoEntregasFiltro {
    lista = List.copyOf(lista);
  }
}
