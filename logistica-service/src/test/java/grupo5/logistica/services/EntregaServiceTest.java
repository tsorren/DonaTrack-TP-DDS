package grupo5.logistica.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import grupo5.common.exceptions.BusinessStateException;
import grupo5.common.exceptions.ErrorCatalog;
import grupo5.common.exceptions.RecursoNoEncontradoException;
import grupo5.common.exceptions.ValidationException;
import grupo5.logistica.dto.entregas.AdjuntarFotoRecepcionRequestDTO;
import grupo5.logistica.dto.entregas.CambioEstadoEntregaRequestDTO;
import grupo5.logistica.dto.entregas.ConsultaSeguimiento;
import grupo5.logistica.dto.entregas.CrearEntregaRequestDTO;
import grupo5.logistica.dto.entregas.DestinoSeguimientoDTO;
import grupo5.logistica.dto.entregas.EntregaMapaPublicoResponseDTO;
import grupo5.logistica.dto.entregas.EntregaResponseDTO;
import grupo5.logistica.dto.entregas.EntregasDelMapaPublico;
import grupo5.logistica.dto.entregas.PosicionCamionDTO;
import grupo5.logistica.dto.entregas.ReporteRecepcionDTO;
import grupo5.logistica.dto.entregas.SeguimientoEntregaResponseDTO;
import grupo5.logistica.dto.entregas.SeguimientosDeEntregas;
import grupo5.logistica.dto.rutas.DireccionDTO;
import grupo5.logistica.models.entities.camiones.Camion;
import grupo5.logistica.models.entities.camiones.PosicionCamion;
import grupo5.logistica.models.entities.entregas.Entrega;
import grupo5.logistica.models.entities.entregas.EstadoEntrega;
import grupo5.logistica.models.entities.entregas.MotivoReporte;
import grupo5.logistica.models.entities.entregas.eventos.EntregaCancelada;
import grupo5.logistica.models.entities.entregas.eventos.EntregaConfirmada;
import grupo5.logistica.models.entities.entregas.eventos.EntregaEnPuerta;
import grupo5.logistica.models.entities.entregas.eventos.EntregaFallida;
import grupo5.logistica.models.entities.rutas.EstadoRuta;
import grupo5.logistica.models.entities.rutas.Ruta;
import grupo5.logistica.models.entities.rutas.direccion.CoordenadasGeograficas;
import grupo5.logistica.models.entities.rutas.direccion.Direccion;
import grupo5.logistica.models.entities.rutas.direccion.Localidad;
import grupo5.logistica.models.entities.rutas.direccion.Pais;
import grupo5.logistica.models.entities.rutas.direccion.Provincia;
import grupo5.logistica.models.repositories.CriterioSeguimiento;
import grupo5.logistica.models.repositories.ICamionRepository;
import grupo5.logistica.models.repositories.IEntregasRepository;
import grupo5.logistica.models.repositories.IRutasRepository;
import grupo5.logistica.models.repositories.TramoDeEntregas;
import grupo5.logistica.services.impl.EntregasService;
import grupo5.logistica.services.mappers.DireccionMapper;
import grupo5.logistica.services.mappers.EntregaMapper;
import grupo5.logistica.testutils.EntregaMother;
import grupo5.logistica.testutils.RutaMother;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class EntregaServiceTest {

  private static final String QUIEN_RECIBIO = "Persona Sintetica";

  private IEntregasRepository entregasRepository;
  private EntregaMapper entregaMapper;
  private ComunicadorEventosLogistica comunicadorEventos;
  private EntregasService entregasService;
  private IRutasRepository rutasRepository;
  private ICamionRepository camionRepository;

  @BeforeEach
  void setUp() {
    entregasRepository = mock(IEntregasRepository.class);
    rutasRepository = mock(IRutasRepository.class);
    camionRepository = mock(ICamionRepository.class);
    entregaMapper = new EntregaMapper(new DireccionMapper());
    comunicadorEventos = mock(ComunicadorEventosLogistica.class);

    entregasService =
        new EntregasService(
            entregasRepository,
            rutasRepository,
            camionRepository,
            entregaMapper,
            comunicadorEventos);
  }

  // ===================== dueño (pertenencia) =====================

  @Test
  void beneficiariaDe_cuandoExiste_deberiaDevolverLaBeneficiariaDeLaEntrega() {
    Entrega entrega = EntregaMother.pendiente();
    when(entregasRepository.findById(entrega.getId())).thenReturn(Optional.of(entrega));

    assertEquals(
        Optional.of(entrega.getIdBeneficiaria()), entregasService.beneficiariaDe(entrega.getId()));
  }

  @Test
  void beneficiariaDe_cuandoNoExiste_deberiaDevolverVacio() {
    UUID id = UUID.randomUUID();
    when(entregasRepository.findById(id)).thenReturn(Optional.empty());

    assertTrue(entregasService.beneficiariaDe(id).isEmpty());
  }

  @Test
  void donanteDeDonacion_cuandoSeConoceElDonante_deberiaDevolverlo() {
    UUID donante = UUID.randomUUID();
    Entrega entrega = EntregaMother.pendiente();
    entrega.registrarDonante(donante);
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));

    assertEquals(Optional.of(donante), entregasService.donanteDeDonacion(entrega.getIdDonacion()));
  }

  @Test
  void donanteDeDonacion_cuandoLaEntregaNoTieneDonante_deberiaDevolverVacio() {
    Entrega entrega = EntregaMother.pendiente();
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));

    assertTrue(entregasService.donanteDeDonacion(entrega.getIdDonacion()).isEmpty());
  }

  @Test
  void donanteDeDonacion_cuandoNoHayEntrega_deberiaDevolverVacio() {
    UUID idDonacion = UUID.randomUUID();
    when(entregasRepository.findByIdDonacion(idDonacion)).thenReturn(Optional.empty());

    assertTrue(entregasService.donanteDeDonacion(idDonacion).isEmpty());
  }

  // ===================== crear() =====================

  @Test
  void crear_deberiaGuardarYDevolverDTO_cuandoDatosValidos() {
    DireccionDTO destino =
        new DireccionDTO("Calle Falsa", 123, 4, "B", "C1000", "CABA", "Buenos Aires", "Argentina");
    CrearEntregaRequestDTO request =
        new CrearEntregaRequestDTO(UUID.randomUUID(), UUID.randomUUID(), destino, 10f, 2f);

    when(entregasRepository.save(any(Entrega.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    EntregaResponseDTO resultado = entregasService.crear(request);

    verify(entregasRepository).save(any(Entrega.class));
    assertNotNull(resultado);
    assertEquals(request.idDonacion(), resultado.idDonacion());
    assertEquals(request.idBeneficiaria(), resultado.idBeneficiaria());
    assertEquals(EstadoEntrega.PENDIENTE, resultado.estadoActual());
  }

  @Test
  void crear_deberiaUsarGeocodificadorCuandoNoVienenCoordenadas() {
    IGeocodificadorDestino geocodificador = mock(IGeocodificadorDestino.class);
    when(geocodificador.geocodificar(any()))
        .thenReturn(Optional.of(new CoordenadasGeograficas(-34.6037, -58.3816)));

    EntregasService serviceConGeo =
        new EntregasService(
            entregasRepository,
            rutasRepository,
            camionRepository,
            entregaMapper,
            comunicadorEventos,
            null,
            geocodificador);

    DireccionDTO destino =
        new DireccionDTO(
            "Calle Falsa", 123, null, null, "C1000", "CABA", "Buenos Aires", "Argentina");
    CrearEntregaRequestDTO request =
        new CrearEntregaRequestDTO(UUID.randomUUID(), UUID.randomUUID(), destino, 10f, 2f);

    when(entregasRepository.save(any(Entrega.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    EntregaResponseDTO resultado = serviceConGeo.crear(request);

    assertEquals(-34.6037, resultado.destino().latitud());
    assertEquals(-58.3816, resultado.destino().longitud());
  }

  @Test
  void crear_deberiaLanzarExcepcion_cuandoMapperDevuelveNull() {
    assertThrows(ValidationException.class, () -> entregasService.crear(null));
    verify(entregasRepository, never()).save(any());
  }

  @Test
  void crear_deberiaLanzarConflicto_cuandoYaExisteEntregaParaLaDonacion() {
    DireccionDTO destino =
        new DireccionDTO("Calle Falsa", 123, 4, "B", "C1000", "CABA", "Buenos Aires", "Argentina");
    CrearEntregaRequestDTO request =
        new CrearEntregaRequestDTO(UUID.randomUUID(), UUID.randomUUID(), destino, 10f, 2f);

    when(entregasRepository.existsByIdDonacion(request.idDonacion())).thenReturn(true);

    BusinessStateException ex =
        assertThrows(BusinessStateException.class, () -> entregasService.crear(request));
    assertEquals(ErrorCatalog.ENTREGA_DONACION_DUPLICADA, ex.getError());
    verify(entregasRepository, never()).save(any());
  }

  // ===================== listar() =====================

  @Test
  void listar_deberiaRetornarListaDeEntregas() {
    Entrega entrega = EntregaMother.pendiente();

    when(entregasRepository.findAll()).thenReturn(List.of(entrega));

    List<EntregaResponseDTO> resultado = entregasService.listar();

    assertEquals(1, resultado.size());
    assertEquals(entrega.getId(), resultado.getFirst().id());
    assertEquals(entrega.getIdDonacion(), resultado.getFirst().idDonacion());
  }

  @Test
  void listar_deberiaRetornarListaVacia_cuandoNoHayEntregas() {
    when(entregasRepository.findAll()).thenReturn(List.of());

    List<EntregaResponseDTO> resultado = entregasService.listar();

    assertTrue(resultado.isEmpty());
  }

  // ===================== listarMapaPublico() (RF-02, R11-19) =====================

  /** 12 de noviembre de 2026, 10:30 en Argentina. */
  private static final Clock HOY_EN_ARGENTINA =
      Clock.fixed(Instant.parse("2026-11-12T13:30:00Z"), ZoneOffset.UTC);

  private EntregasService conReloj(Clock reloj) {
    return new EntregasService(
        entregasRepository,
        rutasRepository,
        camionRepository,
        entregaMapper,
        comunicadorEventos,
        null,
        null,
        reloj);
  }

  @Test
  void listarMapaPublico_deberiaPedirElPeriodoYElTopeALaBaseYDevolverElTotalSinElTope() {
    Localidad caba = new Localidad("CABA", new Provincia("Buenos Aires", new Pais("Argentina")));
    Direccion dirConCoords =
        new Direccion(
            "Av. Medrano",
            951,
            2,
            "A",
            "C1179",
            caba,
            new CoordenadasGeograficas(-34.5986, -58.4201));
    Entrega entregada =
        new Entrega(UUID.randomUUID(), UUID.randomUUID(), dirConCoords, 15.0f, 1.5f);
    entregada.asignarRuta(UUID.randomUUID());
    entregada.iniciarRuta("Chofer");
    entregada.confirmarEntrega("Comedor", "https://storage.donatrack.org/foto1.jpg");
    Instant desde = Instant.parse("2026-11-01T03:00:00Z");
    Instant hasta = Instant.parse("2026-11-11T03:00:00Z");
    when(entregasRepository.findEntregadasParaMapa(desde, hasta, 5)).thenReturn(List.of(entregada));
    when(entregasRepository.contarEntregadasParaMapa(desde, hasta)).thenReturn(340L);

    EntregasDelMapaPublico resultado =
        entregasService.listarMapaPublico(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10), 5);

    assertEquals(340L, resultado.total());
    assertEquals(1, resultado.entregas().size());
    EntregaMapaPublicoResponseDTO item = resultado.entregas().getFirst();
    assertEquals(entregada.getId(), item.idEntrega());
    assertEquals(-34.5986, item.latitud());
    assertEquals(-58.4201, item.longitud());
    assertEquals("CABA", item.localidad());
    assertEquals("Buenos Aires", item.provincia());
    assertEquals("Argentina", item.pais());
    assertNotNull(item.fechaEntrega());
    assertEquals(15.0f, item.pesoTotalKG());
    assertEquals(1.5f, item.volumenTotalM3());
    verify(entregasRepository, never()).findByEstado(any());
  }

  @Test
  void listarMapaPublico_sinParametros_deberiaPedirLosUltimos30DiasEnHoraDeArgentinaHasta200() {
    EntregasService servicio = conReloj(HOY_EN_ARGENTINA);
    Instant desde = Instant.parse("2026-10-13T03:00:00Z");
    Instant hasta = Instant.parse("2026-11-13T03:00:00Z");
    when(entregasRepository.findEntregadasParaMapa(desde, hasta, 200)).thenReturn(List.of());
    when(entregasRepository.contarEntregadasParaMapa(desde, hasta)).thenReturn(0L);

    EntregasDelMapaPublico resultado = servicio.listarMapaPublico(null, null, null);

    assertTrue(resultado.entregas().isEmpty());
    assertEquals(0L, resultado.total());
    verify(entregasRepository).findEntregadasParaMapa(desde, hasta, 200);
  }

  @Test
  void listarMapaPublico_soloConHasta_deberiaEmpezar30DiasAntes() {
    Instant desde = Instant.parse("2026-09-01T03:00:00Z");
    Instant hasta = Instant.parse("2026-10-02T03:00:00Z");
    when(entregasRepository.findEntregadasParaMapa(desde, hasta, 200)).thenReturn(List.of());

    entregasService.listarMapaPublico(null, LocalDate.of(2026, 10, 1), null);

    verify(entregasRepository).findEntregadasParaMapa(desde, hasta, 200);
    verify(entregasRepository).contarEntregadasParaMapa(desde, hasta);
  }

  @Test
  void listarMapaPublico_conHastaAnteriorADesde_deberiaRechazarConArgumentoInvalido() {
    LocalDate desde = LocalDate.of(2026, 11, 10);
    LocalDate hasta = LocalDate.of(2026, 11, 1);

    ValidationException error =
        assertThrows(
            ValidationException.class, () -> entregasService.listarMapaPublico(desde, hasta, 10));

    assertEquals(ErrorCatalog.ARGUMENTO_INVALIDO.getCode(), error.getErrorCode());
    verifyNoInteractions(entregasRepository);
  }

  @Test
  void listarMapaPublico_conLimiteFueraDe1A500_deberiaRechazarConArgumentoInvalido() {
    assertThrows(ValidationException.class, () -> entregasService.listarMapaPublico(null, null, 0));
    assertThrows(
        ValidationException.class, () -> entregasService.listarMapaPublico(null, null, 501));
    verifyNoInteractions(entregasRepository);
  }

  @Test
  void listarMapaPublico_conLimite500_deberiaAceptarlo() {
    when(entregasRepository.findEntregadasParaMapa(any(), any(), eq(500))).thenReturn(List.of());

    entregasService.listarMapaPublico(null, null, 500);

    verify(entregasRepository).findEntregadasParaMapa(any(), any(), eq(500));
  }

  // ===================== obtenerPorId() =====================

  @Test
  void obtenerPorId_deberiaRetornarEntrega_cuandoExiste() {
    Entrega entrega = EntregaMother.pendiente();
    UUID id = entrega.getId();

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));

    EntregaResponseDTO resultado = entregasService.obtenerPorId(id);

    assertEquals(id, resultado.id());
    assertEquals(entrega.getIdDonacion(), resultado.idDonacion());
  }

  @Test
  void obtenerPorId_deberiaLanzarExcepcion_cuandoNoExiste() {
    UUID id = UUID.randomUUID();

    when(entregasRepository.findById(id)).thenReturn(Optional.empty());

    assertThrows(RecursoNoEncontradoException.class, () -> entregasService.obtenerPorId(id));
  }

  // ===================== Seguimiento RF-09 y RF-14 =====================

  @Test
  void obtenerSeguimientoPorDonacion_sinRutaAsignada_retornaUltimaActualizacionNullSiNoHayMarcas() {
    Entrega entrega = EntregaMother.pendiente();
    UUID idDonacion = entrega.getIdDonacion();

    when(entregasRepository.findByIdDonacion(idDonacion)).thenReturn(Optional.of(entrega));

    SeguimientoEntregaResponseDTO dto = entregasService.obtenerSeguimientoPorDonacion(idDonacion);

    assertEquals(entrega.getId(), dto.idEntrega());
    assertEquals(idDonacion, dto.idDonacion());
    assertEquals(EstadoEntrega.PENDIENTE, dto.estadoEntrega());
    assertFalse(dto.rutaAsignada());
    assertNull(dto.idRuta());
    assertNull(dto.ordenVisita());
    assertEquals(0, dto.totalParadas());
    assertEquals(0, dto.paradasEntregadas());
    assertEquals(0, dto.paradasProcesadas());
    assertNull(dto.ultimaActualizacion());
    assertTrue(dto.paradas().isEmpty());
  }

  @Test
  void obtenerSeguimientoPorDonacion_conRutaEnTraslado_distingueEntregadasDeProcesadas() {
    Entrega e1Entregada = EntregaMother.pendiente();
    Entrega e2NoRecibida = EntregaMother.pendiente();
    Entrega e3Consultada = EntregaMother.pendiente();

    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    Ruta ruta = new Ruta(LocalDate.of(2026, 10, 22), UUID.randomUUID(), camion.getId());
    ruta.agregarEntrega(e1Entregada.getId());
    ruta.agregarEntrega(e2NoRecibida.getId());
    ruta.agregarEntrega(e3Consultada.getId());

    e1Entregada.asignarRuta(ruta.getId());
    e2NoRecibida.asignarRuta(ruta.getId());
    e3Consultada.asignarRuta(ruta.getId());

    ruta.iniciarRuta();
    e1Entregada.iniciarRuta("Chofer");
    e2NoRecibida.iniciarRuta("Chofer");
    e3Consultada.iniciarRuta("Chofer");

    e1Entregada.confirmarEntrega("Receptor 1", "https://storage.donatrack.org/e1.jpg");
    e2NoRecibida.negarEntrega("Chofer", "Ausente", true);

    when(entregasRepository.findByIdDonacion(e3Consultada.getIdDonacion()))
        .thenReturn(Optional.of(e3Consultada));
    when(rutasRepository.findById(ruta.getId())).thenReturn(Optional.of(ruta));
    when(camionRepository.findById(camion.getId())).thenReturn(Optional.of(camion));
    when(entregasRepository.findById(e1Entregada.getId())).thenReturn(Optional.of(e1Entregada));
    when(entregasRepository.findById(e2NoRecibida.getId())).thenReturn(Optional.of(e2NoRecibida));

    SeguimientoEntregaResponseDTO dto =
        entregasService.obtenerSeguimientoPorDonacion(e3Consultada.getIdDonacion());

    assertTrue(dto.rutaAsignada());
    assertEquals(ruta.getId(), dto.idRuta());
    assertEquals(EstadoRuta.EN_TRASLADO, dto.estadoRuta());
    assertEquals("AB123CD", dto.patenteCamion());
    assertEquals(3, dto.ordenVisita());
    assertEquals(3, dto.totalParadas());
    assertEquals(1, dto.paradasEntregadas());
    assertEquals(2, dto.paradasProcesadas());
    assertNotNull(dto.ultimaActualizacion());
    assertNull(
        dto.posicionCamion(), "Sin posición registrada, el camión en traslado no la informa");
    assertEquals(3, dto.paradas().size());
    assertFalse(dto.paradas().get(0).esEntregaConsultada());
    assertFalse(dto.paradas().get(1).esEntregaConsultada());
    assertTrue(dto.paradas().get(2).esEntregaConsultada());
  }

  @Test
  void obtenerSeguimientoPorDonacion_lanza404CuandoNoExiste() {
    UUID idDonacion = UUID.randomUUID();
    when(entregasRepository.findByIdDonacion(idDonacion)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNoEncontradoException.class,
        () -> entregasService.obtenerSeguimientoPorDonacion(idDonacion));
  }

  @Test
  void listarSeguimientoPorBeneficiaria_sinParametros_pideLaPrimeraPaginaDe20YDaElTotal() {
    UUID idBeneficiaria = UUID.randomUUID();
    Entrega entrega = EntregaMother.pendiente();
    when(entregasRepository.buscarSeguimiento(any()))
        .thenReturn(new TramoDeEntregas(List.of(entrega), 45));

    SeguimientosDeEntregas resultado =
        entregasService.listarSeguimientoPorBeneficiaria(
            idBeneficiaria, ConsultaSeguimiento.primeraPagina());

    assertEquals(45, resultado.total());
    assertEquals(entrega.getId(), resultado.seguimientos().getFirst().idEntrega());
    ArgumentCaptor<CriterioSeguimiento> criterio =
        ArgumentCaptor.forClass(CriterioSeguimiento.class);
    verify(entregasRepository).buscarSeguimiento(criterio.capture());
    assertEquals(
        new CriterioSeguimiento(idBeneficiaria, null, Set.of(), Set.of(), 0, 20),
        criterio.getValue());
  }

  @Test
  void listarSeguimientoPorBeneficiaria_pasaEstadosYDonacionesAlRepositorio() {
    UUID idBeneficiaria = UUID.randomUUID();
    UUID donacion = UUID.randomUUID();
    when(entregasRepository.buscarSeguimiento(any())).thenReturn(new TramoDeEntregas(List.of(), 0));

    entregasService.listarSeguimientoPorBeneficiaria(
        idBeneficiaria,
        new ConsultaSeguimiento(List.of(EstadoEntrega.EN_PUERTA), List.of(donacion), 2, 5));

    verify(entregasRepository)
        .buscarSeguimiento(
            new CriterioSeguimiento(
                idBeneficiaria, null, Set.of(EstadoEntrega.EN_PUERTA), Set.of(donacion), 2, 5));
  }

  @Test
  void listarSeguimiento_conPaginaFueraDeRango_lanzaValidacion() {
    UUID id = UUID.randomUUID();
    List<ConsultaSeguimiento> invalidas =
        List.of(
            new ConsultaSeguimiento(null, null, -1, null),
            new ConsultaSeguimiento(null, null, null, 0),
            new ConsultaSeguimiento(null, null, null, 101),
            new ConsultaSeguimiento(
                null,
                java.util.stream.Stream.generate(UUID::randomUUID).limit(101).toList(),
                null,
                null));
    for (ConsultaSeguimiento consulta : invalidas) {
      assertThrows(
          ValidationException.class,
          () -> entregasService.listarSeguimientoPorBeneficiaria(id, consulta));
      assertThrows(
          ValidationException.class,
          () -> entregasService.listarSeguimientoPorDonante(id, consulta));
    }
    verify(entregasRepository, never()).buscarSeguimiento(any());
  }

  @Test
  void listarSeguimientoPorDonante_sinEstados_pideSoloLasActivas() {
    UUID donanteId = UUID.randomUUID();
    when(entregasRepository.buscarSeguimiento(any())).thenReturn(new TramoDeEntregas(List.of(), 0));

    entregasService.listarSeguimientoPorDonante(donanteId, ConsultaSeguimiento.primeraPagina());

    // HB-22: la que espera en la puerta sigue activa
    verify(entregasRepository)
        .buscarSeguimiento(
            new CriterioSeguimiento(
                null,
                donanteId,
                Set.of(EstadoEntrega.PENDIENTE, EstadoEntrega.EN_TRASLADO, EstadoEntrega.EN_PUERTA),
                Set.of(),
                0,
                20));
  }

  @Test
  void listarSeguimientoPorDonante_sinDonante_lanzaValidacion() {
    ConsultaSeguimiento consulta = ConsultaSeguimiento.primeraPagina();
    assertThrows(
        ValidationException.class,
        () -> entregasService.listarSeguimientoPorDonante(null, consulta));
  }

  /**
   * C3 de R11-43: una página de entregas en dos rutas se arma con una lectura de rutas, una de
   * camiones y una de las paradas que faltan, no una por entrega ni por parada.
   */
  @Test
  void listarSeguimiento_armaLaPaginaConUnaLecturaDeRutasCamionesYParadas() {
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    Ruta rutaA = new Ruta(LocalDate.of(2026, 10, 22), UUID.randomUUID(), camion.getId());
    Ruta rutaB = new Ruta(LocalDate.of(2026, 10, 23), UUID.randomUUID(), camion.getId());
    List<Entrega> pagina = new java.util.ArrayList<>();
    List<Entrega> otras = new java.util.ArrayList<>();
    for (int i = 0; i < 20; i++) {
      Ruta ruta = i % 2 == 0 ? rutaA : rutaB;
      Entrega deLaPagina = EntregaMother.pendiente();
      Entrega otra = EntregaMother.pendiente();
      ruta.agregarEntrega(deLaPagina.getId());
      ruta.agregarEntrega(otra.getId());
      deLaPagina.asignarRuta(ruta.getId());
      otra.asignarRuta(ruta.getId());
      pagina.add(deLaPagina);
      otras.add(otra);
    }
    when(entregasRepository.buscarSeguimiento(any())).thenReturn(new TramoDeEntregas(pagina, 45));
    when(rutasRepository.findByIds(any())).thenReturn(List.of(rutaA, rutaB));
    when(camionRepository.findByIds(any())).thenReturn(List.of(camion));
    when(entregasRepository.findByIds(any())).thenReturn(otras);

    SeguimientosDeEntregas resultado =
        entregasService.listarSeguimientoPorBeneficiaria(
            UUID.randomUUID(), ConsultaSeguimiento.primeraPagina());

    assertEquals(20, resultado.seguimientos().size());
    assertEquals(45, resultado.total());
    SeguimientoEntregaResponseDTO primero = resultado.seguimientos().getFirst();
    assertEquals("AB123CD", primero.patenteCamion());
    assertEquals(20, primero.totalParadas());
    assertEquals(1, primero.ordenVisita());
    verify(rutasRepository, times(1)).findByIds(Set.of(rutaA.getId(), rutaB.getId()));
    verify(camionRepository, times(1)).findByIds(Set.of(camion.getId()));
    verify(entregasRepository, times(1))
        .findByIds(otras.stream().map(Entrega::getId).collect(java.util.stream.Collectors.toSet()));
    verify(rutasRepository, never()).findById(any());
    verify(camionRepository, never()).findById(any());
    verify(entregasRepository, never()).findById(any());
  }

  // ===================== adjuntarFotoRecepcion() =====================

  @Test
  void adjuntarFotoRecepcion_deberiaGuardarFoto() {
    Entrega entrega = EntregaMother.pendiente();
    entrega.asignarRuta(UUID.randomUUID());
    entrega.iniciarRuta("Chofer");
    entrega.confirmarEntrega("Actor", "https://storage.donatrack.org/inicial.jpg");
    UUID id = entrega.getId();

    AdjuntarFotoRecepcionRequestDTO request = new AdjuntarFotoRecepcionRequestDTO("foto.jpg");

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.adjuntarFotoRecepcion(id, request);

    verify(entregasRepository).save(entrega);
    assertEquals(
        List.of("https://storage.donatrack.org/inicial.jpg", "foto.jpg"),
        resultado.fotosRecepcion());
  }

  // ===================== cambiarEstado() =====================

  @Test
  void cambiarEstado_deberiaConfirmarRecepcion_cuandoEstadoEsEntregadaConEvidenciaFotografica() {
    UUID rutaId = UUID.randomUUID();
    UUID camionId = UUID.randomUUID();
    Entrega entrega = EntregaMother.pendiente();
    entrega.asignarRuta(rutaId);
    entrega.iniciarRuta("Chofer");
    UUID id = entrega.getId();

    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(
            EstadoEntrega.ENTREGADA,
            "actor",
            null,
            null,
            List.of("https://storage.donatrack.org/evidencia-1.jpg"));

    Ruta ruta = mock(Ruta.class);
    Camion camion = mock(Camion.class);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));
    when(rutasRepository.findById(rutaId)).thenReturn(Optional.of(ruta));
    when(ruta.getCamionId()).thenReturn(camionId);
    when(camionRepository.findById(camionId)).thenReturn(Optional.of(camion));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.cambiarEstado(id, request);

    assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstadoActual());
    assertEquals(EstadoEntrega.ENTREGADA, resultado.estadoActual());
    assertEquals(
        List.of("https://storage.donatrack.org/evidencia-1.jpg"), resultado.fotosRecepcion());
    verify(entregasRepository).save(entrega);
    verify(comunicadorEventos).comunicarEntregaExitosa(any(EntregaConfirmada.class), eq(camion));
  }

  @Test
  void cambiarEstado_conRemitoYReporte_losGuardaYLosDevuelve() {
    UUID rutaId = UUID.randomUUID();
    UUID camionId = UUID.randomUUID();
    Entrega entrega = EntregaMother.pendiente();
    entrega.asignarRuta(rutaId);
    entrega.iniciarRuta("Chofer");
    ReporteRecepcionDTO reporte =
        new ReporteRecepcionDTO(MotivoReporte.DANADA, "Caja mojada", null);
    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(
            EstadoEntrega.ENTREGADA,
            "actor",
            null,
            null,
            List.of("https://storage.donatrack.org/evidencia-1.jpg"),
            null,
            "R-0001",
            reporte);
    Ruta ruta = mock(Ruta.class);
    when(entregasRepository.findById(entrega.getId())).thenReturn(Optional.of(entrega));
    when(rutasRepository.findById(rutaId)).thenReturn(Optional.of(ruta));
    when(ruta.getCamionId()).thenReturn(camionId);
    when(camionRepository.findById(camionId)).thenReturn(Optional.of(mock(Camion.class)));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.cambiarEstado(entrega.getId(), request);

    assertEquals("R-0001", resultado.numeroRemito());
    assertEquals(reporte, resultado.reporte());
    assertEquals(MotivoReporte.DANADA, entrega.getReporteRecepcion().motivo());
  }

  @Test
  void cambiarEstado_conQuienRecibio_loGuardaYLoDevuelveSinTocarElActor() {
    UUID rutaId = UUID.randomUUID();
    UUID camionId = UUID.randomUUID();
    Entrega entrega = EntregaMother.pendiente();
    entrega.asignarRuta(rutaId);
    entrega.iniciarRuta("Chofer");
    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(
            EstadoEntrega.ENTREGADA,
            "org-1",
            null,
            null,
            List.of("https://storage.donatrack.org/evidencia-1.jpg"),
            null,
            null,
            null,
            " " + QUIEN_RECIBIO + " ");
    Ruta ruta = mock(Ruta.class);
    when(entregasRepository.findById(entrega.getId())).thenReturn(Optional.of(entrega));
    when(rutasRepository.findById(rutaId)).thenReturn(Optional.of(ruta));
    when(ruta.getCamionId()).thenReturn(camionId);
    when(camionRepository.findById(camionId)).thenReturn(Optional.of(mock(Camion.class)));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.cambiarEstado(entrega.getId(), request);

    assertEquals(QUIEN_RECIBIO, resultado.recibidoPor());
    assertEquals("org-1", resultado.historialEstado().getLast().actor());
  }

  @Test
  void obtenerSeguimientoPorDonacion_entregada_devuelveQuienRecibio() {
    Entrega entrega = EntregaMother.pendiente();
    entrega.iniciarRuta("Chofer");
    entrega.confirmarEntrega(
        "org-1", List.of("https://storage.donatrack.org/f.jpg"), null, null, QUIEN_RECIBIO);
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));

    SeguimientoEntregaResponseDTO dto =
        entregasService.obtenerSeguimientoPorDonacion(entrega.getIdDonacion());

    assertEquals(QUIEN_RECIBIO, dto.recibidoPor());
  }

  @Test
  void cambiarEstado_deberiaRechazarConfirmacionSinFotoYNoPublicarEvento() {
    UUID rutaId = UUID.randomUUID();
    Entrega entrega = EntregaMother.pendiente();
    entrega.asignarRuta(rutaId);
    entrega.iniciarRuta("Chofer");
    UUID id = entrega.getId();

    CambioEstadoEntregaRequestDTO requestSinFoto =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.ENTREGADA, "actor", null, null);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));

    assertThrows(
        ValidationException.class, () -> entregasService.cambiarEstado(id, requestSinFoto));
    assertEquals(EstadoEntrega.EN_TRASLADO, entrega.getEstadoActual());
    verify(entregasRepository, never()).save(any());
    verifyNoInteractions(comunicadorEventos);
  }

  @Test
  void cambiarEstado_deberiaReportarNoRecepcion_cuandoEstadoEsNoRecibida() {
    Entrega entrega = EntregaMother.pendiente();
    entrega.iniciarRuta("Chofer");
    UUID id = entrega.getId();

    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.NO_RECIBIDA, "actor", "Motivo", false);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.cambiarEstado(id, request);

    assertEquals(EstadoEntrega.NO_RECIBIDA, entrega.getEstadoActual());
    assertEquals(EstadoEntrega.NO_RECIBIDA, resultado.estadoActual());
    verify(entregasRepository).save(entrega);
    verify(comunicadorEventos).comunicarEntregaFallida(any(EntregaFallida.class));
  }

  @Test
  void cambiarEstado_deberiaRegresarAlDeposito_cuandoEstadoEsPendiente() {
    Entrega entrega = EntregaMother.pendiente();
    entrega.asignarRuta(UUID.randomUUID());
    entrega.iniciarRuta("Chofer");
    entrega.negarEntrega("actor", "Motivo", false);
    entrega.mandarARevision("Admin");
    UUID id = entrega.getId();

    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.PENDIENTE, "actor", null, null);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.cambiarEstado(id, request);

    assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstadoActual());
    assertEquals(EstadoEntrega.PENDIENTE, resultado.estadoActual());
    verify(entregasRepository).save(entrega);
  }

  @Test
  void cambiarEstado_deberiaLanzarExcepcion_cuandoEstadoNoAlcanzable() {
    Entrega entrega = EntregaMother.pendiente();
    UUID id = entrega.getId();
    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.EN_TRASLADO, "actor", null, null);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));

    assertThrows(ValidationException.class, () -> entregasService.cambiarEstado(id, request));
  }

  @Test
  void cambiarEstado_deberiaMandarARevision_cuandoEstadoEsRevision() {
    Entrega entrega = EntregaMother.pendiente();
    entrega.iniciarRuta("Chofer");
    entrega.negarEntrega("actor", "Motivo", false);
    UUID id = entrega.getId();

    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.REVISION, "Admin Carlos", null, null);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.cambiarEstado(id, request);

    assertEquals(EstadoEntrega.REVISION, entrega.getEstadoActual());
    assertEquals(EstadoEntrega.REVISION, resultado.estadoActual());
    verify(entregasRepository).save(entrega);
  }

  @Test
  void cambiarEstado_deberiaRegistrarSolicitudDeTransicionEnAuditoria_cuandoRepositorioPresente() {
    var transicionRepo =
        mock(grupo5.logistica.models.repositories.ISolicitudesTransicionEntregaRepository.class);
    var serviceConAuditoria =
        new EntregasService(
            entregasRepository,
            rutasRepository,
            camionRepository,
            entregaMapper,
            comunicadorEventos,
            transicionRepo);

    Entrega entrega = EntregaMother.pendiente();
    entrega.iniciarRuta("Chofer");
    entrega.negarEntrega("actor", "Motivo", false);
    UUID id = entrega.getId();

    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.REVISION, "Admin Carlos", null, null);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    serviceConAuditoria.cambiarEstado(id, request);

    verify(transicionRepo).registrar(any());
  }

  @Test
  void cambiarEstado_deberiaLanzarExcepcion_cuandoIntentaPasarAEnTrasladoDirectamente() {
    Entrega entrega = EntregaMother.pendiente();
    UUID id = entrega.getId();
    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.EN_TRASLADO, "Chofer Jose", null, null);

    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));

    ValidationException ex =
        assertThrows(ValidationException.class, () -> entregasService.cambiarEstado(id, request));
    assertEquals(ErrorCatalog.ESTADO_ENTREGA_TRANSICION_INVALIDA, ex.getError());
    verify(entregasRepository, never()).save(any());
  }

  // ===================== Posición del camión (HB-06) =====================

  @Test
  void obtenerSeguimientoPorDonacion_conRutaEnTraslado_incluyeLaPosicionDelCamion() {
    Entrega entrega = EntregaMother.pendiente();
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    Ruta ruta = new Ruta(LocalDate.of(2026, 11, 8), UUID.randomUUID(), camion.getId());
    ruta.agregarEntrega(entrega.getId());
    entrega.asignarRuta(ruta.getId());
    ruta.iniciarRuta();
    PosicionCamion posicion =
        new PosicionCamion(
            -34.6, -58.4, ruta.getHoraInicioReal().toInstant(ZoneOffset.UTC).plusSeconds(30));
    camion.registrarPosicion(posicion);
    entrega.iniciarRuta("Chofer");
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));
    when(rutasRepository.findById(ruta.getId())).thenReturn(Optional.of(ruta));
    when(camionRepository.findById(camion.getId())).thenReturn(Optional.of(camion));

    SeguimientoEntregaResponseDTO dto =
        entregasService.obtenerSeguimientoPorDonacion(entrega.getIdDonacion());

    assertEquals(
        new PosicionCamionDTO(-34.6, -58.4, posicion.registradaEn()), dto.posicionCamion());
  }

  @Test
  void obtenerSeguimientoPorDonacion_traeElPuntoDelDestinoSiTieneCoordenadas() {
    Entrega entrega = EntregaMother.pendienteEn(new CoordenadasGeograficas(-34.64, -58.42));
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));

    SeguimientoEntregaResponseDTO dto =
        entregasService.obtenerSeguimientoPorDonacion(entrega.getIdDonacion());

    assertEquals(new DestinoSeguimientoDTO(-34.64, -58.42), dto.destino());
  }

  @Test
  void obtenerSeguimientoPorDonacion_conPosicionDeUnaRutaAnterior_noLaInforma() {
    Entrega entrega = EntregaMother.pendiente();
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    camion.registrarPosicion(
        new PosicionCamion(-34.6, -58.4, java.time.Instant.parse("2020-01-01T00:00:00Z")));
    Ruta ruta = new Ruta(LocalDate.of(2026, 11, 8), UUID.randomUUID(), camion.getId());
    ruta.agregarEntrega(entrega.getId());
    entrega.asignarRuta(ruta.getId());
    ruta.iniciarRuta();
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));
    when(rutasRepository.findById(ruta.getId())).thenReturn(Optional.of(ruta));
    when(camionRepository.findById(camion.getId())).thenReturn(Optional.of(camion));

    SeguimientoEntregaResponseDTO dto =
        entregasService.obtenerSeguimientoPorDonacion(entrega.getIdDonacion());

    assertEquals(EstadoRuta.EN_TRASLADO, dto.estadoRuta());
    assertNull(dto.posicionCamion());
  }

  @Test
  void obtenerSeguimientoPorDonacion_conRutaFueraDeTraslado_noIncluyePosicion() {
    Entrega entrega = EntregaMother.pendiente();
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    camion.registrarPosicion(
        new PosicionCamion(-34.6, -58.4, java.time.Instant.parse("2026-11-08T12:00:30Z")));
    Ruta ruta = new Ruta(LocalDate.of(2026, 11, 8), UUID.randomUUID(), camion.getId());
    ruta.agregarEntrega(entrega.getId());
    entrega.asignarRuta(ruta.getId());
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));
    when(rutasRepository.findById(ruta.getId())).thenReturn(Optional.of(ruta));
    when(camionRepository.findById(camion.getId())).thenReturn(Optional.of(camion));

    SeguimientoEntregaResponseDTO dto =
        entregasService.obtenerSeguimientoPorDonacion(entrega.getIdDonacion());

    assertEquals(EstadoRuta.PENDIENTE, dto.estadoRuta());
    assertNull(dto.posicionCamion());
    assertNull(dto.horaEstimadaLlegada(), "Con la ruta sin salir no hay hora estimada");
  }

  // ===================== Hora estimada de llegada (HG-02) =====================

  private static final CoordenadasGeograficas DESTINO = new CoordenadasGeograficas(-34.7, -58.4);

  /** Una ruta en traslado del camión con {@code paradas}, en ese orden, ya salidas. */
  private Ruta rutaEnTraslado(Camion camion, Entrega... paradas) {
    Ruta ruta = new Ruta(LocalDate.of(2026, 11, 25), UUID.randomUUID(), camion.getId());
    for (Entrega parada : paradas) {
      ruta.agregarEntrega(parada.getId());
      parada.asignarRuta(ruta.getId());
    }
    ruta.iniciarRuta();
    for (Entrega parada : paradas) {
      parada.iniciarRuta("Chofer");
    }
    when(rutasRepository.findById(ruta.getId())).thenReturn(Optional.of(ruta));
    when(camionRepository.findById(camion.getId())).thenReturn(Optional.of(camion));
    return ruta;
  }

  private static PosicionCamion registrarPosicion(Camion camion, Ruta ruta) {
    PosicionCamion posicion =
        new PosicionCamion(
            -34.6, -58.4, ruta.getHoraInicioReal().toInstant(ZoneOffset.UTC).plusSeconds(30));
    camion.registrarPosicion(posicion);
    return posicion;
  }

  private SeguimientoEntregaResponseDTO seguimientoDe(Entrega entrega) {
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));
    return entregasService.obtenerSeguimientoPorDonacion(entrega.getIdDonacion());
  }

  @Test
  void obtenerSeguimientoPorDonacion_enTrasladoConPosicion_informaLaHoraEstimadaDeLlegada() {
    Entrega entrega = EntregaMother.pendienteEn(DESTINO);
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    Ruta ruta = rutaEnTraslado(camion, entrega);
    PosicionCamion posicion = registrarPosicion(camion, ruta);

    SeguimientoEntregaResponseDTO dto = seguimientoDe(entrega);

    // 11,119 km a 20 km/h desde la hora de la posición.
    assertEquals(posicion.registradaEn().plusSeconds(2002), dto.horaEstimadaLlegada());
  }

  @Test
  void obtenerSeguimientoPorDonacion_sinPosicionDelCamion_noInformaHoraEstimada() {
    Entrega entrega = EntregaMother.pendienteEn(DESTINO);
    rutaEnTraslado(new Camion("AB123CD", 50f, 2000f, 3f), entrega);

    SeguimientoEntregaResponseDTO dto = seguimientoDe(entrega);

    assertEquals(EstadoEntrega.EN_TRASLADO, dto.estadoEntrega());
    assertNull(dto.horaEstimadaLlegada());
  }

  @Test
  void obtenerSeguimientoPorDonacion_destinoSinCoordenadas_noInformaHoraEstimada() {
    Entrega entrega = EntregaMother.pendiente();
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    registrarPosicion(camion, rutaEnTraslado(camion, entrega));

    SeguimientoEntregaResponseDTO dto = seguimientoDe(entrega);

    assertNotNull(dto.posicionCamion());
    assertNull(dto.horaEstimadaLlegada());
  }

  @Test
  void obtenerSeguimientoPorDonacion_entregaYaEntregada_noInformaHoraEstimada() {
    Entrega entrega = EntregaMother.pendienteEn(DESTINO);
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    registrarPosicion(camion, rutaEnTraslado(camion, entrega));
    entrega.confirmarEntrega("Comedor Ejemplo", "https://storage.donatrack.org/foto.jpg");

    SeguimientoEntregaResponseDTO dto = seguimientoDe(entrega);

    assertEquals(EstadoRuta.EN_TRASLADO, dto.estadoRuta());
    assertNull(dto.horaEstimadaLlegada());
  }

  @Test
  void obtenerSeguimientoPorDonacion_entregaEnPuerta_noInformaHoraEstimada() {
    Entrega entrega = EntregaMother.pendienteEn(DESTINO);
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    registrarPosicion(camion, rutaEnTraslado(camion, entrega));
    entrega.llegarAPuerta("Chofer");

    SeguimientoEntregaResponseDTO dto = seguimientoDe(entrega);

    assertEquals(EstadoEntrega.EN_PUERTA, dto.estadoEntrega());
    assertNull(dto.horaEstimadaLlegada());
  }

  @Test
  void obtenerSeguimientoPorDonacion_entregaQueNoFiguraEnSuRuta_noInformaHoraEstimada() {
    Entrega otra = EntregaMother.pendienteEn(new CoordenadasGeograficas(-34.65, -58.4));
    Entrega entrega = EntregaMother.pendienteEn(DESTINO);
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    Ruta ruta = rutaEnTraslado(camion, otra);
    registrarPosicion(camion, ruta);
    entrega.asignarRuta(ruta.getId());
    entrega.iniciarRuta("Chofer");
    when(entregasRepository.findById(otra.getId())).thenReturn(Optional.of(otra));

    SeguimientoEntregaResponseDTO dto = seguimientoDe(entrega);

    assertNull(dto.ordenVisita());
    assertNull(dto.horaEstimadaLlegada());
  }

  @Test
  void obtenerSeguimientoPorDonacion_conParadasAnteriores_sumaLasPendientesYNoLasEntregadas() {
    Entrega yaEntregada = EntregaMother.pendienteEn(new CoordenadasGeograficas(-34.9, -58.4));
    Entrega pendienteAnterior = EntregaMother.pendienteEn(DESTINO);
    Entrega consultada = EntregaMother.pendienteEn(new CoordenadasGeograficas(-34.6, -58.4));
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    Ruta ruta = rutaEnTraslado(camion, yaEntregada, pendienteAnterior, consultada);
    yaEntregada.confirmarEntrega("Comedor Ejemplo", "https://storage.donatrack.org/foto.jpg");
    PosicionCamion posicion = registrarPosicion(camion, ruta);
    when(entregasRepository.findById(yaEntregada.getId())).thenReturn(Optional.of(yaEntregada));
    when(entregasRepository.findById(pendienteAnterior.getId()))
        .thenReturn(Optional.of(pendienteAnterior));

    SeguimientoEntregaResponseDTO dto = seguimientoDe(consultada);

    // Ida y vuelta a la parada pendiente (22,239 km, 4003 s) y sus 10 minutos.
    assertEquals(posicion.registradaEn().plusSeconds(4003 + 600L), dto.horaEstimadaLlegada());
  }

  /**
   * Los listados arman la hora estimada con las paradas leídas por lote: la página trae solo la
   * consultada, y el lote devuelve las otras dos en orden inverso al de visita. El recorrido sigue
   * el orden de la ruta, no el del lote.
   */
  private Instant[] horaEstimadaEnListadoConParadasAnteriores(boolean porDonante) {
    Entrega yaEntregada = EntregaMother.pendienteEn(new CoordenadasGeograficas(-34.9, -58.4));
    Entrega pendienteAnterior = EntregaMother.pendienteEn(DESTINO);
    Entrega consultada = EntregaMother.pendienteEn(new CoordenadasGeograficas(-34.6, -58.4));
    Camion camion = new Camion("AB123CD", 50f, 2000f, 3f);
    Ruta ruta = rutaEnTraslado(camion, yaEntregada, pendienteAnterior, consultada);
    yaEntregada.confirmarEntrega("Comedor Ejemplo", "https://storage.donatrack.org/foto.jpg");
    PosicionCamion posicion = registrarPosicion(camion, ruta);
    when(entregasRepository.buscarSeguimiento(any()))
        .thenReturn(new TramoDeEntregas(List.of(consultada), 1));
    when(rutasRepository.findByIds(any())).thenReturn(List.of(ruta));
    when(camionRepository.findByIds(any())).thenReturn(List.of(camion));
    when(entregasRepository.findByIds(any())).thenReturn(List.of(pendienteAnterior, yaEntregada));

    SeguimientosDeEntregas resultado =
        porDonante
            ? entregasService.listarSeguimientoPorDonante(
                UUID.randomUUID(), ConsultaSeguimiento.primeraPagina())
            : entregasService.listarSeguimientoPorBeneficiaria(
                UUID.randomUUID(), ConsultaSeguimiento.primeraPagina());

    verify(entregasRepository, never()).findById(any());
    // Ida y vuelta a la parada pendiente (22,239 km, 4003 s) y sus 10 minutos.
    return new Instant[] {
      posicion.registradaEn().plusSeconds(4003 + 600L),
      resultado.seguimientos().getFirst().horaEstimadaLlegada()
    };
  }

  @Test
  void listarSeguimientoPorBeneficiaria_conParadasAnteriores_informaLaHoraEstimadaDeLlegada() {
    Instant[] esperadaYObtenida = horaEstimadaEnListadoConParadasAnteriores(false);

    assertEquals(esperadaYObtenida[0], esperadaYObtenida[1]);
  }

  @Test
  void listarSeguimientoPorDonante_conParadasAnteriores_informaLaHoraEstimadaDeLlegada() {
    Instant[] esperadaYObtenida = horaEstimadaEnListadoConParadasAnteriores(true);

    assertEquals(esperadaYObtenida[0], esperadaYObtenida[1]);
  }

  // ===================== cancelarPorDonacion() (HB-19) =====================

  @Test
  void cancelarPorDonacion_pendienteConRuta_laCancelaLaSacaDeLaRutaYPublica() {
    Entrega entrega = EntregaMother.pendiente();
    Ruta ruta = RutaMother.pendienteCon(entrega);
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));
    when(rutasRepository.findById(ruta.getId())).thenReturn(Optional.of(ruta));

    entregasService.cancelarPorDonacion(entrega.getIdDonacion(), "NECESIDAD_DADA_DE_BAJA");

    assertEquals(EstadoEntrega.CANCELADA, entrega.getEstadoActual());
    assertNull(entrega.getIdRuta());
    assertFalse(ruta.getEntregaIds().contains(entrega.getId()));
    verify(rutasRepository).save(ruta);
    verify(entregasRepository).save(entrega);
    verify(comunicadorEventos)
        .comunicarEntregaCancelada(
            argThat(
                e ->
                    e.getEntregaId().equals(entrega.getId())
                        && e.getDonacionId().equals(entrega.getIdDonacion())
                        && "NECESIDAD_DADA_DE_BAJA".equals(e.getMotivo())));
    assertTrue(entrega.getDomainEvents().isEmpty());
  }

  @Test
  void cancelarPorDonacion_pendienteSinRuta_noTocaRutas() {
    Entrega entrega = EntregaMother.pendiente();
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));

    entregasService.cancelarPorDonacion(entrega.getIdDonacion(), "NECESIDAD_DADA_DE_BAJA");

    assertEquals(EstadoEntrega.CANCELADA, entrega.getEstadoActual());
    verifyNoInteractions(rutasRepository);
    verify(comunicadorEventos).comunicarEntregaCancelada(any(EntregaCancelada.class));
  }

  @Test
  void cancelarPorDonacion_siYaSalio_noHaceNada() {
    Entrega entrega = EntregaMother.pendiente();
    RutaMother.pendienteCon(entrega);
    entrega.iniciarRuta("Chofer Jose");
    when(entregasRepository.findByIdDonacion(entrega.getIdDonacion()))
        .thenReturn(Optional.of(entrega));

    entregasService.cancelarPorDonacion(entrega.getIdDonacion(), "NECESIDAD_DADA_DE_BAJA");

    assertEquals(EstadoEntrega.EN_TRASLADO, entrega.getEstadoActual());
    verify(entregasRepository, never()).save(any());
    verifyNoInteractions(comunicadorEventos);
  }

  @Test
  void cancelarPorDonacion_siYaEstabaCancelada_vuelveAConfirmarLaMasReciente() {
    Entrega vieja = EntregaMother.pendiente();
    vieja.cancelar("broker-donaciones", "NECESIDAD_DADA_DE_BAJA");
    UUID idDonacion = vieja.getIdDonacion();
    when(entregasRepository.findByIdDonacion(idDonacion)).thenReturn(Optional.empty());
    when(entregasRepository.findCanceladasByIdDonacion(idDonacion)).thenReturn(List.of(vieja));

    entregasService.cancelarPorDonacion(idDonacion, "NECESIDAD_DADA_DE_BAJA");

    verify(comunicadorEventos)
        .comunicarEntregaCancelada(argThat(e -> e.getEntregaId().equals(vieja.getId())));
    verify(entregasRepository, never()).save(any());
  }

  @Test
  void cancelarPorDonacion_sinEntregaEnEstaInstancia_noPublicaNada() {
    UUID idDonacion = UUID.randomUUID();
    when(entregasRepository.findByIdDonacion(idDonacion)).thenReturn(Optional.empty());
    when(entregasRepository.findCanceladasByIdDonacion(idDonacion)).thenReturn(List.of());

    entregasService.cancelarPorDonacion(idDonacion, "NECESIDAD_DADA_DE_BAJA");

    verifyNoInteractions(comunicadorEventos);
  }

  @Test
  void cambiarEstado_aCanceladaPorPatch_seRechaza() {
    Entrega entrega = EntregaMother.pendiente();
    UUID id = entrega.getId();
    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.CANCELADA, "Admin", null, null);
    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));

    ValidationException ex =
        assertThrows(ValidationException.class, () -> entregasService.cambiarEstado(id, request));
    assertEquals(ErrorCatalog.ESTADO_ENTREGA_TRANSICION_INVALIDA, ex.getError());
    assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstadoActual());
  }

  @Test
  void cambiarEstado_aEnPuerta_laMarcaYPublicaLaLlegadaSinSolicitud() {
    Entrega entrega = EntregaMother.pendiente();
    entrega.iniciarRuta("Chofer");
    UUID id = entrega.getId();
    CambioEstadoEntregaRequestDTO request =
        new CambioEstadoEntregaRequestDTO(EstadoEntrega.EN_PUERTA, "Chofer", null, null);
    when(entregasRepository.findById(id)).thenReturn(Optional.of(entrega));
    when(entregasRepository.save(entrega)).thenReturn(entrega);

    EntregaResponseDTO resultado = entregasService.cambiarEstado(id, request);

    assertEquals(EstadoEntrega.EN_PUERTA, resultado.estadoActual());
    verify(entregasRepository).save(entrega);
    verify(comunicadorEventos).comunicarEntregaEnPuerta(any(EntregaEnPuerta.class));
    assertTrue(entrega.getDomainEvents().isEmpty());
  }

  @Test
  void marcarEnPuerta_siYaEstabaEnLaPuerta_noGuardaNiPublica() {
    Entrega entrega = EntregaMother.pendiente();
    entrega.iniciarRuta("Chofer");
    entrega.llegarAPuerta("Chofer");
    entrega.clearDomainEvents();
    when(entregasRepository.findById(entrega.getId())).thenReturn(Optional.of(entrega));

    EntregaResponseDTO resultado = entregasService.marcarEnPuerta(entrega.getId(), "SIMULADOR");

    assertEquals(EstadoEntrega.EN_PUERTA, resultado.estadoActual());
    verify(entregasRepository, never()).save(any());
    verifyNoInteractions(comunicadorEventos);
  }

  @Test
  void marcarEnPuerta_deUnaPendiente_seRechaza() {
    Entrega entrega = EntregaMother.pendiente();
    when(entregasRepository.findById(entrega.getId())).thenReturn(Optional.of(entrega));

    UUID id = entrega.getId();
    assertThrows(ValidationException.class, () -> entregasService.marcarEnPuerta(id, "SIMULADOR"));
    verifyNoInteractions(comunicadorEventos);
  }
}
