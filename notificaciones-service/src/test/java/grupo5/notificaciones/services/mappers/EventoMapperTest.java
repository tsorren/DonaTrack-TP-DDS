package grupo5.notificaciones.services.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import grupo5.common.exceptions.ValidationException;
import grupo5.notificaciones.dto.input.DestinoEventoDTO;
import grupo5.notificaciones.dto.input.EventoDonacionAsignadaDTO;
import grupo5.notificaciones.dto.input.EventoDonacionAsignadaV1;
import grupo5.notificaciones.dto.input.EventoDonacionEnCaminoDTO;
import grupo5.notificaciones.dto.input.EventoDonacionEnCaminoV1;
import grupo5.notificaciones.dto.input.EventoDonacionEntregaFallidaV1;
import grupo5.notificaciones.dto.input.EventoDonacionRecibidaDTO;
import grupo5.notificaciones.dto.input.EventoDonacionRecibidaV1;
import grupo5.notificaciones.dto.input.EventoDonacionVencidaDTO;
import grupo5.notificaciones.dto.input.EventoDonacionVencidaV1;
import grupo5.notificaciones.dto.input.EventoDonanteInactivoDTO;
import grupo5.notificaciones.dto.input.EventoDonanteRegistradoDTO;
import grupo5.notificaciones.dto.input.EventoDonanteRegistradoV1;
import grupo5.notificaciones.dto.input.EventoEntregaFallidaDTO;
import grupo5.notificaciones.dto.input.EventoIncentivoDonanteInactivoV1;
import grupo5.notificaciones.dto.input.EventoIncentivoMisionCumplidaV1;
import grupo5.notificaciones.dto.input.EventoIncentivoSubioCategoriaV1;
import grupo5.notificaciones.dto.input.EventoMisionCumplidaDTO;
import grupo5.notificaciones.dto.input.EventoSubioCategoriaDTO;
import grupo5.notificaciones.models.entities.notificaciones.Notificacion;
import grupo5.notificaciones.models.entities.notificaciones.eventos.DonacionAsignada;
import grupo5.notificaciones.models.entities.notificaciones.eventos.DonacionEnCamino;
import grupo5.notificaciones.models.entities.notificaciones.eventos.DonacionRecibida;
import grupo5.notificaciones.models.entities.notificaciones.eventos.DonacionVencida;
import grupo5.notificaciones.models.entities.notificaciones.eventos.DonanteInactivo;
import grupo5.notificaciones.models.entities.notificaciones.eventos.DonanteRegistrado;
import grupo5.notificaciones.models.entities.notificaciones.eventos.EntregaFallida;
import grupo5.notificaciones.models.entities.notificaciones.eventos.EventoNotificable;
import grupo5.notificaciones.models.entities.notificaciones.eventos.MisionCumplida;
import grupo5.notificaciones.models.entities.notificaciones.eventos.SubioCategoria;
import grupo5.notificaciones.models.entities.personas.Persona;
import grupo5.notificaciones.models.entities.personas.TipoPersona;
import grupo5.notificaciones.models.repositories.IPersonaRepository;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventoMapperTest {

  private static final LocalDateTime TEST_DATE_TIME =
      LocalDateTime.of(2026, Month.JULY, 2, 12, 0, 0);

  @Mock private IPersonaRepository personaRepository;

  private EventoMapper mapper;

  private Persona donante;
  private Persona beneficiario;
  private Persona admin;

  @BeforeEach
  void setUp() {
    mapper = new EventoMapper(personaRepository);

    donante = new Persona(UUID.randomUUID(), new ArrayList<>(), "Juan", TipoPersona.HUMANA);
    beneficiario =
        new Persona(
            UUID.randomUUID(), new ArrayList<>(), "Comedor Esperanza", TipoPersona.JURIDICA);
    admin = new Persona(UUID.randomUUID(), new ArrayList<>(), "Admin", TipoPersona.HUMANA);

    lenient().when(personaRepository.findById(donante.getId())).thenReturn(Optional.of(donante));
    lenient()
        .when(personaRepository.findById(beneficiario.getId()))
        .thenReturn(Optional.of(beneficiario));
    lenient().when(personaRepository.findById(admin.getId())).thenReturn(Optional.of(admin));
  }

  @Test
  void toEntity_donacionAsignada_deberiaMapearDonanteYBeneficiarioCorrectamente() {
    EventoDonacionAsignadaDTO dto =
        new EventoDonacionAsignadaDTO(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "10kg de arroz",
            null);

    EventoNotificable evento = mapper.toEntity(dto);

    DonacionAsignada resultado = assertInstanceOf(DonacionAsignada.class, evento);
    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals("10kg de arroz", resultado.getDetalleDonacion());
  }

  @Test
  void toEntity_donacionAsignadaV1_deberiaMapearDonanteBeneficiarioYLaDescripcion() {
    UUID donacionId = UUID.randomUUID();
    DestinoEventoDTO destino =
        new DestinoEventoDTO(
            "Av. Corrientes", 1234, 3, "B", "C1043", "San Nicolás", "CABA", "Argentina");
    EventoDonacionAsignadaV1 eventoV1 =
        new EventoDonacionAsignadaV1(
            donacionId,
            donante.getId(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "Ropa de invierno y frazadas",
            destino,
            12.5,
            0.4);

    DonacionAsignada resultado = mapper.toEntity(eventoV1);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());

    // El aviso nombra lo donado; el identificador, el peso, el volumen y el destino viajan en el
    // evento, pero no van al texto que lee la persona.
    assertEquals("Ropa de invierno y frazadas", resultado.getDetalleDonacion());
    assertEquals(
        "Tu donación de Ropa de invierno y frazadas fue asignada a "
            + beneficiario.getDenominacion()
            + ".",
        resultado.generarNotificaciones().get(0).getMensaje());
  }

  /** Evento V1 mínimo para los casos en los que sólo importa qué persona no se encuentra. */
  private EventoDonacionAsignadaV1 eventoV1Con(UUID donanteId, UUID beneficiarioId) {
    DestinoEventoDTO destino =
        new DestinoEventoDTO(
            "Calle Falsa", 123, null, null, "1234", "La Plata", "Buenos Aires", "Argentina");
    return new EventoDonacionAsignadaV1(
        UUID.randomUUID(),
        donanteId,
        donanteId,
        TEST_DATE_TIME,
        beneficiarioId,
        "Alimentos",
        destino,
        5.0,
        0.1);
  }

  @Test
  void toEntity_donacionAsignadaV1_conDonanteInexistente_deberiaLanzarExcepcion() {
    UUID donanteInexistente = UUID.randomUUID();
    when(personaRepository.findById(donanteInexistente)).thenReturn(Optional.empty());

    EventoDonacionAsignadaV1 eventoV1 = eventoV1Con(donanteInexistente, beneficiario.getId());

    assertThrows(ValidationException.class, () -> mapper.toEntity(eventoV1));
  }

  @Test
  void toEntity_donacionAsignadaV1_conBeneficiarioInexistente_deberiaLanzarExcepcion() {
    UUID beneficiarioInexistente = UUID.randomUUID();
    when(personaRepository.findById(beneficiarioInexistente)).thenReturn(Optional.empty());

    EventoDonacionAsignadaV1 eventoV1 = eventoV1Con(donante.getId(), beneficiarioInexistente);

    assertThrows(ValidationException.class, () -> mapper.toEntity(eventoV1));
  }

  @Test
  void toEntity_donacionRecibida_deberiaMapearPatenteDeCamion() {
    EventoDonacionRecibidaDTO dto =
        new EventoDonacionRecibidaDTO(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "ropa",
            "AB123CD",
            null);

    EventoNotificable evento = mapper.toEntity(dto);

    DonacionRecibida resultado = assertInstanceOf(DonacionRecibida.class, evento);
    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals("AB123CD", resultado.getPatenteCamion());
  }

  @Test
  void toEntity_donacionEnCamino_deberiaMapearEnlaceDeSeguimiento() {
    EventoDonacionEnCaminoDTO dto =
        new EventoDonacionEnCaminoDTO(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "ropa",
            "https://donatrack.app/mapa/123",
            null);

    EventoNotificable evento = mapper.toEntity(dto);

    DonacionEnCamino resultado = assertInstanceOf(DonacionEnCamino.class, evento);
    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals("https://donatrack.app/mapa/123", resultado.getEnlaceSeguimiento());
  }

  @Test
  void toEntity_entregaFallida_deberiaMapearDonanteBeneficiarioYAdminSinConfundirlos() {
    EventoEntregaFallidaDTO dto =
        new EventoEntregaFallidaDTO(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "ropa",
            admin.getId(),
            "Nadie respondió",
            true,
            null);

    EventoNotificable evento = mapper.toEntity(dto);

    EntregaFallida resultado = assertInstanceOf(EntregaFallida.class, evento);
    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals(admin.getId(), resultado.getAdministracion().getId());
    assertEquals("Nadie respondió", resultado.getMotivo());
    assertEquals(true, resultado.isReplanificable());
  }

  @Test
  void toEntity_donanteRegistrado_deberiaMapearCredenciales() {
    EventoDonanteRegistradoDTO dto =
        new EventoDonanteRegistradoDTO(
            UUID.randomUUID(), donante.getId(), TEST_DATE_TIME, "usuario: Juan");

    EventoNotificable evento = mapper.toEntity(dto);

    DonanteRegistrado resultado = assertInstanceOf(DonanteRegistrado.class, evento);
    assertEquals(donante.getId(), resultado.getPersona().getId());
  }

  @Test
  void toEntity_donanteInactivo_deberiaMapearDiasInactivo() {
    EventoDonanteInactivoDTO dto =
        new EventoDonanteInactivoDTO(UUID.randomUUID(), donante.getId(), TEST_DATE_TIME, 21);

    EventoNotificable evento = mapper.toEntity(dto);

    assertInstanceOf(DonanteInactivo.class, evento);
  }

  @Test
  void toEntity_misionCumplida_deberiaMapearNombreYRecompensa() {
    EventoMisionCumplidaDTO dto =
        new EventoMisionCumplidaDTO(
            UUID.randomUUID(), donante.getId(), TEST_DATE_TIME, "Racha", "Insignia Oro");

    EventoNotificable evento = mapper.toEntity(dto);

    assertInstanceOf(MisionCumplida.class, evento);
  }

  @Test
  void toEntity_subioCategoria_deberiaMapearCategorias() {
    EventoSubioCategoriaDTO dto =
        new EventoSubioCategoriaDTO(
            UUID.randomUUID(), donante.getId(), TEST_DATE_TIME, "Sostenedor", "Colaborador");

    EventoNotificable evento = mapper.toEntity(dto);

    assertInstanceOf(SubioCategoria.class, evento);
  }

  @Test
  void toEntity_personaNoEncontrada_deberiaLanzarExcepcion() {
    UUID idInexistente = UUID.randomUUID();
    when(personaRepository.findById(idInexistente)).thenReturn(Optional.empty());

    EventoDonanteInactivoDTO dto =
        new EventoDonanteInactivoDTO(UUID.randomUUID(), idInexistente, TEST_DATE_TIME, 21);

    assertThrows(ValidationException.class, () -> mapper.toEntity(dto));
  }

  @Test
  void toEntity_donacionVencida_deberiaMapearCorrectamente() {
    EventoDonacionVencidaDTO dto =
        new EventoDonacionVencidaDTO(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            admin.getId(),
            "10 kg de arroz",
            "Expiró plazo de acopio",
            null);

    EventoNotificable evento = mapper.toEntity(dto);

    assertInstanceOf(DonacionVencida.class, evento);
    DonacionVencida dv = (DonacionVencida) evento;
    assertEquals(donante.getId(), dv.getPersona().getId());
    assertEquals(admin.getId(), dv.getAdministracion().getId());
    assertEquals("10 kg de arroz", dv.getDetalleDonacion());
    assertEquals("Expiró plazo de acopio", dv.getMotivo());
    assertEquals(TEST_DATE_TIME, dv.getFecha());
  }

  @Test
  void toEntity_donacionVencida_conAdminInexistente_deberiaLanzarExcepcion() {
    UUID adminInexistente = UUID.randomUUID();
    when(personaRepository.findById(adminInexistente)).thenReturn(Optional.empty());

    EventoDonacionVencidaDTO dto =
        new EventoDonacionVencidaDTO(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            adminInexistente,
            "10 kg de arroz",
            "Expiró plazo de acopio",
            null);

    assertThrows(ValidationException.class, () -> mapper.toEntity(dto));
  }

  @Test
  void toEntity_donanteRegistradoV1_deberiaMapearCorrectamente() {
    EventoDonanteRegistradoV1 evento =
        new EventoDonanteRegistradoV1(
            donante.getId(), donante.getId(), "Juan Perez", TEST_DATE_TIME, "usr:juan|pwd:hash123");

    DonanteRegistrado resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals("usr:juan|pwd:hash123", resultado.getCredencialesDeAcceso());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_donacionEnCaminoV1_deberiaMapearCorrectamente() {
    EventoDonacionEnCaminoV1 evento =
        new EventoDonacionEnCaminoV1(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "Caja con abrigos",
            "https://mapa.donatrack.org/track/123",
            null);

    DonacionEnCamino resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals("Caja con abrigos", resultado.getDetalleDonacion());
    assertEquals("https://mapa.donatrack.org/track/123", resultado.getEnlaceSeguimiento());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_donacionRecibidaV1_deberiaMapearCorrectamente() {
    EventoDonacionRecibidaV1 evento =
        new EventoDonacionRecibidaV1(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "Medicamentos varios",
            "AF-345-BG",
            null);

    DonacionRecibida resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals("Medicamentos varios", resultado.getDetalleDonacion());
    assertEquals("AF-345-BG", resultado.getPatenteCamion());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_entregaFallidaV1_deberiaMapearCorrectamente() {
    EventoDonacionEntregaFallidaV1 evento =
        new EventoDonacionEntregaFallidaV1(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "Alimentos perecederos",
            admin.getId(),
            "Destinatario no se encontraba en el domicilio",
            true,
            null);

    EntregaFallida resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(beneficiario.getId(), resultado.getEntidadBeneficiaria().getId());
    assertEquals(admin.getId(), resultado.getAdministracion().getId());
    assertEquals("Alimentos perecederos", resultado.getDetalleDonacion());
    assertEquals("Destinatario no se encontraba en el domicilio", resultado.getMotivo());
    assertTrue(resultado.isReplanificable());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_donacionVencidaV1_deberiaMapearCorrectamente() {
    EventoDonacionVencidaV1 evento =
        new EventoDonacionVencidaV1(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            admin.getId(),
            "Lácteos",
            "Superó fecha de vencimiento en depósito",
            null);

    DonacionVencida resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(admin.getId(), resultado.getAdministracion().getId());
    assertEquals("Lácteos", resultado.getDetalleDonacion());
    assertEquals("Superó fecha de vencimiento en depósito", resultado.getMotivo());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_donanteInactivoV1_deberiaMapearCorrectamente() {
    EventoIncentivoDonanteInactivoV1 evento =
        new EventoIncentivoDonanteInactivoV1(donante.getId(), TEST_DATE_TIME, 45);

    DonanteInactivo resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals(45, resultado.getDiasInactividad());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_misionCumplidaV1_deberiaMapearCorrectamente() {
    EventoIncentivoMisionCumplidaV1 evento =
        new EventoIncentivoMisionCumplidaV1(
            donante.getId(), TEST_DATE_TIME, "Misión Solidaria", "Medalla Oro");

    MisionCumplida resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals("Misión Solidaria", resultado.getNombreMision());
    assertEquals("Medalla Oro", resultado.getRecompensa());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_subioCategoriaV1_deberiaMapearCorrectamente() {
    EventoIncentivoSubioCategoriaV1 evento =
        new EventoIncentivoSubioCategoriaV1(donante.getId(), TEST_DATE_TIME, "Platino", "Bronce");

    SubioCategoria resultado = mapper.toEntity(evento);

    assertEquals(donante.getId(), resultado.getPersona().getId());
    assertEquals("Platino", resultado.getCategoriaNueva());
    assertEquals("Bronce", resultado.getCategoriaVieja());
    assertEquals(TEST_DATE_TIME, resultado.getFecha());
  }

  @Test
  void toEntity_v1ConDonacionIndependienteId_dejaLaReferenciaEnLasNotificaciones() {
    UUID donacionId = UUID.randomUUID();
    EventoDonacionEnCaminoV1 v1 =
        new EventoDonacionEnCaminoV1(
            donante.getId(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "Arroz",
            "http://mapa",
            donacionId);

    List<Notificacion> notificaciones = mapper.toEntity(v1).generarNotificaciones();

    assertEquals(2, notificaciones.size());
    notificaciones.forEach(
        n -> {
          assertEquals("DONACION_EN_CAMINO", n.getTipoEvento());
          assertEquals(donacionId, n.getReferenciaId());
        });
  }

  @Test
  void toEntity_v1SinDonacionIndependienteId_guardaElTipoYLaReferenciaQuedaEnNulo() {
    EventoDonacionRecibidaV1 v1 =
        new EventoDonacionRecibidaV1(
            donante.getId(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "Arroz",
            "AB123CD",
            null);

    Notificacion notificacion = mapper.toEntity(v1).generarNotificaciones().getFirst();

    assertEquals("DONACION_RECIBIDA", notificacion.getTipoEvento());
    assertNull(notificacion.getReferenciaId());
  }

  @Test
  void toEntity_donacionAsignadaV1_usaElIdDeLaDonacionComoReferencia() {
    UUID donacionId = UUID.randomUUID();
    DestinoEventoDTO destino =
        new DestinoEventoDTO("Av. Corrientes", 1234, null, null, "C1043", "CABA", "CABA", "AR");
    EventoDonacionAsignadaV1 v1 =
        new EventoDonacionAsignadaV1(
            donacionId,
            donante.getId(),
            donante.getId(),
            TEST_DATE_TIME,
            beneficiario.getId(),
            "Ropa",
            destino,
            12.5,
            0.4);

    Notificacion notificacion = mapper.toEntity(v1).generarNotificaciones().getFirst();

    assertEquals("DONACION_ASIGNADA", notificacion.getTipoEvento());
    assertEquals(donacionId, notificacion.getReferenciaId());
  }

  @Test
  void toEntity_dtoConReferenciaId_laLlevaALasNotificaciones() {
    UUID donacionId = UUID.randomUUID();
    EventoDonacionVencidaDTO dto =
        new EventoDonacionVencidaDTO(
            UUID.randomUUID(),
            donante.getId(),
            TEST_DATE_TIME,
            admin.getId(),
            "Arroz",
            "Vencida",
            donacionId);

    Notificacion notificacion = mapper.toEntity(dto).generarNotificaciones().getFirst();

    assertEquals("DONACION_VENCIDA", notificacion.getTipoEvento());
    assertEquals(donacionId, notificacion.getReferenciaId());
  }

  private grupo5.notificaciones.dto.input.EventoImportacionTerminadaV1 importacion(
      String resultado) {
    return new grupo5.notificaciones.dto.input.EventoImportacionTerminadaV1(
        UUID.randomUUID(), resultado, 70, 70, 10, 10, 50, null, TEST_DATE_TIME);
  }

  /** C4 (R11-30): el aviso de importación va a la persona de la Administración. */
  @Test
  void toEntity_importacionTerminada_vaALaAdministracionConElArchivoComoReferencia() {
    Persona administracion =
        new Persona(
            grupo5.notificaciones.config.AdminConstantes.ID_ADMIN,
            new ArrayList<>(),
            "Administradora Sistema",
            TipoPersona.HUMANA);
    when(personaRepository.findById(administracion.getId()))
        .thenReturn(Optional.of(administracion));
    var evento = importacion("TERMINADA_CON_ERRORES");

    Notificacion notificacion = mapper.toEntity(evento).generarNotificaciones().getFirst();

    assertEquals(administracion.getId(), notificacion.getPersonaId());
    assertEquals("IMPORTACION_TERMINADA", notificacion.getTipoEvento());
    assertEquals(evento.archivoId(), notificacion.getReferenciaId());
  }

  @Test
  void toEntity_importacionCortada_llevaElTipoDeCortada() {
    Persona administracion =
        new Persona(
            grupo5.notificaciones.config.AdminConstantes.ID_ADMIN,
            new ArrayList<>(),
            "Administradora Sistema",
            TipoPersona.HUMANA);
    when(personaRepository.findById(administracion.getId()))
        .thenReturn(Optional.of(administracion));

    Notificacion notificacion =
        mapper.toEntity(importacion("CORTADA")).generarNotificaciones().getFirst();

    assertEquals("IMPORTACION_CORTADA", notificacion.getTipoEvento());
  }

  @Test
  void toEntity_importacionConResultadoDesconocido_lanzaValidacion() {
    var evento = importacion("A_MEDIAS");

    assertThrows(ValidationException.class, () -> mapper.toEntity(evento));
  }
}
