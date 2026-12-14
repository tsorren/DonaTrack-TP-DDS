package grupo5.cliente.web;

import grupo5.cliente.puertos.AreaDeLaSesion;
import grupo5.cliente.puertos.AvisosSinLeer;
import grupo5.cliente.puertos.CuentasDelMenu;
import grupo5.cliente.puertos.DonantePerfilPuerto;
import grupo5.cliente.puertos.DonantePerfilPuerto.Tipo;
import grupo5.cliente.seguridad.Area;
import grupo5.cliente.vistas.CuentaVista;
import grupo5.cliente.vistas.EstadoEntrega;
import grupo5.cliente.vistas.OpcionNavegacion;
import grupo5.cliente.vistas.PasoRecorrido;
import grupo5.cliente.vistas.PasoRecorrido.Avance;
import grupo5.cliente.vistas.SalidaDeLaCuenta;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.ResourcePatternUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

/**
 * Arma la pantalla {@code templates/<pantalla>.html} con la navegación de su área (el prefijo del
 * nombre: publico, donante, entidad o admin) y la cuenta que le da {@link CuentasDelMenu}. La usan
 * la maqueta y el sitio real. Una sección del menú que todavía no tiene plantilla muestra la página
 * de sin dibujar. El menú del donante no tiene Incentivos, que RF-07 oculta a la persona jurídica.
 */
@Component
public class Pantallas {

  /**
   * Los nombres de pantalla que sirve el sitio; el resto (hojas, imágenes, scripts) es estático.
   * Sin grupo repetido (Sonar S5998); acepta guiones dobles, y esa pantalla da 404.
   */
  public static final String NOMBRE = "(?:publico|donante|entidad|admin)-[a-z-]*[a-z]";

  private static final String NO_EXISTE = "No existe esa pantalla";
  private static final String PERFIL = "perfil";
  private static final String CUENTA = "cuenta";

  /**
   * En el modelo: adónde lleva "Cómo funciona" en el menú de la cuenta, o nada si el área no lo
   * tiene.
   */
  private static final String COMO_FUNCIONA = "comoFunciona";

  /** El texto de "Cómo funciona", que marca la entrada del menú de la cuenta. */
  private static final String COMO_FUNCIONA_TEXTO = "Cómo funciona";

  /**
   * "Cómo funciona" en el menú de la cuenta (correcciones de la tanda 2, decidido el 2026-12-13):
   * reemplaza a "Ayuda" de la barra de la organización, y lleva a lo que explica su área; la
   * administración no lo tiene.
   */
  private static final Map<Area, String> COMO_FUNCIONA_DEL_AREA =
      Map.of(Area.ENTIDAD, "publico-para-entidades", Area.DONANTE, "publico-nosotros");

  private static final String DONACIONES = "Donaciones";

  /**
   * Pantallas que el layout privado enlaza fuera del menú; si no están dibujadas, muestran la
   * página de sin dibujar.
   */
  private static final Map<String, String> FUERA_DEL_MENU =
      Map.of(PERFIL, "Mi perfil", "administradores", "Administradores");

  /**
   * Pantallas que son parte de una sección aunque su nombre no empiece con el de ella: la pestaña
   * Importaciones es de Donantes (R11-20), la pestaña Actividad, de Administradores (R11-26),
   * Asignar y sus respuestas, de Pendientes (DA-25), la entrega con problema, de Entregas de la
   * organización (ORG-08), y el seguimiento de quien dona, que se abre desde el detalle de una
   * donación, de Donaciones (DA-03a).
   */
  private static final Map<String, String> EN_LA_SECCION =
      Map.of(
          "admin-importaciones", "admin-donantes",
          "admin-actividad", "admin-administradores",
          "admin-asignaciones", "admin-inicio",
          "entidad-entrega-problema", "entidad-seguimiento",
          "donante-seguimiento", "donante-donaciones");

  private static final String SIN_DIBUJAR = "sin-dibujar";
  private static final String INICIO = "Inicio";
  /* Los íconos del menú: el símbolo nav-<icono> de iconos :: navegacion (usuario, 2026-11-12). */
  private static final String ICONO_INICIO = "inicio";
  private static final String ICONO_DONACIONES = "donaciones";
  private static final String ICONO_ENTIDADES = "entidades";
  private static final String ICONO_AYUDA = "ayuda";
  /* Cómo donar es la página pública Para donantes con otro nombre (DA-05). */
  private static final String COMO_DONAR = "Cómo donar";
  private static final String ICONO_ESTRELLA = "estrella";

  /** Una sección del menú: su nombre, el corto de la barra del celular, su ícono y su pantalla. */
  private record Seccion(String texto, String textoCorto, String icono, String pantalla) {

    Seccion(String texto, String icono, String pantalla) {
      this(texto, texto, icono, pantalla);
    }
  }

  /**
   * Las secciones de cada área, en el orden del menú. Notificaciones va aparte, en la cabecera. La
   * del admin es la del galpón (DA-04, DA-17 y DA-25): Pendientes reemplaza a Inicio y a Asignar, y
   * sus íconos son el símbolo {@code i-<icono>} de {@code iconos :: comunes} (layout-privado).
   */
  private static final Map<Area, List<Seccion>> MENUS =
      Map.of(
          Area.DONANTE,
          List.of(
              new Seccion(INICIO, ICONO_INICIO, "donante-inicio"),
              new Seccion(DONACIONES, ICONO_DONACIONES, "donante-donaciones"),
              new Seccion("Organizaciones", ICONO_ENTIDADES, "donante-entidades"),
              new Seccion(COMO_DONAR, ICONO_AYUDA, "publico-para-donantes")),
          Area.ENTIDAD,
          List.of(
              new Seccion(INICIO, ICONO_INICIO, "entidad-inicio"),
              new Seccion("Necesidades", "necesidades", "entidad-necesidades"),
              new Seccion("Entregas", "entregas", "entidad-seguimiento")),
          Area.ADMIN,
          List.of(
              new Seccion("Pendientes", "bandeja", "admin-inicio"),
              new Seccion(DONACIONES, "caja", "admin-donaciones"),
              new Seccion("Donantes", "cuenta", "admin-donantes"),
              new Seccion("Organizaciones", "gente", "admin-entidades"),
              new Seccion("Camiones", "camion", "admin-camiones"),
              new Seccion("Ranking", "podio", "admin-ranking")));

  /**
   * El menú de la persona que dona: el del donante con Misiones antes de Cómo donar (RF-07 y
   * DA-03b; la empresa no la ve).
   */
  private static final List<Seccion> MENU_PERSONA =
      List.of(
          MENUS.get(Area.DONANTE).get(0),
          MENUS.get(Area.DONANTE).get(1),
          MENUS.get(Area.DONANTE).get(2),
          new Seccion("Misiones", ICONO_ESTRELLA, "donante-misiones"),
          MENUS.get(Area.DONANTE).get(3));

  /** Las pantallas del donante con diseño propio de persona, en templates/persona/. */
  private static final Set<String> PROPIAS_DE_PERSONA =
      Set.of("donante-inicio", "donante-perfil", "donante-perfil-guardado");

  /** En la sesión: el tipo de la cuenta del donante y de qué donante es. */
  private static final String TIPO = "donante.tipo";

  private static final String TIPO_DE_QUIEN = "donante.tipo.de";

  /**
   * Las pantallas que no son de ningún área y, con la sesión iniciada, se ven con el marco privado
   * del rol (docs/interfaz/flujos/raices-paginas-de-error.md, R11-05): Contacto y las informativas
   * (Cómo funciona, Cómo donar y el Cómo funciona de las organizaciones).
   */
  private static final Set<String> CON_MARCO_DE_LA_CUENTA =
      Set.of(
          "publico-contacto",
          "publico-contacto-enviado",
          "publico-contacto-error",
          "publico-nosotros",
          "publico-para-donantes",
          "publico-para-entidades");

  /** El prefijo de las pantallas públicas, las que no son de ningún área. */
  private static final String PUBLICO = "publico";

  /**
   * En el modelo de lo público con la sesión iniciada: la salida a lo propio ({@link
   * SalidaDeLaCuenta}). Las plantillas eligen el final de la navegación por esta marca.
   */
  static final String SALIDA_DE_LA_CUENTA = "salidaDeLaCuenta";

  /** El rol que muestra el menú de la cuenta cuya solicitud de entidad espera la aprobación. */
  private static final String EN_REVISION = "Solicitud en revisión";

  /** Adonde lleva "Ver mi solicitud". */
  private static final String SOLICITUD = "/publico-registro-entidad-enviada";

  /** En el modelo, el layout que usa la página cuando no es el público. */
  private static final String MARCO = "marco";

  /** El layout de las páginas con sesión; sin ella, y por defecto, el público. */
  static final String MARCO_PRIVADO = "layout-privado";

  /** El recorrido de la donación en camino; viaje-datos toma de acá los avances de los pasos. */
  private static final List<PasoRecorrido> PASOS =
      List.of(
          new PasoRecorrido("En depósito", "12 de octubre", Avance.HECHO),
          new PasoRecorrido("Asignada", "13 de octubre", Avance.HECHO),
          new PasoRecorrido("Lista para entregar", "14 de octubre", Avance.HECHO),
          new PasoRecorrido("En camino", "Hoy, 14:30", Avance.ACTUAL),
          new PasoRecorrido("Entregada", "Pendiente", Avance.PENDIENTE));

  /** Los nombres de las plantillas dibujadas; la dirección del pedido nunca llega al disco. */
  private final Set<String> dibujadas;

  private final CuentasDelMenu cuentas;
  private final ObjectProvider<AvisosSinLeer> avisos;
  private final ObjectProvider<DonantePerfilPuerto> perfiles;
  private final ObjectProvider<AreaDeLaSesion> sesiones;

  /**
   * Sin {@link AvisosSinLeer} (los tests que no lo cargan), la cabecera queda sin número; sin
   * {@link DonantePerfilPuerto}, el donante ve la versión de empresa; sin {@link AreaDeLaSesion},
   * las páginas de error y Contacto tienen el marco público.
   */
  Pantallas(
      ResourceLoader recursos,
      CuentasDelMenu cuentas,
      ObjectProvider<AvisosSinLeer> avisos,
      ObjectProvider<DonantePerfilPuerto> perfiles,
      ObjectProvider<AreaDeLaSesion> sesiones) {
    this.dibujadas = plantillas(recursos);
    this.cuentas = cuentas;
    this.avisos = avisos;
    this.perfiles = perfiles;
    this.sesiones = sesiones;
  }

  /** Si hay una plantilla con ese nombre; se compara contra la lista, no se arma una ruta. */
  public boolean existe(String pantalla) {
    return dibujadas.contains(pantalla);
  }

  private static Set<String> plantillas(ResourceLoader recursos) {
    try {
      return Arrays.stream(
              ResourcePatternUtils.getResourcePatternResolver(recursos)
                  .getResources("classpath*:templates/*.html"))
          .map(Resource::getFilename)
          .filter(Objects::nonNull)
          .map(nombre -> nombre.substring(0, nombre.length() - ".html".length()))
          .collect(Collectors.toUnmodifiableSet());
    } catch (IOException falla) {
      throw new UncheckedIOException("No se pudieron listar las plantillas", falla);
    }
  }

  /** La pantalla con los datos del sistema: su modelo y la plantilla de {@code reales/}. */
  public String mostrarReal(String pantalla, Model model) {
    mostrar(pantalla, model);
    return "reales/" + pantalla;
  }

  /** Completa el modelo de la pantalla y devuelve su vista. */
  public String mostrar(String pantalla, Model model) {
    return armar(pantalla, model, false);
  }

  /**
   * La pantalla del donante en la versión de su tipo de cuenta (docs/interfaz/flujos/
   * r11-p0-persona.md): {@code persona} en el modelo es true salvo en la empresa, y {@code sinTipo}
   * true si Donaciones no dice el tipo. La persona confirmada tiene Misiones en el menú; Inicio y
   * Mi perfil de la persona (también sin tipo) son las plantillas de {@code persona/}. El tipo se
   * pide una vez por sesión y por donante; si el pedido falla, no se guarda y la falla sigue su
   * camino (página de error). Sin el puerto (tests de pantalla sueltos), la versión de empresa.
   */
  public String mostrarDonante(
      String pantalla, UUID donante, Model model, HttpServletRequest pedido) {
    Tipo tipo = tipoDe(donante, pedido);
    String vista = armar(pantalla, model, tipo == Tipo.PERSONA);
    boolean persona = tipo != Tipo.EMPRESA;
    model.addAttribute("persona", persona);
    model.addAttribute("sinTipo", tipo == Tipo.SIN_TIPO);
    return persona && PROPIAS_DE_PERSONA.contains(vista) ? "persona/" + vista : vista;
  }

  private Tipo tipoDe(UUID donante, HttpServletRequest pedido) {
    DonantePerfilPuerto puerto = perfiles == null ? null : perfiles.getIfAvailable();
    if (puerto == null) {
      return Tipo.EMPRESA;
    }
    HttpSession sesion = pedido.getSession();
    if (donante.equals(sesion.getAttribute(TIPO_DE_QUIEN))
        && sesion.getAttribute(TIPO) instanceof Tipo guardado) {
      return guardado;
    }
    Tipo tipo = Objects.requireNonNullElse(puerto.tipo(donante), Tipo.SIN_TIPO);
    sesion.setAttribute(TIPO_DE_QUIEN, donante);
    sesion.setAttribute(TIPO, tipo);
    return tipo;
  }

  private String armar(String pantalla, Model model, boolean conMisiones) {
    if (!pantalla.matches(NOMBRE)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, NO_EXISTE);
    }
    boolean dibujada = existe(pantalla);
    String prefijo = pantalla.substring(0, pantalla.indexOf('-'));
    Optional<Area> area = Area.deRuta(prefijo);
    List<Seccion> menu = conMisiones ? MENU_PERSONA : area.map(MENUS::get).orElse(List.of());
    String deLaSeccion = deLaSeccion(pantalla);
    Seccion actual =
        menu.stream()
            .filter(
                seccion ->
                    deLaSeccion.equals(seccion.pantalla())
                        || deLaSeccion.startsWith(seccion.pantalla() + "-"))
            .findFirst()
            .orElse(null);
    String fueraDelMenu = FUERA_DEL_MENU.get(deLaSeccion.substring(prefijo.length() + 1));
    boolean sinDibujar = area.isPresent() && (actual != null || fueraDelMenu != null);
    if (!dibujada && !sinDibujar) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, NO_EXISTE);
    }
    model.addAttribute("completarPerfil", model.containsAttribute("completarPerfil"));
    model.addAttribute("sesionPendiente", model.containsAttribute("sesionPendiente"));
    model.addAttribute("persona", false);
    model.addAttribute("sinTipo", false);
    model.addAttribute("estados", EstadoEntrega.values());
    model.addAttribute("pasos", PASOS);
    model.addAttribute("seccion", actual == null ? fueraDelMenu : actual.texto());
    model.addAttribute("navegacion", opciones(menu, actual));
    model.addAttribute(CUENTA, cuentas.de(prefijo).orElse(null));
    model.addAttribute("sinLeer", area.isPresent() ? sinLeer(prefijo) : 0L);
    model.addAttribute(PERFIL, area.map(Pantallas::miPerfil).orElse(null));
    model.addAttribute(COMO_FUNCIONA, area.map(Pantallas::comoFunciona).orElse(null));
    if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes pedido) {
      if (CON_MARCO_DE_LA_CUENTA.contains(pantalla)) {
        conMarcoDeLaCuenta(pedido.getRequest(), model, pantalla);
        if (!model.containsAttribute(MARCO)) {
          // Sin el marco (la solicitud pendiente): el encabezado público, con su cuenta.
          conLaCuentaEnLoPublico(pedido.getRequest(), model);
        }
      } else if (PUBLICO.equals(prefijo)) {
        conLaCuentaEnLoPublico(pedido.getRequest(), model);
      }
    }
    return dibujada ? pantalla : SIN_DIBUJAR;
  }

  /**
   * La pantalla de la sección a la que pertenece: la de {@link #EN_LA_SECCION}, también para sus
   * pantallas de nivel 3 (como el menú, por el prefijo con guion), o ella misma.
   */
  private static String deLaSeccion(String pantalla) {
    return EN_LA_SECCION.entrySet().stream()
        .filter(e -> pantalla.equals(e.getKey()) || pantalla.startsWith(e.getKey() + "-"))
        .map(Map.Entry::getValue)
        .findFirst()
        .orElse(pantalla);
  }

  private static List<OpcionNavegacion> opciones(List<Seccion> menu, Seccion actual) {
    return menu.stream()
        .map(
            seccion ->
                new OpcionNavegacion(
                    seccion.texto(),
                    seccion.textoCorto(),
                    seccion.icono(),
                    "/" + seccion.pantalla(),
                    seccion.equals(actual)))
        .toList();
  }

  /**
   * La dirección de Mi perfil del área: cada una tiene la suya (la administración, desde R11-10).
   */
  private static String miPerfil(Area area) {
    return "/" + area.prefijo() + "-perfil";
  }

  /**
   * Adónde lleva "Cómo funciona" en el menú de la cuenta del área, o {@code null} si no lo tiene.
   */
  private static String comoFunciona(Area area) {
    String pantalla = COMO_FUNCIONA_DEL_AREA.get(area);
    return pantalla == null ? null : "/" + pantalla;
  }

  /**
   * Las páginas que no son de ningún área (las de error, Contacto y las informativas: Cómo
   * funciona, Cómo donar y la de organizaciones) con la sesión iniciada: el marco privado del área
   * de la cuenta, con su menú sin ninguna sección marcada, su cuenta, la campanita sin número y
   * {@code inicio}, la dirección de "Volver a mi inicio". Solo usa lo que ya está en la sesión (el
   * área del token, y el tipo de la cuenta si ya se guardó): no pide nada a ningún servicio, porque
   * una falla de uno rompería también la página de error. Sin sesión, con la cuenta sin perfil o
   * pendiente, o si el marco no se puede armar, el modelo queda como estaba y la página usa el
   * marco público.
   */
  public void conMarcoDeLaCuenta(HttpServletRequest pedido, Model model) {
    conMarcoDeLaCuenta(pedido, model, null);
  }

  /**
   * Lo mismo, marcando en el menú la sección de {@code pantalla} si es una de las del área: Cómo
   * donar es una página informativa que también está en el menú del área; "Cómo funciona" del área
   * se marca en el menú de la cuenta.
   */
  private void conMarcoDeLaCuenta(HttpServletRequest pedido, Model model, String pantalla) {
    AreaDeLaSesion sesion = sesiones == null ? null : sesiones.getIfAvailable();
    if (sesion == null) {
      return;
    }
    try {
      Area area = sesion.activa(pedido).orElse(null);
      if (area == null) {
        return;
      }
      CuentaVista cuenta = cuentas.deLaSesion(area.prefijo()).orElse(null);
      if (cuenta == null) {
        return;
      }
      List<Seccion> menu =
          area == Area.DONANTE && esPersona(pedido) ? MENU_PERSONA : MENUS.get(area);
      Seccion actual =
          menu.stream().filter(s -> s.pantalla().equals(pantalla)).findFirst().orElse(null);
      model.addAttribute("navegacion", opciones(menu, actual));
      boolean enComoFunciona =
          pantalla != null && pantalla.equals(COMO_FUNCIONA_DEL_AREA.get(area));
      model.addAttribute(
          "seccion",
          actual != null ? actual.texto() : (enComoFunciona ? COMO_FUNCIONA_TEXTO : null));
      model.addAttribute(CUENTA, cuenta);
      model.addAttribute("sinLeer", 0L);
      model.addAttribute(PERFIL, miPerfil(area));
      model.addAttribute(COMO_FUNCIONA, comoFunciona(area));
      model.addAttribute(ICONO_INICIO, area.inicio());
      model.addAttribute(MARCO, MARCO_PRIVADO);
    } catch (RuntimeException noSePudoArmar) {
      // Una página de error nunca falla por su marco: "marco" es lo último que se pone, y sin él la
      // plantilla usa el público.
    }
  }

  /**
   * Lo público (la portada y las páginas de {@code layout-publico}) con la sesión iniciada
   * (docs/interfaz/flujos/r11-p1-portada.md, R11-15): la navegación pública sigue igual y, en lugar
   * de "Ingresar" y "Crear una cuenta", la salida a lo propio y el menú de la cuenta. Con la cuenta
   * activa, "Ir a mi inicio" y su Mi perfil; con la solicitud de su entidad pendiente, "Ver mi
   * solicitud" y "Solicitud en revisión", sin Mi perfil. Las mismas reglas que {@link
   * #conMarcoDeLaCuenta}: solo lo que hay en la sesión, sin campanita ni ningún servicio. Sin
   * sesión, o si la cuenta no se puede armar, el modelo queda sin la salida y la página muestra el
   * encabezado de visitante.
   */
  void conLaCuentaEnLoPublico(HttpServletRequest pedido, Model model) {
    AreaDeLaSesion sesion = sesiones == null ? null : sesiones.getIfAvailable();
    if (sesion == null) {
      return;
    }
    try {
      Optional<Area> activa = sesion.activa(pedido);
      Area area = activa.or(() -> sesion.pendiente(pedido)).orElse(null);
      CuentaVista cuenta = area == null ? null : cuentas.deLaSesion(area.prefijo()).orElse(null);
      if (cuenta == null) {
        return;
      }
      if (activa.isPresent()) {
        model.addAttribute(CUENTA, cuenta);
        model.addAttribute(PERFIL, miPerfil(area));
        model.addAttribute(COMO_FUNCIONA, comoFunciona(area));
        model.addAttribute(SALIDA_DE_LA_CUENTA, new SalidaDeLaCuenta(area.inicio(), false));
      } else {
        model.addAttribute(
            CUENTA, new CuentaVista(cuenta.nombre(), EN_REVISION, cuenta.cambiarClave()));
        model.addAttribute(SALIDA_DE_LA_CUENTA, new SalidaDeLaCuenta(SOLICITUD, true));
      }
    } catch (RuntimeException noSePudoArmar) {
      // La página nunca falla por su encabezado: la salida es lo último que se pone, y sin ella la
      // plantilla muestra el de visitante.
    }
  }

  /** Si la sesión ya sabe que la cuenta del donante es una persona; no se la pide a nadie. */
  private static boolean esPersona(HttpServletRequest pedido) {
    HttpSession sesion = pedido.getSession(false);
    return sesion != null && sesion.getAttribute(TIPO) == Tipo.PERSONA;
  }

  /** Las sin leer de la cuenta, para la cabecera del layout privado. */
  private long sinLeer(String prefijo) {
    AvisosSinLeer conteo = avisos.getIfAvailable();
    if (conteo == null
        || !(RequestContextHolder.getRequestAttributes()
            instanceof ServletRequestAttributes pedido)) {
      return 0;
    }
    return conteo.sinLeer(prefijo, pedido.getRequest());
  }
}
