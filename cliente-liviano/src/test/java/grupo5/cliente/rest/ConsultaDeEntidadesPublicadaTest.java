package grupo5.cliente.rest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * La consulta de Entidades y necesidades tiene dos copias, como el esquema (SPEC-11, D14): la que
 * manda el adaptador y la publicada en {@code docs/arquitectura/contratos/consultas-del-cliente/}.
 * Donaciones valida la publicada contra su esquema y sus límites ({@code
 * ConsultaDelClienteLivianoTest}); este test falla si las dos copias difieren (DTI-46, ítem 15).
 */
class ConsultaDeEntidadesPublicadaTest {

  private static final Path PUBLICADA =
      Path.of(
          "../docs/arquitectura/contratos/consultas-del-cliente/entidades-y-necesidades.graphql");

  @Test
  void laConsultaDelAdaptadorEsLaPublicada() throws IOException {
    String publicada = Files.readString(PUBLICADA).replace("\r\n", "\n");

    assertThat(PublicoEntidadesGraphQl.CONSULTA)
        .as("PublicoEntidadesGraphQl.CONSULTA tiene que ser idéntica a %s", PUBLICADA)
        .isEqualTo(publicada);
  }
}
