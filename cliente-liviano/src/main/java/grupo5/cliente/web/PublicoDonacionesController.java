package grupo5.cliente.web;

import grupo5.cliente.puertos.PublicoPuerto;
import grupo5.cliente.vistas.Listado;
import grupo5.cliente.vistas.PublicoEntregas;
import grupo5.cliente.vistas.PublicoEntregasFiltro;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Entregas confirmadas (RF-01), con las del puerto. La barra del componente listado (R11-B04;
 * filtros aprobados por la diseñadora el 2026-12-12, los que no piden cambios en Donaciones):
 * Buscar (por lo que se entregó o por la organización), Categoría y Período a la vista, y en "Más
 * filtros" la organización ({@code quien}), las fechas exactas (dentro del período traído) y el
 * orden. El período ({@code ?periodo=semana} o {@code anio}; cualquier otro valor es el último mes)
 * elige qué se pide al puerto: la semana sale de las del mes. El resto se filtra acá, sobre las que
 * trajo el puerto (hasta 50): si trajo su tope, la cuenta lo dice.
 */
@Controller
public class PublicoDonacionesController {

  static final String SEMANA = "semana";

  private static final List<Listado.Opcion> PERIODOS =
      List.of(
          new Listado.Opcion("", "Último mes"),
          new Listado.Opcion(SEMANA, "Última semana"),
          new Listado.Opcion(PublicoPuerto.ANIO, "Último año"));

  private final Pantallas pantallas;
  private final PublicoPuerto publico;

  PublicoDonacionesController(Pantallas pantallas, PublicoPuerto publico) {
    this.pantallas = pantallas;
    this.publico = publico;
  }

  @GetMapping("/publico-donaciones")
  @SuppressWarnings("java:S107") // un parámetro por campo de la barra, como en las demás listas
  String donaciones(
      @RequestParam(required = false) String periodo,
      @RequestParam(required = false) String buscar,
      @RequestParam(required = false) String categoria,
      @RequestParam(required = false) String quien,
      @RequestParam(required = false) String desde,
      @RequestParam(required = false) String hasta,
      @RequestParam(required = false) String orden,
      Model model) {
    String vista = pantallas.mostrar("publico-donaciones", model);
    String per =
        PERIODOS.stream().anyMatch(o -> !o.valor().isEmpty() && o.valor().equals(periodo))
            ? periodo
            : "";
    PublicoEntregas todas = publico.entregasConfirmadas(per);
    model.addAttribute("entregasConfirmadas", todas);

    String texto = Objects.requireNonNullElse(buscar, "").strip();
    String organizacion = Objects.requireNonNullElse(quien, "").strip();
    List<Listado.Opcion> categorias = categorias(todas);
    String cat = categorias.stream().anyMatch(o -> o.valor().equals(categoria)) ? categoria : "";
    LocalDate[] dias = Listado.rango(desde, hasta);
    boolean alReves = Listado.ANTIGUAS.equals(orden);
    boolean semana = SEMANA.equals(per);
    boolean filtrada =
        !texto.isEmpty()
            || !organizacion.isEmpty()
            || !cat.isEmpty()
            || dias[0] != null
            || dias[1] != null;

    List<PublicoEntregas.Entrega> lista =
        todas.lista().stream()
            .filter(e -> !semana || e.semana())
            .filter(e -> Listado.contiene(e.que() + " " + e.entidad(), texto))
            .filter(e -> cat.isEmpty() || cat.equals(e.categoria()))
            .filter(e -> Listado.contiene(e.entidad(), organizacion))
            .filter(e -> Listado.entre(Listado.dia(e.fecha()), dias[0], dias[1]))
            .toList();
    if (alReves) {
      lista = lista.reversed();
    }
    int cuantas = filtrada || semana ? lista.size() : todas.total();
    boolean tope = filtrada && todas.total() > todas.lista().size();
    model.addAttribute(
        "filtro",
        new PublicoEntregasFiltro(
            lista,
            cuantas,
            switch (per) {
              case SEMANA -> "la última semana";
              case PublicoPuerto.ANIO -> "el último año";
              default -> "el último mes";
            },
            semana ? todas.rangoSemana() : todas.rangoMes(),
            filtrada,
            alReves,
            tope
                ? "Filtramos entre las "
                    + todas.lista().size()
                    + " entregas más recientes del período."
                : null));

    model.addAttribute(
        "listado",
        Listado.en("entregas", "/publico-donaciones", "Buscar y filtrar las entregas")
            .buscar(
                "Buscar por lo que se entregó o por la organización",
                texto,
                "Por ejemplo: leche o Comedor")
            .aLaVista("categoria", "periodo")
            .fecha("Entregada", dias[0], dias[1])
            .categoria(cat, categorias)
            .quien("Organización", organizacion, "Por ejemplo: Comedor")
            .otra(new Listado.Eleccion("periodo", "Período", per, PERIODOS))
            .orden(alReves ? Listado.ANTIGUAS : "", Listado.POR_FECHA)
            .sacar("/publico-donaciones")
            .listo());
    return vista;
  }

  /** Las categorías de las entregas traídas, sin repetir y por nombre: no hay otra fuente. */
  private static List<Listado.Opcion> categorias(PublicoEntregas todas) {
    return todas.lista().stream()
        .map(PublicoEntregas.Entrega::categoria)
        .filter(Objects::nonNull)
        .distinct()
        .sorted()
        .map(c -> new Listado.Opcion(c, c))
        .toList();
  }
}
