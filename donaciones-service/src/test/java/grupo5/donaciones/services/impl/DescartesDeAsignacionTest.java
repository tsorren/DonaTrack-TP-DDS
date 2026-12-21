package grupo5.donaciones.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import grupo5.donaciones.fixtures.NecesidadMother;
import grupo5.donaciones.models.algoritmos.ParDescartado;
import grupo5.donaciones.models.entities.necesidades.NecesidadExtraordinaria;
import grupo5.donaciones.models.entities.propuestas.EstadoPropuesta;
import grupo5.donaciones.models.entities.propuestas.PosibleFragmentacion;
import grupo5.donaciones.models.entities.propuestas.Propuesta;
import grupo5.donaciones.models.repositories.impl.PropuestaRepositoryEnMemoria;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Issue #1049: cuándo un descarte sigue bloqueando la donación para la necesidad. */
class DescartesDeAsignacionTest {

  private static final LocalDateTime AHORA =
      LocalDate.now(ZoneId.systemDefault()).atTime(LocalTime.NOON);

  private PropuestaRepositoryEnMemoria propuestas;
  private DescartesDeAsignacion descartes;
  private NecesidadExtraordinaria necesidad;
  private UUID donacion;

  @BeforeEach
  void setUp() {
    propuestas = new PropuestaRepositoryEnMemoria();
    descartes = new DescartesDeAsignacion(propuestas, 30);
    necesidad = NecesidadMother.extraordinaria(UUID.randomUUID(), 10);
    donacion = UUID.randomUUID();
  }

  private void decidida(
      EstadoPropuesta estado, UUID necesidadId, LocalDateTime cuando, UUID... donaciones) {
    List<PosibleFragmentacion> fragmentaciones =
        Arrays.stream(donaciones).map(d -> new PosibleFragmentacion(d, 5)).toList();
    propuestas.save(
        new Propuesta(
            UUID.randomUUID(),
            necesidadId,
            estado,
            cuando.minusDays(1),
            fragmentaciones,
            "sub-de-ana",
            cuando));
  }

  private Set<ParDescartado> vigentes() {
    return descartes.vigentesPara(List.of(necesidad), AHORA);
  }

  @Test
  void unDescarteReciente_bloqueaCadaDonacionDeLaPropuesta() {
    UUID otraDonacion = UUID.randomUUID();
    decidida(
        EstadoPropuesta.DESCARTADA, necesidad.getId(), AHORA.minusDays(5), donacion, otraDonacion);

    assertEquals(
        Set.of(
            new ParDescartado(necesidad.getId(), donacion),
            new ParDescartado(necesidad.getId(), otraDonacion)),
        vigentes());
  }

  @Test
  void unaAprobada_noBloquea() {
    decidida(EstadoPropuesta.APROBADA, necesidad.getId(), AHORA.minusDays(1), donacion);

    assertTrue(vigentes().isEmpty());
  }

  @Test
  void pasadaLaVigencia_laDonacionVuelveAPoderProponerse() {
    decidida(EstadoPropuesta.DESCARTADA, necesidad.getId(), AHORA.minusDays(31), donacion);

    assertTrue(vigentes().isEmpty());
  }

  @Test
  void laVigenciaEsConfigurable() {
    decidida(EstadoPropuesta.DESCARTADA, necesidad.getId(), AHORA.minusDays(5), donacion);

    assertTrue(
        new DescartesDeAsignacion(propuestas, 3).vigentesPara(List.of(necesidad), AHORA).isEmpty());
    assertEquals(
        1, new DescartesDeAsignacion(propuestas, 7).vigentesPara(List.of(necesidad), AHORA).size());
  }

  @Test
  void siLaNecesidadCambioSuCantidadDespuesDelDescarte_seLevanta() {
    decidida(EstadoPropuesta.DESCARTADA, necesidad.getId(), AHORA.minusDays(2), donacion);
    necesidad.actualizarCantidadNecesitada(20); // el cambio queda con la fecha de hoy

    assertTrue(vigentes().isEmpty());
  }

  @Test
  void unCambioDelMismoDiaDelDescarte_noLoLevanta() {
    decidida(EstadoPropuesta.DESCARTADA, necesidad.getId(), AHORA.minusHours(1), donacion);
    necesidad.actualizarCantidadNecesitada(20);

    assertEquals(Set.of(new ParDescartado(necesidad.getId(), donacion)), vigentes());
  }

  @Test
  void unaNecesidadQueNoEntraEnLaCorrida_noAportaDescartes() {
    decidida(EstadoPropuesta.DESCARTADA, UUID.randomUUID(), AHORA.minusDays(1), donacion);

    assertTrue(vigentes().isEmpty());
  }
}
