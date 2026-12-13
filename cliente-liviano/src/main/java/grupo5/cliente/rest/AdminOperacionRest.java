package grupo5.cliente.rest;

import grupo5.cliente.puertos.AdminOperacionPuerto;
import grupo5.cliente.puertos.DirectorioDeAdministradores;
import grupo5.cliente.vistas.AdminAsignacionesVista;
import grupo5.cliente.vistas.AdminCamionesVista;
import grupo5.cliente.vistas.AdminCamionesVista.Camion;
import grupo5.cliente.vistas.AdminDonacionesRegistroVista;
import grupo5.cliente.vistas.AdminDonacionesVista;
import grupo5.cliente.vistas.ConsultaAsignaciones;
import grupo5.cliente.vistas.ConsultaDonaciones;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * La operación del admin desde Logística y Donaciones. Logística da de cada camión la patente, las
 * capacidades y el estado (con los deshabilitados, HB-23); de sus rutas ({@code /api/rutas}) y los
 * choferes ({@code /api/choferes}) salen el chofer y la última ruta (tablero de camiones, tanda 2,
 * 2026-12-13), y de la ruta en curso, el viaje: paradas, próxima parada, carga y la posición del
 * camión, del mismo seguimiento que ve quien dona. Un camión disponible con una ruta pendiente que
 * ya tiene entregas está "En depósito" (decisión de la diseñadora, 2026-12-13): su carga, sus
 * paradas y lo asignado salen de esa ruta. No da nombre, kilómetros, motivo ni rendimiento:
 * quedan null y la pantalla no los muestra. Las asignaciones y las donaciones salen de Donaciones
 * (con {@link AdminOperacionAsignaciones} y {@link AdminOperacionDonaciones}).
 */
// @Primary solo para el análisis estático (S9352): la propiedad ya deja un único adaptador activo.
@Component
@Primary
@ConditionalOnProperty(name = "cliente.datos.admin-operacion", havingValue = "rest")
class AdminOperacionRest implements AdminOperacionPuerto {

  /** Las paradas ya hechas: entregada, no recibida o cancelada. */
  private static final Set<String> HECHAS = Set.of("ENTREGADA", "NO_RECIBIDA", "CANCELADA");

  private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", Comun.ES_AR);
  private static final int FURGON = 1500;
  private static final int MEDIANO = 3000;

  private final LogisticaApi logistica;
  private final DonacionesApi donaciones;
  private final Clock reloj;
  private final AdminOperacionRegistro registro;
  private final DirectorioDeAdministradores cuentas;

  /** {@code cuentas} da el nombre de quien hizo cada cambio del historial (R11-10). */
  @Autowired
  AdminOperacionRest(
      LogisticaApi logistica,
      DonacionesApi donaciones,
      Clock reloj,
      ObjectProvider<DirectorioDeAdministradores> cuentas) {
    this(logistica, donaciones, reloj, RestClient.create(), cuentas.getIfAvailable());
  }

  AdminOperacionRest(LogisticaApi logistica, DonacionesApi donaciones, Clock reloj) {
    this(logistica, donaciones, reloj, RestClient.create(), null);
  }

  /** {@code subidas} sube las fotos a la dirección firmada (los tests le pasan uno simulado). */
  AdminOperacionRest(
      LogisticaApi logistica, DonacionesApi donaciones, Clock reloj, RestClient subidas) {
    this(logistica, donaciones, reloj, subidas, null);
  }

  AdminOperacionRest(
      LogisticaApi logistica,
      DonacionesApi donaciones,
      Clock reloj,
      RestClient subidas,
      DirectorioDeAdministradores cuentas) {
    this.logistica = logistica;
    this.donaciones = donaciones;
    this.reloj = reloj;
    this.registro = new AdminOperacionRegistro(donaciones, subidas);
    this.cuentas = cuentas;
  }

  @Override
  public AdminDonacionesRegistroVista registro(String buscar, String donante) {
    return registro.registro(buscar, donante);
  }

  @Override
  public void registrarDonacion(DonacionNueva donacion) {
    registro.registrar(donacion);
  }

  @Override
  public AdminCamionesVista camiones(String accion) {
    ZonedDateTime ahora = ZonedDateTime.now(reloj).withZoneSameInstant(Comun.ARGENTINA);
    List<LogisticaApi.Ruta> rutas = leer(logistica::rutas);
    Map<UUID, LogisticaApi.Chofer> choferes =
        leer(logistica::choferes).stream()
            .filter(ch -> ch.id() != null)
            .collect(Collectors.toMap(LogisticaApi.Chofer::id, ch -> ch, (a, b) -> a));
    return new AdminCamionesVista(
        logistica.camiones(true).stream()
            .map(c -> conRutas(camion(c), c, rutas, choferes, ahora))
            .toList(),
        "Al " + Comun.DIA_Y_ANIO.format(ahora) + ", " + HORA.format(ahora) + ".",
        null,
        null);
  }

  @Override
  public String agregarCamion(String patente, float capacidadKg, float volumen, float altura) {
    return logistica
        .agregarCamion(new LogisticaApi.CamionNuevo(patente, volumen, altura, capacidadKg))
        .id()
        .toString();
  }

  @Override
  public String cambiarCamion(String camion, boolean habilitado, String motivo) {
    return logistica
        .cambiarEstadoDeCamion(
            UUID.fromString(camion),
            new LogisticaApi.CambioDeCamion(
                habilitado ? "DISPONIBLE" : "DESHABILITADO",
                motivo == null || motivo.isBlank() ? null : motivo.trim()))
        .patente();
  }

  @Override
  public boolean donacionesPorQuien() {
    return false;
  }

  @Override
  public boolean decididasPorQuien() {
    return false;
  }

  @Override
  public AdminDonacionesVista donaciones(ConsultaDonaciones consulta, String accion) {
    return new AdminOperacionDonaciones(
            donaciones, LocalDateTime.now(reloj.withZone(Comun.ARGENTINA)))
        .vista(consulta);
  }

  @Override
  public AdminDonacionesVista.Donacion donacion(String clave, String accion) {
    return new AdminOperacionDonaciones(
            donaciones,
            LocalDateTime.now(reloj.withZone(Comun.ARGENTINA)),
            AutoresDelHistorial.con(cuentas))
        .detalle(clave);
  }

  @Override
  public void marcarVencida(String donacion, String actor, String motivo) {
    donaciones.cambiarEstado(
        UUID.fromString(donacion),
        actor,
        new DonacionesApi.Cambiar(
            "VENCIDA",
            motivo == null || motivo.isBlank() ? null : motivo.trim(),
            null,
            null,
            null,
            null));
  }

  @Override
  public AdminAsignacionesVista asignaciones(ConsultaAsignaciones consulta, String accion) {
    return asignaciones().vista(consulta);
  }

  @Override
  public int correrAsignacion() {
    return donaciones.correrAsignacion().size();
  }

  @Override
  public int decidirPropuesta(String propuesta, boolean aprobar, String motivo) {
    return asignaciones().decidir(UUID.fromString(propuesta), aprobar, motivo);
  }

  private AdminOperacionAsignaciones asignaciones() {
    return new AdminOperacionAsignaciones(
        donaciones, LocalDateTime.now(reloj.withZone(Comun.ARGENTINA)), cuentas);
  }

  private static Camion camion(LogisticaApi.Camion c) {
    int kg = c.capacidadKG() == null ? 0 : Math.round(c.capacidadKG());
    String estado =
        switch (c.estado() == null ? "" : c.estado()) {
          case "EN_RUTA" -> "ruta";
          case "DESHABILITADO" -> "deshabilitado";
          default -> "disponible";
        };
    return new Camion(
        c.id().toString(),
        c.patente(),
        null,
        kg <= FURGON ? "furgon" : "camion",
        cifra(kg) + " kg · " + cifra(c.capacidadVolumen()) + " m³",
        kg,
        tamano(kg),
        estado,
        "ruta".equals(estado) ? "En ruta" : "En el depósito",
        null,
        null,
        null,
        null,
        null,
        false);
  }

  /**
   * Rutas y choferes son un agregado: si Logística no los da (caída, permisos), la flota se muestra
   * igual, sin chofer ni última ruta.
   */
  private static <T> List<T> leer(Supplier<List<T>> pedido) {
    try {
      return Objects.requireNonNullElse(pedido.get(), List.of());
    } catch (RestClientException e) {
      return List.of();
    }
  }

  /**
   * El chofer de la ruta en curso, de la pendiente con entregas o, sin ellas, de la última
   * completada; y "14 de octubre · 5 paradas" de esa última, para el camión que no está en ruta. El
   * disponible con una ruta pendiente que ya tiene entregas pasa a "En depósito", con esa ruta como
   * viaje (la más próxima, si hay varias).
   */
  private Camion conRutas(
      Camion camion,
      LogisticaApi.Camion c,
      List<LogisticaApi.Ruta> rutas,
      Map<UUID, LogisticaApi.Chofer> choferes,
      ZonedDateTime ahora) {
    List<LogisticaApi.Ruta> suyas =
        rutas.stream()
            .filter(r -> c.id().equals(r.camionId()) && r.fecha() != null)
            .sorted(Comparator.comparing(LogisticaApi.Ruta::fecha).reversed())
            .toList();
    Optional<LogisticaApi.Ruta> enCurso =
        suyas.stream().filter(r -> "EN_TRASLADO".equals(r.estado())).findFirst();
    Optional<LogisticaApi.Ruta> ultima =
        suyas.stream().filter(r -> "COMPLETADA".equals(r.estado())).findFirst();
    Optional<LogisticaApi.Ruta> pendiente =
        "disponible".equals(camion.estado())
            ? suyas.stream()
                .filter(r -> "PENDIENTE".equals(r.estado()))
                .filter(r -> r.entregaIds() != null && !r.entregaIds().isEmpty())
                .min(Comparator.comparing(LogisticaApi.Ruta::fecha))
            : Optional.empty();
    AdminCamionesVista.Chofer chofer =
        enCurso
            .or(() -> pendiente)
            .or(() -> ultima)
            .map(LogisticaApi.Ruta::choferId)
            .map(choferes::get)
            .map(AdminOperacionRest::chofer)
            .orElse(null);
    String ultimaTexto =
        "ruta".equals(camion.estado())
            ? null
            : ultima.map(r -> Comun.DIA.format(r.fecha()) + " · " + paradas(r)).orElse(null);
    return new Camion(
        camion.clave(),
        camion.patente(),
        camion.nombre(),
        camion.forma(),
        camion.capacidad(),
        camion.kg(),
        camion.tamano(),
        pendiente.isPresent() ? "deposito" : camion.estado(),
        pendiente.isPresent() ? "En el depósito, con carga asignada" : camion.ahora(),
        camion.motivo(),
        ultimaTexto,
        chofer,
        enCurso
            .map(r -> viaje(c, r, ahora))
            .or(() -> pendiente.map(r -> deposito(c, r)))
            .orElse(null),
        camion.rendimiento(),
        camion.nuevo());
  }

  /**
   * El viaje de la ruta en curso, con lo mismo que ve quien dona en Seguimiento: las entregas de la
   * ruta en su orden de visita ({@code /api/rutas/{id}/entregas}: destino, estado, peso y volumen)
   * y la última posición del camión, del seguimiento de una de ellas. Logística no da los
   * kilómetros, la dirección donde está el camión, los bultos ni las categorías: quedan null o
   * vacíos y la pantalla no los muestra. Las etapas: en ruta hasta la primera parada hecha,
   * entregando mientras queden, de vuelta con todas hechas. La carga, lo que falta entregar sobre
   * la capacidad. Si Logística no da la ruta, el camión se muestra en ruta sin viaje; sin posición,
   * sin el punto.
   */
  private AdminCamionesVista.Viaje viaje(
      LogisticaApi.Camion c, LogisticaApi.Ruta ruta, ZonedDateTime ahora) {
    LogisticaApi.RutaConEntregas conEntregas;
    try {
      conEntregas = logistica.rutaConEntregas(ruta.id());
    } catch (RestClientException e) {
      return null;
    }
    List<LogisticaApi.Entrega> entregas =
        conEntregas == null || conEntregas.entregas() == null
            ? List.of()
            : conEntregas.entregas().stream().filter(Objects::nonNull).toList();
    if (entregas.isEmpty()) {
      return null;
    }
    List<LogisticaApi.Entrega> faltan =
        entregas.stream().filter(e -> !HECHAS.contains(e.estadoActual())).toList();
    int hechas = entregas.size() - faltan.size();
    LogisticaApi.Destino proxima = faltan.isEmpty() ? null : faltan.getFirst().destino();
    LogisticaApi.Posicion posicion = posicion(entregas);
    double kg = kilos(faltan);
    double m3 = faltan.stream().mapToDouble(e -> nada(e.volumenTotalM3())).sum();
    double capacidadKg = nada(c.capacidadKG());
    return new AdminCamionesVista.Viaje(
        hechas == 0 ? 2 : hechas < entregas.size() ? 3 : 4,
        null,
        null,
        salio(conEntregas.horaInicioReal(), ahora),
        null,
        proxima == null ? "el depósito" : direccion(proxima),
        entregas.size(),
        hechas,
        posicion == null ? null : posicion.latitud(),
        posicion == null ? null : posicion.longitud(),
        proxima == null ? null : proxima.latitud(),
        proxima == null ? null : proxima.longitud(),
        capacidadKg > 0 ? (int) Math.min(100, Math.round(kg * 100 / capacidadKg)) : null,
        cifra(kg) + " de " + cifra(capacidadKg) + " kg",
        cifra(m3) + " de " + cifra(c.capacidadVolumen()) + " m³",
        null,
        List.of(),
        salida(conEntregas.horaInicioReal(), ahora),
        null,
        cifra(kg) + " kg",
        asignadas(faltan));
  }

  /**
   * La ruta pendiente del camión "En depósito": sus entregas en orden de visita, lo que suman sobre
   * la capacidad y el día programado ({@code fecha}; Logística no da la hora de salida ni la de
   * llegada). Si no se pueden leer las entregas, solo las paradas y el día.
   */
  private AdminCamionesVista.Viaje deposito(LogisticaApi.Camion c, LogisticaApi.Ruta ruta) {
    List<LogisticaApi.Entrega> entregas;
    try {
      LogisticaApi.RutaConEntregas conEntregas = logistica.rutaConEntregas(ruta.id());
      entregas =
          conEntregas == null || conEntregas.entregas() == null
              ? List.of()
              : conEntregas.entregas().stream().filter(Objects::nonNull).toList();
    } catch (RestClientException e) {
      entregas = List.of();
    }
    boolean conCarga = !entregas.isEmpty();
    double kg = kilos(entregas);
    double m3 = entregas.stream().mapToDouble(e -> nada(e.volumenTotalM3())).sum();
    double capacidadKg = nada(c.capacidadKG());
    LogisticaApi.Destino primera = conCarga ? entregas.getFirst().destino() : null;
    return new AdminCamionesVista.Viaje(
        0,
        null,
        null,
        null,
        null,
        primera == null ? null : direccion(primera),
        conCarga ? entregas.size() : ruta.entregaIds().size(),
        0,
        null,
        null,
        null,
        null,
        conCarga && capacidadKg > 0
            ? (int) Math.min(100, Math.round(kg * 100 / capacidadKg))
            : null,
        conCarga ? cifra(kg) + " de " + cifra(capacidadKg) + " kg" : null,
        conCarga ? cifra(m3) + " de " + cifra(c.capacidadVolumen()) + " m³" : null,
        null,
        List.of(),
        Comun.DIA.format(ruta.fecha()),
        null,
        conCarga ? cifra(kg) + " kg" : null,
        asignadas(entregas));
  }

  private static double kilos(List<LogisticaApi.Entrega> entregas) {
    return entregas.stream().mapToDouble(e -> nada(e.pesoTotalKG())).sum();
  }

  /**
   * Una línea por entrega: "Av. Ejemplo 2300, Quilmes · 1.200 kg". Logística no da qué lleva ni a
   * qué organización va: el destino y el peso, lo que haya ("Una entrega" sin ninguno).
   */
  private static List<String> asignadas(List<LogisticaApi.Entrega> entregas) {
    return entregas.stream()
        .map(
            e -> {
              String destino = lugar(e.destino());
              String kg = nada(e.pesoTotalKG()) > 0 ? cifra(e.pesoTotalKG()) + " kg" : "";
              if (destino.isEmpty() || kg.isEmpty()) {
                return destino.isEmpty() && kg.isEmpty() ? "Una entrega" : destino + kg;
              }
              return destino + " · " + kg;
            })
        .toList();
  }

  /** "hoy, 14:30" o "14 de octubre, 14:30": la salida real; null si Logística no la da. */
  private static String salida(LocalDateTime inicioUtc, ZonedDateTime ahora) {
    if (inicioUtc == null) {
      return null;
    }
    ZonedDateTime inicio = inicioUtc.atZone(ZoneOffset.UTC).withZoneSameInstant(Comun.ARGENTINA);
    String dia =
        inicio.toLocalDate().equals(ahora.toLocalDate()) ? "Hoy" : Comun.DIA.format(inicio);
    return dia + ", " + HORA.format(inicio);
  }

  /** La última posición del camión, del seguimiento de la primera entrega con donación. */
  private LogisticaApi.Posicion posicion(List<LogisticaApi.Entrega> entregas) {
    return entregas.stream()
        .map(LogisticaApi.Entrega::idDonacion)
        .filter(Objects::nonNull)
        .findFirst()
        .map(
            donacion -> {
              try {
                LogisticaApi.Seguimiento s = logistica.seguimiento(donacion);
                return s == null ? null : s.posicionCamion();
              } catch (RestClientException e) {
                return null;
              }
            })
        .filter(p -> p.latitud() != null && p.longitud() != null)
        .orElse(null);
  }

  /** "Salió del depósito hoy a las 14:30" o "el 14 de octubre a las 14:30". */
  private static String salio(LocalDateTime inicioUtc, ZonedDateTime ahora) {
    if (inicioUtc == null) {
      return "Salió del depósito";
    }
    ZonedDateTime inicio = inicioUtc.atZone(ZoneOffset.UTC).withZoneSameInstant(Comun.ARGENTINA);
    String dia =
        inicio.toLocalDate().equals(ahora.toLocalDate()) ? "hoy" : "el " + Comun.DIA.format(inicio);
    return "Salió del depósito " + dia + " a las " + HORA.format(inicio);
  }

  /** "Av. Ejemplo 2300, Quilmes": calle, altura y localidad, lo que haya. */
  private static String direccion(LogisticaApi.Destino d) {
    String texto = lugar(d);
    return texto.isEmpty() ? "su próxima parada" : texto;
  }

  /** Calle, altura y localidad, lo que haya; vacío si no hay nada. */
  private static String lugar(LogisticaApi.Destino d) {
    if (d == null) {
      return "";
    }
    String calle =
        (Objects.toString(d.calle(), "") + " " + Objects.toString(d.altura(), "")).strip();
    String localidad = Objects.toString(d.localidad(), "").strip();
    return calle.isEmpty() || localidad.isEmpty() ? calle + localidad : calle + ", " + localidad;
  }

  private static double nada(Number n) {
    return n == null ? 0 : n.doubleValue();
  }

  private static String paradas(LogisticaApi.Ruta r) {
    int n = r.entregaIds() == null ? 0 : r.entregaIds().size();
    return n == 1 ? "1 parada" : n + " paradas";
  }

  /** Logística no da el correo del chofer: queda null y la pantalla no ofrece "Escribir". */
  private static AdminCamionesVista.Chofer chofer(LogisticaApi.Chofer ch) {
    String nombre =
        (Objects.toString(ch.nombre(), "") + " " + Objects.toString(ch.apellido(), "")).strip();
    String iniciales =
        Arrays.stream(nombre.split(" "))
            .filter(s -> !s.isEmpty())
            .limit(2)
            .map(s -> s.substring(0, 1).toUpperCase(Comun.ES_AR))
            .collect(Collectors.joining());
    String tel =
        ch.telefonoContacto() == null || ch.telefonoContacto().isBlank()
            ? null
            : ch.telefonoContacto().strip();
    return new AdminCamionesVista.Chofer(
        nombre, iniciales, tel == null ? null : tel.replaceAll("[^+0-9]", ""), tel, null);
  }

  /** Los tamaños del filtro de capacidad: hasta 1.500 kg, hasta 3.000 y más. */
  private static String tamano(int kg) {
    if (kg <= FURGON) {
      return "chico";
    }
    return kg <= MEDIANO ? "mediano" : "grande";
  }

  /** "3.500", "12,5": la cifra como se escribe en la Argentina. */
  private static String cifra(Number valor) {
    DecimalFormat formato =
        new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(Comun.ES_AR));
    return formato.format(valor == null ? 0 : valor);
  }
}
