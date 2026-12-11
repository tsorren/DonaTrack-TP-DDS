package grupo5.cliente.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.cliente.maqueta.MaquetaConfig;
import grupo5.cliente.puertos.EntidadPerfilPuerto;
import grupo5.cliente.vistas.EntidadPerfilVista;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Mi perfil de la entidad con lo que da Donaciones, con datos que faltan; por {@code ?entidad=}.
 */
@WebMvcTest(
    controllers = {EntidadPerfilController.class, PantallasController.class},
    properties = "cliente.datos.cuenta=parametro")
@ActiveProfiles("maqueta")
@Import({
  MaquetaConfig.class,
  Pantallas.class,
  CuentaPorParametro.class,
  EntidadPerfilControllerTest.UnPerfil.class
})
class EntidadPerfilControllerTest {

  private static final String PANTALLA = "/entidad-perfil";
  private static final String COMEDOR = "6f1c2c1e-0000-4000-8000-0000000000c1";
  private static final String CENTRO = "6f1c2c1e-0000-4000-8000-0000000000c2";

  /** El rubro de cada entidad de prueba, como texto libre; la que no figura no lo tiene cargado. */
  private static final Map<UUID, String> RUBROS =
      Map.of(
          UUID.fromString(COMEDOR), "Comedor comunitario",
          UUID.fromString(CENTRO), "Centro comunitario");

  @TestConfiguration
  static class UnPerfil {

    @Bean
    EntidadPerfilPuerto perfiles() {
      return entidad ->
          new EntidadPerfilVista(
              "Club Ejemplo",
              null,
              RUBROS.get(entidad),
              "institucion",
              null,
              "Ana Ejemplo",
              null,
              "club@ejemplo.org",
              null,
              null,
              "correo",
              "Todavía no aceptaste los términos y la política de privacidad.");
    }
  }

  @Autowired private MockMvc mvc;

  @Test
  void sinEntidadMandaAIngresar() throws Exception {
    mvc.perform(get(PANTALLA)).andExpect(redirectedUrl("/publico-ingresar"));
  }

  @Test
  void muestraLosDatosDeLaEntidad() throws Exception {
    mvc.perform(get(PANTALLA).param("entidad", "6f1c2c1e-0000-4000-8000-0000000000e1"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("value=\"Club Ejemplo\"")))
        .andExpect(content().string(containsString("value=\"institucion\" checked=\"checked\"")))
        .andExpect(content().string(containsString("value=\"Ana Ejemplo\"")))
        .andExpect(content().string(containsString("Todavía no aceptaste los términos")))
        .andExpect(content().string(not(containsString("Calle Ejemplo 450"))))
        .andExpect(content().string(not(containsString("11 5555-0200"))));
  }

  /**
   * «Qué es» marca la opción con la que empieza el rubro y guarda el rubro entero; el que no
   * empieza como ninguna queda en «Otra», con su texto; sin rubro no se marca nada.
   */
  @Test
  void queEsMarcaLaOpcionDelRubroSinRecortarlo() throws Exception {
    mvc.perform(get(PANTALLA).param("entidad", COMEDOR))
        .andExpect(status().isOk())
        .andExpect(
            content()
                .string(
                    containsString(
                        "<option value=\"Comedor comunitario\" selected=\"selected\">Comedor</option>")))
        .andExpect(
            content().string(containsString("<option value=\"Merendero\">Merendero</option>")))
        .andExpect(content().string(containsString("<option value=\"Otra\">Otra</option>")));
    mvc.perform(get(PANTALLA).param("entidad", CENTRO))
        .andExpect(status().isOk())
        .andExpect(
            content()
                .string(
                    containsString(
                        "<option value=\"Centro comunitario\" selected=\"selected\">Otra</option>")))
        .andExpect(content().string(containsString("<option value=\"Comedor\">Comedor</option>")));
    mvc.perform(get(PANTALLA).param("entidad", "6f1c2c1e-0000-4000-8000-0000000000e1"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<option value=\"Otra\">Otra</option>")))
        .andExpect(content().string(not(containsString("selected=\"selected\">"))));
  }

  /**
   * Deriva de A12 (ORG-06): un formulario por sección, con los campos, las opciones y el botón del
   * catálogo, y sin las clases del perfil del donante. Cada formulario guarda con la pieza envio.
   */
  @Test
  void cadaSeccionEsUnFormularioConLasPiezasDelCatalogo() throws Exception {
    mvc.perform(get(PANTALLA).param("entidad", "6f1c2c1e-0000-4000-8000-0000000000e1"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("/css/entidad-perfil.css")))
        .andExpect(content().string(containsString("<h1>Mi perfil</h1>")))
        .andExpect(content().string(containsString("aria-label=\"Secciones de tu perfil\"")))
        .andExpect(
            content().string(containsString("hx-indicator=\"#enviando-entidad-perfil-datos\"")))
        .andExpect(
            content().string(containsString("hx-indicator=\"#enviando-entidad-perfil-avisos\"")))
        .andExpect(content().string(containsString("<div class=\"campo\">")))
        .andExpect(content().string(containsString("<fieldset class=\"opciones\"")))
        .andExpect(content().string(containsString("class=\"boton\" data-tono=\"principal\"")))
        .andExpect(content().string(not(containsString("class=\"formulario"))))
        .andExpect(content().string(not(containsString("class=\"perfil"))))
        .andExpect(content().string(not(containsString("donante-perfil.css"))));
  }

  /** DA-06: después de guardar, el perfil muestra el aviso breve del servidor en su región. */
  @Test
  void despuesDeGuardarMuestraElAvisoBreve() throws Exception {
    mvc.perform(
            get(PANTALLA)
                .param("entidad", "6f1c2c1e-0000-4000-8000-0000000000e1")
                .flashAttr(Envios.AVISO, "Todavía no podemos guardar estos cambios desde acá."))
        .andExpect(status().isOk())
        .andExpect(
            content()
                .string(
                    containsString(
                        "class=\"aviso-breve\" data-estado=\"hecho\">Todavía no podemos guardar"
                            + " estos cambios desde acá.")));
  }

  /** En la maqueta, la ruta de guardado sigue: es el perfil con el aviso breve de la sección. */
  @Test
  void enLaMaquetaGuardadoEsElPerfilConElAvisoBreve() throws Exception {
    mvc.perform(
            get("/entidad-perfil-guardado")
                .param("entidad", "6f1c2c1e-0000-4000-8000-0000000000e1")
                .param("seccion", "datos"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<h1>Mi perfil</h1>")))
        .andExpect(content().string(containsString("class=\"aviso-breve\" data-estado=\"hecho\"")))
        .andExpect(
            content()
                .string(
                    containsString(
                        "Guardamos los datos de tu organización.</p><button type=\"button\"\n"
                            + "        class=\"aviso-cerrar\" data-cerrar"
                            + " aria-label=\"Cerrar el aviso\">×</button></div>")))
        .andExpect(content().string(not(containsString("Guardamos cómo te avisamos."))));
  }
}
