package grupo5.cliente.web;

import static org.springframework.http.HttpStatus.NOT_FOUND;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Pantallas de ejemplo de la maqueta que, sin esto, el sitio real serviría por {@link
 * PantallasController} con datos de ejemplo (auditoría del 2026-12-13): la activación de una cuenta
 * creada por el admin (la resuelve Keycloak con su correo) y los errores de datos de los altas (el
 * sitio real vuelve al formulario con el error). En el sitio real no existen.
 */
@Controller
@Profile("!maqueta")
class SoloEnLaMaquetaController {

  @GetMapping({
    "/publico-activar",
    "/publico-activar-pedir",
    "/publico-activar-lista",
    "/publico-activar-pedido",
    "/publico-activar-error",
    "/admin-donantes-registrar-error",
    "/admin-entidades-registrar-error"
  })
  void noExiste() {
    throw new ResponseStatusException(NOT_FOUND, "No existe esa pantalla");
  }
}
