package grupo5.cliente.web;

import grupo5.cliente.puertos.AdminPersonasPuerto;
import grupo5.cliente.puertos.DescargaDeFilas;
import grupo5.cliente.vistas.AdminDonantesVista;
import grupo5.cliente.vistas.AdminDonantesVista.Donante;
import grupo5.cliente.vistas.AdminDonantesVista.Importacion;
import grupo5.cliente.vistas.AdminDonantesVista.SusDonaciones;
import grupo5.cliente.vistas.ConsultaDonantes;
import grupo5.cliente.vistas.Listado;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Donantes del admin (RF-15 y RF-20) con los datos del puerto, de a una página (R11-01), y la
 * página de avance de una importación (R11-02). Con {@code ?archivo=} (fuera de la maqueta) la
 * importación sale de Donaciones; la página de avance no carga la lista de donantes.
 *
 * <p>El avance se actualiza solo: con HTMX, el bloque {@code #avance} se vuelve a pedir a la misma
 * dirección con {@code ?etapa=} (la etapa que se ve), y la respuesta dice el cambio de etapa en la
 * región que se lee sola. Si Donaciones no responde a ese pedido, quedan las cifras de antes y un
 * aviso breve. La última importación que subió el admin queda en su sesión ({@link #SESION}), para
 * que Donantes muestre la franja con su avance hasta que abra el resultado.
 *
 * <p>R11-20: si mientras se actualiza sola la importación pasa a {@code ERROR} sin ninguna fila
 * leída, la respuesta lleva {@code HX-Redirect} a la página de error (no solo el bloque); una
 * importación que ya no existe vuelve a Importaciones con su aviso; y las filas con error se bajan
 * como CSV, escritas de a tandas mientras llegan.
 */
@Controller
public class AdminDonantesController {

  /** La etapa que se ve en la página, en el pedido de la actualización sola. */
  static final String ETAPA = "etapa";

  /** La última importación que subió el admin en esta sesión. */
  static final String SESION = "adminDonantesImportacion";

  private static final Logger LOG = LoggerFactory.getLogger(AdminDonantesController.class);

  private static final String DONANTES = "admin-donantes";
  private static final String MODELO = "adminDonantes";
  private static final String IMPORTAR_ERROR = "importar-error";

  /** El aviso en el lugar de la ficha (R11-34): {@code no-existe} o {@code no-cargo}. */
  static final String FICHA_AVISO = "fichaAviso";

  /** Lo que se guarda en la sesión: el archivo y el nombre con que se subió. */
  record DeLaSesion(UUID archivo, String nombre) implements Serializable {}

  private final AdminPersonasPuerto personas;
  private final Pantallas pantallas;
  private final boolean maqueta;

  AdminDonantesController(AdminPersonasPuerto personas, Pantallas pantallas, Environment entorno) {
    this.personas = personas;
    this.pantallas = pantallas;
    this.maqueta = entorno.acceptsProfiles(Profiles.of("maqueta"));
  }

  /**
   * El donante quedó registrado, solo en la maqueta (DA-06 y DA-33, ADM2-11): es Donantes con el
   * aviso breve, armada como si se pidiera {@code /admin-donantes}, para que la barra, el paginador
   * y la ficha sigan ahí. El envío real ya vuelve a Donantes con el aviso ({@code
   * AdminDonantesEnvioController}); fuera de la maqueta esta pantalla no existe.
   */
  @GetMapping("/" + DONANTES + "-registrado")
  String registrado(HttpServletRequest pedido, HttpSession sesion, Model model) {
    if (!maqueta) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe esa pantalla");
    }
    HttpServletRequest comoDonantes =
        new HttpServletRequestWrapper(pedido) {
          @Override
          public String getRequestURI() {
            return "/" + DONANTES;
          }
        };
    donantes(null, null, null, null, null, null, null, comoDonantes, sesion, model);
    return pantallas.mostrar(DONANTES + "-registrado", model);
  }

  @GetMapping("/" + DONANTES)
  String donantes(
      @RequestParam(required = false) String buscar,
      @RequestParam(required = false) String tipo,
      @RequestParam(required = false) String dona,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String alta,
      @RequestParam(required = false) String orden,
      @RequestParam(required = false) String donante,
      HttpServletRequest pedido,
      HttpSession sesion,
      Model model) {
    String vista = pantallas.mostrar(DONANTES, model);
    ConsultaDonantes consulta =
        new ConsultaDonantes(buscar, tipo, dona, estado, orden, Paginadores.pedida(pedido), alta);
    AdminDonantesVista datos = personas.donantes(consulta).conImportacion(franja(sesion));
    lista(datos, pedido, model);
    elegido(datos, donante, model);
    return vista;
  }

  /**
   * La bandeja (R11-34, ficha r11-p2-admin-bandeja §4 y §5): {@code donanteElegido}, la clave del
   * donante cuya ficha se abre, y {@code donantePartida}, si es el de partida (sin {@code
   * ?donante=}: el primero de la página; en el celular su ficha no se abre sola). Si el pedido no
   * está en la página, se lee por su clave y va en {@code donanteFuera} (su ficha, antes de los
   * renglones; ninguno queda marcado); si no existe o no se pudo leer, {@code fichaAviso} dice
   * {@code no-existe} o {@code no-cargo} y la pantalla lo avisa en el lugar de la ficha. La ficha
   * pide aparte sus 3 donaciones más recientes con el total ({@code susDonaciones}); si Donaciones
   * no responde, la ficha lo dice y el resto se muestra igual.
   */
  private void elegido(AdminDonantesVista datos, String pedido, Model model) {
    List<Donante> filas = datos.donantes() == null ? List.of() : datos.donantes().filas();
    if (pedido == null || pedido.isBlank()) {
      if (!filas.isEmpty()) {
        ficha(filas.getFirst().clave(), true, model);
      }
      return;
    }
    if (filas.stream().anyMatch(d -> d.clave().equals(pedido))) {
      ficha(pedido, false, model);
      return;
    }
    Donante fuera;
    try {
      fuera = personas.donante(pedido);
    } catch (RestClientException noRespondio) {
      LOG.warn("No se pudo leer el donante {}", pedido, noRespondio);
      model.addAttribute(FICHA_AVISO, "no-cargo");
      return;
    }
    if (fuera == null) {
      model.addAttribute(FICHA_AVISO, "no-existe");
      return;
    }
    model.addAttribute("donanteFuera", fuera);
    ficha(fuera.clave(), false, model);
  }

  private void ficha(String clave, boolean dePartida, Model model) {
    model.addAttribute("donanteElegido", clave);
    model.addAttribute("donantePartida", dePartida);
    SusDonaciones suyas;
    try {
      suyas = personas.donacionesDe(clave);
    } catch (RestClientException noRespondio) {
      LOG.warn("No se pudieron leer las donaciones del donante {}", clave, noRespondio);
      suyas = SusDonaciones.noCargaron();
    }
    model.addAttribute("susDonaciones", suyas);
  }

  @GetMapping("/" + DONANTES + "-{accion:importando|importado|importar-error}")
  String importacion(
      @PathVariable String accion,
      @RequestParam(required = false) UUID archivo,
      @RequestParam(required = false) String nombre,
      @RequestParam(name = ETAPA, required = false) String etapa,
      @RequestParam(required = false) String escenario,
      HttpServletRequest pedido,
      HttpServletResponse respuesta,
      HttpSession sesion,
      RedirectAttributes atributos,
      Model model) {
    boolean sondeo = etapa != null && pedido.getHeader("HX-Request") != null;
    String ejemplo = escenario == null ? accion : accion + ":" + escenario;
    Importacion importacion;
    try {
      importacion = personas.importacion(archivo, nombre, ejemplo, Paginadores.pedida(pedido));
    } catch (HttpClientErrorException.NotFound noExiste) {
      if (!sondeo) {
        return Envios.listo(
            AdminImportacionesController.PANTALLA, "No encontramos esa importación.", atributos);
      }
      respuesta.setHeader("HX-Reswap", "none");
      return DONANTES + " :: no-actualizado";
    } catch (RestClientException noRespondio) {
      if (!sondeo) {
        throw noRespondio;
      }
      // Quedan a la vista las cifras de antes: no se cambia el bloque, solo el aviso breve.
      respuesta.setHeader("HX-Reswap", "none");
      return DONANTES + " :: no-actualizado";
    }
    if (importacion == null && !IMPORTAR_ERROR.equals(accion)) {
      return "redirect:/" + DONANTES;
    }
    String cual = importacion == null ? accion : importacion.accion();
    String vista = pantallas.mostrar(DONANTES + "-" + cual, model);
    if (yaNoHaceFalta(archivo, importacion)) {
      olvidar(sesion, archivo);
    }
    if (IMPORTAR_ERROR.equals(cual)) {
      if (sondeo) {
        redirigirAlError(archivo, respuesta);
      }
      AdminDonantesVista datos = personas.donantes(ConsultaDonantes.primera());
      lista(datos, pedido, model);
      elegido(datos, null, model);
    } else {
      avance(importacion, etapa, sondeo, pedido, model);
    }
    model.addAttribute("importacion", importacion);
    return vista;
  }

  private static boolean yaNoHaceFalta(UUID archivo, Importacion importacion) {
    return archivo != null && (importacion == null || !importacion.enCurso());
  }

  /** El bloque #avance no existe en la página de error: va la página entera (DTI-40, ítem 7). */
  private static void redirigirAlError(UUID archivo, HttpServletResponse respuesta) {
    respuesta.setHeader(
        "HX-Redirect",
        UriComponentsBuilder.fromPath("/" + DONANTES + "-" + IMPORTAR_ERROR)
            .queryParam("archivo", archivo)
            .build()
            .toUriString());
  }

  private static void avance(
      Importacion importacion,
      String etapa,
      boolean sondeo,
      HttpServletRequest pedido,
      Model model) {
    model.addAttribute(
        "paginador", Paginadores.de(pedido, "Páginas de filas con error", importacion.filas()));
    model.addAttribute("sondeo", sondeo);
    model.addAttribute("cambioDeEtapa", sondeo && !etapa.equals(importacion.etapa()));
    model.addAttribute(
        "actualizar",
        UriComponentsBuilder.fromPath(pedido.getRequestURI())
            .query(pedido.getQueryString())
            .replaceQueryParam(ETAPA, importacion.etapa())
            .build()
            .toUriString());
  }

  /**
   * Las filas con error como CSV (R11-20): con BOM, separadas por punto y coma, una por renglón,
   * con el mismo texto que la tabla. Se escriben mientras llegan de a tandas; si Donaciones deja de
   * responder a mitad de camino, la última línea lo dice.
   */
  @GetMapping("/" + DONANTES + "-importado/filas-con-error.csv")
  void descargarFilasConError(@RequestParam UUID archivo, HttpServletResponse respuesta)
      throws IOException {
    DescargaDeFilas descarga = personas.filasConError(archivo);
    String nombre =
        descarga.archivo() == null
            ? "filas-con-error.csv"
            : "filas-con-error-" + sinExtension(descarga.archivo()) + ".csv";
    respuesta.setContentType("text/csv;charset=UTF-8");
    respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
    respuesta.setHeader(
        HttpHeaders.CONTENT_DISPOSITION,
        ContentDisposition.attachment()
            .filename(nombre, StandardCharsets.UTF_8)
            .build()
            .toString());
    descarga.contenido().escribir(respuesta.getWriter());
  }

  private static String sinExtension(String nombre) {
    return nombre.toLowerCase(Locale.ROOT).endsWith(".csv")
        ? nombre.substring(0, nombre.length() - 4)
        : nombre;
  }

  private static void lista(AdminDonantesVista datos, HttpServletRequest pedido, Model model) {
    model.addAttribute(MODELO, datos);
    model.addAttribute("listado", listado(datos));
    model.addAttribute(
        "paginador", Paginadores.de(pedido, "Páginas de donantes", datos.donantes()));
  }

  /**
   * La barra (R11-B04): la búsqueda por nombre o documento, el estado de la cuenta, el tipo, qué
   * dona y el alta (si la fuente los filtra) y el orden. El alta sigue siendo un período fijo
   * ({@code ?alta=}): la consulta no lleva un rango de días. El donante elegido no se conserva:
   * filtrar abre la ficha del primero, como antes.
   */
  private static Listado listado(AdminDonantesVista datos) {
    ConsultaDonantes c = datos.consulta();
    AdminDonantesVista.Opciones o = datos.opciones();
    Listado.Armado barra =
        Listado.en("donantes", "/" + DONANTES, "Filtrar los donantes")
            .buscar("Buscar por nombre o documento", c.buscar(), "Por ejemplo: Ana o 20.000.001")
            .aLaVista("estado", "tipo")
            .estado(c.estado(), opciones(o.estados()))
            .otra(new Listado.Eleccion("tipo", "Tipo de donante", c.tipo(), opciones(o.tipos())));
    if (o.categorias().size() > 1) {
      barra.otra(new Listado.Eleccion("dona", "Qué dona", c.dona(), opciones(o.categorias())));
    }
    if (o.altas().size() > 1) {
      barra.otra(new Listado.Eleccion("alta", "Alta", c.alta(), opciones(o.altas())));
    }
    return barra.orden(c.orden(), opciones(o.ordenes())).sacar("/" + DONANTES).listo();
  }

  private static List<Listado.Opcion> opciones(List<AdminDonantesVista.Opcion> opciones) {
    return opciones.stream().map(o -> new Listado.Opcion(o.valor(), o.texto())).toList();
  }

  /**
   * La importación de la sesión para la franja de Donantes: en curso, o terminada y sin abrir. Si
   * ya no existe o Donaciones no responde, no hay franja: la lista se muestra igual.
   */
  private Importacion franja(HttpSession sesion) {
    if (!(sesion.getAttribute(SESION) instanceof DeLaSesion(UUID archivo, String nombre))) {
      return null;
    }
    try {
      Importacion importacion = personas.importacion(archivo, nombre, "importando", 1);
      if (importacion == null || IMPORTAR_ERROR.equals(importacion.accion())) {
        sesion.removeAttribute(SESION);
        return null;
      }
      return importacion;
    } catch (RestClientException noRespondio) {
      return null;
    }
  }

  /** Abrió el resultado: la franja ya no hace falta. */
  private static void olvidar(HttpSession sesion, UUID archivo) {
    if (sesion.getAttribute(SESION) instanceof DeLaSesion guardada
        && guardada.archivo().equals(archivo)) {
      sesion.removeAttribute(SESION);
    }
  }
}
