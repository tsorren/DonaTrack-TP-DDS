package grupo5.cliente.web;

import grupo5.cliente.puertos.CuentaActual;
import grupo5.cliente.puertos.EntidadNecesidadesPuerto;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Necesidades de la entidad (RF-10) con los datos del puerto, también las pantallas de después de
 * un envío en la maqueta ({@code -publicada}, {@code -cambiada}, {@code -baja} y {@code
 * -publicar-error}), que usan su mismo fragmento, y la página de publicar ({@code -publicar}). Sin
 * entidad, manda a ingresar.
 */
@Controller
public class EntidadNecesidadesController {

  private static final String PANTALLA = "entidad-necesidades";

  private final EntidadNecesidadesPuerto necesidades;
  private final CuentaActual cuentas;
  private static final Set<String> DE_LA_MAQUETA =
      Set.of(
          "entidad-necesidades-publicada",
          "entidad-necesidades-cambiada",
          "entidad-necesidades-baja",
          "entidad-necesidades-publicar-error");

  private final Pantallas pantallas;

  private final boolean maqueta;

  EntidadNecesidadesController(
      EntidadNecesidadesPuerto necesidades,
      CuentaActual cuentas,
      Pantallas pantallas,
      Environment entorno) {
    this.necesidades = necesidades;
    this.cuentas = cuentas;
    this.pantallas = pantallas;
    this.maqueta = entorno.acceptsProfiles(Profiles.of("maqueta"));
  }

  @GetMapping({
    "/entidad-necesidades",
    "/entidad-necesidades-publicada",
    "/entidad-necesidades-cambiada",
    "/entidad-necesidades-baja",
    "/entidad-necesidades-publicar",
    "/entidad-necesidades-publicar-error"
  })
  String necesidades(Model model, HttpServletRequest pedido) {
    String pantalla = Entidad.pantalla(pedido);
    // Las pantallas de después de un envío son de la maqueta (formularios con datos de ejemplo):
    // fuera de ella el envío real vuelve a Necesidades con su aviso (auditoría, tanda 2,
    // 2026-12-13).
    if (!maqueta && DE_LA_MAQUETA.contains(pantalla)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe esa pantalla");
    }
    String vista = pantallas.mostrar(pantalla, model);
    Optional<UUID> entidad = cuentas.entidad(pedido);
    if (entidad.isEmpty()) {
      return Entidad.INGRESAR;
    }
    String accion = pantalla.equals(PANTALLA) ? "" : pantalla.substring(PANTALLA.length() + 1);
    model.addAttribute("necesidadesEntidad", necesidades.necesidades(entidad.get(), accion));
    return vista;
  }
}
