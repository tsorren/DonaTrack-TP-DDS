package grupo5.cliente.web;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Un alta que el backend no aceptó (400; auditoría del 2026-12-13): vuelve al formulario con lo
 * escrito ({@code escritos}) y lo que el servicio dijo de cada dato ({@code rechazo}), en lugar de
 * la página de error. El cuerpo es el ErrorResponse de common-lib: {@code errors[].message}, o
 * {@code details} si no trae errores por campo.
 */
final class RechazoDeDatos {

  // Sin alternativa dentro de la repetición: con un cuerpo largo desbordaría la pila (S5998).
  private static final Pattern MENSAJE =
      Pattern.compile("\"message\"\\s*:\\s*\"([^\"\\\\]*+(?:\\\\.[^\"\\\\]*+)*+)\"");
  private static final Pattern DETALLE =
      Pattern.compile("\"details\"\\s*:\\s*\"([^\"\\\\]*+(?:\\\\.[^\"\\\\]*+)*+)\"");

  private RechazoDeDatos() {}

  static String volver(
      String formulario,
      HttpClientErrorException.BadRequest rechazo,
      HttpServletRequest pedido,
      RedirectAttributes atributos) {
    atributos.addFlashAttribute("rechazo", motivos(rechazo.getResponseBodyAsString()));
    Map<String, String> escritos = new LinkedHashMap<>();
    pedido
        .getParameterMap()
        .forEach(
            (nombre, valores) -> {
              if (!nombre.startsWith("_") && valores.length > 0) {
                escritos.put(nombre, valores[0]);
              }
            });
    atributos.addFlashAttribute("escritos", escritos);
    return "redirect:/" + formulario;
  }

  /** Los mensajes por campo del cuerpo; si no hay, el detalle; si tampoco, ninguno. */
  static List<String> motivos(String cuerpo) {
    List<String> motivos = new ArrayList<>();
    Matcher mensajes = MENSAJE.matcher(cuerpo == null ? "" : cuerpo);
    while (mensajes.find()) {
      motivos.add(limpio(mensajes.group(1)));
    }
    if (motivos.isEmpty() && cuerpo != null) {
      Matcher detalle = DETALLE.matcher(cuerpo);
      if (detalle.find()) {
        motivos.add(limpio(detalle.group(1)));
      }
    }
    return motivos.stream().filter(m -> !m.isBlank()).distinct().toList();
  }

  private static String limpio(String texto) {
    return texto.replace("\\\"", "\"").replace("\\n", " ").strip();
  }
}
