package grupo5.donaciones.contracts;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.common.testutils.OpenApiTestUtils;
import grupo5.donaciones.dto.Pagina;
import grupo5.donaciones.dto.publico.EntidadPublicaDTO;
import grupo5.donaciones.dto.publico.NecesidadPublicaDTO;
import grupo5.donaciones.graphql.comun.BaseSliceGraphQl;
import grupo5.donaciones.graphql.entidades.EntidadesResolver;
import grupo5.donaciones.graphql.limites.LimitesDeConsulta;
import grupo5.donaciones.graphql.limites.MetricasEnMemoria;
import grupo5.donaciones.graphql.limites.RechazosDeConsulta;
import grupo5.donaciones.graphql.necesidades.NecesidadesResolver;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;

/**
 * La consulta que manda el cliente liviano en Entidades y necesidades, la publicada en {@code
 * docs/arquitectura/contratos/consultas-del-cliente/}, contra el esquema real y los límites reales
 * (SPEC-11, G3): si un cambio del esquema o de los topes la rompe, falla acá y no en la pantalla
 * (DTI-46, ítem 15). El cliente comprueba que su copia es la publicada ({@code
 * ConsultaDeEntidadesPublicadaTest}).
 */
@Tag("contract")
@WebMvcTest(controllers = {NecesidadesResolver.class, EntidadesResolver.class})
@Import({MetricasEnMemoria.class, LimitesDeConsulta.class, RechazosDeConsulta.class})
class ConsultaDelClienteLivianoTest extends BaseSliceGraphQl {

  private static final String ARCHIVO = "consultas-del-cliente/entidades-y-necesidades.graphql";

  /** El tamaño de página del cliente: el tope de SPEC-11. */
  private static final int TAMANIO = 50;

  private static final UUID ENTIDAD = UUID.fromString("00000000-0000-4000-8000-0000000000c1");
  private static final UUID SUBCATEGORIA = UUID.fromString("00000000-0000-4000-8000-0000000000c2");

  private String consulta;

  @BeforeEach
  void laConsultaPublicadaYServiciosQueResponden() throws IOException {
    consulta = Files.readString(Path.of(OpenApiTestUtils.resolveContractPath(ARCHIVO)));
    when(entidadBeneficiariaService.buscarPublicas(any(), any(), eq(0), eq(TAMANIO)))
        .thenReturn(new Pagina<>(List.of(new EntidadPublicaDTO(ENTIDAD, "Comedor", "Comedor")), 1));
    when(necesidadesService.buscarPublicas(any(), any(), any(), any(), eq(0), eq(TAMANIO)))
        .thenReturn(
            new Pagina<>(
                List.of(
                    new NecesidadPublicaDTO(
                        UUID.randomUUID(),
                        ENTIDAD,
                        SUBCATEGORIA,
                        "Leche",
                        10,
                        "EXTRAORDINARIA",
                        LocalDate.of(2026, 12, 31))),
                1));
  }

  @Test
  void conLasDosRaicesUnVisitanteRecibeLosCamposQueUsaLaPantalla() throws Exception {
    consultar(consulta, variables(true, true), null)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.errors").doesNotExist())
        .andExpect(jsonPath("$.data.entidades.total").value(1))
        .andExpect(jsonPath("$.data.entidades.elementos[0].id").value(ENTIDAD.toString()))
        .andExpect(jsonPath("$.data.entidades.elementos[0].razonSocial").value("Comedor"))
        .andExpect(jsonPath("$.data.entidades.elementos[0].rubro").value("Comedor"))
        .andExpect(jsonPath("$.data.necesidades.total").value(1))
        .andExpect(jsonPath("$.data.necesidades.elementos[0].entidadId").value(ENTIDAD.toString()))
        .andExpect(
            jsonPath("$.data.necesidades.elementos[0].subcategoriaId")
                .value(SUBCATEGORIA.toString()))
        .andExpect(jsonPath("$.data.necesidades.elementos[0].descripcion").value("Leche"))
        .andExpect(jsonPath("$.data.necesidades.elementos[0].cantidadNecesitada").value(10))
        .andExpect(jsonPath("$.data.necesidades.elementos[0].tipo").value("EXTRAORDINARIA"))
        .andExpect(jsonPath("$.data.necesidades.elementos[0].fechaFin").value("2026-12-31"));
  }

  @Test
  void conUnaSolaRaizLaOtraNoSePideNiSeLee() throws Exception {
    consultar(consulta, variables(false, true), null)
        .andExpect(jsonPath("$.errors").doesNotExist())
        .andExpect(jsonPath("$.data.entidades").doesNotExist())
        .andExpect(jsonPath("$.data.necesidades.total").value(1));

    verifyNoInteractions(entidadBeneficiariaService);
    verify(necesidadesService).buscarPublicas(any(), any(), any(), any(), eq(0), eq(TAMANIO));
  }

  private static Map<String, Object> variables(boolean conEntidades, boolean conNecesidades) {
    return Map.of(
        "conEntidades", conEntidades,
        "paginaEntidades", 0,
        "conNecesidades", conNecesidades,
        "paginaNecesidades", 0,
        "tamanio", TAMANIO);
  }
}
