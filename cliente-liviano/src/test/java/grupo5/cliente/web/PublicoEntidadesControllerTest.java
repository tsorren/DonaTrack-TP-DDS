package grupo5.cliente.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.cliente.maqueta.MaquetaConfig;
import grupo5.cliente.puertos.PublicoEntidadesPuerto;
import grupo5.cliente.vistas.PublicoEntidadesVista;
import grupo5.cliente.vistas.PublicoEntidadesVista.Entidad;
import grupo5.cliente.vistas.PublicoEntidadesVista.Pedido;
import grupo5.cliente.vistas.PublicoMapaVista.Entrega;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Entidades y necesidades con lo que da el puerto, sin lo que la API pública no trae: sin
 * categorías, sin emergencias, sin misión ni lo cubierto del mes.
 */
@WebMvcTest(PublicoEntidadesController.class)
@ActiveProfiles("maqueta")
@Import({MaquetaConfig.class, Pantallas.class, PublicoEntidadesControllerTest.DatosDeLaApi.class})
class PublicoEntidadesControllerTest {

  @TestConfiguration
  static class DatosDeLaApi {

    @Bean
    PublicoEntidadesPuerto entidades() {
      return () -> datos;
    }
  }

  /** Lo que devuelve el puerto; cada test lo arma. */
  private static PublicoEntidadesVista datos;

  @Autowired private MockMvc mvc;

  private static PublicoEntidadesVista conEntidades(Entidad... entidades) {
    return new PublicoEntidadesVista(
        List.of(entidades),
        31,
        "10 de noviembre de 2026",
        null,
        false,
        false,
        "Todavía no mostramos X.");
  }

  private static Entidad parroquia(String nombre, String tipo) {
    return new Entidad(
        "e2",
        tipo,
        nombre,
        null,
        null,
        null,
        null,
        null,
        List.of(
            new Pedido(
                "Frazadas",
                null,
                "Piden 20",
                "Sin fecha de cierre",
                null,
                20,
                "extraordinaria",
                false)));
  }

  @Test
  void muestraLasEntidadesDelPuertoYDiceLoQueNoSabe() throws Exception {
    datos = conEntidades(parroquia("Parroquia Ejemplo", "Otra"));

    mvc.perform(get("/publico-entidades?agrupar=tipo"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Otras organizaciones")))
        .andExpect(content().string(containsString("Parroquia Ejemplo")))
        .andExpect(content().string(containsString("de las 31 que están en DonaTrack")))
        .andExpect(content().string(containsString("Al 10 de noviembre de 2026")))
        .andExpect(content().string(containsString("Piden 20")))
        .andExpect(content().string(containsString("Todavía no mostramos X.")))
        .andExpect(content().string(not(containsString("Necesidades satisfechas"))))
        .andExpect(content().string(not(containsString("Misión:"))))
        .andExpect(content().string(not(containsString("Emergencias"))))
        .andExpect(content().string(not(containsString("Todas las categorías"))))
        .andExpect(content().string(not(containsString("Comedor Barrio Ejemplo"))))
        // HG-04: sin lo que falta, la cuenta va en palabras y sin barra
        .andExpect(content().string(not(containsString("<progress"))));
  }

  private static Entidad comedor(int numero) {
    return new Entidad(
        "c" + numero,
        "Comedor",
        "Comedor Número " + numero,
        null,
        null,
        null,
        null,
        null,
        List.of(
            new Pedido(
                "Arroz", null, "Faltan 25 de 40 kg", "Se repite", 25, 40, "recurrente", false)));
  }

  @Test
  void pasaDePaginaDeASeisConservandoLosFiltros() throws Exception {
    datos =
        conEntidades(
            comedor(1), comedor(2), comedor(3), comedor(4), comedor(5), comedor(6), comedor(7));

    mvc.perform(get("/publico-entidades?pedido=recurrente"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Comedor Número 6")))
        .andExpect(content().string(not(containsString("Comedor Número 7"))))
        .andExpect(content().string(containsString("Página 1 de 2.")))
        .andExpect(content().string(containsString("aria-label=\"Páginas de organizaciones\"")))
        .andExpect(
            content().string(containsString("/publico-entidades?pedido=recurrente&amp;pagina=2")))
        // HG-04: con lo que falta de cuánto, la barra acompaña la cuenta
        .andExpect(content().string(containsString("aria-label=\"Arroz: faltan 25 de 40 kg\"")));

    mvc.perform(get("/publico-entidades?pedido=recurrente&pagina=2"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Comedor Número 7")))
        .andExpect(content().string(not(containsString("Comedor Número 1<"))))
        .andExpect(content().string(containsString("Página 2 de 2.")));
  }

  @Test
  void conUnaSolaPaginaNoHayPaginador() throws Exception {
    datos = conEntidades(comedor(1), comedor(2));

    mvc.perform(get("/publico-entidades"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Comedor Número 2")))
        .andExpect(content().string(not(containsString("Páginas de organizaciones"))))
        .andExpect(content().string(not(containsString("Página 1 de"))));
  }

  /** Pulido del 2026-12-12: por defecto, la lista completa, sin los títulos de los grupos. */
  @Test
  void porDefectoEsLaListaCompletaSinGrupos() throws Exception {
    datos = conEntidades(parroquia("Comedor del Sur", "Comedor"));

    mvc.perform(get("/publico-entidades"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Comedor del Sur")))
        .andExpect(content().string(not(containsString("data-v=\"grupo\""))));
  }

  @Test
  void unaEntidadDeUnTipoConocidoVaEnSuGrupo() throws Exception {
    datos = conEntidades(parroquia("Comedor del Sur", "Comedor"));

    mvc.perform(get("/publico-entidades?agrupar=tipo"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Comedores y merenderos")))
        .andExpect(content().string(not(containsString("Otras organizaciones"))));
  }

  @Test
  void conUnNombreConApostrofoLaPaginaSigue() throws Exception {
    datos = conEntidades(parroquia("Hogar 'San José' \" __${1+1}__", "Hogar"));

    mvc.perform(get("/publico-entidades?q=hogar&agrupar=tipo"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Hogares")))
        .andExpect(content().string(not(containsString("__2__"))));
  }

  private static Pedido pide(String que, String cat) {
    return new Pedido(que, cat, "Piden 10", "Se repite", null, 10, "recurrente", false);
  }

  /**
   * La tarjeta desplegable (prueba 4 de las ABC, opción A, 2026-12-12): en la cabeza, el nombre,
   * las categorías y la misión (recortada, a la vista solo desplegada); en el details, con la
   * flecha redonda, todas las necesidades con su avance. Con ?abrir=<clave>, llega desplegada.
   */
  @Test
  void cadaTarjetaPliegaTodasSusNecesidadesDebajoDeLaFlecha() throws Exception {
    datos =
        conEntidades(
            new Entidad(
                "comedor",
                "Comedor",
                "Comedor Ejemplo",
                "alimentos",
                null,
                null,
                "Damos el almuerzo a 120 personas.",
                null,
                List.of(
                    pide("Arroz", "alimentos"),
                    pide("Fideos", "alimentos"),
                    new Pedido(
                        "Camperas",
                        "ropa",
                        "Faltan 15 de 20 unidades",
                        "Hasta el 15 de noviembre",
                        15,
                        20,
                        "extraordinaria",
                        false))),
            parroquia("Parroquia Ejemplo", "Otra"));

    String pagina =
        mvc.perform(get("/publico-entidades"))
            .andExpect(status().isOk())
            .andExpect(
                content()
                    .string(
                        containsString(
                            "<summary class=\"flecha-redonda\"><span class=\"solo-lectores\">Ver las"
                                + " necesidades de Comedor Ejemplo</span></summary>")))
            .andExpect(content().string(containsString("Ver las necesidades de Parroquia Ejemplo")))
            .andExpect(content().string(containsString("data-forma=\"avance\"")))
            .andExpect(content().string(not(containsString("necesidades más"))))
            .andExpect(content().string(containsString("Leer más.")))
            // HG-04: la barra y el porcentaje, solo si se sabe cuánto falta de cuánto
            .andExpect(content().string(containsString("25 %</span>")))
            .andReturn()
            .getResponse()
            .getContentAsString();
    int flecha = pagina.indexOf("<details class=\"organizacion-mas\"");
    assertTrue(flecha > 0, "el details del comedor");
    int mision = pagina.indexOf("Damos el almuerzo a 120 personas.");
    assertTrue(mision > 0 && mision < flecha, "la misión, en la cabeza");
    assertTrue(pagina.indexOf("<b>Arroz</b>") > flecha, "la primera necesidad, plegada");
    assertTrue(pagina.indexOf("<b>Camperas</b>") > flecha, "y la tercera también");
    assertEquals(
        1,
        pagina.split("class=\"necesidad-cifra\"", -1).length - 1,
        "solo las Camperas dicen de cuánto");

    // Con ?abrir=<clave>, esa tarjeta llega desplegada.
    mvc.perform(get("/publico-entidades?abrir=comedor"))
        .andExpect(
            content().string(containsString("<details class=\"organizacion-mas\" open=\"open\"")));
  }

  /**
   * Las entregas dentro de la tarjeta (prueba 6 de las ABC, opción A): el número del mapa en el
   * círculo del marcador y, desplegada, bajo un filete y después de las necesidades, cada entrega
   * confirmada con su fecha y "Ver foto". Una organización sin entregas va sin filete.
   */
  @Test
  void laTarjetaMuestraElNumeroDelMapaYLasEntregasConfirmadas() throws Exception {
    datos =
        new PublicoEntidadesVista(
            List.of(
                new Entidad(
                    "comedor",
                    "Comedor",
                    "Comedor Ejemplo",
                    "alimentos",
                    1,
                    null,
                    null,
                    null,
                    List.of(pide("Arroz", "alimentos"))),
                parroquia("Parroquia Ejemplo", "Otra")),
            31,
            "10 de noviembre de 2026",
            null,
            true,
            false,
            null,
            Map.of(
                "comedor",
                List.of(
                    new Entrega(
                        "Fideos secos, 8 kg",
                        "alimentos",
                        "Alimentos",
                        "5 de noviembre",
                        "2026",
                        "2026-11-05",
                        "Comedor Ejemplo",
                        "/fotos/una/foto",
                        "Foto de los fideos"))));

    String pagina =
        mvc.perform(get("/publico-entidades"))
            .andExpect(status().isOk())
            .andExpect(
                content()
                    .string(
                        containsString(
                            "<span class=\"mapa-marcador\" data-tamano=\"chico\""
                                + " aria-hidden=\"true\">1</span>")))
            .andExpect(content().string(containsString("Número 1 en el mapa.")))
            .andExpect(
                content()
                    .string(
                        containsString("aria-label=\"Entregas confirmadas de Comedor Ejemplo\"")))
            .andExpect(
                content()
                    .string(
                        containsString("<time datetime=\"2026-11-05\">5 de noviembre</time>")))
            .andExpect(
                content()
                    .string(
                        containsString("popovertarget=\"entidad-comedor-foto-1\">Ver foto<span")))
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertTrue(
        pagina.indexOf("<b>Arroz</b>") < pagina.indexOf("<b>Fideos secos, 8 kg</b>"),
        "las entregas, después de las necesidades");
    assertEquals(
        1,
        pagina.split("class=\"organizacion-filete\"", -1).length - 1,
        "la parroquia, sin entregas, va sin filete");
  }

  /**
   * La emergencia (prueba 2 de las ABC, opción C, con el ajuste de la diseñadora): el chip
   * "Emergencia" de la cabeza abre el globo que la explica, con el motivo si la organización lo
   * cuenta y "Ver solo las emergencias". Sin lo cubierto del mes ni el número del mapa (como llega
   * de la API), la tarjeta va sin pie y sin el botón del mapa.
   */
  @Test
  void elChipEmergenciaAbreElGloboConElMotivo() throws Exception {
    datos =
        conEntidades(
            new Entidad(
                "hogar",
                "Hogar",
                "Hogar Ejemplo",
                "ropa",
                null,
                null,
                null,
                "Un temporal tiró abajo el techo.",
                List.of(
                    new Pedido(
                        "Chapas",
                        null,
                        "Piden 10",
                        "Sin fecha",
                        null,
                        10,
                        "extraordinaria",
                        true))),
            parroquia("Parroquia Ejemplo", "Otra"));

    String pagina =
        mvc.perform(get("/publico-entidades"))
            .andExpect(status().isOk())
            .andExpect(
                content()
                    .string(
                        containsString("class=\"info-chip\" popovertarget=\"emergencia-hogar\"")))
            .andExpect(content().string(containsString(", qué significa</span>")))
            .andExpect(content().string(containsString("Qué es una emergencia")))
            .andExpect(
                content().string(containsString("href=\"/publico-entidades?emergencia=si\"")))
            .andExpect(content().string(not(containsString("data-v=\"pie\""))))
            .andExpect(content().string(not(containsString("Ver entregas en el mapa"))))
            .andReturn()
            .getResponse()
            .getContentAsString();
    int globo = pagina.indexOf("id=\"emergencia-hogar\"");
    assertTrue(globo > 0, "el globo del hogar");
    assertTrue(pagina.indexOf("Un temporal tiró abajo el techo.") > globo, "con el motivo");
    assertEquals(
        pagina.indexOf("class=\"info-chip\""),
        pagina.lastIndexOf("class=\"info-chip\""),
        "la parroquia, sin emergencia, no lleva el chip");
  }

  @Test
  void lasNecesidadesSatisfechasDelMesNoCambianConLosFiltros() throws Exception {
    datos =
        new PublicoEntidadesVista(
            List.of(
                new Entidad(
                    "comedor",
                    "Comedor",
                    "Comedor Ejemplo",
                    "alimentos",
                    null,
                    3,
                    null,
                    null,
                    List.of(
                        pide("Arroz", "alimentos"),
                        pide("Fideos", "alimentos"),
                        pide("Camperas", "ropa"),
                        pide("Medias", "ropa"),
                        pide("Frazadas", "ropa")))),
            31,
            "10 de noviembre de 2026",
            "octubre de 2026",
            true,
            false,
            null);

    // el total del mes son todas sus necesidades vigentes, no solo las que pasan el filtro
    for (String ruta : List.of("/publico-entidades", "/publico-entidades?categoria=ropa")) {
      mvc.perform(get(ruta))
          .andExpect(status().isOk())
          .andExpect(
              content().string(containsString("Necesidades satisfechas en octubre: 3 de 8.")))
          .andExpect(content().string(containsString("data-v=\"pie\"")));
    }
  }

  @Test
  void sinEntidadesConPedidosMuestraElEstadoVacio() throws Exception {
    datos = conEntidades();

    mvc.perform(get("/publico-entidades"))
        .andExpect(status().isOk())
        .andExpect(
            content()
                .string(containsString("Ninguna organización tiene necesidades vigentes ahora.")));
  }
}
