package grupo5.donaciones.models.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import grupo5.donaciones.fixtures.DonacionIndependienteMother;
import grupo5.donaciones.fixtures.NecesidadMother;
import grupo5.donaciones.models.entities.donacionesIndependientes.DonacionIndependiente;
import grupo5.donaciones.models.entities.necesidades.Necesidad;
import grupo5.donaciones.models.entities.propuestas.PosibleFragmentacion;
import grupo5.donaciones.models.entities.propuestas.Propuesta;
import grupo5.donaciones.models.entities.propuestas.TipoAlgoritmo;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Issue #1049: la base del Template Method no propone una donación descartada para la necesidad.
 */
class AlgoritmoAsignacionDescartesTest {

  private UUID subcategoriaId;
  private DonacionIndependiente descartada;
  private DonacionIndependiente otra;

  /** Un algoritmo mínimo: filtra por subcategoría y no reordena. */
  private static AlgoritmoAsignacion algoritmoConTope(int tope) {
    return new AlgoritmoAsignacion(tope) {
      @Override
      public TipoAlgoritmo tipo() {
        return TipoAlgoritmo.PRIORIDAD_SUBATENDIDOS;
      }

      @Override
      public List<DonacionIndependiente> filtrarDonaciones(
          Necesidad necesidad, List<DonacionIndependiente> donaciones) {
        return filtrarPorSubcategoria(necesidad, donaciones);
      }
    };
  }

  private static DatosDeAsignacion conDescarte(Necesidad necesidad, DonacionIndependiente d) {
    return new DatosDeAsignacion(
        Map.of(), Map.of(), Set.of(new ParDescartado(necesidad.getId(), d.getId())));
  }

  private static List<UUID> donacionesDe(Propuesta propuesta) {
    return propuesta.getPosiblesFragmentaciones().stream()
        .map(PosibleFragmentacion::getDonacionOriginalId)
        .toList();
  }

  @BeforeEach
  void setUp() {
    subcategoriaId = UUID.randomUUID();
    descartada = DonacionIndependienteMother.crearParaSubcategoria(subcategoriaId, 5);
    otra = DonacionIndependienteMother.crearParaSubcategoria(subcategoriaId, 5);
  }

  @Test
  void ejecutar_unaCandidataDescartadaNoEntraYLaOtraSi() {
    Necesidad necesidad = NecesidadMother.extraordinaria(subcategoriaId, 10);

    List<Propuesta> propuestas =
        algoritmoConTope(10)
            .ejecutar(
                List.of(necesidad), List.of(descartada, otra), conDescarte(necesidad, descartada));

    assertEquals(1, propuestas.size());
    assertEquals(List.of(otra.getId()), donacionesDe(propuestas.getFirst()));
  }

  @Test
  void ejecutar_laDescartadaPuedeIrAOtraNecesidadYNoOcupaElTope() {
    Necesidad conDescarte = NecesidadMother.extraordinaria(subcategoriaId, 5);
    Necesidad otraNecesidad = NecesidadMother.extraordinaria(subcategoriaId, 5);

    // Tope 1: si la necesidad sin candidatas ocupara el lugar, la otra no recibiría nada
    List<Propuesta> propuestas =
        algoritmoConTope(1)
            .ejecutar(
                List.of(conDescarte, otraNecesidad),
                List.of(descartada),
                conDescarte(conDescarte, descartada));

    assertEquals(1, propuestas.size());
    assertEquals(otraNecesidad.getId(), propuestas.getFirst().getNecesidadQueSatisfaceId());
    assertEquals(List.of(descartada.getId()), donacionesDe(propuestas.getFirst()));
  }

  @Test
  void ejecutar_loQueQuedaDeLaDescartadaDespuesDeFragmentarseSigueBloqueado() {
    Necesidad necesidad = NecesidadMother.extraordinaria(subcategoriaId, 10);
    DatosDeAsignacion datos = conDescarte(necesidad, descartada);
    // Otra aprobación se llevó una parte; lo que queda en el depósito conserva el id
    descartada.fragmentarse(2);

    List<Propuesta> propuestas =
        algoritmoConTope(10).ejecutar(List.of(necesidad), List.of(descartada), datos);

    assertTrue(propuestas.isEmpty());
  }

  @Test
  void ejecutar_sinDescartes_proponeTodasLasCandidatas() {
    Necesidad necesidad = NecesidadMother.extraordinaria(subcategoriaId, 10);

    List<Propuesta> propuestas =
        algoritmoConTope(10)
            .ejecutar(
                List.of(necesidad), List.of(descartada, otra), DatosDeAsignacion.sinAsignaciones());

    assertEquals(
        Set.of(descartada.getId(), otra.getId()), Set.copyOf(donacionesDe(propuestas.getFirst())));
  }
}
