package grupo5.cliente.maqueta;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * La portada y las demás públicas con la sesión iniciada, en la maqueta (docs/interfaz/flujos/
 * r11-p1-portada.md, R11-15): {@code ?escenario=con-sesion} muestra la cuenta y "Ir a mi inicio" en
 * lugar de "Ingresar" y "Crear una cuenta"; {@code ?escenario=con-sesion-pendiente}, la cuenta con
 * la solicitud en revisión y "Ver mi solicitud".
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("maqueta")
class PortadaConSesionMaquetaTest {

  private static final String CREAR_UNA_CUENTA = "href=\"/publico-registro\"";
  private static final String INGRESAR = "href=\"/publico-ingresar\"";
  private static final String CERRAR_SESION = "Cerrar sesión";
  private static final String IR_A_MI_INICIO = "Ir a mi inicio";
  private static final String ADMINISTRADORES = "href=\"/admin-administradores\"";

  @Autowired private MockMvc mvc;

  @Test
  void conSesionLaPortadaMuestraLaCuentaYIrAMiInicio() throws Exception {
    mvc.perform(get("/publico-portada?escenario=con-sesion"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("class=\"navegacion-cuenta\"")))
        .andExpect(content().string(containsString("aria-label=\"Cuenta de Distribuidora")))
        .andExpect(content().string(containsString(IR_A_MI_INICIO)))
        .andExpect(content().string(containsString(">Mi inicio<")))
        .andExpect(content().string(containsString("href=\"/donante-inicio\"")))
        .andExpect(content().string(containsString("href=\"/donante-perfil\">Mi perfil")))
        .andExpect(content().string(containsString(CERRAR_SESION)))
        // Con la sesión, el menú público sigue entero: Cómo funciona incluida (DA-05).
        .andExpect(content().string(containsString("href=\"/publico-nosotros\"")))
        .andExpect(content().string(not(containsString(CREAR_UNA_CUENTA))))
        .andExpect(content().string(not(containsString(INGRESAR))))
        .andExpect(content().string(not(containsString("armazon-avisos"))))
        .andExpect(
            content()
                .string(
                    not(matchesPattern("(?s).*aria-current=\"page\"[^>]*>\\s*<span[^>]*>Ir a.*"))));
  }

  @Test
  void elLogoDeLaPortadaLlevaALaPortadaConOSinSesion() throws Exception {
    for (String direccion : List.of("/publico-portada", "/publico-portada?escenario=con-sesion")) {
      mvc.perform(get(direccion))
          .andExpect(content().string(containsString("aria-label=\"DonaTrack, ir a la portada\"")))
          .andExpect(content().string(not(containsString("ir al inicio"))));
    }
  }

  @Test
  void laAdministracionVaASuInicioConSuPerfilYAdministradores() throws Exception {
    // Desde R11-10 (p1-admins) la administración tiene su Mi perfil y, solo ella, Administradores.
    mvc.perform(get("/publico-portada?escenario=con-sesion&area=admin"))
        .andExpect(content().string(containsString("href=\"/admin-inicio\"")))
        .andExpect(content().string(containsString(IR_A_MI_INICIO)))
        .andExpect(content().string(containsString("href=\"/admin-perfil\">Mi perfil")))
        .andExpect(content().string(containsString(ADMINISTRADORES)));
    mvc.perform(get("/publico-portada?escenario=con-sesion&area=entidad"))
        .andExpect(content().string(containsString("href=\"/entidad-inicio\"")))
        .andExpect(content().string(containsString("href=\"/entidad-perfil\">Mi perfil")))
        .andExpect(content().string(not(containsString(ADMINISTRADORES))));
  }

  @Test
  void conLaSolicitudPendienteOfreceVerLaSolicitudSinMiPerfil() throws Exception {
    mvc.perform(get("/publico-portada?escenario=con-sesion-pendiente"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("class=\"navegacion-cuenta\"")))
        .andExpect(content().string(containsString("Ver mi solicitud")))
        .andExpect(content().string(containsString(">Mi solicitud<")))
        .andExpect(content().string(containsString("href=\"/publico-registro-entidad-enviada\"")))
        .andExpect(content().string(containsString("Solicitud en revisión")))
        .andExpect(content().string(containsString(CERRAR_SESION)))
        .andExpect(content().string(not(containsString(IR_A_MI_INICIO))))
        .andExpect(content().string(not(containsString(">Mi perfil<"))))
        .andExpect(content().string(not(containsString(CREAR_UNA_CUENTA))));
  }

  @Test
  void sinSesionLaPortadaSigueConElEncabezadoDeVisitante() throws Exception {
    for (String direccion :
        List.of("/", "/publico-portada", "/publico-portada?escenario=vacio", "/publico-mapa")) {
      mvc.perform(get(direccion))
          .andExpect(content().string(containsString(CREAR_UNA_CUENTA)))
          .andExpect(content().string(containsString(INGRESAR)))
          .andExpect(content().string(not(containsString("class=\"navegacion-cuenta\""))))
          .andExpect(content().string(not(containsString(IR_A_MI_INICIO))));
    }
  }

  @Test
  void lasDemasPublicasTambienMuestranLaCuenta() throws Exception {
    for (String pantalla :
        List.of("publico-donaciones", "publico-mapa", "publico-entidades", "publico-legales")) {
      mvc.perform(get("/" + pantalla + "?escenario=con-sesion"))
          .andExpect(status().isOk())
          .andExpect(content().string(containsString("class=\"navegacion-cuenta\"")))
          .andExpect(content().string(containsString(IR_A_MI_INICIO)))
          .andExpect(content().string(not(containsString(CREAR_UNA_CUENTA))));
    }
  }

  /**
   * Las informativas (Cómo funciona, Cómo donar y Ayuda) con la sesión iniciada llevan el menú de
   * la cuenta, como Contacto: desde el área propia no cambia el encabezado ni se invita a crear una
   * cuenta o a ingresar. Con la solicitud pendiente no hay marco privado: el público, con su
   * cuenta.
   */
  @Test
  void lasInformativasLlevanElMarcoPrivadoYNoInvitanACrearUnaCuenta() throws Exception {
    for (String pantalla :
        List.of("publico-nosotros", "publico-para-donantes", "publico-para-entidades")) {
      mvc.perform(get("/" + pantalla + "?escenario=con-sesion"))
          .andExpect(status().isOk())
          .andExpect(content().string(containsString("class=\"raices-privado\"")))
          .andExpect(content().string(containsString("Volver a mi inicio")))
          .andExpect(content().string(not(containsString(IR_A_MI_INICIO))))
          .andExpect(content().string(not(containsString(INGRESAR))))
          .andExpect(content().string(not(containsString("href=\"/publico-registro"))));
      mvc.perform(get("/" + pantalla + "?escenario=con-sesion-pendiente"))
          .andExpect(status().isOk())
          .andExpect(content().string(containsString("class=\"raices-publico\"")))
          .andExpect(content().string(containsString("class=\"navegacion-cuenta\"")))
          .andExpect(content().string(not(containsString(INGRESAR))));
      mvc.perform(get("/" + pantalla))
          .andExpect(content().string(containsString("class=\"raices-publico\"")))
          .andExpect(content().string(containsString(CREAR_UNA_CUENTA)));
    }
  }

  /** Cada área vuelve a su inicio, y la página que es una sección de su menú queda marcada. */
  @Test
  void lasInformativasVuelvenAlInicioDelAreaYMarcanSuSeccion() throws Exception {
    mvc.perform(get("/publico-para-donantes?escenario=con-sesion"))
        .andExpect(content().string(containsString("href=\"/donante-inicio\">Volver a mi inicio")))
        .andExpect(
            content()
                .string(
                    matchesPattern(
                        "(?s).*href=\"/publico-para-donantes\"\\s+aria-current=\"page\".*")));
    mvc.perform(get("/publico-para-entidades?escenario=con-sesion&area=entidad"))
        .andExpect(content().string(containsString("href=\"/entidad-inicio\">Volver a mi inicio")))
        .andExpect(
            content()
                .string(
                    matchesPattern(
                        "(?s).*href=\"/publico-para-entidades\"\\s+aria-current=\"page\".*")));
    // La administración no tiene estas páginas en su menú: su marco, sin sección marcada.
    mvc.perform(get("/publico-nosotros?escenario=con-sesion&area=admin"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("class=\"raices-privado\"")))
        .andExpect(content().string(containsString("href=\"/admin-inicio\">Volver a mi inicio")))
        .andExpect(content().string(not(containsString("aria-current=\"page\""))));
  }

  /**
   * Entregas y las pantallas de la organización cuentan las confirmadas en una frase, sin frutos.
   */
  @Test
  void laCuentaDeConfirmadasVaEnUnaFraseSinFrutos() throws Exception {
    for (String pantalla : List.of("publico-donaciones", "entidad-inicio", "entidad-seguimiento")) {
      mvc.perform(get("/" + pantalla))
          .andExpect(status().isOk())
          .andExpect(content().string(containsString("entregas confirmadas</strong>")))
          .andExpect(content().string(not(containsString("class=\"huerta-frutos\""))));
    }
  }

  /**
   * La bandeja del inicio de la organización (prueba ABC del inicio de la empresa, 7 B): las dos
   * que esperan su confirmación, cada una una ficha que lleva a confirmarla, en "Para tener en
   * cuenta".
   */
  @Test
  void elInicioDeLaOrganizacionEsUnaBandejaConUnaFichaPorEntrega() throws Exception {
    String pagina =
        mvc.perform(get("/entidad-inicio"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("class=\"bandeja\"")))
            .andExpect(
                content()
                    .string(containsString("class=\"bandeja-cuenta\" aria-hidden=\"true\">3<")))
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertEquals(2, pagina.split("entidad-seguimiento-confirmar\\?entrega=", -1).length - 1);
    mvc.perform(get("/entidad-inicio?escenario=sin-puerta"))
        .andExpect(content().string(containsString("Aceite de girasol, 10 litros")))
        .andExpect(content().string(containsString(">Ya llegó<")))
        .andExpect(content().string(not(containsString("entidad-seguimiento-confirmar"))));
  }

  @Test
  void contactoSigueConElMarcoPrivadoDelRol() throws Exception {
    mvc.perform(get("/publico-contacto?escenario=con-sesion"))
        .andExpect(content().string(containsString("class=\"raices-privado\"")))
        .andExpect(content().string(not(containsString(IR_A_MI_INICIO))));
  }
}
