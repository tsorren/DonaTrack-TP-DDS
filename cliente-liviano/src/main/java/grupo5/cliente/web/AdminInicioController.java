package grupo5.cliente.web;

import grupo5.cliente.puertos.AdminOperacionPuerto;
import grupo5.cliente.puertos.AdminPersonasPuerto;
import grupo5.cliente.vistas.AdminAsignacionesVista;
import grupo5.cliente.vistas.AdminEntidadesVista;
import grupo5.cliente.vistas.AdminInicioVista;
import grupo5.cliente.vistas.ConsultaAsignaciones;
import grupo5.cliente.vistas.ConsultaDonaciones;
import java.util.List;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

/**
 * El inicio del admin, "Pendientes" (A03, DA-04 y DA-25; prueba 4 B del 2026-12-13, "Lista y
 * ficha"): lo que necesita atención en una lista corta (asignaciones, solicitudes y donaciones por
 * vencer) y la ficha de la elegida ({@code ?tema=}), con lo necesario para resolver sin salir. Las
 * cuentas de la lista salen del puerto de personas ({@code adminInicio}) y de la primera página de
 * propuestas sin problemas ({@code asignaciones}); la ficha pide solo lo del tema elegido: las
 * propuestas en conflicto ({@code conflictos}), las organizaciones que piden sumarse ({@code
 * solicitudes}) o las donaciones que vencen pronto (las del depósito: el filtro de Donaciones)
 * ({@code porVencer}). Sin tema, el primero que tiene algo (asignaciones si no hay nada). Si una
 * fuente no responde, su atributo no llega y solo esa parte muestra su aviso.
 */
@Controller
public class AdminInicioController {

  static final String ASIGNACIONES = "asignaciones";
  static final String SOLICITUDES = "solicitudes";
  static final String VENCER = "vencer";
  private static final List<String> TEMAS = List.of(ASIGNACIONES, SOLICITUDES, VENCER);

  private static final Logger LOG = LoggerFactory.getLogger(AdminInicioController.class);

  private final AdminPersonasPuerto personas;
  private final AdminOperacionPuerto operacion;
  private final Pantallas pantallas;

  AdminInicioController(
      AdminPersonasPuerto personas, AdminOperacionPuerto operacion, Pantallas pantallas) {
    this.personas = personas;
    this.operacion = operacion;
    this.pantallas = pantallas;
  }

  @GetMapping("/admin-inicio")
  String inicio(@RequestParam(required = false) String tema, Model model) {
    String vista = pantallas.mostrar("admin-inicio", model);
    AdminInicioVista inicio = personas.inicio();
    model.addAttribute("adminInicio", inicio);
    AdminAsignacionesVista asignaciones =
        leer("las propuestas", () -> operacion.asignaciones(ConsultaAsignaciones.primera(), ""));
    model.addAttribute("asignaciones", asignaciones);
    String elegido = tema != null && TEMAS.contains(tema) ? tema : primero(inicio, asignaciones);
    model.addAttribute("tema", elegido);
    switch (elegido) {
      case SOLICITUDES ->
          model.addAttribute(
              "solicitudes",
              leer(
                  "las solicitudes",
                  () ->
                      personas.entidades(
                          "", new AdminEntidadesVista.Filtro("pendientes", "", ""), 1)));
      case VENCER ->
          model.addAttribute(
              "porVencer",
              leer(
                  "las donaciones por vencer",
                  () -> operacion.donaciones(new ConsultaDonaciones("", true, "", 1), "")));
      default ->
          model.addAttribute(
              "conflictos",
              leer(
                  "los conflictos",
                  () ->
                      operacion.asignaciones(
                          new ConsultaAsignaciones(ConsultaAsignaciones.CONFLICTOS, "", "", "", 1),
                          "")));
    }
    return vista;
  }

  /** El primer tema con algo pendiente; asignaciones si no hay nada (o si no se sabe). */
  private static String primero(AdminInicioVista inicio, AdminAsignacionesVista asignaciones) {
    if (asignaciones != null && asignaciones.cuentas().pendientes() > 0) {
      return ASIGNACIONES;
    }
    AdminInicioVista.Decisiones d = inicio == null ? null : inicio.decisiones();
    if (d != null && d.entidades() > 0) {
      return SOLICITUDES;
    }
    if (d != null && d.vencen() > 0) {
      return VENCER;
    }
    return ASIGNACIONES;
  }

  /** Lo que da una fuente, o null si no respondió: solo esa parte muestra su aviso. */
  private static <T> T leer(String que, Supplier<T> fuente) {
    try {
      return fuente.get();
    } catch (RestClientException noRespondio) {
      LOG.warn("No se pudieron leer {} del inicio", que, noRespondio);
      return null;
    }
  }
}
