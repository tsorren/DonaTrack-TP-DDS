package grupo5.cliente.rest;

import grupo5.cliente.puertos.PersonaNueva;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PatchExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.service.annotation.PutExchange;
import tools.jackson.databind.annotation.JsonDeserialize;

/**
 * Lo que el cliente usa de Donaciones (docs/arquitectura/contratos/openapi-donaciones.yaml). Los
 * records copian los campos de cada DTO; el resto del JSON se ignora. La interfaz entera la declara
 * el esqueleto de la conexión de pantallas (SPEC-08): los frentes la usan y no la cambian. Quién
 * puede llamar cada endpoint lo dice su {@code @PreAuthorize}: las llamadas llevan el token de
 * quien tiene la sesión ({@link ClientesHttp}).
 *
 * <p>Los filtros van como {@code MultiValueMap}: solo viajan las claves que se cargan (por ejemplo
 * {@code estado}, {@code categoriaId}, {@code donanteId}, {@code entidadId}, {@code desde}, {@code
 * hasta} y {@code necesidadId} en las donaciones independientes; {@code nombre}, {@code page} y
 * {@code size} en las entidades; {@code entidadId}, {@code tipo} y {@code estado}, repetible, en
 * las necesidades).
 */
interface DonacionesApi {

  /** El tamaño de página más grande que acepta Donaciones (R11-01). */
  int TOPE = 100;

  // --- Donaciones independientes ---------------------------------------------------------------

  /**
   * Las de un donante, de a una página del tamaño más grande que acepta Donaciones ({@link #TOPE}).
   * Desde R11-01 el servicio ya no manda todas cuando no se pide página (manda 20): las pantallas
   * que muestran estas donaciones como lista se paginan en su lote (R11-13, lote {@code
   * p1-donante-listas}); hasta entonces, como mucho las {@link #TOPE} más recientes (DTI-39).
   */
  @GetExchange("/donaciones-independientes?size=" + TOPE)
  List<Donacion> donaciones(@RequestParam UUID donanteId);

  /**
   * Las cifras de las asignadas a una organización (R11-43): cuántas en cada estado, cuántas
   * recibió en el mes en curso y lo mismo por necesidad. Con {@code necesidadId}, solo de esa.
   * Reemplaza leer todas las asignadas para contarlas.
   */
  @GetExchange("/donaciones-independientes/conteos")
  Conteos conteos(@RequestParam UUID entidadId, @RequestParam(required = false) UUID necesidadId);

  /**
   * Una página con filtros ({@code page}, {@code size}); el total viene en {@code X-Total-Count}.
   */
  @GetExchange("/donaciones-independientes")
  ResponseEntity<List<Donacion>> pagina(@RequestParam MultiValueMap<String, String> filtros);

  /** El donante (dueño) o ADMIN. La entidad no puede leer una por id: usa el listado. */
  @GetExchange("/donaciones-independientes/{id}")
  Donacion donacionIndependiente(@PathVariable UUID id);

  /** Solo ADMIN; {@code actor} queda en el historial. */
  @PatchExchange("/donaciones-independientes/{id}/estado")
  Donacion cambiarEstado(
      @PathVariable UUID id, @RequestHeader("X-Actor") String actor, @RequestBody Cambiar cambio);

  // --- Donaciones originales -------------------------------------------------------------------

  /**
   * Solo ADMIN. Siempre de a una página (R11-01): {@code page}, {@code size}, {@code donanteId},
   * {@code desde}, {@code hasta}, {@code q} y {@code orden}; el total, en {@code X-Total-Count}.
   */
  @GetExchange("/api/donaciones")
  ResponseEntity<List<Original>> originales(@RequestParam MultiValueMap<String, String> filtros);

  /** Solo ADMIN: las cifras del inicio del admin, cada una contada en Donaciones (R11-01). */
  @GetExchange("/api/donaciones/resumen")
  Resumen resumen();

  /**
   * Solo ADMIN: los gráficos del inicio del admin (R11-42), los últimos 12 meses por mes y por
   * categoría, contados en Donaciones.
   */
  @GetExchange("/api/donaciones/resumen/evolucion")
  Evolucion evolucion();

  /** La donación original, para saber quién donó: el donante (dueño) o ADMIN. */
  @GetExchange("/api/donaciones/{id}")
  Original donacion(@PathVariable UUID id);

  /** El donante (con REGISTRAR_DONACIONES, sobre sí mismo) o ADMIN. */
  @PostExchange("/api/donaciones")
  Original registrarDonacion(@RequestBody DonacionNueva donacion);

  /** Público. */
  @GetExchange("/api/donaciones/contadores")
  Contadores contadores();

  /**
   * Público; {@code periodo} y {@code limite}, opcionales. Da hasta 50; cuántas hay en el período,
   * en {@code X-Total-Count}.
   */
  @GetExchange("/api/donaciones/destacadas")
  ResponseEntity<List<Destacada>> destacadas(@RequestParam MultiValueMap<String, String> filtros);

  /** La dirección firmada para subir la foto de un bien: el donante o ADMIN. */
  @PostExchange("/api/donaciones/fotos")
  SubidaDeFoto pedirSubidaDeFoto(@RequestBody PedidoDeSubida pedido);

  // --- Categorías ------------------------------------------------------------------------------

  /** Con sesión. */
  @GetExchange("/api/categorias")
  List<Categoria> categorias();

  /** Con sesión. */
  @GetExchange("/api/subcategorias")
  List<Subcategoria> subcategorias();

  // --- Entidades beneficiarias -----------------------------------------------------------------

  /** La entidad (dueña) o ADMIN. */
  @GetExchange("/api/entidades/{id}")
  Entidad entidad(@PathVariable UUID id);

  /** Solo ADMIN; el total viene en la cabecera {@code X-Total-Count}. */
  @GetExchange("/api/entidades")
  ResponseEntity<List<Entidad>> entidades(@RequestParam MultiValueMap<String, String> filtros);

  /** Público, solo las activas; el total viene en la cabecera {@code X-Total-Count}. */
  @GetExchange("/api/entidades/publicas")
  ResponseEntity<List<EntidadPublica>> entidadesPublicas(
      @RequestParam MultiValueMap<String, String> filtros);

  /**
   * Las entidades activas vistas por un donante (R11-12): el donante dueño o ADMIN. Con {@code
   * nombre}, {@code categoriaId}, {@code soloDonadas}, {@code page} y {@code size}; el total viene
   * en {@code X-Total-Count} y cada una dice si ese donante ya le donó.
   */
  @GetExchange("/api/donantes/{id}/entidades")
  ResponseEntity<List<EntidadParaDonante>> entidadesParaDonante(
      @PathVariable UUID id, @RequestParam MultiValueMap<String, String> filtros);

  /** Solo ADMIN. */
  @PostExchange("/api/entidades")
  Entidad registrarEntidad(@RequestBody EntidadNueva entidad);

  // --- Necesidades -----------------------------------------------------------------------------

  /** La entidad (con VER_NECESIDADES, de su {@code entidadId}) o ADMIN. */
  @GetExchange("/api/necesidades")
  List<Necesidad> necesidades(@RequestParam MultiValueMap<String, String> filtros);

  /** Público: las vigentes, sin las vencidas. */
  @GetExchange("/api/necesidades/publicas")
  List<NecesidadPublica> necesidadesPublicas(@RequestParam(required = false) UUID entidadId);

  @GetExchange("/api/necesidades/{id}")
  Necesidad necesidad(@PathVariable UUID id);

  /** Lo pedido, lo asignado y lo recibido de cada período de una recurrente. */
  @GetExchange("/api/necesidades/{id}/periodos")
  List<Periodo> periodos(@PathVariable UUID id);

  /** La entidad, con GESTIONAR_NECESIDADES. */
  @PostExchange("/api/necesidades")
  Necesidad publicarNecesidad(@RequestBody Necesidad necesidad);

  /** Con la {@code version} leída: otra responde 409. */
  @PutExchange("/api/necesidades/{id}")
  Necesidad cambiarNecesidad(@PathVariable UUID id, @RequestBody Necesidad necesidad);

  @DeleteExchange("/api/necesidades/{id}")
  void darDeBajaNecesidad(@PathVariable UUID id);

  // --- Personas, donantes y legales ------------------------------------------------------------

  /**
   * ADMIN o el token técnico. De a una página (R11-01): {@code tipo} (HUMANA o JURIDICA), {@code
   * tipoJuridico}, {@code q}, {@code page}, {@code size} e {@code id}, repetible hasta 100, para
   * leer varias de una vez.
   */
  @GetExchange("/api/personas")
  ResponseEntity<List<Persona>> personas(@RequestParam MultiValueMap<String, String> filtros);

  /** ADMIN o el token técnico. */
  @PostExchange("/api/personas")
  Persona crearPersona(@RequestBody PersonaNueva persona);

  /** La persona (con EDITAR_DATOS_ORGANIZACION, sobre sí misma) o ADMIN. */
  @PutExchange("/api/personas/{id}")
  Persona cambiarPersona(@PathVariable UUID id, @RequestBody PersonaNueva persona);

  /** La persona (donante o entidad), el token técnico o ADMIN. */
  @GetExchange("/api/personas/{id}/legales")
  Legales legales(@PathVariable UUID id);

  @PutExchange("/api/personas/{id}/legales")
  Legales aceptarLegales(@PathVariable UUID id, @RequestBody AceptarLegales aceptar);

  /**
   * La solicitud de entidad que espera la aprobación (R11-41): la propia cuenta, sin rol, o ADMIN.
   * 409 si ya no está pendiente.
   */
  @GetExchange("/api/personas/{id}/solicitud-entidad")
  SolicitudEntidad solicitudEntidad(@PathVariable UUID id);

  @PutExchange("/api/personas/{id}/solicitud-entidad")
  SolicitudEntidad corregirSolicitudEntidad(
      @PathVariable UUID id, @RequestBody SolicitudEntidad solicitud);

  /**
   * Solo ADMIN. De a una página (R11-01), con la búsqueda y los filtros resueltos en Donaciones:
   * {@code q}, {@code tipo}, {@code tipoJuridico}, {@code activo}, {@code categoriaId}, {@code
   * canal}, {@code orden} (nuevos, antiguos o nombre), {@code page} y {@code size}; el total, en
   * {@code X-Total-Count}.
   */
  @GetExchange("/api/donantes")
  ResponseEntity<List<Donante>> donantes(@RequestParam MultiValueMap<String, String> filtros);

  /** El donante (el id es el de su persona) o ADMIN. */
  @GetExchange("/api/donantes/{id}")
  Donante donante(@PathVariable UUID id);

  /** ADMIN o el token técnico. */
  @PostExchange("/api/donantes")
  Donante registrarDonante(@RequestBody DonanteNuevo donante);

  /** El donante, sobre sí mismo, o ADMIN. */
  @PatchExchange("/api/donantes/{id}/preferencias")
  Donante cambiarPreferencias(@PathVariable UUID id, @RequestBody Preferencias preferencias);

  /** Solo ADMIN: el CSV va en la parte {@code archivo}. */
  @PostExchange(value = "/api/donantes/archivos", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
  Archivo importarDonantes(@RequestBody MultiValueMap<String, ?> partes);

  /**
   * Solo ADMIN (R11-20): las importaciones de a una página, con {@code q} (en el nombre del
   * archivo), {@code estado} (repetible), {@code desde}, {@code hasta}, {@code orden} ({@code
   * recientes} o {@code antiguas}), {@code page} y {@code size}; el total, en {@code
   * X-Total-Count}.
   */
  @GetExchange("/api/donantes/archivos")
  ResponseEntity<List<Archivo>> archivos(@RequestParam MultiValueMap<String, String> filtros);

  // --- Actividad de administración (R11-26) ---------------------------------------------------

  /**
   * Solo ADMIN: de a una página, de la más reciente a la más vieja, con {@code autor} y {@code
   * accion} (repetibles), {@code desde}, {@code hasta}, {@code page} y {@code size}; el total, en
   * {@code X-Total-Count}.
   */
  @GetExchange("/api/actividad")
  ResponseEntity<List<Actividad>> actividad(@RequestParam MultiValueMap<String, String> filtros);

  /** Solo ADMIN: anota una acción hecha fuera de Donaciones, a nombre del token. */
  @PostExchange("/api/actividad")
  void anotarActividad(@RequestBody AnotacionActividad anotacion);

  @GetExchange("/api/donantes/archivos/{id}")
  Archivo archivo(@PathVariable UUID id);

  /** De a una página; el total, en {@code X-Total-Count} (y en {@code conError} del avance). */
  @GetExchange("/api/donantes/archivos/{id}/filas-con-error")
  List<FilaConError> filasConError(
      @PathVariable UUID id,
      @RequestParam(required = false) Integer page,
      @RequestParam(required = false) Integer size);

  // --- Asignaciones (solo ADMIN) ---------------------------------------------------------------

  @PostExchange("/api/asignaciones/ejecuciones")
  List<Propuesta> correrAsignacion();

  /** De a una página, la más reciente primero (R11-24): {@code size=1} da la última corrida. */
  @GetExchange("/api/asignaciones/ejecuciones")
  ResponseEntity<List<Ejecucion>> ejecuciones(@RequestParam MultiValueMap<String, String> filtros);

  /**
   * De a una página (R11-24), filtrada en Donaciones: {@code estado}, {@code situacion}, {@code
   * algoritmo}, {@code donacion}, {@code orden}, {@code page} y {@code size}.
   */
  @GetExchange("/api/asignaciones/propuestas")
  ResponseEntity<List<Propuesta>> propuestas(@RequestParam MultiValueMap<String, String> filtros);

  /** Cuántas pendientes hay en cada situación (R11-24), contadas en Donaciones. */
  @GetExchange("/api/asignaciones/propuestas/resumen")
  ResumenPropuestas resumenPropuestas();

  /**
   * Las donaciones que están en alguna propuesta pendiente, de a una página (R11-24): {@code
   * categoriaId}, {@code soloEnConflicto}, {@code page} y {@code size}.
   */
  @GetExchange("/api/asignaciones/donaciones")
  ResponseEntity<List<DonacionEnPropuestas>> donacionesEnPropuestas(
      @RequestParam MultiValueMap<String, String> filtros);

  /** {@code estado}: APROBADA o RECHAZADA. */
  @PutExchange("/api/asignaciones/propuestas/{id}/estado")
  void decidirPropuesta(@PathVariable UUID id, @RequestBody Decision decision);

  // --- Records de las respuestas ---------------------------------------------------------------

  /**
   * Una donación independiente. {@code estadoActual} y {@code estadoNuevo} llegan como "EnDeposito"
   * (ver el mapper). {@code quienDono} trae el nombre visible, o null si el donante lo ocultó.
   */
  record Donacion(
      UUID id,
      String descripcion,
      String estadoActual,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime fechaRegistro,
      List<Cambio> historial,
      List<Item> items,
      int cantidad,
      UUID entidadBeneficiariaId,
      UUID donacionOriginalId,
      UUID necesidadId,
      Boolean cancelacionPedida,
      QuienDono quienDono) {
    public Donacion {
      descripcion = Comun.prolijo(descripcion);
    }
  }

  record Cambio(
      String estadoNuevo,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime timestamp,
      String justificacion,
      String estadoAnterior,
      String actor) {}

  record Item(BienNormalizado bien, Integer cantidad) {}

  record BienNormalizado(Categoria categoria, Bien bien, Subcategoria subcategoria) {}

  record Bien(String descripcion, String fotoUrl, LocalDate fechaVencimiento, String estado) {
    public Bien {
      descripcion = Comun.prolijo(descripcion);
    }
  }

  /** {@code tipo}: HUMANA o JURIDICA; {@code nombreVisible}, null si el donante lo ocultó. */
  record QuienDono(String tipo, String nombreVisible, UUID donanteId) {}

  /** El cuerpo de {@code PATCH .../estado}: {@code estado} con el nombre del enum del contrato. */
  record Cambiar(
      String estado,
      String justificacion,
      UUID necesidadId,
      String urlMapa,
      String patenteCamion,
      Boolean replanificable) {}

  record Categoria(
      UUID id,
      String nombre,
      String unidad,
      Boolean conUso,
      Boolean conVencimiento,
      List<Subcategoria> subcategorias) {}

  record Subcategoria(UUID id, String nombre, Categoria categoria, String unidad) {}

  record Original(
      UUID id,
      Donante donante,
      List<ItemOriginal> items,
      String descripcion,
      // Sin HoraUtc: mezcla la recepción cargada a mano (día de Buenos Aires) con now() en UTC.
      LocalDateTime fecha,
      Direccion deposito,
      String estadoActual,
      List<Cambio> historialEstados) {}

  record ItemOriginal(
      String descripcionBien,
      String fotoUrl,
      LocalDate fechaVencimiento,
      String estadoBien,
      Double pesoUnitario,
      Double volumenUnitario,
      Integer cantidad) {}

  /**
   * {@code idDonante} es el id de su persona (en Donaciones, {@code Donante.id == personaId});
   * {@code fechaAlta}, la de su primer registro como donante.
   */
  record Donante(
      UUID idDonante,
      UUID personaId,
      Persona persona,
      Boolean activo,
      Boolean mostrarNombre,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime fechaAlta) {}

  /**
   * El cuerpo del alta: {@code idDonante} es su persona; {@code descripcion} e ítems, obligatorios.
   */
  record DonacionNueva(
      UUID idDonante,
      String descripcion,
      List<ItemNuevo> items,
      String nombreDeposito,
      Direccion direccion,
      LocalDateTime fecha,
      Boolean mostrarNombre) {}

  /** {@code descripcionBien} y {@code cantidad} (mayor que cero), obligatorios. */
  record ItemNuevo(
      String descripcionBien,
      String fotoUrl,
      LocalDate fechaVencimiento,
      String estadoBien,
      Double pesoUnitario,
      Double volumenUnitario,
      Integer cantidad) {}

  record Contadores(
      Long donantesActivos,
      Long donacionesRealizadas,
      Long beneficiariosActivos,
      OffsetDateTime calculadoEn) {}

  record Destacada(
      UUID id,
      String categoria,
      String subcategoria,
      Integer cantidad,
      String unidad,
      UUID entidadId,
      String entidad,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime fechaEntrega,
      List<String> fotos) {}

  record PedidoDeSubida(String tipoContenido) {}

  record SubidaDeFoto(
      String uploadUrl, String metodo, String tipoContenido, String referencia, Instant expiraEn) {}

  record Entidad(UUID id, Persona juridica, Boolean activo) {}

  record EntidadPublica(UUID id, String razonSocial, String rubro) {}

  record EntidadParaDonante(UUID id, String razonSocial, String rubro, boolean yaLeDono) {}

  record EntidadNueva(UUID juridicaId) {}

  /**
   * Una necesidad: sirve de respuesta y de cuerpo. {@code estado}, {@code periodicidad} y {@code
   * unidad} con el nombre del enum del contrato; {@code version}, la que se leyó, para el 409.
   */
  record Necesidad(
      UUID id,
      String tipo,
      UUID idEntidad,
      UUID idSubcategoria,
      Integer cantidadNecesitada,
      String descripcion,
      Boolean estaSatisfecha,
      LocalDate fechaInicio,
      LocalDate fechaFin,
      String estado,
      Long version,
      LocalDate fechaLimite,
      String periodicidad,
      String unidad,
      UltimoCambio ultimoCambio) {}

  record UltimoCambio(Integer cantidadAnterior, LocalDate fecha) {}

  /**
   * Una necesidad vigente de las rutas públicas. {@code avance}: cuánto llegó, cuánto va en camino
   * y cuánto queda sin asignar, en sus unidades (HG-04, OpenAPI de Donaciones 1.14.0); opcional: el
   * GraphQL no lo da.
   */
  record NecesidadPublica(
      UUID id,
      UUID idEntidad,
      UUID idSubcategoria,
      String descripcion,
      Integer cantidadNecesitada,
      String tipo,
      LocalDate fechaFin,
      AvanceNecesidad avance) {

    /** Sin el avance (el GraphQL público no lo trae). */
    NecesidadPublica(
        UUID id,
        UUID idEntidad,
        UUID idSubcategoria,
        String descripcion,
        Integer cantidadNecesitada,
        String tipo,
        LocalDate fechaFin) {
      this(id, idEntidad, idSubcategoria, descripcion, cantidadNecesitada, tipo, fechaFin, null);
    }
  }

  /**
   * El avance de una necesidad en sus unidades (HG-04): {@code llegaron}, {@code asignadas} (con
   * destino y todavía sin llegar) y {@code sinAsignar} (lo que falta para el objetivo; nulo sin
   * objetivo).
   */
  record AvanceNecesidad(Integer llegaron, Integer asignadas, Integer sinAsignar) {}

  record Periodo(
      UUID id,
      LocalDate inicio,
      LocalDate fin,
      Integer objetivo,
      Integer asignado,
      Integer recibido,
      String resultado) {}

  /**
   * Una persona humana trae {@code nombre} y {@code apellido}; una jurídica, {@code razonSocial},
   * {@code tipoJuridico}, {@code rubro} y sus {@code representantes}.
   */
  record Persona(
      String tipo,
      UUID id,
      String tipoDocumento,
      String documento,
      Direccion direccion,
      List<Medio> mediosDeContacto,
      String nombre,
      String apellido,
      String razonSocial,
      String tipoJuridico,
      String rubro,
      List<Persona> representantes) {}

  record Direccion(
      String calle,
      Integer altura,
      Integer piso,
      String departamento,
      String codigoPostal,
      String localidad,
      String provincia,
      String pais) {}

  /** {@code tipo}: CORREO (con {@code direccionCorreo}), TELEFONO o WHATSAPP (con el número). */
  record Medio(
      String tipo,
      Boolean esPredeterminado,
      String direccionCorreo,
      String caracteristica,
      String codigoArea,
      String numero) {}

  record Legales(
      Integer versionAceptada,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime aceptadaEn,
      Integer versionVigente,
      Boolean vigenteAceptada) {}

  record AceptarLegales(int version) {}

  record SolicitudEntidad(
      String razonSocial,
      String rubro,
      String tipoJuridico,
      DireccionDeLaSolicitud direccion,
      Representante representante,
      String correo) {}

  record DireccionDeLaSolicitud(
      String calle, Integer altura, String codigoPostal, String localidad, String provincia) {}

  record Representante(String nombre, String apellido) {}

  record DonanteNuevo(UUID idPersona) {}

  record Preferencias(boolean mostrarNombre) {}

  /**
   * El avance de un CSV: {@code estado} y los contadores de filas; {@code ultimos}, los últimos
   * donantes procesados, el más reciente primero (hasta 5). {@code nombre} y {@code subidoEn}
   * (R11-20): con qué nombre y cuándo se subió (hora de Argentina); null en las importaciones
   * anteriores a que Donaciones los guardara.
   */
  record Archivo(
      UUID id,
      String path,
      String estado,
      Integer totalFilas,
      Integer procesadas,
      Integer creadas,
      Integer actualizadas,
      Integer conError,
      List<Ultimo> ultimos,
      String nombre,
      LocalDateTime subidoEn) {}

  /** Un donante que leyó el archivo: su nombre visible y {@code NUEVO} o {@code ACTUALIZADO}. */
  record Ultimo(String nombre, String resultado) {}

  /**
   * Las cifras del inicio del admin. {@code donacionesPorEstado}: los 8 estados (EN_DEPOSITO…),
   * cada uno con su cantidad.
   */
  record Resumen(
      Map<String, Long> donacionesPorEstado,
      EntregadasEnElMes entregadasEnElMes,
      PorVencer porVencer,
      CuantosDonantes donantes,
      Long entidadesActivas,
      Long propuestasPendientes,
      OffsetDateTime calculadoEn) {}

  /** {@code mes}: "2026-11". */
  record EntregadasEnElMes(String mes, Long cantidad) {}

  /**
   * Los gráficos del inicio del admin (R11-42). {@code desde} y {@code hasta}: "2025-11" y
   * "2026-10", o null si no hay ninguna donación; {@code otras}: la suma de las categorías que
   * pasan de 8, o null.
   */
  record Evolucion(
      String desde,
      String hasta,
      List<MesEvolucion> meses,
      List<CategoriaEvolucion> categorias,
      OtrasCategorias otras,
      OffsetDateTime calculadoEn) {}

  /** {@code entregadas}: las que pasaron a ENTREGADA en el mes. */
  record MesEvolucion(String mes, Long registradas, Long entregadas) {}

  record CategoriaEvolucion(UUID categoriaId, String nombre, Long registradas, Long entregadas) {}

  record OtrasCategorias(Integer categorias, Long registradas, Long entregadas) {}

  /**
   * Las cifras de una organización (R11-43). {@code porEstado}: los 8 estados, con 0 si no hay;
   * {@code porNecesidad}: solo las necesidades con alguna asignada.
   */
  record Conteos(
      List<PorEstado> porEstado,
      EntregadasEnElMes entregadasEnElMes,
      List<PorNecesidad> porNecesidad) {}

  /** {@code estado}: EN_DEPOSITO, ASIGNACION_REALIZADA… */
  record PorEstado(String estado, Long cantidad) {}

  record PorNecesidad(UUID necesidadId, List<PorEstado> porEstado) {}

  /** {@code proxima}: la de vencimiento más cercano, o null. */
  record PorVencer(Integer dias, Long cantidad, Proxima proxima) {}

  record Proxima(UUID id, String descripcion, LocalDate fechaVencimiento) {}

  record CuantosDonantes(Long total, Long activos) {}

  record FilaConError(Integer linea, String motivo, String codigo) {}

  /**
   * Una propuesta de asignación. Desde R11-24: {@code sugeridaPor} (vacía si se generó antes),
   * {@code situacion} (LIBRE, EN_CONFLICTO o SIN_STOCK; null si no está pendiente) y cuántas otras
   * pendientes cubren la misma necesidad. Quién la decidió y cuándo ({@code decididaPor}, el id de
   * la cuenta o "SISTEMA"; null en las de antes de R11-10) y, desde R11-35, el motivo del descarte.
   */
  record Propuesta(
      UUID id,
      String estado,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime fechaCreacion,
      NecesidadResumen necesidad,
      List<Fragmento> fragmentaciones,
      List<Sugerencia> sugeridaPor,
      String situacion,
      Integer otrasPendientesMismaNecesidad,
      String decididaPor,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime fechaDecision,
      String motivoDescarte) {}

  /** {@code entidadId}, {@code entidadNombre} y {@code unidad}, desde R11-24. */
  record NecesidadResumen(
      UUID id,
      String descripcion,
      Integer cantidadNecesitada,
      String tipo,
      String estado,
      UUID entidadId,
      String entidadNombre,
      String unidad) {}

  /**
   * Lo que pide de una donación. Desde R11-24: lo que queda de ella ({@code disponible}), lo que
   * piden las otras pendientes y cuántas son.
   */
  record Fragmento(
      Donacion donacionIndependiente,
      Integer cantidadNecesaria,
      Integer disponible,
      Integer pedidaEnOtras,
      Integer otrasPropuestas) {}

  /** {@code algoritmo}: COMPATIBILIDAD_SEMANTICA o PRIORIDAD_SUBATENDIDOS. */
  record Sugerencia(
      String algoritmo, Integer puesto, Integer deCuantas, Boolean eligioLasDonaciones) {}

  /** {@code decididasSinFecha}, desde R11-35: las decididas sin fecha guardada. */
  record ResumenPropuestas(
      Long pendientes, Long libres, Long enConflicto, Long sinStock, Long decididasSinFecha) {}

  record DonacionEnPropuestas(
      Donacion donacionIndependiente,
      Integer disponible,
      Integer pedidaEnPendientes,
      Integer propuestasPendientes,
      Boolean alcanza) {}

  record Ejecucion(
      UUID id,
      @JsonDeserialize(using = HoraUtc.class) LocalDateTime fechaEjecucion,
      Integer cantidadPropuestasGeneradas) {}

  record Decision(String estado, String justificacion) {}

  /**
   * Una acción del registro de actividad (R11-26); {@code objetoId} y {@code detalle}, nullable.
   */
  record Actividad(
      UUID id,
      LocalDateTime ocurrioEn,
      String autor,
      String accion,
      String objetoId,
      String detalle) {}

  /** Lo que el sitio anota: una de las cinco acciones del sitio; el autor lo pone Donaciones. */
  record AnotacionActividad(String accion, String objetoId, String detalle) {}
}
