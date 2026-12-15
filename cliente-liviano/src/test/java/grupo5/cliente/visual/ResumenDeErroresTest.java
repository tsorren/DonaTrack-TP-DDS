package grupo5.cliente.visual;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

/**
 * DTI-52, ítem 1: en los registros, reenviar con errores después de un error del servidor deja un
 * solo resumen y una sola alerta; el de publico.js reemplaza al del servidor. Perfil Maven {@code
 * visual} (necesita Playwright): {@code mvn test -pl cliente-liviano -Pvisual
 * -Dtest=ResumenDeErroresTest}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("maqueta")
class ResumenDeErroresTest {

  @LocalServerPort private int puerto;

  @ParameterizedTest
  @ValueSource(strings = {"/publico-registro-donante-error", "/publico-registro-entidad-error"})
  void reenviarConErroresDejaUnSoloResumen(String ruta) {
    try (Playwright playwright = Playwright.create();
        Browser navegador = playwright.chromium().launch()) {
      Page pagina = navegador.newPage();
      pagina.navigate("http://localhost:" + puerto + ruta);
      pagina.waitForLoadState();
      assertThat(pagina.locator("form[data-validar] #resumen").count())
          .as("el resumen del servidor está antes de reenviar")
          .isEqualTo(1);

      pagina.locator("form[data-validar] [required]").first().fill("");
      pagina.evaluate("() => document.querySelector('form[data-validar]').requestSubmit()");

      assertThat(pagina.locator("form[data-validar] .resumen[data-js]").count()).isEqualTo(1);
      assertThat(pagina.locator("form[data-validar] [role=alert]").count()).isEqualTo(1);
    }
  }
}
