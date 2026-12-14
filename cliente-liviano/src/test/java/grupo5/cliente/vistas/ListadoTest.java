package grupo5.cliente.vistas;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** La barra del componente listado (R11-B04): lo que cuenta como elegido y los textos comunes. */
class ListadoTest {

  private static final List<Listado.Opcion> ESTADOS =
      List.of(new Listado.Opcion("", "Todas"), new Listado.Opcion("sin-leer", "Sin leer"));

  private static Listado.Armado barra() {
    return Listado.en("prueba", "/prueba", "Filtrar la prueba")
        .buscar("Buscar", "", "Por ejemplo: algo")
        .sacar("/prueba");
  }

  @Test
  void laPrimeraOpcionDiceLoMismoEnTodasLasListas() {
    Listado l =
        barra()
            .estado("", ESTADOS)
            .categoria("", List.of(new Listado.Opcion("ropa", "Ropa")))
            .listo();

    assertThat(l.estado().opciones())
        .containsExactly(
            new Listado.Opcion("", Listado.TODOS_LOS_ESTADOS),
            new Listado.Opcion("sin-leer", "Sin leer"));
    assertThat(l.categoria().opciones().getFirst())
        .isEqualTo(new Listado.Opcion("", Listado.TODAS_LAS_CATEGORIAS));

    Listado persona = l.conCategorias(List.of(Map.of("valor", "", "texto", "Todas")));
    assertThat(persona.categoria().opciones())
        .containsExactly(new Listado.Opcion("", Listado.TODAS_LAS_CATEGORIAS));
  }

  @Test
  void loQueSoloCambiaComoSeVeNoCuentaComoFiltro() {
    Listado soloAgrupar =
        barra()
            .otra(
                Listado.Eleccion.deVista(
                    "agrupar",
                    "Agrupar",
                    "fecha",
                    List.of(
                        new Listado.Opcion("", "Sin agrupar"),
                        new Listado.Opcion("fecha", "Por fecha"))))
            .listo();

    assertThat(soloAgrupar.elegidos()).isZero();
    assertThat(soloAgrupar.filtrada()).isFalse();
    assertThat(soloAgrupar.conSacar()).isFalse();
  }

  @Test
  void elOrdenCuentaParaElBotonPeroNoFiltraYUnValorQueNoEstaNoCuenta() {
    Listado conOrden = barra().orden(Listado.ANTIGUAS, Listado.POR_FECHA).listo();
    assertThat(conOrden.elegidos()).isEqualTo(1);
    assertThat(conOrden.filtrada()).isFalse();

    Listado valorAjeno = barra().estado("no-existe", ESTADOS).listo();
    assertThat(valorAjeno.elegidos()).isZero();
  }

  @Test
  void lasFechasAlRevesSeDanVueltaYUnaMalEscritaNoAcota() {
    assertThat(Listado.rango("2026-10-20", "2026-10-10"))
        .containsExactly(LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 20));
    assertThat(Listado.rango("ayer", "2026-10-10"))
        .containsExactly(null, LocalDate.of(2026, 10, 10));
    assertThat(Listado.entre(null, null, null)).isTrue();
    assertThat(Listado.entre(null, LocalDate.of(2026, 10, 1), null)).isFalse();
    assertThat(Listado.contiene("Fundación Ejemplo Sur", "FUNDACION")).isTrue();
  }

  /** Solo la barra chica (la búsqueda sola o con un campo) queda fija. */
  @Test
  void laBarraChicaEsLaDeUnCampoOMenos() {
    Listado soloBuscar = barra().listo();
    assertThat(soloBuscar.soloBusqueda()).isTrue();
    assertThat(soloBuscar.chica()).isTrue();

    Listado unCampo = barra().otra(new Listado.Eleccion("periodo", "Período", "", ESTADOS)).listo();
    assertThat(unCampo.soloBusqueda()).isFalse();
    assertThat(unCampo.chica()).isTrue();

    Listado dos = barra().estado("", ESTADOS).categoria("", ESTADOS).listo();
    assertThat(dos.chica()).isFalse();
    assertThat(dos.otra("no-esta")).isNull();
  }

  /**
   * Rediseño del 2026-12-12: Estado y Categoría van a la línea si la pantalla no dice otra cosa; la
   * fecha, quién, los propios y el orden, al panel, separados en lo que filtra y lo que cambia cómo
   * se ve.
   */
  @Test
  void porDefectoEstadoYCategoriaVanALaVistaYElRestoAlPanel() {
    Listado l =
        barra()
            .fecha("Registrada", null, null)
            .estado("", ESTADOS)
            .categoria("", List.of(new Listado.Opcion("ropa", "Ropa")))
            .quien("Donante", "", "Por ejemplo: Ana")
            .otra(new Listado.Eleccion("tipo", "Tipo", "", ESTADOS))
            .otra(Listado.Eleccion.deVista("agrupar", "Agrupar", "", ESTADOS))
            .orden("", Listado.POR_FECHA)
            .listo();

    assertThat(l.principales())
        .extracting(Listado.Eleccion::nombre)
        .containsExactly("estado", "categoria");
    assertThat(l.filtrosDelPanel()).extracting(Listado.Eleccion::nombre).containsExactly("tipo");
    assertThat(l.vistaDelPanel())
        .extracting(Listado.Eleccion::nombre)
        .containsExactly("agrupar", "orden");
    assertThat(l.seccionesDelPanel()).isEqualTo(5);
    assertThat(l.conPanel()).isTrue();
  }

  @Test
  void laPantallaEligeQueVaALaVista() {
    Listado l =
        barra()
            .aLaVista("categoria")
            .categoria("", List.of(new Listado.Opcion("ropa", "Ropa")))
            .otra(new Listado.Eleccion("pedido", "Tipo de necesidad", "", ESTADOS))
            .listo();
    assertThat(l.principales()).extracting(Listado.Eleccion::nombre).containsExactly("categoria");
    assertThat(l.filtrosDelPanel()).extracting(Listado.Eleccion::nombre).containsExactly("pedido");

    Listado sinPanel = barra().categoria("", List.of(new Listado.Opcion("ropa", "Ropa"))).listo();
    assertThat(sinPanel.conPanel()).isFalse();
  }

  /** La cuenta de "Más filtros" y de "Limpiar": lo del panel que no está como al principio. */
  @Test
  void elContadorCuentaSoloLoDelPanelIncluidoElOrdenYAgrupar() {
    Listado l =
        barra()
            .fecha("Registrada", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15))
            .estado("sin-leer", ESTADOS)
            .quien("Donante", "Ana", "Por ejemplo: Ana")
            .otra(Listado.Eleccion.deVista("agrupar", "Agrupar", "sin-leer", ESTADOS))
            .orden(Listado.ANTIGUAS, Listado.POR_FECHA)
            .casilla("ya", "si", "Ya doné", true)
            .listo();

    // la fecha, quién, Agrupar y el orden; Estado (en la línea) y la casilla no
    assertThat(l.elegidosEnElPanel()).isEqualTo(4);
    assertThat(barra().estado("sin-leer", ESTADOS).listo().elegidosEnElPanel()).isZero();
  }

  /** Sin JavaScript, "Sacar", "Limpiar" y las pastillas de sí o no son enlaces con lo aplicado. */
  @Test
  void lasDireccionesConservanLoAplicadoMenosLoQueSeSaca() {
    Listado l =
        Listado.en("prueba", "/prueba", "Filtrar la prueba")
            .oculto("vista", "decididas")
            .buscar("Buscar", "leche entera", "Por ejemplo: algo")
            .fecha("Registrada", LocalDate.of(2026, 10, 1), null)
            .estado("sin-leer", ESTADOS)
            .casilla("ya", "si", "Ya doné", false)
            .orden(Listado.ANTIGUAS, Listado.POR_FECHA)
            .listo();

    assertThat(l.sin("estado"))
        .isEqualTo("/prueba?vista=decididas&buscar=leche+entera&desde=2026-10-01&orden=antiguas");
    assertThat(l.sinElPanel())
        .isEqualTo("/prueba?vista=decididas&buscar=leche+entera&estado=sin-leer");
    Listado.Casilla ya = l.casillas().getFirst();
    assertThat(l.alternar(ya)).endsWith("&orden=antiguas&ya=si");
    assertThat(
            barra()
                .casilla("ya", "si", "Ya doné", true)
                .listo()
                .alternar(new Listado.Casilla("ya", "si", "Ya doné", true)))
        .isEqualTo("/prueba");
  }

  @Test
  void laPastillaDiceLoElegidoOElNombreDelFiltro() {
    Listado.Eleccion libre = new Listado.Eleccion("estado", "Estado", "", ESTADOS);
    Listado.Eleccion elegida = new Listado.Eleccion("estado", "Estado", "sin-leer", ESTADOS);
    assertThat(libre.pastilla()).isEqualTo("Estado");
    assertThat(libre.textoElegido()).isEqualTo("Todas");
    assertThat(elegida.pastilla()).isEqualTo("Sin leer");

    assertThat(
            new Listado.Fechas("Registrada", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15))
                .texto())
        .isEqualTo("Del 1 al 15 de octubre");
    assertThat(
            new Listado.Fechas("Registrada", LocalDate.of(2026, 9, 28), LocalDate.of(2026, 10, 3))
                .texto())
        .isEqualTo("Del 28 de septiembre al 3 de octubre");
    assertThat(new Listado.Fechas("Registrada", null, LocalDate.of(2026, 10, 3)).texto())
        .isEqualTo("Hasta el 3 de octubre");
    assertThat(new Listado.Fechas("Registrada", null, null).texto()).isEqualTo("Cualquier fecha");
  }
}
