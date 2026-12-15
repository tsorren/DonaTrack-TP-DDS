package grupo5.cliente.puertos;

import grupo5.cliente.vistas.PublicoEntidadesVista;

/**
 * Lo que lee Entidades y necesidades, sin sesión. Lo implementan la maqueta, el adaptador REST y el
 * GraphQL; {@code cliente.datos.publico-entidades} elige cuál (maqueta, rest o graphql).
 */
public interface PublicoEntidadesPuerto {

  /** Las entidades con pedidos vigentes. La búsqueda y los filtros los aplica la pantalla. */
  PublicoEntidadesVista entidades();
}
