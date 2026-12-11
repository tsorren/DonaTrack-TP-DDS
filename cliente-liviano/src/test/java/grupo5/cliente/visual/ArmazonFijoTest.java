package grupo5.cliente.visual;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.ReducedMotion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

/**
 * R11-33 y R11-40 (ficha docs/interfaz/flujos/r11-p2-armazon.md, criterios de la sección 9): lo que
 * queda fijo al desplazarse (la cabecera desde la tableta, la barra de filtros de los listados y el
 * botón principal de Confirmar recepción en el celular) y la pantalla de carga, que se va sola sin
 * JavaScript. Perfil Maven {@code visual} (necesita Playwright): {@code mvn test -pl
 * cliente-liviano -Pvisual -Dtest=ArmazonFijoTest}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("maqueta")
class ArmazonFijoTest {

  private static final List<String> PANTALLAS =
      List.of(
          "/publico-portada",
          "/donante-inicio",
          "/donante-entidades",
          "/admin-donantes",
          "/entidad-seguimiento-confirmar");

  private static final String CARGA_VISIBLE =
      "() => getComputedStyle(document.body, '::before').visibility === 'visible'";

  /**
   * La cabecera, la barra y la distancia entre las dos, medidas en la ventana. La barra es la que
   * queda fija: `.filtros-barra`, la barra del componente listado (`.listado`, R11-B04), la barra
   * de una pública (`.publica-barra`).
   */
  private static final String CABECERA_Y_BARRA =
      """
      () => {
        const c = document.querySelector('body > header').getBoundingClientRect();
        const b = [...document.querySelectorAll('.filtros-barra, .listado, .publica-barra')]
          .find(e => getComputedStyle(e).position === 'sticky').getBoundingClientRect();
        return [Math.round(c.top), Math.round(c.bottom), Math.round(b.top)];
      }
      """;

  /**
   * La barra de búsqueda y filtros: la del componente listado (R11-B04) o la anterior, en las
   * listas que todavía la usan.
   */
  private static final String BARRA = ".filtros-barra, .listado";

  /** Desde dónde se recorre con Tab: el botón de la búsqueda o, en el listado, su campo. */
  private static final String BUSCAR =
      "form.filtros-barra .filtro-buscar-fila button, form.listado .listado-buscar input";

  @LocalServerPort private int puerto;

  @Test
  void sinJavaScriptLaPantallaDeCargaSeVaSolaAntesDe600Ms() {
    try (Playwright playwright = Playwright.create();
        Browser navegador = playwright.chromium().launch();
        BrowserContext contexto =
            navegador.newContext(new Browser.NewContextOptions().setJavaScriptEnabled(false))) {
      Page pagina = contexto.newPage();
      List<String> fallas = new ArrayList<>();
      for (String ruta : PANTALLAS) {
        pagina.navigate(url(ruta));
        pagina.waitForTimeout(600);
        if (Boolean.TRUE.equals(pagina.evaluate(CARGA_VISIBLE))) {
          fallas.add(ruta);
        }
      }
      assertThat(fallas).as("La pantalla de carga sigue a los 0,6 s").isEmpty();
    }
  }

  @Test
  void laPantallaDeCargaSeVeAlEmpezarYNoTapaLosToques() {
    conPagina(
        1280,
        900,
        false,
        pagina -> {
          pagina.navigate(url("/donante-inicio"));
          assertThat(
                  (Boolean)
                      pagina.evaluate(
                          "() => document.getAnimations().some(a => a.animationName"
                              + " === 'pantalla-de-carga')"))
              .isTrue();
          assertThat(
                  pagina.evaluate(
                      "() => getComputedStyle(document.body, '::before').pointerEvents"))
              .isEqualTo("none");
          pagina.waitForFunction("() => !(" + CARGA_VISIBLE + ")()");
        });
  }

  @Test
  void conReducirMovimientoNoHayPantallaDeCarga() {
    conPagina(
        1280,
        900,
        true,
        pagina -> {
          pagina.navigate(url("/donante-inicio"));
          assertThat((Boolean) pagina.evaluate(CARGA_VISIBLE)).isFalse();
          assertThat((Integer) pagina.evaluate("() => document.getAnimations().length")).isZero();
        });
  }

  @Test
  void laCabeceraYLaBarraQuedanFijasSinHuecoEntreEllas() {
    List<String> fallas = new ArrayList<>();
    // 960 px: entre los dos últimos puntos de quiebre, donde la cabecera pública ya va en una fila.
    for (int ancho : List.of(768, 960, 1280, 1920)) {
      // Las barras chicas, sin pliegue: las únicas que quedan fijas (decisión del 2026-12-11).
      for (String ruta : List.of("/admin-camiones", "/admin-asignaciones", "/publico-donaciones")) {
        conPagina(
            ancho,
            900,
            false,
            pagina -> {
              pagina.navigate(url(ruta));
              pagina.evaluate("() => window.scrollTo(0, 900)");
              List<?> medidas = (List<?>) pagina.evaluate(CABECERA_Y_BARRA);
              int arriba = ((Number) medidas.get(0)).intValue();
              int finCabecera = ((Number) medidas.get(1)).intValue();
              int barra = ((Number) medidas.get(2)).intValue();
              // El papel de la barra sube 6 px: un hueco menor no deja ver la lista.
              if (arriba != 0 || barra < finCabecera - 1 || barra > finCabecera + 6) {
                fallas.add(ruta + " a " + ancho + " px: " + medidas);
              }
            });
      }
    }
    assertThat(fallas)
        .as("[arriba de la cabecera, fin de la cabecera, arriba de la barra]")
        .isEmpty();
  }

  /** En el celular arriba no queda nada fijo: ni la cabecera ni la barra, tampoco plegada. */
  @Test
  void enElCelularArribaNoQuedaNadaFijo() {
    for (int[] ventana : new int[][] {{360, 640}, {390, 844}}) {
      for (String ruta : List.of("/donante-entidades", "/admin-camiones", "/publico-donaciones")) {
        conPagina(
            ventana[0],
            ventana[1],
            false,
            pagina -> {
              pagina.navigate(url(ruta));
              assertThat(posicion(pagina, "body > header")).as(ruta).isNotEqualTo("sticky");
              assertThat(posicion(pagina, BARRA)).as(ruta).isNotEqualTo("sticky");
            });
      }
    }
  }

  /**
   * Ficha §4.2 y criterio 4 (revisión de p2-armazon, ronda 1): en un celular de 390 × 844, una
   * barra fija entra en un cuarto del alto y en --medida-filtros-fijos; la de la administración,
   * con cinco pastillas, no queda fija.
   */
  @Test
  void enElCelularSoloQuedaFijaLaBarraQueEntraEnUnCuartoDelAlto() {
    List<String> fallas = new ArrayList<>();
    for (String ruta :
        List.of(
            "/admin-donantes",
            "/admin-donaciones",
            "/donante-entidades",
            "/admin-camiones",
            // Sin pliegue y con un filtro elegido: en el celular no reserva medida (0), así que
            // si quedara fija esta prueba fallaría
            "/admin-camiones?buscar=Norte&capacidad=grande")) {
      conPagina(
          390,
          844,
          false,
          pagina -> {
            pagina.navigate(url(ruta));
            List<?> medidas =
                (List<?>)
                    pagina.evaluate(
                        """
                        () => {
                          const b = document.querySelector('.filtros-barra, .listado');
                          const prueba = document.createElement('div');
                          prueba.style.height = 'var(--medida-filtros-fijos)';
                          document.body.append(prueba);
                          const medida = prueba.getBoundingClientRect().height;
                          prueba.remove();
                          return [getComputedStyle(b).position === 'sticky',
                            b.getBoundingClientRect().height, medida];
                        }
                        """);
            boolean fija = Boolean.TRUE.equals(medidas.get(0));
            double alto = ((Number) medidas.get(1)).doubleValue();
            double medida = ((Number) medidas.get(2)).doubleValue();
            if (fija && (alto >= 844 / 4.0 || alto > medida + 0.5)) {
              fallas.add(ruta + ": mide " + alto + " px, la medida es " + medida + " px");
            }
          });
    }
    assertThat(fallas).as("Barras fijas que pasan un cuarto del alto o su medida").isEmpty();
    conPagina(
        390,
        844,
        false,
        pagina -> {
          // La barra del listado con pliegue no queda fija ni plegada ni abierta con «Filtros y
          // orden»: se desplaza con la página (decisión del 2026-12-11, que acota R11-B04)
          pagina.navigate(url("/admin-donantes"));
          assertThat(posicion(pagina, BARRA)).isNotEqualTo("sticky");
          pagina.locator(".listado-alternar").click();
          assertThat(posicion(pagina, BARRA)).isNotEqualTo("sticky");
        });
  }

  /**
   * Decisión del usuario del 2026-12-11, que acota R11-B04: desde la tableta solo queda fija la
   * barra chica del componente listado, la que no tiene pliegue (la búsqueda sola o con un campo),
   * y entra en --medida-filtros-fijos (lo que deja libre el scroll-padding para que el foco no
   * quede debajo). La barra con dos campos o más se desplaza con la página en todos los anchos.
   */
  @Test
  void desdeLaTabletaSoloLaBarraSinPliegueQuedaFijaYEntraEnSuMedida() {
    List<String> fallas = new ArrayList<>();
    Map<String, Boolean> fijaSegunLaRuta = new LinkedHashMap<>();
    for (String conPliegue :
        List.of(
            "/donante-donaciones",
            "/entidad-recibidas",
            "/donante-entidades",
            "/admin-donaciones",
            "/admin-donantes",
            "/admin-asignaciones?vista=decididas",
            "/donante-notificaciones")) {
      fijaSegunLaRuta.put(conPliegue, false);
    }
    fijaSegunLaRuta.put("/admin-camiones", true);
    fijaSegunLaRuta.put("/admin-asignaciones", true);
    fijaSegunLaRuta.put("/publico-donaciones", true);
    // Sin pliegue y con un filtro elegido: la más alta de las barras de un campo
    fijaSegunLaRuta.put("/admin-camiones?buscar=Norte&capacidad=grande", true);
    for (int ancho : List.of(768, 960, 1280, 1920)) {
      fijaSegunLaRuta.forEach(
          (ruta, debeQuedarFija) ->
              conPagina(
                  ancho,
                  900,
                  false,
                  pagina -> {
                    pagina.navigate(url(ruta));
                    List<?> medidas =
                        (List<?>)
                            pagina.evaluate(
                                """
                                () => {
                                  const b = document.querySelector('.listado');
                                  const prueba = document.createElement('div');
                                  prueba.style.height = 'var(--medida-filtros-fijos)';
                                  document.body.append(prueba);
                                  const medida = prueba.getBoundingClientRect().height;
                                  prueba.remove();
                                  return [getComputedStyle(b).position === 'sticky',
                                    b.getBoundingClientRect().height, medida,
                                    b.dataset.pliegue === 'no'];
                                }
                                """);
                    boolean fija = Boolean.TRUE.equals(medidas.get(0));
                    double alto = ((Number) medidas.get(1)).doubleValue();
                    double medida = ((Number) medidas.get(2)).doubleValue();
                    boolean sinPliegue = Boolean.TRUE.equals(medidas.get(3));
                    if (fija != debeQuedarFija
                        || sinPliegue != debeQuedarFija
                        || (fija && alto > medida + 0.5)) {
                      fallas.add(
                          ruta
                              + " a "
                              + ancho
                              + " px: fija "
                              + fija
                              + " (se esperaba "
                              + debeQuedarFija
                              + "), sin pliegue "
                              + sinPliegue
                              + ", mide "
                              + alto
                              + " px, la medida es "
                              + medida
                              + " px");
                    }
                  }));
    }
    assertThat(fallas)
        .as(
            "Barras del listado que quedan fijas sin ser chicas, o chicas que no, o pasan su medida")
        .isEmpty();
  }

  @Test
  void enElCelularConTabYShiftTabElFocoNoQuedaTapado() {
    List<String> tapados = new ArrayList<>();
    for (String ruta : List.of("/admin-donantes", "/donante-entidades")) {
      conPagina(
          390,
          844,
          false,
          pagina -> {
            pagina.navigate(url(ruta));
            pagina.locator(BUSCAR).focus();
            for (int i = 0; i < 30; i++) {
              pagina.keyboard().press("Tab");
              anotarSiEstaTapado(pagina, ruta + " (Tab)", tapados);
            }
            for (int i = 0; i < 30; i++) {
              pagina.keyboard().press("Shift+Tab");
              anotarSiEstaTapado(pagina, ruta + " (Shift+Tab)", tapados);
            }
          });
    }
    assertThat(tapados).isEmpty();
  }

  private static void anotarSiEstaTapado(Page pagina, String donde, List<String> tapados) {
    Object tapado =
        pagina.evaluate(
            """
            () => {
              const f = document.activeElement;
              if (!f || !f.closest('main') || f.closest('.filtros-barra, .listado')) return null;
              const r = f.getBoundingClientRect();
              const b = document.querySelector('.filtros-barra, .listado');
              const fija = getComputedStyle(b).position === 'sticky';
              const despues = b.compareDocumentPosition(f) & Node.DOCUMENT_POSITION_FOLLOWING;
              const tope = fija && despues ? b.getBoundingClientRect().bottom : 0;
              const menu = document.querySelector('nav.navegacion');
              const piso = menu ? menu.getBoundingClientRect().top : innerHeight;
              return r.top < tope - 1 || r.bottom > piso + 1
                ? (f.textContent || f.name || f.tagName).trim().slice(0, 30) : null;
            }
            """);
    if (tapado instanceof String nombre) {
      tapados.add(donde + ": " + nombre);
    }
  }

  @Test
  void enElCelularElBotonDeConfirmarQuedaEncimaDelMenuHastaElFinal() {
    conPagina(
        360,
        640,
        false,
        pagina -> {
          pagina.navigate(url("/entidad-seguimiento-confirmar"));
          String medir =
              """
              () => {
                const b = document.querySelector('[data-fijo="celular"]').getBoundingClientRect();
                const m = document.querySelector('nav.navegacion').getBoundingClientRect();
                return [Math.round(b.bottom), Math.round(m.top)];
              }
              """;
          // Con el principio del formulario a la vista, el botón ya está abajo, encima del menú.
          pagina.evaluate("() => document.querySelector('form.acta-formulario').scrollIntoView()");
          List<?> arriba = (List<?>) pagina.evaluate(medir);
          assertThat(arriba.get(0)).as("pegado encima del menú").isEqualTo(arriba.get(1));
          pagina.evaluate("() => window.scrollTo(0, document.body.scrollHeight)");
          List<?> abajo = (List<?>) pagina.evaluate(medir);
          assertThat(((Number) abajo.get(0)).intValue())
              .as("al final vuelve a su lugar, por encima del menú")
              .isLessThan(((Number) abajo.get(1)).intValue());
        });
    conPagina(
        1280,
        900,
        false,
        pagina -> {
          pagina.navigate(url("/entidad-seguimiento-confirmar"));
          assertThat(
                  pagina.evaluate(
                      "() => getComputedStyle(document.querySelector('[data-fijo]')).display"))
              .isEqualTo("contents");
        });
  }

  @Test
  void conTabElFocoNoQuedaDebajoDeLaCabeceraNiDeLaBarra() {
    conPagina(
        1280,
        900,
        false,
        pagina -> {
          pagina.navigate(url("/admin-donantes"));
          pagina.locator(BUSCAR).focus();
          List<String> tapados = new ArrayList<>();
          for (int i = 0; i < 40; i++) {
            pagina.keyboard().press("Tab");
            Object tapado =
                pagina.evaluate(
                    """
                    () => {
                      const f = document.activeElement;
                      if (!f || !f.closest('main') || f.closest('.filtros-barra, .listado')) return null;
                      const r = f.getBoundingClientRect();
                      const b = document.querySelector('.filtros-barra, .listado');
                      const menu = document.querySelector('body > header').getBoundingClientRect();
                      // La barra solo tapa lo que viene después de ella.
                      const despues = b.compareDocumentPosition(f) & Node.DOCUMENT_POSITION_FOLLOWING;
                      const tope = despues ? Math.max(menu.bottom, b.getBoundingClientRect().bottom)
                        : menu.bottom;
                      return r.top < tope - 1 || r.bottom > innerHeight + 1
                        ? (f.textContent || f.name || f.tagName).trim().slice(0, 30) : null;
                    }
                    """);
            if (tapado instanceof String nombre) {
              tapados.add(nombre);
            }
          }
          assertThat(tapados).isEmpty();
        });
  }

  @Test
  void laPortadaYLasPaginasCarganLasDosLetrasAntes() {
    conPagina(
        1280,
        900,
        false,
        pagina -> {
          for (String ruta :
              List.of("/publico-portada", "/donante-inicio", "/publico-donaciones")) {
            pagina.navigate(url(ruta));
            assertThat(pagina.locator("head link[rel=preload][as=font][crossorigin]").count())
                .as("precargas en %s", ruta)
                .isEqualTo(2);
          }
        });
  }

  /**
   * Criterio 2 de la ficha: con las letras demoradas (llegan después de la pantalla de carga), la
   * página casi no salta al llegar la definitiva gracias a las letras de respaldo ajustadas.
   */
  @Test
  void conLasLetrasDemoradasLaPaginaCasiNoSalta() {
    List<String> fallas = new ArrayList<>();
    for (String ruta : List.of("/publico-portada", "/donante-inicio")) {
      conPagina(
          1280,
          900,
          false,
          pagina -> {
            pagina.route(
                "**/*.woff2",
                pedido -> {
                  pagina.waitForTimeout(900);
                  pedido.resume();
                });
            pagina.addInitScript(
                "window.__salto = 0; new PerformanceObserver(l => l.getEntries().forEach(e => {"
                    + " if (!e.hadRecentInput) window.__salto += e.value; }))"
                    + ".observe({type: 'layout-shift', buffered: true});");
            pagina.navigate(url(ruta));
            pagina.evaluate("() => document.fonts.ready");
            pagina.waitForTimeout(300);
            double salto = ((Number) pagina.evaluate("() => window.__salto")).doubleValue();
            if (salto >= 0.05) {
              fallas.add(ruta + ": " + salto);
            }
          });
    }
    assertThat(fallas).as("Desplazamiento acumulado de diseño menor a 0,05").isEmpty();
  }

  private static String posicion(Page pagina, String selector) {
    return (String)
        pagina.evaluate("s => getComputedStyle(document.querySelector(s)).position", selector);
  }

  private String url(String ruta) {
    return "http://localhost:" + puerto + ruta;
  }

  private static void conPagina(int ancho, int alto, boolean reducir, Consumer<Page> prueba) {
    try (Playwright playwright = Playwright.create();
        Browser navegador = playwright.chromium().launch();
        BrowserContext contexto =
            navegador.newContext(
                new Browser.NewContextOptions()
                    .setViewportSize(ancho, alto)
                    .setReducedMotion(
                        reducir ? ReducedMotion.REDUCE : ReducedMotion.NO_PREFERENCE))) {
      prueba.accept(contexto.newPage());
    }
  }
}
