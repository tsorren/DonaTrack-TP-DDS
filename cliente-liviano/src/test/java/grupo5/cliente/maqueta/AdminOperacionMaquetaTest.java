package grupo5.cliente.maqueta;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.cliente.web.AdminAsignacionesController;
import grupo5.cliente.web.AdminCamionesController;
import grupo5.cliente.web.AdminDonacionesController;
import grupo5.cliente.web.Pantallas;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * La operación del admin en la maqueta: los datos de ejemplo salen del adaptador y cada pantalla de
 * resultado muestra lo que cambió.
 */
@WebMvcTest({
  AdminCamionesController.class,
  AdminAsignacionesController.class,
  AdminDonacionesController.class
})
@ActiveProfiles("maqueta")
@Import({MaquetaConfig.class, Pantallas.class, AdminOperacionMaqueta.class})
class AdminOperacionMaquetaTest {

  @Autowired private MockMvc mvc;

  @Test
  void camionesYSusPantallasDeResultado() throws Exception {
    mvc.perform(get("/admin-camiones"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Al 15 de octubre de 2026, 18:30.")))
        .andExpect(
            content().string(containsString("Entregas del 16 de septiembre al 15 de octubre")))
        .andExpect(content().string(not(containsString("Camión Mediano"))));
    mvc.perform(get("/admin-camiones-deshabilitado"))
        .andExpect(content().string(containsString("Service de frenos. Desde hoy, 18:35.")));
    mvc.perform(get("/admin-camiones-agregado"))
        .andExpect(content().string(containsString("Camión Mediano")));
  }

  /**
   * ADM1-07: Camiones deriva de A03. La cabecera del galpón con las utilidades de composición y el
   * botón denso, sin la cabecera heredada de la mesa; el error de la lista es el aviso del
   * catálogo; el mapa chico deja sus márgenes para los marcadores.
   */
  @Test
  void camionesDerivaDeLaBandejaDelGalpon() throws Exception {
    mvc.perform(get("/admin-camiones"))
        .andExpect(
            content()
                .string(
                    matchesPattern(
                        "(?s).*<header class=\"racimo\" data-alinea=\"entre arriba\">.*<h1>Camiones</h1>.*")))
        .andExpect(
            content()
                .string(
                    matchesPattern(
                        "(?s).*class=\"boton\" data-tamano=\"chico\""
                            + " popovertarget=\"agregar-camion\">Agregar camión</button>.*")))
        .andExpect(content().string(not(containsString("mesa-cabecera"))))
        .andExpect(content().string(not(containsString("class=\"rotulo\""))))
        // El estado, en la barra junto a Capacidad (ya no en pestañas; 2026-12-13)
        .andExpect(content().string(not(containsString("class=\"segmentos\""))))
        .andExpect(content().string(containsString("Todos los estados · 5")))
        .andExpect(content().string(containsString("En depósito · 1")));
    // El mapa chico de la ficha, con la ruta a la vista
    mvc.perform(get("/admin-camiones?camion=ab123cd&ruta=1"))
        .andExpect(content().string(containsString("data-mapa-margenes=\"")));
    mvc.perform(get("/admin-camiones?escenario=error"))
        .andExpect(content().string(containsString("class=\"aviso\" data-tipo=\"error\"")))
        .andExpect(content().string(containsString("No pudimos cargar los camiones.")))
        .andExpect(content().string(not(containsString("class=\"banner\""))));
    mvc.perform(get("/admin-camiones-agregar-error"))
        .andExpect(content().string(containsString("Revisá 2 datos para seguir.")))
        .andExpect(
            content()
                .string(containsString("<header class=\"racimo\" data-alinea=\"entre arriba\">")));
  }

  /**
   * El dashboard de camiones de la diseñadora (2026-12-13): la tarjeta de cada estado con su dibujo
   * (los camiones de la diseñadora: bultos, mecánico; el mapa chico) y la ficha con la capacidad en
   * uso, lo asignado con "Ver todas", el programa y "Ver ruta".
   */
  @Test
  void camionesSiguenElWireframeConElEstadoEnDeposito() throws Exception {
    mvc.perform(get("/admin-camiones"))
        .andExpect(content().string(containsString("En depósito")))
        .andExpect(content().string(containsString("<symbol id=\"flota-camion-vacio\"")))
        .andExpect(content().string(containsString("href=\"#flota-camion-bultos\"")))
        .andExpect(content().string(containsString("href=\"#flota-camion-taller\"")))
        // La carga del que está en ruta llena el panel del camión vacío
        .andExpect(content().string(containsString("data-parte=\"carga\"")))
        .andExpect(content().string(containsString("class=\"flota-plano\"")))
        .andExpect(content().string(containsString("Ver mapa")))
        // De partida, el que está en ruta: su salida es la real y no la programada
        .andExpect(content().string(containsString("<dt>Salida</dt>")))
        .andExpect(content().string(containsString("2.625 kg (75 %)")));
    mvc.perform(get("/admin-camiones?camion=ae012ij"))
        .andExpect(content().string(containsString("id=\"ficha-titulo\">Furgón Oeste</h2>")))
        .andExpect(content().string(containsString("1.170 kg (78 %)")))
        .andExpect(content().string(containsString("Donaciones asignadas")))
        .andExpect(content().string(containsString("Ver todas (5)")))
        .andExpect(content().string(containsString("Salida programada")))
        .andExpect(content().string(containsString("Llegada programada")))
        .andExpect(
            content()
                .string(
                    containsString(
                        "href=\"/admin-camiones?camion=ae012ij&amp;ruta=1#ficha-viaje\"")))
        // Sigue siendo disponible para Logística: se puede deshabilitar
        .andExpect(content().string(containsString("Deshabilitar: camión AE 012 IJ")));
    mvc.perform(get("/admin-camiones?estado=deposito"))
        .andExpect(content().string(containsString("Furgón Oeste")))
        .andExpect(content().string(not(containsString("Camión Norte"))));
  }

  /**
   * Pedidos de la diseñadora (2026-12-13): "Ver todas (N)" queda debajo de las primeras y, con la
   * lista entera, "Ver menos" debajo (nunca lista, botón, lista); "Ver ruta" muestra el tablero,
   * que con viaje llega oculto, y entonces dice "Ocultar ruta". Sin viaje no hay botón y el tablero
   * se ve.
   */
  @Test
  void camionesPlieganLasAsignadasYLaRutaConEnlacesReales() throws Exception {
    mvc.perform(get("/admin-camiones?camion=ae012ij"))
        .andExpect(
            content().string(not(containsString("20 kg de lentejas · Comedor Barrio Ejemplo"))))
        .andExpect(
            content()
                .string(
                    matchesPattern(
                        "(?s).*</ul>\\s*<a data-parte=\"ver-todas\"\\s+href=\"/admin-camiones\\?camion=ae012ij&amp;todas=1#ficha-asignadas\"[^>]*>Ver"
                            + " todas \\(5\\)</a>\\s*</section>.*")))
        .andExpect(content().string(not(containsString("id=\"ficha-ruta\""))))
        .andExpect(content().string(containsString(">Ver ruta</a>")));
    mvc.perform(get("/admin-camiones?camion=ae012ij&todas=1&ruta=1"))
        .andExpect(content().string(containsString("20 kg de lentejas · Comedor Barrio Ejemplo")))
        .andExpect(
            content()
                .string(
                    matchesPattern(
                        "(?s).*</ul>\\s*<a data-parte=\"ver-todas\"\\s+href=\"/admin-camiones\\?camion=ae012ij&amp;ruta=1#ficha-asignadas\"[^>]*>Ver"
                            + " menos</a>\\s*</section>.*")))
        .andExpect(content().string(containsString("id=\"ficha-ruta\"")))
        .andExpect(content().string(containsString("5 paradas, todavía sin salir")))
        .andExpect(
            content()
                .string(
                    containsString(
                        "href=\"/admin-camiones?camion=ae012ij&amp;todas=1#ficha-ver-ruta\"")))
        .andExpect(content().string(containsString(">Ocultar ruta</a>")));
    // Sin viaje (disponible), sin botón y con el tablero a la vista
    mvc.perform(get("/admin-camiones?camion=ac456ef"))
        .andExpect(content().string(containsString("id=\"ficha-ruta\"")))
        .andExpect(content().string(not(containsString("data-parte=\"ver-ruta\""))));
  }

  @Test
  void asignacionesYSusPantallasDeResultado() throws Exception {
    mvc.perform(get("/admin-asignaciones"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Última asignación: hoy, 0:00 · generó 12")))
        .andExpect(content().string(containsString("Propuestas sin problemas · 4")))
        .andExpect(content().string(containsString("Quienes menos recibieron · 2.º de 6")));
    mvc.perform(get("/admin-asignaciones-corrida?escenario=nuevas"))
        .andExpect(content().string(containsString("Propuestas sin problemas · 6")));
    mvc.perform(get("/admin-asignaciones-aprobada"))
        .andExpect(content().string(containsString("Propuestas sin problemas · 3")))
        .andExpect(content().string(not(containsString("Lentejas · 15 kg (de Juan Ejemplo)"))));
    mvc.perform(get("/admin-asignaciones?pestana=conflictos"))
        .andExpect(content().string(containsString("Propuestas en conflicto · 4")))
        .andExpect(content().string(containsString("Ya no alcanza: Azúcar · 15 kg")));
    mvc.perform(get("/admin-asignaciones?pestana=destino&donacion=arroz-ana"))
        .andExpect(content().string(containsString("La piden 2 propuestas y no alcanza")));
  }

  @Test
  void donacionesYElDetalleDeLaVencida() throws Exception {
    mvc.perform(get("/admin-donaciones?vence=pronto"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Pan lactal · 15 u")))
        .andExpect(content().string(not(containsString("Arroz · 25 kg"))));
    mvc.perform(get("/admin-donaciones-detalle?donacion=lentejas"))
        .andExpect(
            content().string(containsString("8 de octubre: Comedor Barrio Ejemplo confirmó que")));
    mvc.perform(get("/admin-donaciones-detalle-vencida"))
        .andExpect(content().string(containsString("la marcaste como vencida. Dejó de estar")));
  }
}
