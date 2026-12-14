import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.*;

/**
 * Grabación del video de la entrega final (docs/entrega-final/12-grabacion.md, hoja de tomas del guion 06).
 * Se corre con scripts/grabacion/grabar.sh, que arma el classpath de Playwright (perfil visual del cliente liviano).
 *
 *   toma A-01 [A-02 ...]           tomas del sitio y de Grafana: target/grabacion/video/a01.webm
 *   terminal B-01 'texto final' -- comando...   corre el comando, guarda su salida y la graba: video/b01.webm
 *   capturas [K-01 D-01 ...]       capturas fijas K y D (sin argumentos, todas menos D-06): capturas/k01.png
 *   laminas                        las doce láminas (diez del video y dos de casos de uso) a PNG: laminas/donacion.png
 *
 * Cada toma deja un renglón en target/grabacion/resultados.tsv (toma, caso, resultado, fecha, detalle). Si lo que
 * «tiene que quedar a la vista» no aparece, la toma falla, deja una captura del error y el programa sale con 1.
 * Las claves se leen del .env de la raíz y nunca se imprimen.
 */
public class Grabacion {

  static final Path RAIZ = Paths.get("").toAbsolutePath();
  static final Path SALIDA = RAIZ.resolve("target/grabacion");
  static final Map<String, String> ENV = leerEnv(RAIZ.resolve(System.getenv().getOrDefault("ENV_FILE", ".env")));
  static final String SITIO = System.getenv().getOrDefault("SITIO", "http://localhost:8090");
  static final String GRAFANA = System.getenv().getOrDefault("GRAFANA", "http://localhost:3000");
  static final String DEMO = "@demo.donatrack.test";

  // Cursor dibujado: Playwright no mueve el puntero del sistema, así que la página pinta uno que sigue al mouse.
  static final String CURSOR = """
      (() => {
        const c = document.createElement('div');
        c.style.cssText = 'position:fixed;left:0;top:0;width:24px;height:24px;z-index:2147483647;pointer-events:none;'
          + 'transform:translate(-100px,-100px)';
        c.innerHTML = '<svg width="24" height="24" viewBox="0 0 24 24"><path d="M3 2 L3 19 L7.5 14.6 L10.6 21.4 '
          + 'L13.8 20 L10.8 13.4 L17.2 13.4 Z" fill="#111" stroke="#fff" stroke-width="1.6" stroke-linejoin="round"/></svg>';
        const poner = () => document.documentElement.appendChild(c);
        if (document.documentElement) poner(); else document.addEventListener('DOMContentLoaded', poner);
        addEventListener('mousemove', e => { c.style.transform = `translate(${e.clientX - 3}px,${e.clientY - 2}px)`; }, true);
        addEventListener('mousedown', () => { c.style.scale = '0.85'; }, true);
        addEventListener('mouseup', () => { c.style.scale = '1'; }, true);
      })();
      """;

  static Playwright pw;
  static Browser navegador;
  static double cx = 960, cy = 540;
  static boolean fallo = false;

  public static void main(String[] args) throws Exception {
    if (args.length == 0) {
      System.err.println("Uso: grabar.sh toma A-01 ... | terminal B-01 'texto' -- comando | capturas [K-01 ...] | laminas");
      System.exit(2);
    }
    Files.createDirectories(SALIDA.resolve("video"));
    pw = Playwright.create();
    navegador = pw.chromium().launch();
    try {
      List<String> resto = Arrays.asList(args).subList(1, args.length);
      switch (args[0]) {
        case "toma" -> resto.forEach(Grabacion::toma);
        case "terminal" -> terminal(resto);
        case "capturas" -> Capturas.todas(resto);
        case "laminas" -> Capturas.laminas();
        default -> throw new IllegalArgumentException("Orden desconocida: " + args[0]);
      }
    } finally {
      navegador.close();
      pw.close();
    }
    System.exit(fallo ? 1 : 0);
  }

  // ---------------------------------------------------------------- tomas del sitio (tanda A) y de Grafana

  static void toma(String id) {
    switch (id) {
      case "A-01" -> grabar(id, "CP-01", null, p -> {
        ir(p, SITIO);
        quieto(p);
        desplazar(p, 900);
        quieto(p);
        clic(p, enlace(p, "Entregas"));
        ver(p, "Entregas");
        elegirPeriodo(p, "semana");
        quieto(p);
        clic(p, p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(Pattern.compile("mapa", Pattern.CASE_INSENSITIVE))));
        p.waitForTimeout(2500);
        if (p.locator(".maplibregl-marker").count() == 0) throw new AssertionError("El mapa no tiene marcas");
        clic(p, enlace(p, "Organizaciones"));
        ver(p, "Organizaciones");
        desplazar(p, 600);
        if (p.url().contains(":8180")) throw new AssertionError("Pidió ingresar en lo público");
      });
      case "A-02" -> grabar(id, "CP-15 (1)", null, p -> {
        ir(p, SITIO + "/publico-contacto");
        quieto(p);
        elegir(p, "Sobre qué es", "Una entrega");
        escribir(p, p.locator("#mensaje"), "Hola. Quería saber si la entrega de ayer al comedor llegó completa. Gracias.");
        escribir(p, p.locator("#correo"), "contacto.video" + DEMO);
        clic(p, boton(p, "Enviar mensaje"));
        ver(p, "Recibimos tu mensaje");
        ver(p, "Su número es");
      });
      case "A-03" -> grabar(id, "CP-02", null, p -> {
        String correo = "video." + System.currentTimeMillis() % 100000 + DEMO;
        ir(p, SITIO);
        quieto(p);
        clic(p, enlace(p, "Quiero donar"));
        p.waitForTimeout(1500);
        escribirSiHay(p, "#email", correo);
        escribirSiHay(p, "#firstName", "Valeria");
        escribirSiHay(p, "#lastName", "Prueba");
        llenarClave(p, "#password");
        llenarClave(p, "#password-confirm");
        clic(p, p.locator("input[type=submit], button[type=submit]").first());
        p.waitForTimeout(2000);
        if (p.getByText("Persona donante").count() > 0) clic(p, p.getByText("Persona donante").first());
        Formularios.completarPerfilDonante(p);
        Locator terminos = p.getByLabel(Pattern.compile("acepto", Pattern.CASE_INSENSITIVE)).first();
        if (terminos.count() > 0 && !terminos.isChecked()) clic(p, terminos);
        clic(p, boton(p, "Guardar mi perfil"));
        ver(p, "Valeria");
      });
      case "A-04" -> grabar(id, "CP-03", "lucia", p -> {
        ir(p, SITIO);
        quieto(p);
        ir(p, SITIO + "/admin-inicio");
        ver(p, "Esta página no es para tu cuenta");
      });
      case "A-05" -> grabar(id, "CP-04", "lucia", p -> {
        miInicio(p);
        clic(p, enlace(p, "Donaciones"));
        p.waitForTimeout(1500);
        clic(p, p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(Pattern.compile("^Confirmadas"))).first());
        clic(p, p.locator("main a[href*='donante-donaciones-detalle']").first());
        ver(p, "Entrega confirmada");
        p.waitForTimeout(2000);
        desplazar(p, 500);
        clic(p, enlace(p, "Misiones"));
        ver(p, "Sostenedor");
        verRe(p, "5\\s*(de|/)\\s*6");
        desplazar(p, 600);
      });
      case "A-06" -> grabar(id, "CP-05", "lucia", p -> {
        miInicio(p);
        clic(p, enlace(p, "Donaciones"));
        clic(p, donacionDeHoy(p));
        p.waitForTimeout(1500);
        clic(p, p.getByText("Ver dónde está el camión").first());
        p.waitForTimeout(3000);
        if (p.locator("span.estado[data-estado]").count() == 0) throw new AssertionError("No se ve el estado de la entrega");
        if (p.locator(".maplibregl-marker").count() == 0) throw new AssertionError("El mapa no muestra el camión");
      });
      case "A-07" -> grabar(id, "CP-08 (1)", null, p -> {
        ingresarEnVivo(p, "hogar.esperanza" + DEMO, clave("DEMO_PASSWORD"));
        ver(p, "Recibimos la solicitud");
      });
      case "A-08" -> grabar(id, "CP-08 (2-3)", "admin", p -> {
        ir(p, SITIO + "/admin-inicio");
        quieto(p);
        clic(p, enlace(p, "Organizaciones"));
        p.waitForTimeout(1500);
        clic(p, p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(Pattern.compile("Hogar de Tránsito La Esperanza"))).first());
        ver(p, "Pendiente de aprobación");
        quieto(p);
        clic(p, botonConTexto(p, "Aprobar"));
        p.waitForTimeout(1000);
        confirmarSiHay(p, "Aprobar");
        ver(p, "Aprobaste a");
      });
      case "A-09" -> grabar(id, "CP-15 (2)", "admin", p -> {
        ir(p, SITIO + "/admin-inicio");
        quieto(p);
        novedades(p);
        ver(p, "Novedades");
        verRe(p, "Nuevo mensaje de contacto Nº \\d+, sobre una entrega");
        desplazar(p, 300);
      });
      case "A-10" -> grabar(id, "CP-06", "admin", p -> {
        ir(p, SITIO + "/admin-inicio");
        quieto(p);
        clic(p, enlace(p, "Donaciones"));
        clic(p, p.getByText("Registrar donación").first());
        p.waitForTimeout(1500);
        Formularios.completarDonacion(p);
        clic(p, boton(p, "Registrar donación"));
        ver(p, "Registraste la donación");
        ver(p, "Cajas de leche larga vida para el comedor");
      });
      case "A-11" -> grabar(id, "CP-07", "admin", p -> {
        ir(p, SITIO + "/admin-inicio");
        quieto(p);
        clic(p, boton(p, "Correr la asignación"));
        ver(p, "La asignación");
        quieto(p);
        if (enlace(p, "Ver cuáles son").count() > 0) {
          clic(p, enlace(p, "Ver cuáles son"));
          p.waitForTimeout(1500);
          clic(p, p.locator("input[type=checkbox][name=propuesta]").first());
          clic(p, boton(p, "Aprobar las elegidas"));
        } else {
          clic(p, botonConTexto(p, "Aprobar"));
        }
        confirmarSiHay(p, "Aprobar");
        ver(p, "Aprobaste la propuesta");
      });
      case "A-12" -> grabar(id, "CP-09", "admin", p -> {
        Path csv = SALIDA.resolve("donantes-cp09.csv");
        ir(p, SITIO + "/admin-inicio");
        quieto(p);
        clic(p, enlace(p, "Donantes"));
        clic(p, p.getByText("Importar CSV").first());
        p.locator("input[type=file]").first().setInputFiles(csv);
        p.waitForTimeout(1000);
        clic(p, boton(p, "Importar"));
        ver(p, "Recibimos el archivo");
        // La página del archivo se queda en «importando» hasta que el lote termina: se vuelve a pedir
        for (int i = 0; i < 12 && p.getByText("Importación terminada").count() == 0; i++) {
          p.waitForTimeout(5000);
          p.reload();
        }
        ver(p, "Importación terminada");
        ver(p, "2 donantes nuevos");
        verRe(p, "Filas con error\\s*·\\s*1");
        p.waitForTimeout(2500);
      });
      case "A-13" -> grabar(id, "CP-10", "admin", p -> {
        String patente = "AF" + (100 + (int) (System.currentTimeMillis() % 900)) + "VD";
        ir(p, SITIO + "/admin-inicio");
        quieto(p);
        clic(p, enlace(p, "Camiones"));
        clic(p, p.getByText("Agregar camión").first());
        p.waitForTimeout(1000);
        Formularios.completarCamion(p, patente);
        clic(p, boton(p, "Agregar camión"));
        ver(p, "Agregaste el camión");
        ver(p, patente);
      });
      case "A-14" -> grabar(id, "CP-08 (4)", null, p -> {
        ingresarEnVivo(p, "hogar.esperanza" + DEMO, clave("DEMO_PASSWORD"));
        p.waitForTimeout(2000);
        if (p.getByText("Recibimos la solicitud").count() > 0) throw new AssertionError("El Hogar sigue pendiente");
        verRe(p, "(?i)esperanza");
        desplazar(p, 400);
      });
      case "A-15" -> grabar(id, "CP-12", "comedor", p -> {
        Path foto = SALIDA.resolve("foto-cp12.jpg");
        miInicio(p);
        clic(p, enlace(p, "Entregas"));
        p.waitForTimeout(1500);
        clic(p, p.locator("main a[href*='entidad-seguimiento-confirmar']").first());
        p.waitForTimeout(1500);
        p.locator("input[type=file]").first().setInputFiles(foto);
        escribir(p, campo(p, "remito"), "R-0001-" + (1000 + (int) (System.currentTimeMillis() % 9000)));
        clic(p, boton(p, "Confirmar recepción"));
        ver(p, "Recepción confirmada");
        quieto(p);
        clic(p, enlace(p, "Entregas"));
        ver(p, "Confirmadas");
      });
      case "A-16" -> grabar(id, "CP-11", "comedor", p -> {
        miInicio(p);
        clic(p, enlace(p, "Necesidades"));
        clic(p, p.getByText("Publicar otra necesidad").first());
        Formularios.completarNecesidad(p);
        clic(p, boton(p, "Publicar necesidad"));
        ver(p, "Publicamos tu necesidad");
        quieto(p);
        cerrarSesion(p);
        ir(p, SITIO + "/publico-entidades");
        clic(p, p.locator("summary").filter(new Locator.FilterOptions().setHasText("Comedor Los Pibes")).first());
        p.waitForTimeout(2500);
        ver(p, "Leche y cacao para la merienda de los chicos");
      });
      case "A-17" -> grabar(id, "sin caso", null, p -> {
        ir(p, SITIO);
        quieto(p);
        desplazar(p, 900);
        clic(p, enlace(p, "Entregas"));
        p.waitForTimeout(2500);
        desplazar(p, 300);
      });
      case "A-18" -> grabar(id, "CP-13", "escuela", p -> {
        miInicio(p);
        clic(p, p.locator("main a[href*='entidad-entrega-problema']").first()
            .or(p.locator("main").getByText(Pattern.compile("no se pudo|no pudo llegar|problema", Pattern.CASE_INSENSITIVE)).first()).first());
        ver(p, "Qué sigue");
        desplazar(p, 600);
      });
      case "A-19" -> grabar(id, "CP-14", "lucia", p -> {
        miInicio(p);
        novedades(p);
        p.waitForTimeout(2500);
        clic(p, enlace(p, "Donaciones"));
        clic(p, donacionDeHoy(p));
        ver(p, "Entrega confirmada");
        desplazar(p, 500);
        clic(p, enlace(p, "Misiones"));
        p.waitForTimeout(2500);
      });
      case "B-04-grafana" -> grabar(id, "CA-05 (Grafana)", "grafana", p -> {
        String traza = System.getenv("TRAZA");
        if (traza == null || traza.isBlank()) throw new IllegalArgumentException("Falta TRAZA=<identificador> (ver 12)");
        String panes = "{\"a\":{\"datasource\":\"loki\",\"queries\":[{\"refId\":\"A\",\"datasource\":{\"type\":\"loki\",\"uid\":\"loki\"},"
            + "\"expr\":\"{service_name=~\\\".+\\\"} | trace_id=\\\"" + traza + "\\\"\"}],\"range\":{\"from\":\"now-1h\",\"to\":\"now\"}}}";
        ir(p, GRAFANA + "/explore?schemaVersion=1&orgId=1&panes=" + java.net.URLEncoder.encode(panes, StandardCharsets.UTF_8));
        p.waitForTimeout(6000);
        ver(p, traza);
        verRe(p, "(?i)gateway");
        verRe(p, "(?i)donaciones");
        desplazar(p, 400);
      });
      case "B-05" -> grabar(id, "sin caso", "grafana", p -> {
        ir(p, GRAFANA + "/d/servicios-general");
        p.waitForTimeout(6000);
        ver(p, "Estado Global de la Plataforma DonaTrack");
        desplazar(p, 700);
        ir(p, GRAFANA + "/d/rabbitmq-general");
        p.waitForTimeout(6000);
        ver(p, "Estado General del Broker");
        desplazar(p, 700);
        ir(p, GRAFANA + "/alerting/list");
        p.waitForTimeout(4000);
        verRe(p, "(?i)alert");
      });
      default -> throw new IllegalArgumentException("Toma desconocida: " + id + " (las B de terminal van con «terminal»)");
    }
  }

  static void grabar(String id, String caso, String cuenta, Consumer<Page> pasos) {
    Path tmp = SALIDA.resolve("tmp");
    Path destino = SALIDA.resolve("video/" + id.toLowerCase().replace("-", "") + ".webm");
    Browser.NewContextOptions o = opciones().setRecordVideoDir(tmp).setRecordVideoSize(1920, 1080);
    if (cuenta != null) {
      try {
        o.setStorageStatePath(sesion(cuenta));
      } catch (RuntimeException | AssertionError e) {
        fallo = true;
        anotar(id, caso, "Falló", "No se pudo ingresar con la cuenta «" + cuenta + "» fuera de cámara");
        System.out.println(id + ": Falló — no se pudo ingresar con la cuenta «" + cuenta + "»");
        return;
      }
    }
    BrowserContext ctx = navegador.newContext(o);
    ctx.addInitScript(CURSOR);
    Page p = ctx.newPage();
    cx = 960;
    cy = 540;
    String resultado = "Pasó", detalle = "";
    System.out.println("Grabando " + id + " (" + caso + ")...");
    try {
      pasos.accept(p);
      quieto(p);
    } catch (RuntimeException | AssertionError e) {
      resultado = "Falló";
      String m = (e.getMessage() == null ? e.toString() : e.getMessage()).replaceAll("\\s+", " ").trim();
      // El timeout de Playwright dice qué esperaba recién en su «Call log»: eso es lo que sirve leer
      java.util.regex.Matcher espera = Pattern.compile("waiting for (.{0,220})").matcher(m);
      if (espera.find()) m = "Timeout esperando " + espera.group(1);
      detalle = m.length() > 300 ? m.substring(0, 300) : m;
      try {
        p.screenshot(new Page.ScreenshotOptions().setPath(SALIDA.resolve("errores/" + id + ".png")));
      } catch (RuntimeException ignorada) {
        // la captura del error es ayuda, no resultado
      }
      fallo = true;
    } finally {
      ctx.close();
      p.video().saveAs(destino);
      p.video().delete();
    }
    anotar(id, caso, resultado, detalle);
    System.out.println(id + ": " + resultado + (detalle.isEmpty() ? "" : " — " + detalle) + " → " + RAIZ.relativize(destino));
  }

  static Browser.NewContextOptions opciones() {
    return new Browser.NewContextOptions().setViewportSize(1920, 1080).setLocale("es-AR")
        .setTimezoneId("America/Argentina/Buenos_Aires").setReducedMotion(ReducedMotion.NO_PREFERENCE);
  }

  /** Inicia sesión fuera de cámara y guarda las cookies: la toma arranca con la sesión iniciada (regla 5). */
  static Path sesion(String cuenta) {
    Path archivo = SALIDA.resolve("sesiones/" + cuenta + ".json");
    try (BrowserContext ctx = navegador.newContext(opciones())) {
      Page p = ctx.newPage();
      if (cuenta.equals("grafana")) {
        p.navigate(GRAFANA + "/login");
        p.locator("input[name=user]").fill(ENV.getOrDefault("GRAFANA_ADMIN_USER", "admin"));
        p.locator("input[name=password]").fill(clave("GRAFANA_ADMIN_PASSWORD"));
        p.locator("button[type=submit]").click();
        p.waitForURL(u -> !u.contains("/login"));
      } else {
        String correo = switch (cuenta) {
          case "admin" -> ENV.get("AUTH_ADMIN_EMAIL");
          case "lucia" -> "lucia.fernandez" + DEMO;
          case "comedor" -> "comedor.lospibes" + DEMO;
          case "escuela" -> "escuela12" + DEMO;
          default -> throw new IllegalArgumentException("Cuenta desconocida: " + cuenta);
        };
        p.navigate(SITIO + "/oauth2/authorization/keycloak");
        p.locator("#username").fill(correo);
        p.locator("#password").fill(clave(cuenta.equals("admin") ? "AUTH_ADMIN_PASSWORD" : "DEMO_PASSWORD"));
        p.locator("#kc-login").click();
        p.waitForURL(u -> u.startsWith(SITIO));
      }
      ctx.storageState(new BrowserContext.StorageStateOptions().setPath(archivo));
    }
    return archivo;
  }

  /** El ingreso es parte del caso (A-07, A-14): se ve el formulario, la clave sale tapada por el campo. */
  static void ingresarEnVivo(Page p, String correo, String claveDemo) {
    ir(p, SITIO);
    quieto(p);
    clic(p, enlace(p, "Ingresar"));
    p.waitForTimeout(1500);
    if (!p.url().contains(":8180") && p.locator("#username").count() == 0) clic(p, p.locator("a[href*='oauth2'], button[type=submit]").first());
    escribir(p, p.locator("#username"), correo);
    p.locator("#password").fill(claveDemo);
    p.waitForTimeout(600);
    clic(p, p.locator("#kc-login"));
    p.waitForURL(u -> u.startsWith(SITIO));
    p.waitForTimeout(1500);
  }

  /** Con la sesión iniciada, la raíz muestra la portada pública: al inicio del rol se entra por su botón. */
  static void miInicio(Page p) {
    ir(p, SITIO);
    quieto(p);
    // Según de dónde venga la sesión, la raíz ya lleva al inicio del rol
    Locator entrar = enlace(p, "Ir a mi inicio");
    try {
      entrar.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(4000));
      clic(p, entrar);
    } catch (PlaywrightException yaEnElInicio) {
      if (!p.url().contains("-inicio")) throw yaEnElInicio;
    }
    p.waitForTimeout(1200);
  }

  /** La campanita de la barra: abre las novedades de la cuenta. */
  static Locator campanita(Page p) {
    return p.locator("summary[aria-label^='Notificaciones']").first();
  }

  /** Abre la campanita y entra a la lista completa de novedades. */
  static void novedades(Page p) {
    clic(p, campanita(p));
    p.waitForTimeout(1500);
    clic(p, enlace(p, "Ver todas las notificaciones"));
  }

  /** La donación de hoy de Lucía que va al comedor: la lista muestra el bien, no la descripción de la donación. */
  static Locator donacionDeHoy(Page p) {
    Locator hoy = p.locator("main li, main tr, main article").filter(new Locator.FilterOptions().setHasText("Comedor Los Pibes"))
        .locator("a[href*='donante-donaciones-detalle'], a[href*='donante-seguimiento']");
    return hoy.count() > 0 ? hoy.first() : p.locator("main a[href*='donante-donaciones-detalle']").first();
  }

  static void cerrarSesion(Page p) {
    Locator salir = p.getByText("Cerrar sesión").first();
    if (!salir.isVisible()) clic(p, p.locator("summary[aria-label^='Cuenta']").first());
    clic(p, p.getByText("Cerrar sesión").first());
    confirmarSiHay(p, "Cerrar sesión");
    p.waitForTimeout(1500);
  }

  // ---------------------------------------------------------------- gestos

  static void ir(Page p, String url) {
    p.navigate(url);
    p.waitForLoadState(LoadState.NETWORKIDLE);
    p.mouse().move(cx, cy);
  }

  static void quieto(Page p) {
    p.waitForTimeout(2000);
  }

  /** Mueve el cursor despacio, con aceleración suave (regla 4). */
  static void mover(Page p, double x, double y) {
    int pasos = 32;
    for (int i = 1; i <= pasos; i++) {
      double t = i / (double) pasos;
      t = t * t * (3 - 2 * t);
      p.mouse().move(cx + (x - cx) * t, cy + (y - cy) * t);
      p.waitForTimeout(18);
    }
    cx = x;
    cy = y;
  }

  static void clic(Page p, Locator l) {
    Locator uno = l.first();
    uno.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(15000));
    uno.scrollIntoViewIfNeeded();
    BoundingBox b = uno.boundingBox();
    mover(p, b.x + b.width / 2, b.y + b.height / 2);
    p.waitForTimeout(350);
    String antes = p.url();
    Object destino = uno.evaluate("e => { const a = e.closest('a[href]'); return a ? a.href : null; }");
    p.mouse().click(cx, cy);
    p.waitForLoadState(LoadState.NETWORKIDLE);
    p.waitForTimeout(900);
    // Si el clic cae justo cuando la página se refresca sola, el enlace no navega: se toca de nuevo
    if (destino != null && !destino.toString().split("#")[0].equals(antes.split("#")[0]) && p.url().equals(antes)) {
      p.mouse().click(cx, cy);
      p.waitForLoadState(LoadState.NETWORKIDLE);
      p.waitForTimeout(900);
    }
    p.mouse().move(cx, cy);
  }

  static void escribir(Page p, Locator l, String texto) {
    clic(p, l);
    l.first().pressSequentially(texto, new Locator.PressSequentiallyOptions().setDelay(40));
    p.waitForTimeout(300);
  }

  static void escribirSiHay(Page p, String selector, String texto) {
    if (p.locator(selector).count() > 0) escribir(p, p.locator(selector), texto);
  }

  static void llenarClave(Page p, String selector) {
    if (p.locator(selector).count() == 0) return;
    clic(p, p.locator(selector));
    p.locator(selector).fill(clave("DEMO_PASSWORD"));
    p.waitForTimeout(400);
  }

  static void desplazar(Page p, int dy) {
    for (int i = 0; i < 20; i++) {
      p.mouse().wheel(0, dy / 20.0);
      p.waitForTimeout(30);
    }
    p.waitForTimeout(1200);
  }

  static void ver(Page p, String texto) {
    try {
      p.getByText(texto).locator("visible=true").first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(15000));
    } catch (PlaywrightException e) {
      throw new AssertionError("No apareció «" + texto + "» en " + p.url());
    }
  }

  static void verRe(Page p, String regex) {
    try {
      // «(?i)» no existe en las expresiones del navegador: va como bandera
      Pattern patron = regex.startsWith("(?i)") ? Pattern.compile(regex.substring(4), Pattern.CASE_INSENSITIVE) : Pattern.compile(regex);
      p.getByText(patron).locator("visible=true").first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(15000));
    } catch (PlaywrightException e) {
      throw new AssertionError("No apareció /" + regex + "/ en " + p.url());
    }
  }

  static Locator enlace(Page p, String nombre) {
    return p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(nombre).setExact(true))
        .or(p.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(nombre))).first();
  }

  static Locator boton(Page p, String nombre) {
    return p.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(nombre)).last();
  }

  /** El botón por lo que se lee en pantalla: su nombre accesible puede decir además a quién se aplica. */
  static Locator botonConTexto(Page p, String texto) {
    return p.locator("main button:visible:text-is(\"" + texto + "\")").first();
  }

  static Locator campo(Page p, String nombre) {
    return p.getByLabel(Pattern.compile(nombre, Pattern.CASE_INSENSITIVE)).first();
  }

  static void elegir(Page p, String etiqueta, String opcion) {
    Locator l = p.getByLabel(etiqueta).first();
    if ("SELECT".equals(l.evaluate("e => e.tagName"))) {
      clic(p, l);
      l.selectOption(new SelectOption().setLabel(opcion));
    } else {
      clic(p, p.getByText(opcion, new Page.GetByTextOptions().setExact(true)).first());
    }
    p.waitForTimeout(500);
  }

  /** El período de Entregas: la pastilla con menú de la barra de filtros (PR 1040) o, si no está, el select de antes. */
  static void elegirPeriodo(Page p, String valor) {
    Locator pastilla = p.locator("button.listado-pastilla[popovertarget$='-menu-periodo']");
    if (pastilla.count() > 0) {
      clic(p, pastilla.first());
      Locator menu = p.locator("[id$='-menu-periodo']").first();
      clic(p, menu.locator("label.listado-opcion:has(input[name=periodo][value='" + valor + "'])").first());
      clic(p, menu.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Aplicar")));
      p.waitForLoadState(LoadState.NETWORKIDLE);
      if (!p.url().contains("periodo=" + valor)) throw new AssertionError("No quedó elegido el período «" + valor + "»");
    } else {
      Locator sel = p.locator("select").first();
      clic(p, sel);
      sel.selectOption(valor);
    }
    p.waitForLoadState(LoadState.NETWORKIDLE);
    p.waitForTimeout(1500);
  }

  static void confirmarSiHay(Page p, String nombre) {
    Locator dialogo = p.locator("dialog[open]");
    if (dialogo.count() > 0) clic(p, dialogo.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(nombre)).first());
  }

  // ---------------------------------------------------------------- terminal (tanda B)

  static final Pattern JWT = Pattern.compile("eyJ[\\w-]{8,}\\.[\\w-]{8,}\\.[\\w-]{8,}");
  static final Pattern ANSI = Pattern.compile("\u001B\\[([0-9;]*)([A-Za-z])");

  /** terminal B-01 'texto que tiene que aparecer' -- comando ... */
  static void terminal(List<String> a) throws Exception {
    int corte = a.indexOf("--");
    if (corte != 2) throw new IllegalArgumentException("Uso: terminal B-01 'texto final' -- comando ...");
    String id = a.get(0), espera = a.get(1), comando = String.join(" ", a.subList(3, a.size())), visible = ocultar(comando);
    List<long[]> tiempos = new ArrayList<>();
    List<String> lineas = new ArrayList<>();
    long inicio = System.currentTimeMillis();
    Process proc = new ProcessBuilder(System.getenv().getOrDefault("GRABACION_BASH", "bash"), "-c", comando).redirectErrorStream(true).start();
    try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
      for (String l; (l = r.readLine()) != null; ) {
        String limpia = ocultar(l.contains("\r") ? l.substring(l.lastIndexOf('\r') + 1) : l);
        System.out.println(limpia);
        tiempos.add(new long[] {System.currentTimeMillis() - inicio});
        lineas.add(limpia);
      }
    }
    int salida = proc.waitFor();
    boolean ok = salida == 0 && lineas.stream().anyMatch(l -> l.replaceAll(ANSI.pattern(), "").contains(espera));
    Path tsv = SALIDA.resolve("terminal/" + id.toLowerCase().replace("-", "") + ".tsv");
    Files.createDirectories(tsv.getParent());
    StringBuilder sb = new StringBuilder("$ " + visible + "\n");
    for (int i = 0; i < lineas.size(); i++) sb.append(tiempos.get(i)[0]).append('\t').append(lineas.get(i)).append('\n');
    Files.writeString(tsv, sb);
    reproducir(id, visible, tiempos, lineas);
    String detalle = ok ? "" : "salida " + salida + (lineas.isEmpty() ? "" : "; última línea: " + lineas.get(lineas.size() - 1).replaceAll(ANSI.pattern(), ""));
    anotar(id, System.getenv().getOrDefault("CASO", ""), ok ? "Pasó" : "Falló", detalle);
    System.out.println(id + ": " + (ok ? "Pasó" : "Falló — " + detalle));
    if (!ok) fallo = true;
  }

  /** Reproduce la salida guardada en una página con aspecto de terminal, a su ritmo real (pausas de 2 s como máximo). */
  static void reproducir(String id, String comando, List<long[]> tiempos, List<String> lineas) {
    long maxPausa = Long.parseLong(System.getenv().getOrDefault("MAX_PAUSA_MS", "2000"));
    StringBuilder js = new StringBuilder("[");
    long t = 0, previo = 0;
    for (int i = 0; i < lineas.size(); i++) {
      t += Math.min(tiempos.get(i)[0] - previo, maxPausa);
      previo = tiempos.get(i)[0];
      js.append("[").append(t).append(",").append(jsCadena(aHtml(lineas.get(i)))).append("],");
    }
    js.append("]");
    String html = """
        <!doctype html><html><head><meta charset="utf-8"><style>
        html,body{margin:0;height:100%%;background:#15171a}
        #t{box-sizing:border-box;height:100%%;padding:48px 64px;margin:0;color:#e6e6e6;overflow:hidden;
           font:22px/1.45 Menlo,"SF Mono",Consolas,"DejaVu Sans Mono",monospace;white-space:pre-wrap;word-break:break-all}
        .p{color:#7ee787}.c1{font-weight:bold}.c31,.c91{color:#ff7b72}.c32,.c92{color:#7ee787}.c33,.c93{color:#e3b341}
        .c34,.c94{color:#79c0ff}.c35,.c95{color:#d2a8ff}.c36,.c96{color:#76e3ea}.c90{color:#8b949e}
        </style></head><body><pre id="t"></pre><script>
        const L = %s, cmd = %s, t = document.getElementById('t');
        const fin = () => setTimeout(() => window.__fin = true, 2500);
        let i = 0; t.innerHTML = '<span class="p">$ </span>';
        const teclear = () => { if (i < cmd.length) { t.append(cmd[i++]); setTimeout(teclear, 35); } else setTimeout(salida, 700); };
        const salida = () => { t.append('\\n'); const t0 = performance.now(); let k = 0;
          const paso = () => { while (k < L.length && performance.now() - t0 >= L[k][0]) {
              t.insertAdjacentHTML('beforeend', L[k++][1] + '\\n'); while (t.scrollHeight > t.clientHeight && t.firstChild) t.firstChild.remove(); }
            if (k < L.length) requestAnimationFrame(paso); else fin(); };
          paso(); };
        setTimeout(teclear, 2000);
        </script></body></html>
        """.formatted(js, jsCadena(comando));
    Path tmp = SALIDA.resolve("tmp");
    BrowserContext ctx = navegador.newContext(opciones().setRecordVideoDir(tmp).setRecordVideoSize(1920, 1080));
    Page p = ctx.newPage();
    p.setContent(html);
    p.waitForFunction("() => window.__fin === true", null, new Page.WaitForFunctionOptions().setTimeout(0));
    ctx.close();
    p.video().saveAs(SALIDA.resolve("video/" + id.toLowerCase().replace("-", "") + ".webm"));
    p.video().delete();
  }

  static String ocultar(String linea) {
    String l = JWT.matcher(linea).replaceAll("[token oculto]");
    for (var e : ENV.entrySet())
      if (e.getKey().matches(".*(PASS|SECRET|TOKEN|KEY).*") && e.getValue().length() >= 6) l = l.replace(e.getValue(), "[oculto]");
    return l;
  }

  static String aHtml(String linea) {
    StringBuilder sb = new StringBuilder();
    Matcher m = ANSI.matcher(linea);
    int desde = 0, abiertas = 0;
    while (m.find()) {
      sb.append(escapar(linea.substring(desde, m.start())));
      desde = m.end();
      if (!m.group(2).equals("m")) continue;
      for (String c : m.group(1).isEmpty() ? new String[] {"0"} : m.group(1).split(";")) {
        if (c.equals("0") || c.isEmpty()) {
          sb.append("</span>".repeat(abiertas));
          abiertas = 0;
        } else {
          sb.append("<span class=\"c").append(c).append("\">");
          abiertas++;
        }
      }
    }
    return sb.append(escapar(linea.substring(desde))).append("</span>".repeat(abiertas)).toString();
  }

  // ---------------------------------------------------------------- utilidades

  static String escapar(String s) {
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  static String jsCadena(String s) {
    StringBuilder sb = new StringBuilder("\"");
    for (char c : s.toCharArray()) {
      if (c == '"' || c == '\\') sb.append('\\').append(c);
      else if (c < 0x20 || c == 0x2028 || c == 0x2029 || c == '<') sb.append(String.format("\\u%04x", (int) c));
      else sb.append(c);
    }
    return sb.append('"').toString();
  }

  static String clave(String nombre) {
    String v = ENV.get(nombre);
    if (v == null || v.isBlank()) throw new IllegalStateException("Falta " + nombre + " en el .env");
    return v;
  }

  static void anotar(String id, String caso, String resultado, String detalle) {
    try {
      Path f = SALIDA.resolve("resultados.tsv");
      String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
      Files.writeString(f, String.join("\t", id, caso, resultado, fecha, detalle) + "\n", StandardCharsets.UTF_8,
          StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static Map<String, String> leerEnv(Path archivo) {
    Map<String, String> m = new HashMap<>();
    if (!Files.exists(archivo)) return m;
    try {
      for (String l : Files.readAllLines(archivo)) {
        Matcher x = Pattern.compile("^\\s*(?:export\\s+)?([A-Z0-9_]+)=(.*)$").matcher(l);
        if (x.matches()) m.put(x.group(1), x.group(2).trim().replaceAll("^(['\"])(.*)\\1$", "$2"));
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return m;
  }

  // ---------------------------------------------------------------- formularios (datos sintéticos)

  static class Formularios {
    static Map<String, String> orden(String... claveValor) {
      Map<String, String> m = new LinkedHashMap<>();
      for (int i = 0; i < claveValor.length; i += 2) m.put(claveValor[i], claveValor[i + 1]);
      return m;
    }

    /** Llena cada campo visible y vacío del formulario con un valor sintético según su etiqueta. */
    static void completar(Page p, Map<String, String> valores) {
      for (var e : valores.entrySet()) {
        Locator l = p.getByLabel(Pattern.compile(e.getKey(), Pattern.CASE_INSENSITIVE)).first();
        if (l.count() == 0 || !l.isVisible()) continue;
        String tipo = (String) l.evaluate("e => e.tagName === 'SELECT' ? 'select' : (e.type || '')");
        if (tipo.equals("select")) {
          clic(p, l);
          List<?> opciones = (List<?>) l.evaluate("e => [...e.options].filter(o => o.value).map(o => o.value)");
          if (!opciones.isEmpty()) l.selectOption(e.getValue().isEmpty() ? opciones.get(0).toString() : e.getValue());
          p.waitForTimeout(500);
        } else if (tipo.equals("date")) {
          clic(p, l);
          l.fill(e.getValue());
        } else if (l.inputValue().isEmpty()) {
          escribir(p, l, e.getValue());
        }
      }
    }

    static void completarPerfilDonante(Page p) {
      completar(p, orden(
          "^nombre", "Valeria", "apellido", "Prueba", "documento", "90" + (100000 + System.currentTimeMillis() % 899999),
          "nacimiento", "1994-05-17", "tel[eé]fono", "1155550600", "calle|direcci", "Av. Siempre Viva 742"));
    }

    static void completarDonacion(Page p) {
      String hoy = java.time.LocalDate.now().toString();
      // 1. Quién dona: se busca por una palabra del nombre y se elige de la lista
      escribir(p, p.locator("#donantes-buscar"), "Fernández");
      clic(p, p.locator("form[role=search] button[type=submit]").first());
      clic(p, p.locator("main a[href*='admin-donaciones-registrar?donante=']").first());
      p.waitForTimeout(800);
      escribir(p, p.locator("#descripcion"), "Cajas de leche larga vida para el comedor");
      escribir(p, p.locator("#que-1"), "Leche larga vida");
      escribir(p, p.locator("#cantidad-1"), "12");
      Locator vence = p.locator("#vence-1");
      clic(p, vence);
      vence.fill(java.time.LocalDate.now().plusMonths(4).toString());
      Locator recepcion = p.locator("#recepcion");
      clic(p, recepcion);
      recepcion.fill(hoy);
    }

    static void completarCamion(Page p, String patente) {
      completar(p, orden("patente", patente, "capacidad|kg", "1500", "volumen|m3|m³", "12", "altura", "2.8",
          "modelo|marca", "Utilitario mediano"));
    }

    static void completarNecesidad(Page p) {
      Locator que = p.locator("#que");
      clic(p, que);
      List<?> opciones = (List<?>) que.evaluate("e => [...e.options].filter(o => o.value).map(o => o.text.trim())");
      String elegida = opciones.stream().map(Object::toString).filter(o -> o.startsWith("No Perecederos")).findFirst().orElse(opciones.get(0).toString());
      que.selectOption(new SelectOption().setLabel(elegida));
      p.waitForTimeout(500);
      escribir(p, p.locator("#cuanto"), "40");
      clic(p, p.getByLabel("Una sola vez").first());
      Locator hasta = p.locator("#hasta");
      clic(p, hasta);
      hasta.fill(java.time.LocalDate.now().plusWeeks(3).toString());
      escribir(p, p.locator("#motivo"), "Leche y cacao para la merienda de los chicos");
    }
  }

  // ---------------------------------------------------------------- capturas fijas (tanda C) y láminas

  static class Capturas {
    static final String J = "src/main/java/grupo5/";

    /** Código: archivo y rangos de línea, tal cual la tabla de la tanda C del guion 06. */
    static final Map<String, String[]> CODIGO = new LinkedHashMap<>();

    static {
      CODIGO.put("K-01", new String[] {"cliente-liviano/" + J + "cliente/web/DonanteInicioController.java:36-46"});
      CODIGO.put("K-03", new String[] {"api-gateway/" + J + "gateway/RutasGateway.java:93-121"});
      CODIGO.put("K-04", new String[] {"api-gateway/src/main/resources/application.yml:77-89"});
      CODIGO.put("K-05", new String[] {"donaciones-service/src/main/resources/graphql/donaciones.graphqls:21-45"});
      CODIGO.put("K-06", new String[] {"donaciones-service/" + J + "donaciones/seguridad/Acceso.java:6-15",
          "donaciones-service/" + J + "donaciones/controllers/impl/DonacionesController.java:105-108"});
      CODIGO.put("K-07", new String[] {"api-gateway/" + J + "gateway/LimiteDeSolicitudes.java:73-80"});
      CODIGO.put("K-08", new String[] {"donaciones-service/" + J + "donaciones/models/entities/donaciones/Donacion.java:114-133"});
      CODIGO.put("K-09", new String[] {"donaciones-service/" + J + "donaciones/models/entities/donacionesIndependientes/EnTraslado.java:9-31"});
      CODIGO.put("K-10", new String[] {"donaciones-service/" + J + "donaciones/models/algoritmos/AlgoritmoAsignacion.java:26-45"});
      CODIGO.put("K-11", new String[] {"donaciones-service/" + J + "donaciones/models/entities/propuestas/GestorPropuestasDeAsignacion.java:54-64",
          "donaciones-service/" + J + "donaciones/models/entities/propuestas/GestorPropuestasDeAsignacion.java:86-110"});
      CODIGO.put("K-12", new String[] {"logistica-service/" + J + "logistica/infrastructure/EntregaSolicitadaEventListener.java:42-55"});
      CODIGO.put("K-13", new String[] {"logistica-service/" + J + "logistica/models/entities/entregas/Entrega.java:271-280"});
      CODIGO.put("K-14", new String[] {"donaciones-service/" + J + "donaciones/infrastructure/outbox/LogisticaOutboxRelay.java:49-58"});
      CODIGO.put("K-15", new String[] {"notificaciones-service/" + J + "notificaciones/models/entities/notificaciones/Notificacion.java:125-144"});
      CODIGO.put("K-16", new String[] {"notificaciones-service/" + J + "notificaciones/infrastructure/NotificacionRouter.java:23-35"});
      CODIGO.put("K-17", new String[] {"notificaciones-service/" + J + "notificaciones/services/impl/NotificacionService.java:199-218"});
      CODIGO.put("K-18", new String[] {"incentivos-service/" + J + "incentivos/models/entities/misiones/Mision.java:77-98"});
      CODIGO.put("K-19", new String[] {"incentivos-service/" + J + "incentivos/models/entities/ranking/GestorDeRankings.java:19-33"});
      CODIGO.put("D-02", new String[] {"docs/arquitectura/contratos/openapi-logistica.yaml:284-317"});
    }

    static final List<String> TODAS = List.of("K-01", "K-02", "K-03", "K-04", "K-05", "K-06", "K-07", "K-08", "K-09", "K-10",
        "K-11", "K-12", "K-13", "K-14", "K-15", "K-16", "K-17", "K-18", "K-19", "K-20", "D-01", "D-02", "D-03", "D-04", "D-05",
        "D-07");

    static void todas(List<String> pedidas) throws IOException {
      Files.createDirectories(SALIDA.resolve("capturas"));
      for (String id : pedidas.isEmpty() ? TODAS : pedidas) {
        String nombre = id.toLowerCase().replace("-", "");
        switch (id) {
          case "K-02" -> pagina(nombre, arbol("cliente-liviano/" + J + "cliente", Set.of("puertos", "rest", "maqueta")));
          case "K-20" -> pagina(nombre, arbol("", Set.of()));
          case "D-01" -> pagina(nombre, tabla("docs/adr/20261028-base-de-datos-por-servicio-en-el-mismo-motor-postgresql.md",
              "Alternativas Consideradas", null));
          case "D-02" -> {
            pagina(nombre + "a", codigo(CODIGO.get(id)));
            mermaid(nombre + "b", "docs/interfaz/mapa-del-sitio.md");
          }
          case "D-03" -> {
            imagen(nombre + "a", "docs/entrega-final/laminas/casos-de-uso-1.png");
            imagen(nombre + "b", "docs/entrega-final/laminas/casos-de-uso-2.png");
          }
          case "D-04" -> imagen(nombre, "docs/arquitectura/diagramas/donaciones/png/clases-donaciones.png");
          case "D-05" -> pagina(nombre, tabla("docs/adr/logistica-service/20260630-manejo-de-transiciones-y-ciclo-de-vida-de-entrega.md",
              "Alternativas Consideradas", null));
          case "D-06" -> pagina(nombre, tabla("docs/entrega-final/04-casos-de-prueba.md", "Planilla de ejecución", null));
          case "D-07" -> pagina(nombre, tabla("docs/requerimientos/requerimientos-e6.md", "6.1 Requerimientos funcionales de pantalla", List.of(0, 1, 2)));
          default -> {
            if (!CODIGO.containsKey(id)) throw new IllegalArgumentException("Captura desconocida: " + id);
            pagina(nombre, codigo(CODIGO.get(id)));
          }
        }
        System.out.println(id + " → target/grabacion/capturas/" + nombre + "*.png");
      }
    }

    static void laminas() throws IOException {
      Path dir = SALIDA.resolve("laminas");
      Files.createDirectories(dir);
      try (var svgs = Files.list(RAIZ.resolve("docs/entrega-final/laminas"))) {
        for (Path svg : svgs.filter(f -> f.toString().endsWith(".svg")).sorted().toList()) {
          try (BrowserContext ctx = navegador.newContext(opciones().setDeviceScaleFactor(2))) {
            Page p = ctx.newPage();
            p.navigate(svg.toUri().toString());
            p.waitForTimeout(500);
            String png = svg.getFileName().toString().replace(".svg", ".png");
            p.screenshot(new Page.ScreenshotOptions().setPath(dir.resolve(png)));
            System.out.println("lámina → target/grabacion/laminas/" + png);
          }
        }
      }
    }

    // Página de 1920 × 1080 con el cuadrado de arriba a la derecha libre para la cámara: el contenido se achica
    // hasta entrar en 1560 × 980.
    static void pagina(String nombre, String cuerpo) {
      String html = """
          <!doctype html><html><head><meta charset="utf-8"><style>
          html,body{margin:0;width:1920px;height:1080px;background:#fbfbfc;color:#1f2328;font-family:Inter,"Segoe UI",system-ui,sans-serif}
          #c{position:absolute;left:64px;top:56px;width:1560px;height:968px;overflow:hidden;font-size:24px}
          .ruta{font-size:.8em;color:#59636e;margin:0 0 .5em;font-family:Menlo,Consolas,monospace}
          .doc{font-size:.85em;color:#59636e;margin:0 0 .2em}
          h1{font-size:1.25em;margin:0 0 .6em}
          pre{margin:0 0 1em;padding:.6em 0;background:#fff;border:1px solid #d1d9e0;border-radius:8px;
              font:1em/1.5 Menlo,"SF Mono",Consolas,"DejaVu Sans Mono",monospace;white-space:pre}
          .n{display:inline-block;width:3.2em;padding-right:1em;text-align:right;color:#8c959f;user-select:none}
          .k{color:#cf222e}.s{color:#0a3069}.c{color:#6e7781;font-style:italic}.a{color:#8250df}.y{color:#0550ae}
          table{border-collapse:collapse;font-size:.8em;background:#fff}
          th,td{border:1px solid #d1d9e0;padding:.35em .6em;text-align:left;vertical-align:top}
          th{background:#f1f3f5}
          code{font-family:Menlo,Consolas,monospace;background:#eff2f5;padding:0 .2em;border-radius:4px}
          .arbol{font:1em/1.55 Menlo,Consolas,monospace;white-space:pre;columns:4 20em;column-fill:auto;height:calc(100%% - 2.5em)}
          </style></head><body><div id="c">%s</div><script>
          const c = document.getElementById('c'); let t = 24;
          while ((c.scrollWidth > c.clientWidth || c.scrollHeight > c.clientHeight) && t > 9) c.style.fontSize = (t -= 0.5) + 'px';
          </script></body></html>
          """.formatted(cuerpo);
      try (BrowserContext ctx = navegador.newContext(opciones().setDeviceScaleFactor(2))) {
        Page p = ctx.newPage();
        p.setContent(html);
        p.waitForTimeout(300);
        p.screenshot(new Page.ScreenshotOptions().setPath(SALIDA.resolve("capturas/" + nombre + ".png")));
      }
    }

    static String codigo(String[] partes) throws IOException {
      StringBuilder sb = new StringBuilder();
      String anterior = "";
      for (String parte : partes) {
        String archivo = parte.substring(0, parte.lastIndexOf(':'));
        String[] rango = parte.substring(parte.lastIndexOf(':') + 1).split("-");
        int desde = Integer.parseInt(rango[0]), hasta = Integer.parseInt(rango[1]);
        List<String> lineas = Files.readAllLines(RAIZ.resolve(archivo));
        if (!archivo.equals(anterior)) sb.append("<p class=\"ruta\">").append(escapar(archivo.replace(J, "…/"))).append("</p>");
        anterior = archivo;
        sb.append("<pre>");
        for (int i = desde; i <= Math.min(hasta, lineas.size()); i++)
          sb.append("<span class=\"n\">").append(i).append("</span>").append(colorear(lineas.get(i - 1), archivo)).append('\n');
        sb.append("</pre>");
      }
      return sb.toString();
    }

    static final Pattern JAVA = Pattern.compile("(//.*$|^\\s*/?\\*.*$)|(\"(?:\\\\.|[^\"\\\\])*\")|(@\\w+)|\\b(public|private|protected|static|final"
        + "|class|interface|enum|record|extends|implements|return|if|else|for|while|new|void|this|throw|throws|try|catch|switch|case"
        + "|default|var|boolean|int|long|double|null|true|false|import|package|abstract|instanceof|super)\\b");
    static final Pattern YAML = Pattern.compile("(#.*$)|(\"(?:\\\\.|[^\"\\\\])*\"|'[^']*')|^(\\s*-?\\s*[\\w./{}$-]+:)");
    static final Pattern GRAPHQL = Pattern.compile("(#.*$)|(\"(?:\\\\.|[^\"\\\\])*\")|(@\\w+)|\\b(type|query|input|enum|schema|extend|scalar|interface)\\b");

    static String colorear(String linea, String archivo) {
      Pattern patron = archivo.endsWith(".java") ? JAVA : archivo.endsWith(".graphqls") ? GRAPHQL : YAML;
      Matcher m = patron.matcher(linea);
      StringBuilder sb = new StringBuilder();
      int desde = 0;
      while (m.find()) {
        sb.append(escapar(linea.substring(desde, m.start())));
        String clase = m.group(1) != null ? "c" : m.group(2) != null ? "s" : (m.groupCount() >= 3 && m.group(3) != null)
            ? (patron == YAML ? "y" : "a") : "k";
        sb.append("<span class=\"").append(clase).append("\">").append(escapar(m.group())).append("</span>");
        desde = m.end();
      }
      return sb.append(escapar(linea.substring(desde))).toString();
    }

    /** Árbol de lo que sigue git, sin ningún .env; abre solo las carpetas pedidas. */
    static String arbol(String dir, Set<String> abiertas) throws IOException {
      List<String> rutas = git("-c", "core.quotePath=false", "ls-tree", "--name-only", "-r", "HEAD", dir.isEmpty() ? "." : dir + "/");
      String base = dir.isEmpty() ? "" : dir + "/";
      TreeMap<String, TreeSet<String>> hijos = new TreeMap<>();
      TreeSet<String> archivos = new TreeSet<>();
      for (String r : rutas) {
        if (r.substring(r.lastIndexOf('/') + 1).startsWith(".env")) continue; // el .env está versionado: nunca a la vista
        String resto = r.substring(base.length());
        int barra = resto.indexOf('/');
        if (barra < 0) archivos.add(resto);
        else hijos.computeIfAbsent(resto.substring(0, barra), k -> new TreeSet<>()).add(resto.substring(barra + 1).split("/")[0]
            + (resto.substring(barra + 1).contains("/") ? "/" : ""));
      }
      StringBuilder sb = new StringBuilder("<p class=\"ruta\">" + escapar(dir.isEmpty() ? "DonaTrack-TP-DDS/" : dir.replace(J, "…/") + "/") + "</p><div class=\"arbol\">");
      for (var e : hijos.entrySet()) {
        sb.append(abiertas.contains(e.getKey()) ? "▾ " : "▸ ").append("<b>").append(escapar(e.getKey())).append("/</b>\n");
        if (abiertas.contains(e.getKey())) e.getValue().forEach(h -> sb.append("    ").append(escapar(h)).append('\n'));
      }
      archivos.forEach(a -> sb.append("  ").append(escapar(a)).append('\n'));
      return sb.append("</div>").toString();
    }

    /** La tabla que sigue a un título (o la primera del archivo), con las columnas pedidas. */
    static String tabla(String archivo, String titulo, List<Integer> columnas) throws IOException {
      List<String> lineas = Files.readAllLines(RAIZ.resolve(archivo));
      String doc = lineas.stream().filter(l -> l.startsWith("# ")).findFirst().orElse("").substring(2);
      int i = 0;
      if (titulo != null) while (i < lineas.size() && !lineas.get(i).matches("#+\\s+" + Pattern.quote(titulo) + ".*")) i++;
      while (i < lineas.size() && !lineas.get(i).startsWith("|")) i++;
      StringBuilder sb = new StringBuilder("<p class=\"doc\">" + escapar(archivo) + "</p><h1>" + escapar(doc)
          + (titulo == null ? "" : " · " + escapar(titulo)) + "</h1><table>");
      boolean cabecera = true;
      for (; i < lineas.size() && lineas.get(i).startsWith("|"); i++) {
        if (lineas.get(i).matches("\\|[\\s:|-]+\\|?")) continue;
        String[] celdas = lineas.get(i).replaceAll("^\\||\\|$", "").split("(?<!\\\\)\\|", -1);
        sb.append("<tr>");
        for (int c = 0; c < celdas.length; c++) {
          if (columnas != null && !columnas.contains(c)) continue;
          sb.append(cabecera ? "<th>" : "<td>").append(enLinea(celdas[c].trim())).append(cabecera ? "</th>" : "</td>");
        }
        sb.append("</tr>");
        cabecera = false;
      }
      return sb.append("</table>").toString();
    }

    static String enLinea(String s) {
      return escapar(s.replace("\\|", "|")).replaceAll("`([^`]+)`", "<code>$1</code>").replaceAll("\\*\\*([^*]+)\\*\\*", "<b>$1</b>")
          .replaceAll("\\[([^\\]]+)\\]\\([^)]*\\)", "$1");
    }

    /** Una imagen del repo, entera y centrada en 1920 × 1080 (se abre como archivo: about:blank no carga file://). */
    static void imagen(String nombre, String archivo) {
      try (BrowserContext ctx = navegador.newContext(opciones().setDeviceScaleFactor(2))) {
        Page p = ctx.newPage();
        p.navigate(RAIZ.resolve(archivo).toUri().toString());
        p.evaluate("() => { document.body.style.cssText = 'margin:0;background:#fff'; const i = document.querySelector('img');"
            + " i.style.cssText = 'width:1920px;height:1080px;object-fit:contain;display:block'; }");
        p.waitForTimeout(300);
        p.screenshot(new Page.ScreenshotOptions().setPath(SALIDA.resolve("capturas/" + nombre + ".png")));
      }
    }

    /** El primer diagrama mermaid del documento, entero y achicado a la página (mermaid se baja de jsDelivr). */
    static void mermaid(String nombre, String archivo) throws IOException {
      String md = Files.readString(RAIZ.resolve(archivo));
      Matcher m = Pattern.compile("```mermaid\\n(.*?)\\n```", Pattern.DOTALL).matcher(md.replace("\r\n", "\n"));
      if (!m.find()) throw new IllegalStateException("No hay diagrama mermaid en " + archivo);
      String html = """
          <!doctype html><html><head><meta charset="utf-8"><style>
          html,body{margin:0;width:1920px;height:1080px;background:#fbfbfc;font-family:Inter,"Segoe UI",sans-serif}
          .doc{position:absolute;left:64px;top:40px;margin:0;color:#59636e;font-size:20px}
          #c{position:absolute;left:64px;top:84px;width:1560px;height:960px;display:flex;align-items:center;justify-content:center}
          #c pre{margin:0;width:100%%;height:100%%;display:flex}
          #c svg{max-width:100%%!important;max-height:100%%!important;width:100%%;height:100%%}
          </style></head><body><p class="doc">%s</p><div id="c"><pre class="mermaid">%s</pre></div>
          <script type="module">
          import mermaid from 'https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.esm.min.mjs';
          mermaid.initialize({startOnLoad: false, theme: 'neutral', fontFamily: 'Inter, Segoe UI, sans-serif'});
          await mermaid.run(); window.__listo = true;
          </script></body></html>
          """.formatted(escapar(archivo), escapar(m.group(1)));
      try (BrowserContext ctx = navegador.newContext(opciones().setDeviceScaleFactor(2))) {
        Page p = ctx.newPage();
        p.setContent(html);
        p.waitForFunction("() => window.__listo === true", null, new Page.WaitForFunctionOptions().setTimeout(60000));
        p.waitForTimeout(500);
        p.screenshot(new Page.ScreenshotOptions().setPath(SALIDA.resolve("capturas/" + nombre + ".png")));
      }
    }

    static List<String> git(String... args) throws IOException {
      List<String> cmd = new ArrayList<>(List.of("git"));
      cmd.addAll(List.of(args));
      Process proc = new ProcessBuilder(cmd).directory(RAIZ.toFile()).redirectErrorStream(true).start();
      try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
        return r.lines().toList();
      }
    }
  }
}
