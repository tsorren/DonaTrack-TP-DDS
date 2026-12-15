package grupo5.cliente.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.cliente.puertos.PublicoEntidadesPuerto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Con {@code cliente.datos.publico-entidades=graphql}, Entidades y necesidades lee por el GraphQL
 * de Donaciones y el resto del frente público sigue con su clave: el sitio arranca con un solo
 * adaptador por puerto, y con Donaciones caída la pantalla es una falla nuestra.
 */
@SpringBootTest(
    properties = {
      "cliente.datos.publico-entidades=graphql",
      "cliente.datos.cuenta=parametro",
      "cliente.api.donaciones.url=http://localhost:1"
    })
@ActiveProfiles("maqueta")
@AutoConfigureMockMvc
class EntidadesPorGraphQlTest {

  @Autowired private MockMvc mvc;
  @Autowired private PublicoEntidadesPuerto entidades;

  @Test
  void entidadesYNecesidadesUsaElAdaptadorGraphQl() {
    assertThat(entidades.getClass().getSimpleName()).isEqualTo("PublicoEntidadesGraphQl");
  }

  @Test
  void conDonacionesCaidaEsUnaFallaNuestra() throws Exception {
    mvc.perform(get("/publico-entidades")).andExpect(status().isBadGateway());
  }

  @Test
  void laPortadaSigueConSuClave() throws Exception {
    mvc.perform(get("/")).andExpect(status().isOk());
  }
}
