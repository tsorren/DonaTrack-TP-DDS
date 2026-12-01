package grupo5.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

import grupo5.common.exceptions.BusinessStateException;
import grupo5.common.exceptions.ErrorCatalog;
import grupo5.common.exceptions.RecursoNoEncontradoException;
import grupo5.common.exceptions.ValidationException;
import grupo5.donaciones.dto.AvanceNecesidadDTO;
import grupo5.donaciones.dto.NecesidadDTO;
import grupo5.donaciones.dto.PeriodoNecesidadDTO;
import grupo5.donaciones.dto.publico.NecesidadPublicaDTO;
import grupo5.donaciones.fixtures.DonacionIndependienteMother;
import grupo5.donaciones.fixtures.NecesidadMother;
import grupo5.donaciones.models.entities.beneficiarios.EntidadBeneficiaria;
import grupo5.donaciones.models.entities.categorias.Categoria;
import grupo5.donaciones.models.entities.categorias.Subcategoria;
import grupo5.donaciones.models.entities.categorias.Unidad;
import grupo5.donaciones.models.entities.donacionesIndependientes.DonacionIndependiente;
import grupo5.donaciones.models.entities.donacionesIndependientes.TipoEstadoDonacion;
import grupo5.donaciones.models.entities.necesidades.DatosNecesidad;
import grupo5.donaciones.models.entities.necesidades.EstadoNecesidad;
import grupo5.donaciones.models.entities.necesidades.Necesidad;
import grupo5.donaciones.models.entities.necesidades.NecesidadExtraordinaria;
import grupo5.donaciones.models.entities.necesidades.NecesidadRecurrente;
import grupo5.donaciones.models.entities.necesidades.Periodicidad;
import grupo5.donaciones.models.entities.necesidades.PeriodoNecesidad;
import grupo5.donaciones.models.entities.necesidades.ResultadoPeriodo;
import grupo5.donaciones.models.repositories.ICategoriasRepository;
import grupo5.donaciones.models.repositories.IDonacionesIndependientesRepository;
import grupo5.donaciones.models.repositories.IEntidadesBeneficiariasRepository;
import grupo5.donaciones.models.repositories.INecesidadesRepository;
import grupo5.donaciones.models.repositories.ISubcategoriasRepository;
import grupo5.donaciones.services.impl.AcumuladosDeAsignacion;
import grupo5.donaciones.services.impl.CancelacionDeEntregas;
import grupo5.donaciones.services.impl.NecesidadesService;
import grupo5.donaciones.services.logistica.ILogisticaBroker;
import grupo5.donaciones.services.logistica.ResultadoPedidoCancelacion;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NecesidadesServiceTest {

  private INecesidadesRepository necesidadRepositoryMock;
  private IEntidadesBeneficiariasRepository entidadesBeneficiariasRepositoryMock;
  private ISubcategoriasRepository subcategoriaRepositoryMock;
  private IDonacionesIndependientesRepository donacionesIndependientesRepositoryMock;
  private ICategoriasRepository categoriasRepositoryMock;
  private NecesidadesService necesidadesService;
  private ILogisticaBroker logisticaBrokerMock;

  @BeforeEach
  void setUp() {
    necesidadRepositoryMock = mock(INecesidadesRepository.class);
    entidadesBeneficiariasRepositoryMock = mock(IEntidadesBeneficiariasRepository.class);
    subcategoriaRepositoryMock = mock(ISubcategoriasRepository.class);
    donacionesIndependientesRepositoryMock = mock(IDonacionesIndependientesRepository.class);
    categoriasRepositoryMock = mock(ICategoriasRepository.class);
    logisticaBrokerMock = mock(ILogisticaBroker.class);

    necesidadesService =
        new NecesidadesService(
            necesidadRepositoryMock,
            entidadesBeneficiariasRepositoryMock,
            subcategoriaRepositoryMock,
            categoriasRepositoryMock,
            new AcumuladosDeAsignacion(donacionesIndependientesRepositoryMock),
            new CancelacionDeEntregas(donacionesIndependientesRepositoryMock, logisticaBrokerMock));
  }

  @Test
  void guardar_DeberiaPersistirNecesidadRecurrenteCorrectamente() {
    UUID subcategoriaId = UUID.randomUUID();
    UUID entidadId = UUID.randomUUID();

    NecesidadDTO inputDto =
        entrada("RECURRENTE", entidadId, subcategoriaId, null, Periodicidad.MENSUAL);

    Subcategoria subcategoriaMock = mock(Subcategoria.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);
    when(entidadMock.estaActivo()).thenReturn(true);

    when(subcategoriaRepositoryMock.findById(subcategoriaId))
        .thenReturn(Optional.of(subcategoriaMock));
    when(entidadesBeneficiariasRepositoryMock.findById(entidadId))
        .thenReturn(Optional.of(entidadMock));

    NecesidadDTO resultado = necesidadesService.guardar(inputDto);

    assertNotNull(resultado);
    assertEquals("RECURRENTE", resultado.tipo());
    assertEquals(Periodicidad.MENSUAL, resultado.periodicidad());
    assertEquals(EstadoNecesidad.VIGENTE, resultado.estado());
    verify(necesidadRepositoryMock, times(1)).save(any(Necesidad.class));
  }

  @Test
  void guardar_conEntidadDeBaja_lanzaEntidadInactivaYNoGuarda() {
    UUID entidadId = UUID.randomUUID();
    NecesidadDTO inputDto =
        new NecesidadDTO(
            UUID.randomUUID(),
            "EXTRAORDINARIA",
            entidadId,
            UUID.randomUUID(),
            5,
            "Mantas",
            false,
            null,
            null);
    EntidadBeneficiaria entidadDeBaja = mock(EntidadBeneficiaria.class);
    when(entidadDeBaja.estaActivo()).thenReturn(false);
    when(subcategoriaRepositoryMock.findById(inputDto.idSubcategoria()))
        .thenReturn(Optional.of(mock(Subcategoria.class)));
    when(entidadesBeneficiariasRepositoryMock.findById(entidadId))
        .thenReturn(Optional.of(entidadDeBaja));

    BusinessStateException ex =
        assertThrows(BusinessStateException.class, () -> necesidadesService.guardar(inputDto));

    assertEquals(ErrorCatalog.ENTIDAD_BENEFICIARIA_INACTIVA, ex.getError());
    verify(necesidadRepositoryMock, never()).save(any(Necesidad.class));
  }

  @Test
  void guardar_DeberiaPersistirNecesidadExtraordinariaCorrectamente() {
    UUID subcategoriaId = UUID.randomUUID();
    UUID entidadId = UUID.randomUUID();

    NecesidadDTO inputDto =
        entrada("EXTRAORDINARIA", entidadId, subcategoriaId, NecesidadMother.FECHA_LIMITE, null);

    Subcategoria subcategoriaMock = mock(Subcategoria.class);
    EntidadBeneficiaria entidadMock = mock(EntidadBeneficiaria.class);
    when(entidadMock.estaActivo()).thenReturn(true);

    when(subcategoriaRepositoryMock.findById(subcategoriaId))
        .thenReturn(Optional.of(subcategoriaMock));
    when(entidadesBeneficiariasRepositoryMock.findById(entidadId))
        .thenReturn(Optional.of(entidadMock));

    NecesidadDTO resultado = necesidadesService.guardar(inputDto);

    assertNotNull(resultado);
    assertEquals("EXTRAORDINARIA", resultado.tipo());
    assertEquals(NecesidadMother.FECHA_LIMITE, resultado.fechaLimite());
    verify(necesidadRepositoryMock, times(1)).save(any(Necesidad.class));
  }

  @Test
  void obtenerPorId_DeberiaRetornarDto_CuandoElIdExiste() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 5);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));

    NecesidadDTO resultado = necesidadesService.obtenerPorId(necesidad.getId());

    assertNotNull(resultado);
    assertEquals(necesidad.getId(), resultado.id());
    assertEquals(necesidad.getDescripcion(), resultado.descripcion());
  }

  @Test
  void obtenerPorId_DeberiaLanzarExcepcion_CuandoElIdNoExiste() {
    UUID idInexistente = UUID.randomUUID();
    when(necesidadRepositoryMock.findById(idInexistente)).thenReturn(Optional.empty());

    assertThrows(
        RecursoNoEncontradoException.class,
        () -> {
          necesidadesService.obtenerPorId(idInexistente);
        });
  }

  // ===================== listarPublicas (HB-08) =====================

  @Test
  void listarPublicas_devuelveSoloLasActivasNoSatisfechasConElDtoPublico() {
    UUID entidadId = UUID.randomUUID();
    UUID subcategoriaId = UUID.randomUUID();
    NecesidadExtraordinaria vigente = NecesidadMother.extraordinaria(entidadId, subcategoriaId, 10);
    NecesidadExtraordinaria satisfecha =
        NecesidadMother.extraordinaria(entidadId, subcategoriaId, 3);
    NecesidadExtraordinaria inactiva = NecesidadMother.extraordinaria(entidadId, subcategoriaId, 5);
    inactiva.desactivar();
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(vigente, satisfecha, inactiva));
    when(donacionesIndependientesRepositoryMock.sumarCantidadAsignada(anyMap()))
        .thenReturn(Map.of(vigente.getId(), 4, satisfecha.getId(), 3, inactiva.getId(), 0));

    List<NecesidadPublicaDTO> publicas = necesidadesService.listarPublicas(null);

    assertEquals(
        List.of(
            new NecesidadPublicaDTO(
                vigente.getId(),
                entidadId,
                subcategoriaId,
                vigente.getDescripcion(),
                10,
                "EXTRAORDINARIA",
                null,
                new AvanceNecesidadDTO(4, 0, 6))),
        publicas);
  }

  @Test
  void listarPublicas_porEntidad_filtraLasDeEsaEntidad() {
    UUID entidadId = UUID.randomUUID();
    NecesidadExtraordinaria propia =
        NecesidadMother.extraordinaria(entidadId, UUID.randomUUID(), 2);
    NecesidadExtraordinaria ajena =
        NecesidadMother.extraordinaria(UUID.randomUUID(), UUID.randomUUID(), 2);
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(propia, ajena));

    assertEquals(
        List.of(propia.getId()),
        necesidadesService.listarPublicas(entidadId).stream()
            .map(NecesidadPublicaDTO::id)
            .toList());
  }

  @Test
  void listarPublicas_ordenaPorDescripcionSinTildesNiMayusculas_comoGraphQl() {
    // DTI-46, ítem 16: el mismo orden que la raíz necesidades de GraphQL (buscarPublicas)
    UUID entidadId = UUID.randomUUID();
    NecesidadExtraordinaria zapatillas = conDescripcion(entidadId, "zapatillas");
    NecesidadExtraordinaria abrigos = conDescripcion(entidadId, "Ábrigos");
    NecesidadExtraordinaria leche = conDescripcion(entidadId, "Leche");
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(zapatillas, leche, abrigos));

    assertEquals(
        List.of("Ábrigos", "Leche", "zapatillas"),
        necesidadesService.listarPublicas(null).stream()
            .map(NecesidadPublicaDTO::descripcion)
            .toList());
  }

  @Test
  void listarPublicas_conLaMismaDescripcion_desempataPorId() {
    UUID entidadId = UUID.randomUUID();
    NecesidadExtraordinaria una = conDescripcion(entidadId, "Leche");
    NecesidadExtraordinaria otra = conDescripcion(entidadId, "Leche");
    boolean unaVaPrimero = una.getId().toString().compareTo(otra.getId().toString()) < 0;
    NecesidadExtraordinaria primera = unaVaPrimero ? una : otra;
    NecesidadExtraordinaria segunda = unaVaPrimero ? otra : una;
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(segunda, primera));

    assertEquals(
        List.of(primera.getId(), segunda.getId()),
        necesidadesService.listarPublicas(null).stream().map(NecesidadPublicaDTO::id).toList());
  }

  private static NecesidadExtraordinaria conDescripcion(UUID entidadId, String descripcion) {
    NecesidadExtraordinaria necesidad =
        NecesidadMother.extraordinaria(entidadId, UUID.randomUUID(), 2);
    necesidad.actualizar(descripcion, 2);
    return necesidad;
  }

  @Test
  void listarPublicas_recurrente_informaElFinDelPeriodoActual() {
    UUID entidadId = UUID.randomUUID();
    NecesidadRecurrente semanal =
        NecesidadMother.recurrenteSemanal(entidadId, UUID.randomUUID(), 4);
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(semanal));

    List<NecesidadPublicaDTO> publicas = necesidadesService.listarPublicas(entidadId);

    assertEquals(1, publicas.size());
    assertEquals("RECURRENTE", publicas.getFirst().tipo());
    assertEquals(semanal.obtenerPeriodoActual().fechaFin(), publicas.getFirst().fechaFin());
    assertNotNull(publicas.getFirst().fechaFin());
  }

  // ===================== Ciclo de vida (HB-18) =====================

  private static NecesidadDTO entrada(
      String tipo,
      UUID entidadId,
      UUID subcategoriaId,
      LocalDate fechaLimite,
      Periodicidad periodicidad) {
    return new NecesidadDTO(
        null,
        tipo,
        entidadId,
        subcategoriaId,
        10,
        "Fideos para el comedor",
        null,
        null,
        null,
        null,
        null,
        fechaLimite,
        periodicidad,
        null,
        null);
  }

  private void conEntidadYSubcategoriaValidas(NecesidadDTO dto) {
    EntidadBeneficiaria entidad = mock(EntidadBeneficiaria.class);
    when(entidad.estaActivo()).thenReturn(true);
    when(subcategoriaRepositoryMock.findById(dto.idSubcategoria()))
        .thenReturn(Optional.of(mock(Subcategoria.class)));
    when(entidadesBeneficiariasRepositoryMock.findById(dto.idEntidad()))
        .thenReturn(Optional.of(entidad));
  }

  @Test
  void guardar_extraordinariaSinFechaLimite_respondeFechaLimiteNulaYNoGuarda() {
    NecesidadDTO dto = entrada("EXTRAORDINARIA", UUID.randomUUID(), UUID.randomUUID(), null, null);
    conEntidadYSubcategoriaValidas(dto);

    ValidationException ex =
        assertThrows(ValidationException.class, () -> necesidadesService.guardar(dto));

    assertEquals(ErrorCatalog.FECHA_LIMITE_NULA, ex.getError());
    verify(necesidadRepositoryMock, never()).save(any(Necesidad.class));
  }

  @Test
  void guardar_extraordinariaConFechaLimiteDeHoy_respondeFechaLimiteNoFutura() {
    NecesidadDTO dto =
        entrada(
            "EXTRAORDINARIA",
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.now(ZoneId.systemDefault()),
            null);
    conEntidadYSubcategoriaValidas(dto);

    ValidationException ex =
        assertThrows(ValidationException.class, () -> necesidadesService.guardar(dto));

    assertEquals(ErrorCatalog.FECHA_LIMITE_NO_FUTURA, ex.getError());
  }

  @Test
  void guardar_recurrenteSinPeriodicidad_respondeSinPeriodoAunqueTengaFechaFin() {
    NecesidadDTO dto =
        new NecesidadDTO(
            null,
            "RECURRENTE",
            UUID.randomUUID(),
            UUID.randomUUID(),
            10,
            "Leche",
            null,
            LocalDate.now(ZoneId.systemDefault()),
            LocalDate.now(ZoneId.systemDefault()).plusMonths(1));
    conEntidadYSubcategoriaValidas(dto);

    ValidationException ex =
        assertThrows(ValidationException.class, () -> necesidadesService.guardar(dto));

    assertEquals(ErrorCatalog.NECESIDAD_RECURRENTE_SIN_PERIODO, ex.getError());
    verify(necesidadRepositoryMock, never()).save(any(Necesidad.class));
  }

  @Test
  void guardar_recurrenteQuincenal_terminaSuPrimerPeriodoA15Dias() {
    NecesidadDTO dto =
        entrada("RECURRENTE", UUID.randomUUID(), UUID.randomUUID(), null, Periodicidad.QUINCENAL);
    conEntidadYSubcategoriaValidas(dto);

    NecesidadDTO resultado = necesidadesService.guardar(dto);

    assertEquals(Periodicidad.QUINCENAL, resultado.periodicidad());
    assertEquals(LocalDate.now(ZoneId.systemDefault()).plusDays(15), resultado.fechaFin());
    assertNull(resultado.fechaLimite());
  }

  @Test
  void listarConFiltros_calculaElEstadoYFiltraPorEl() {
    UUID subcategoriaId = UUID.randomUUID();
    NecesidadExtraordinaria vigente = NecesidadMother.extraordinaria(subcategoriaId, 10);
    NecesidadExtraordinaria cumplida = NecesidadMother.extraordinaria(subcategoriaId, 3);
    NecesidadExtraordinaria terminada = vencida(subcategoriaId);
    NecesidadExtraordinaria deBaja = NecesidadMother.extraordinaria(subcategoriaId, 5);
    deBaja.desactivar();
    when(necesidadRepositoryMock.findAll())
        .thenReturn(List.of(vigente, cumplida, terminada, deBaja));
    when(donacionesIndependientesRepositoryMock.sumarCantidadRecibida(anyMap()))
        .thenReturn(Map.of(cumplida.getId(), 3));

    Map<UUID, EstadoNecesidad> estados = new java.util.HashMap<>();
    necesidadesService
        .listarConFiltros(null, null, null)
        .forEach(dto -> estados.put(dto.id(), dto.estado()));

    assertEquals(
        Map.of(
            vigente.getId(), EstadoNecesidad.VIGENTE,
            cumplida.getId(), EstadoNecesidad.CUMPLIDA,
            terminada.getId(), EstadoNecesidad.TERMINADA,
            deBaja.getId(), EstadoNecesidad.DADA_DE_BAJA),
        estados);
    assertEquals(
        List.of(vigente.getId(), terminada.getId()),
        necesidadesService
            .listarConFiltros(
                null, null, List.of(EstadoNecesidad.VIGENTE, EstadoNecesidad.TERMINADA))
            .stream()
            .map(NecesidadDTO::id)
            .toList());
  }

  @Test
  void listarPublicas_noIncluyeLasVencidas() {
    NecesidadExtraordinaria terminada = vencida(UUID.randomUUID());
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(terminada));

    assertTrue(necesidadesService.listarPublicas(null).isEmpty());
  }

  /** Una extraordinaria guardada antes con una fecha límite que ya pasó. */
  private static NecesidadExtraordinaria vencida(UUID subcategoriaId) {
    return new NecesidadExtraordinaria(
        new DatosNecesidad(
            UUID.randomUUID(),
            subcategoriaId,
            8,
            "Vencida",
            LocalDate.now(ZoneId.systemDefault()).minusDays(20),
            null,
            0L,
            null,
            null),
        true,
        LocalDate.now(ZoneId.systemDefault()).minusDays(1));
  }

  @Test
  void obtenerPorId_devuelveLaUnidadPropiaOLaDeLaCategoria() {
    Categoria alimentos = new Categoria("Alimentos", false, true, Unidad.KILOGRAMO);
    Subcategoria aceite = new Subcategoria(alimentos.getId(), "Aceite");
    aceite.asignarUnidad(Unidad.LITROS);
    Subcategoria fideos = new Subcategoria(alimentos.getId(), "Fideos");
    when(categoriasRepositoryMock.findAll()).thenReturn(List.of(alimentos));
    when(subcategoriaRepositoryMock.findAll()).thenReturn(List.of(aceite, fideos));
    NecesidadExtraordinaria deAceite = NecesidadMother.extraordinaria(aceite.getId(), 4);
    NecesidadExtraordinaria deFideos = NecesidadMother.extraordinaria(fideos.getId(), 4);
    when(necesidadRepositoryMock.findById(deAceite.getId())).thenReturn(Optional.of(deAceite));
    when(necesidadRepositoryMock.findById(deFideos.getId())).thenReturn(Optional.of(deFideos));

    assertEquals(Unidad.LITROS, necesidadesService.obtenerPorId(deAceite.getId()).unidad());
    assertEquals(Unidad.KILOGRAMO, necesidadesService.obtenerPorId(deFideos.getId()).unidad());
  }

  @Test
  void actualizar_conOtraVersion_respondeModificadaConcurrentementeYNoGuarda() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 5);
    necesidad.asignarVersion(3L);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));
    NecesidadDTO cambio = conVersion(2L);
    UUID id = necesidad.getId();

    BusinessStateException ex =
        assertThrows(BusinessStateException.class, () -> necesidadesService.actualizar(id, cambio));

    assertEquals(ErrorCatalog.NECESIDAD_MODIFICADA_CONCURRENTEMENTE, ex.getError());
    assertEquals(5, necesidad.getCantidadNecesitada());
    verify(necesidadRepositoryMock, never()).save(any(Necesidad.class));
  }

  @Test
  void actualizar_conLaMismaVersionOSinVersion_guardaYDevuelveElUltimoCambio() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 5);
    necesidad.asignarVersion(3L);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));

    NecesidadDTO resultado = necesidadesService.actualizar(necesidad.getId(), conVersion(3L));

    assertEquals(9, resultado.cantidadNecesitada());
    assertEquals(
        new NecesidadDTO.UltimoCambio(5, LocalDate.now(ZoneId.systemDefault())),
        resultado.ultimoCambio());
    NecesidadDTO sinVersion = necesidadesService.actualizar(necesidad.getId(), conVersion(null));
    assertEquals(9, sinVersion.cantidadNecesitada());
    assertEquals("Mantas", sinVersion.descripcion());
    verify(necesidadRepositoryMock, times(2)).save(necesidad);
  }

  @Test
  void guardar_recurrenteConPeriodicidadYFechaFin_ignoraLaFechaFin() {
    NecesidadDTO dto =
        new NecesidadDTO(
            null,
            "RECURRENTE",
            UUID.randomUUID(),
            UUID.randomUUID(),
            10,
            "Leche",
            null,
            null,
            LocalDate.now(ZoneId.systemDefault()).plusYears(1),
            null,
            null,
            null,
            Periodicidad.SEMANAL,
            null,
            null);
    conEntidadYSubcategoriaValidas(dto);

    NecesidadDTO resultado = necesidadesService.guardar(dto);

    assertEquals(LocalDate.now(ZoneId.systemDefault()).plusDays(7), resultado.fechaFin());
  }

  @Test
  void obtenerPorId_recurrenteGuardadaConOtroLargo_devuelvePeriodicidadNula() {
    NecesidadRecurrente anual =
        new NecesidadRecurrente(
            UUID.randomUUID(),
            4,
            "Anual",
            java.time.Period.ofYears(1),
            LocalDate.now(ZoneId.systemDefault()));
    when(necesidadRepositoryMock.findById(anual.getId())).thenReturn(Optional.of(anual));

    NecesidadDTO resultado = necesidadesService.obtenerPorId(anual.getId());

    assertNull(resultado.periodicidad());
    assertEquals(EstadoNecesidad.VIGENTE, resultado.estado());
  }

  private static NecesidadDTO conVersion(Long version) {
    return new NecesidadDTO(
        null,
        "EXTRAORDINARIA",
        null,
        UUID.randomUUID(),
        9,
        "Mantas",
        null,
        null,
        null,
        null,
        version,
        null,
        null,
        null,
        null);
  }

  @Test
  void listarPeriodos_deUnaRecurrente_devuelveObjetivoAsignadoRecibidoYResultado() {
    NecesidadRecurrente semanal = NecesidadMother.recurrenteSemanal(UUID.randomUUID(), 4);
    semanal.generarNuevoPeriodo();
    List<PeriodoNecesidad> periodos = semanal.getPeriodos();
    UUID cerrado = periodos.get(0).id();
    UUID enCurso = periodos.get(1).id();
    when(necesidadRepositoryMock.findById(semanal.getId())).thenReturn(Optional.of(semanal));
    when(donacionesIndependientesRepositoryMock.sumarCantidadAsignada(semanal.getId(), cerrado))
        .thenReturn(4);
    when(donacionesIndependientesRepositoryMock.sumarCantidadRecibida(semanal.getId(), cerrado))
        .thenReturn(2);
    when(donacionesIndependientesRepositoryMock.sumarCantidadSinLlegar(semanal.getId(), cerrado))
        .thenReturn(2);

    List<PeriodoNecesidadDTO> historia = necesidadesService.listarPeriodos(semanal.getId());

    assertEquals(
        List.of(
            new PeriodoNecesidadDTO(
                cerrado,
                semanal.getFechaInicio(),
                periodos.get(0).fechaFin(),
                4,
                4,
                2,
                ResultadoPeriodo.INCOMPLETO,
                new AvanceNecesidadDTO(2, 2, 0)),
            new PeriodoNecesidadDTO(
                enCurso,
                periodos.get(0).fechaFin(),
                periodos.get(1).fechaFin(),
                4,
                0,
                0,
                ResultadoPeriodo.EN_CURSO,
                new AvanceNecesidadDTO(0, 0, 4))),
        historia);
  }

  @Test
  void listarPeriodos_deUnaExtraordinaria_devuelveVacio() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 5);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));

    assertTrue(necesidadesService.listarPeriodos(necesidad.getId()).isEmpty());
  }

  // ===================== eliminar() y la cancelación de entregas (HB-19) =====================

  @Test
  void eliminar_cancelaLoQueNoSalioSegunLoQueRespondeElBroker() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 10);
    DonacionIndependiente pedida = DonacionIndependienteMother.asignada(2, necesidad);
    DonacionIndependiente sinEntrega = DonacionIndependienteMother.listaParaEntregar(2, necesidad);
    DonacionIndependiente noSoportada = DonacionIndependienteMother.asignada(2, necesidad);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));
    when(donacionesIndependientesRepositoryMock.findCancelablesPorNecesidad(necesidad.getId()))
        .thenReturn(List.of(pedida, sinEntrega, noSoportada));
    when(logisticaBrokerMock.pedirCancelacion(pedida.getId()))
        .thenReturn(ResultadoPedidoCancelacion.PEDIDA);
    when(logisticaBrokerMock.pedirCancelacion(sinEntrega.getId()))
        .thenReturn(ResultadoPedidoCancelacion.SIN_ENTREGA);
    when(logisticaBrokerMock.pedirCancelacion(noSoportada.getId()))
        .thenReturn(ResultadoPedidoCancelacion.NO_SOPORTADA);

    necesidadesService.eliminar(necesidad.getId());

    assertFalse(necesidad.isActiva());
    assertTrue(pedida.isCancelacionPedida());
    assertEquals(TipoEstadoDonacion.ASIGNACION_REALIZADA, pedida.getEstadoActual().getTipo());
    assertEquals(TipoEstadoDonacion.EN_DEPOSITO, sinEntrega.getEstadoActual().getTipo());
    assertNull(sinEntrega.getNecesidadId());
    assertFalse(noSoportada.isCancelacionPedida());
    assertEquals(TipoEstadoDonacion.ASIGNACION_REALIZADA, noSoportada.getEstadoActual().getTipo());
    verify(donacionesIndependientesRepositoryMock).save(pedida);
    verify(donacionesIndependientesRepositoryMock).save(sinEntrega);
    verify(donacionesIndependientesRepositoryMock, never()).save(noSoportada);
  }

  @Test
  void eliminar_sinDonacionesPendientesNoLlamaAlBroker() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 10);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));
    when(donacionesIndependientesRepositoryMock.findCancelablesPorNecesidad(necesidad.getId()))
        .thenReturn(List.of());

    necesidadesService.eliminar(necesidad.getId());

    assertFalse(necesidad.isActiva());
    verifyNoInteractions(logisticaBrokerMock);
  }

  // ===================== Avance en unidades (HG-04) =====================

  @Test
  void listarPeriodos_traeElAvanceEnUnidadesDeCadaPeriodo() {
    NecesidadRecurrente semanal = NecesidadMother.recurrenteSemanal(UUID.randomUUID(), 24);
    UUID periodoId = semanal.periodoActualId();
    when(necesidadRepositoryMock.findById(semanal.getId())).thenReturn(Optional.of(semanal));
    // 12 llegaron y 6 están asignadas sin llegar: 18 asignadas en total
    when(donacionesIndependientesRepositoryMock.sumarCantidadAsignada(semanal.getId(), periodoId))
        .thenReturn(18);
    when(donacionesIndependientesRepositoryMock.sumarCantidadRecibida(semanal.getId(), periodoId))
        .thenReturn(12);
    when(donacionesIndependientesRepositoryMock.sumarCantidadSinLlegar(semanal.getId(), periodoId))
        .thenReturn(6);

    PeriodoNecesidadDTO periodo = necesidadesService.listarPeriodos(semanal.getId()).getFirst();

    assertEquals(new AvanceNecesidadDTO(12, 6, 6), periodo.avance());
    assertEquals(18, periodo.asignado());
    assertEquals(12, periodo.recibido());
  }

  @Test
  void obtenerPorId_deUnaExtraordinaria_traeElAvanceConLoQueLlegoMenos() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 20);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));
    // Salieron 10 y llegaron 7 (HB-17): lo asignado cuenta 7; hay 5 más en camino
    when(donacionesIndependientesRepositoryMock.sumarCantidadAsignada(necesidad.getId(), null))
        .thenReturn(12);
    when(donacionesIndependientesRepositoryMock.sumarCantidadRecibida(necesidad.getId(), null))
        .thenReturn(10);
    when(donacionesIndependientesRepositoryMock.sumarCantidadSinLlegar(necesidad.getId(), null))
        .thenReturn(5);

    NecesidadDTO dto = necesidadesService.obtenerPorId(necesidad.getId());

    assertEquals(new AvanceNecesidadDTO(7, 5, 8), dto.avance());
  }

  @Test
  void obtenerPorId_conMasDeLoPedido_noDejaNadaSinAsignarNiNegativo() {
    NecesidadExtraordinaria necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 5);
    when(necesidadRepositoryMock.findById(necesidad.getId())).thenReturn(Optional.of(necesidad));
    when(donacionesIndependientesRepositoryMock.sumarCantidadAsignada(necesidad.getId(), null))
        .thenReturn(8);
    when(donacionesIndependientesRepositoryMock.sumarCantidadSinLlegar(necesidad.getId(), null))
        .thenReturn(8);

    assertEquals(
        new AvanceNecesidadDTO(0, 8, 0),
        necesidadesService.obtenerPorId(necesidad.getId()).avance());
  }

  @Test
  void avance_sinObjetivo_dejaSinAsignarNulo() {
    assertEquals(new AvanceNecesidadDTO(3, 2, null), AvanceNecesidadDTO.de(null, 5, 2));
  }

  @Test
  void listarConFiltros_traeElAvanceDelPeriodoEnCursoConUnaConsultaPorLote() {
    NecesidadRecurrente semanal = NecesidadMother.recurrenteSemanal(UUID.randomUUID(), 10);
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(semanal));
    when(donacionesIndependientesRepositoryMock.sumarCantidadAsignada(anyMap()))
        .thenReturn(Map.of(semanal.getId(), 9));
    when(donacionesIndependientesRepositoryMock.sumarCantidadSinLlegar(anyMap()))
        .thenReturn(Map.of(semanal.getId(), 4));

    NecesidadDTO dto = necesidadesService.listarConFiltros(null, null, null).getFirst();

    assertEquals(new AvanceNecesidadDTO(5, 4, 1), dto.avance());
    verify(donacionesIndependientesRepositoryMock)
        .sumarCantidadSinLlegar(Map.of(semanal.getId(), semanal.periodoActualId()));
  }

  @Test
  void listarPublicas_traeElAvanceEnUnidades() {
    NecesidadExtraordinaria necesidad =
        NecesidadMother.extraordinaria(UUID.randomUUID(), UUID.randomUUID(), 40);
    when(necesidadRepositoryMock.findAll()).thenReturn(List.of(necesidad));
    when(donacionesIndependientesRepositoryMock.sumarCantidadAsignada(anyMap()))
        .thenReturn(Map.of(necesidad.getId(), 25));
    when(donacionesIndependientesRepositoryMock.sumarCantidadSinLlegar(anyMap()))
        .thenReturn(Map.of(necesidad.getId(), 15));

    NecesidadPublicaDTO publica = necesidadesService.listarPublicas(null).getFirst();

    assertEquals(new AvanceNecesidadDTO(10, 15, 15), publica.avance());
  }
}
