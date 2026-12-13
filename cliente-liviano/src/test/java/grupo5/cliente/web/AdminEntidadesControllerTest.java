package grupo5.cliente.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.cliente.puertos.AdminPersonasPuerto;
import grupo5.cliente.puertos.CuentasDelMenu;
import grupo5.cliente.puertos.PersonaNueva;
import grupo5.cliente.vistas.AdminEntidadesVista;
import grupo5.cliente.vistas.AdminEntidadesVista.Entidad;
import grupo5.cliente.vistas.CuentaVista;
import grupo5.cliente.vistas.Tramo;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

/**
 * Entidades fuera de la maqueta, sin la cadena de seguridad (la prueba SolicitudesConIngresoTest):
 * lo que llega al puerto y lo que vuelve a la pantalla.
 */
@WebMvcTest({AdminEntidadesController.class, AdminEntidadesEnvioController.class})
@AutoConfigureMockMvc(addFilters = false)
@Import({Pantallas.class, AdminDonantesControllerTest.Keycloak.class})
@TestPropertySource(
    properties = {
      "CLIENTE_LIVIANO_SECRET=prueba",
      "spring.security.oauth2.client.provider.keycloak.issuer-uri=http://keycloak/realms/donatrack"
    })
class AdminEntidadesControllerTest {

  @MockitoBean private AdminPersonasPuerto personas;
  @MockitoBean private CuentasDelMenu cuentas;
  @Autowired private MockMvc mvc;

  @BeforeEach
  void armar() {
    when(cuentas.de("admin"))
        .thenReturn(Optional.of(new CuentaVista("Leo", "Administración", null)));
  }

  /** Una entidad como la da la API: sin lo que nadie guarda. */
  private static Entidad comoLaApi(String clave, String estado, String nombre, String cuit) {
    return new Entidad(
        clave, estado, nombre, "ONG", null, "", null, null, null, List.of(), null, null, null, null,
        null, null, null, cuit, null, null, null, null, null);
  }

  @Test
  void conLoQueDaLaApiCadaFichaMuestraLoQueSabeYNoEscribeNull() throws Exception {
    when(personas.entidades(anyString(), any(), anyInt()))
        .thenReturn(
            new AdminEntidadesVista(
                1,
                "10 de noviembre de 2026, 18:30",
                List.of(
                    comoLaApi("e1", "activa", "Comedor Ejemplo", null),
                    comoLaApi("cuenta-1", "pendiente", "Hogar Ejemplo", "30-00000011-0"),
                    comoLaApi("e2", "inactiva", "Club Ejemplo", null))));

    for (String entidad : new String[] {"e1", "cuenta-1", "e2"}) {
      mvc.perform(get("/admin-entidades?entidad=" + entidad))
          .andExpect(status().isOk())
          .andExpect(content().string(not(containsString("null"))))
          .andExpect(
              content()
                  .string(
                      containsString(
                          "Elegí una para ver su ficha. Al 10 de noviembre de 2026, 18:30.")))
          .andExpect(content().string(containsString("Activas · 1")));
    }
    mvc.perform(get("/admin-entidades?entidad=cuenta-1"))
        .andExpect(content().string(containsString("ONG · pidió sumarse")))
        .andExpect(content().string(containsString("Pendiente de aprobación")))
        // Sin categoría (toda solicitud pendiente), el avatar lleva el ícono genérico, no queda
        // vacío.
        .andExpect(content().string(containsString("href=\"#cat-generico\"")))
        .andExpect(content().string(containsString("</span> CUIT 30-00000011-0")))
        .andExpect(content().string(containsString("data-signo=\"e-confirmada\"")))
        // Sin la falta: ni el renglón del problema ni el texto prellenado de la corrección
        .andExpect(content().string(not(matchesPattern("(?s).*</svg>\\s*Falta la constancia.*"))))
        .andExpect(content().string(not(containsString("data-signo=\"e-problema\""))))
        .andExpect(content().string(not(containsString("Falta la constancia de domicilio.</"))))
        .andExpect(content().string(containsString("name=\"entidad\" value=\"cuenta-1\"")))
        .andExpect(content().string(containsString("hx-indicator=\"#enviando-aprobar-cuenta-1\"")));
    mvc.perform(get("/admin-entidades?entidad=e1"))
        .andExpect(content().string(containsString(">Activa<")))
        .andExpect(content().string(not(containsString("Entregas confirmadas"))))
        .andExpect(content().string(not(containsString("Misión"))));
    mvc.perform(get("/admin-entidades?entidad=e2"))
        .andExpect(content().string(containsString(">Inactiva<")))
        .andExpect(content().string(not(containsString("Estuvo activa"))));
  }

  @Test
  void deAUnaPaginaBuscaYFiltraEnLaFuenteConLasCifrasDeLaFuenteYElPaginador() throws Exception {
    Entidad comedor = comoLaApi("e1", "activa", "Comedor Ejemplo", null);
    AdminEntidadesVista.Filtro filtro = new AdminEntidadesVista.Filtro("activas", "con", "Comedor");
    when(personas.entidades("jose", filtro, 2))
        .thenReturn(
            new AdminEntidadesVista(
                46,
                "10 de noviembre de 2026, 18:30",
                List.of(comedor),
                new AdminEntidadesVista.EnPaginas(
                    "jose", 45, new Tramo<>(List.of(comedor), 45, 2, 3), 7, 2)));

    mvc.perform(
            get("/admin-entidades")
                .param("buscar", " jose ")
                .param("ver", "activas")
                .param("pedidos", "con")
                .param("tipo", "Comedor")
                .param("pagina", "2"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Página 2 de 3")))
        // El paginador del catálogo (componentes/paginas), con su nombre
        .andExpect(
            content()
                .string(
                    containsString("class=\"paginas\" aria-label=\"Páginas de organizaciones\"")))
        .andExpect(content().string(containsString("Coinciden 45 organizaciones.")))
        .andExpect(content().string(containsString("Mostrando 21 a 21 de 45 organizaciones.")))
        .andExpect(content().string(containsString("Buscar por nombre</label>")))
        .andExpect(content().string(containsString("pagina=3")))
        // R11-43: los filtros vuelven, con las cifras de la fuente (no las de la página)
        .andExpect(content().string(containsString("Activas · 46")))
        .andExpect(content().string(containsString("Inactivas · 7")))
        .andExpect(content().string(containsString("Pendientes · 2")))
        // R11-B04: la primera opción es la común de todas las listas, con su cuenta (antes, "Todas
        // · 55")
        .andExpect(content().string(containsString(">Todos los estados · 55</span>")))
        .andExpect(content().string(containsString("Sacar")));
    verify(personas).entidades("jose", filtro, 2);
  }

  @Test
  void unFiltroQueNoExisteNoFiltra() throws Exception {
    when(personas.entidades(anyString(), any(), anyInt()))
        .thenReturn(new AdminEntidadesVista(0, "10 de noviembre de 2026, 18:30", List.of()));

    mvc.perform(get("/admin-entidades").param("ver", "todas").param("tipo", "Otro"))
        .andExpect(status().isOk());
    verify(personas).entidades("", AdminEntidadesVista.Filtro.NINGUNO, 1);
  }

  @Test
  void aprobarDesdePendientesVuelveASuFicha() throws Exception {
    when(personas.aprobarEntidad("cuenta-1")).thenReturn("Hogar Ejemplo");

    mvc.perform(
            post("/admin-entidades-aprobada")
                .param("entidad", "cuenta-1")
                .param("volver", "inicio"))
        .andExpect(redirectedUrl("/admin-inicio?tema=solicitudes"));
  }

  @Test
  void aprobarDejaElAvisoConElNombre() throws Exception {
    when(personas.aprobarEntidad("cuenta-1")).thenReturn("Hogar Ejemplo");

    mvc.perform(post("/admin-entidades-aprobada").param("entidad", "cuenta-1"))
        .andExpect(redirectedUrl("/admin-entidades"))
        .andExpect(
            flash()
                .attribute(
                    Envios.AVISO,
                    "Aprobaste a Hogar Ejemplo. Ya puede publicar sus necesidades y recibir"
                        + " donaciones."));
  }

  @Test
  void registrarLaEntidadLlevaSuDireccionYSuResponsableYQuedaActiva() throws Exception {
    mvc.perform(
            post("/admin-entidades-registrada")
                .param("razonSocial", "Escuela Ejemplo N.º 5")
                .param("tipo", "Institución")
                .param("cuit", "30-00000001-0")
                .param("calle", "Calle Ejemplo")
                .param("altura", "123")
                .param("localidad", "Localidad Ejemplo")
                .param("provincia", "Buenos Aires")
                .param("pais", "Argentina")
                .param("responsable", "Clara María Ejemplo")
                .param("correo", "escuela5@ejemplo.org"))
        .andExpect(redirectedUrl("/admin-entidades"))
        .andExpect(
            flash()
                .attribute(
                    Envios.AVISO,
                    "Registraste a Escuela Ejemplo N.º 5. Queda activa: la registraste vos, no"
                        + " necesita aprobación."));
    verify(personas)
        .registrarEntidad(
            new PersonaNueva.Juridica(
                "Escuela Ejemplo N.º 5",
                "INSTITUCION",
                null,
                new PersonaNueva.Direccion(
                    "Calle Ejemplo", 123, null, "Localidad Ejemplo", "Buenos Aires", "Argentina"),
                new PersonaNueva.Humana("Clara María", "Ejemplo", "escuela5@ejemplo.org"),
                "escuela5@ejemplo.org"));
  }

  // Auditoría del 2026-12-13: un 400 de Donaciones vuelve al formulario con lo escrito y el motivo
  @Test
  void siDonacionesNoAceptaLosDatosVuelveAlFormularioConElMotivo() throws Exception {
    doThrow(
            HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                HttpHeaders.EMPTY,
                ("{\"code\":\"ERR-VAL-001\",\"details\":\"Validación fallida para 1 campo(s)\","
                        + "\"errors\":[{\"field\":\"direccion.calle\",\"message\":\"La calle es"
                        + " obligatoria\"}]}")
                    .getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8))
        .when(personas)
        .registrarEntidad(any());

    mvc.perform(
            post("/admin-entidades-registrada")
                .param("razonSocial", "Escuela Ejemplo N.º 5")
                .param("tipo", "Institución")
                .param("calle", " ")
                .param("altura", "123")
                .param("localidad", "Localidad Ejemplo")
                .param("provincia", "Buenos Aires")
                .param("pais", "Argentina")
                .param("responsable", "Clara María Ejemplo")
                .param("correo", "escuela5@ejemplo.org"))
        .andExpect(redirectedUrl("/admin-entidades-registrar"))
        .andExpect(flash().attribute("rechazo", List.of("La calle es obligatoria")))
        .andExpect(
            flash()
                .attribute(
                    "escritos",
                    org.hamcrest.Matchers.hasEntry("razonSocial", "Escuela Ejemplo N.º 5")));
  }

  /**
   * DA-06 (ADM2-13): fuera de la maqueta, "registrada" no es una página; la respuesta es el aviso
   * breve en Organizaciones, adonde vuelve el envío.
   */
  @Test
  void registradaNoEsUnaPaginaFueraDeLaMaqueta() throws Exception {
    mvc.perform(get("/admin-entidades-registrada")).andExpect(status().isNotFound());
  }

  /** Auditoría (tanda 2): las pantallas de después de una acción traen avisos de ejemplo. */
  @Test
  void lasPantallasDeDespuesDeUnaAccionNoExistenFueraDeLaMaqueta() throws Exception {
    for (String accion : java.util.List.of("aprobada", "correccion", "rechazada")) {
      mvc.perform(get("/admin-entidades-" + accion)).andExpect(status().isNotFound());
    }
  }
}
