package grupo5.cliente.rest;

import static grupo5.cliente.rest.Comun.DIA;
import static grupo5.cliente.rest.Comun.DIA_Y_ANIO;

import grupo5.cliente.rest.DonacionesApi.Categoria;
import grupo5.cliente.rest.DonacionesApi.EntidadPublica;
import grupo5.cliente.rest.DonacionesApi.NecesidadPublica;
import grupo5.cliente.rest.DonacionesApi.Subcategoria;
import grupo5.cliente.vistas.PublicoEntidadesVista;
import grupo5.cliente.vistas.PublicoEntidadesVista.Entidad;
import grupo5.cliente.vistas.PublicoEntidadesVista.Pedido;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.web.client.RestClientException;

/**
 * Arma Entidades y necesidades (público) con lo que ya se leyó de Donaciones. Lo comparten los dos
 * adaptadores de la pantalla, el REST y el GraphQL: cada uno solo decide cómo trae los datos (ADR
 * del adaptador GraphQL de Entidades y necesidades). Lo que la API pública no da no se muestra: el
 * barrio, la misión, las emergencias, lo recibido de cada necesidad (HB-18) y qué entidades tienen
 * entregas en el mapa. La categoría y la unidad salen de las subcategorías, que piden sesión: sin
 * ella, los pedidos van sin categoría.
 */
final class ArmadoDeEntidadesPublicas {

  private static final String OTRA = "Otra";

  private static final String NOTA =
      "Todavía no mostramos cuánto de cada pedido ya llegó, ni la misión de cada organización.";

  /**
   * Palabras del rubro (texto libre) que ubican a la entidad en uno de los grupos de la pantalla.
   */
  private static final List<String> TIPOS =
      List.of("Comedor", "Merendero", "Escuela", "Biblioteca", "Hogar", "Club");

  private ArmadoDeEntidadesPublicas() {}

  /**
   * La vista: las entidades, en el orden en que llegan, que tienen alguna necesidad vigente.
   *
   * @param total cuántas entidades activas hay, tengan o no pedidos
   */
  static PublicoEntidadesVista vista(
      List<EntidadPublica> publicas,
      long total,
      List<NecesidadPublica> vigentes,
      Map<UUID, Subcategoria> subcategorias,
      LocalDate hoy) {
    Map<UUID, List<NecesidadPublica>> necesidades =
        vigentes.stream()
            .filter(n -> n.idEntidad() != null)
            .collect(Collectors.groupingBy(NecesidadPublica::idEntidad));
    List<Entidad> entidades =
        publicas.stream()
            .filter(e -> necesidades.containsKey(e.id()))
            .map(e -> entidad(e, necesidades.get(e.id()), subcategorias))
            .toList();
    boolean conCategorias =
        entidades.stream().flatMap(e -> e.pedidos().stream()).anyMatch(p -> p.cat() != null);
    return new PublicoEntidadesVista(
        entidades, total, DIA_Y_ANIO.format(hoy), null, conCategorias, false, NOTA);
  }

  /**
   * Las subcategorías por id. Piden sesión: un visitante recibe 401 y los pedidos van sin categoría
   * ni unidad, no una página de error.
   */
  static Map<UUID, Subcategoria> subcategorias(DonacionesApi api) {
    try {
      return api.subcategorias().stream()
          .filter(s -> s.id() != null)
          .collect(Collectors.toMap(Subcategoria::id, Function.identity(), (a, b) -> a));
    } catch (RestClientException sinSesion) {
      return Map.of();
    }
  }

  private static Entidad entidad(
      EntidadPublica e, List<NecesidadPublica> necesidades, Map<UUID, Subcategoria> subcategorias) {
    List<Pedido> pedidos =
        necesidades.stream()
            .map(
                n ->
                    pedido(
                        n,
                        n.idSubcategoria() == null ? null : subcategorias.get(n.idSubcategoria())))
            .toList();
    String cat =
        pedidos.stream().map(Pedido::cat).filter(Objects::nonNull).findFirst().orElse(null);
    return new Entidad(
        e.id().toString(), tipo(e.rubro()), e.razonSocial(), cat, null, null, null, null, pedidos);
  }

  private static String tipo(String rubro) {
    String minusculas = rubro == null ? "" : rubro.toLowerCase(Locale.ROOT);
    return TIPOS.stream()
        .filter(t -> minusculas.contains(t.toLowerCase(Locale.ROOT)))
        .findFirst()
        .orElse(OTRA);
  }

  private static Pedido pedido(NecesidadPublica n, Subcategoria sub) {
    Categoria categoria = sub == null ? null : sub.categoria();
    String unidad = sub == null ? null : sub.unidad();
    if (unidad == null && categoria != null) {
      unidad = categoria.unidad();
    }
    String icono =
        categoria == null || categoria.nombre() == null ? null : Comun.icono(categoria.nombre());
    int cantidad = Objects.requireNonNullElse(n.cantidadNecesitada(), 0);
    boolean recurrente = "RECURRENTE".equals(n.tipo());
    String hasta = n.fechaFin() == null ? null : n.fechaFin().format(DIA);
    String cuando;
    if (recurrente) {
      cuando = hasta == null ? "Se repite" : "Se repite; este período termina el " + hasta;
    } else {
      cuando = hasta == null ? "Sin fecha de cierre" : "Hasta el " + hasta;
    }
    return new Pedido(
        n.descripcion(),
        icono == null ? null : icono.substring("cat-".length()),
        "Piden " + Comun.cantidad(cantidad, new Categoria(null, null, unidad, null, null, null)),
        cuando,
        null,
        cantidad,
        recurrente ? "recurrente" : "extraordinaria",
        false);
  }
}
