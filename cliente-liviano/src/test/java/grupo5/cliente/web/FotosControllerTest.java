package grupo5.cliente.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.cliente.puertos.FotosPublicasPuerto;
import grupo5.cliente.puertos.FotosPublicasPuerto.Foto;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** La ruta de las fotos públicas, sin la cadena de seguridad (la prueba SeguridadTest). */
@WebMvcTest(FotosController.class)
@AutoConfigureMockMvc(addFilters = false)
// Sin Keycloak levantado: el registro del cliente OAuth2 sale del doble, no de la red.
@Import(AdminDonantesControllerTest.Keycloak.class)
@TestPropertySource(
    properties = {
      "CLIENTE_LIVIANO_SECRET=prueba",
      "spring.security.oauth2.client.provider.keycloak.issuer-uri=http://keycloak/realms/donatrack"
    })
class FotosControllerTest {

  private static final UUID ENTREGA = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final UUID FOTO = UUID.fromString("00000000-0000-4000-8000-000000000002");
  private static final String RUTA = "/fotos/" + ENTREGA + "/" + FOTO;

  @MockitoBean private FotosPublicasPuerto fotos;
  @Autowired private MockMvc mvc;

  @Test
  void sirveLaImagenConSuTipoYDejaGuardarla() throws Exception {
    when(fotos.leer(ENTREGA, FOTO))
        .thenReturn(Optional.of(new Foto(new byte[] {1, 2, 3}, MediaType.IMAGE_PNG)));

    mvc.perform(get(RUTA))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.IMAGE_PNG))
        .andExpect(content().bytes(new byte[] {1, 2, 3}))
        .andExpect(header().string("Cache-Control", "max-age=3600, public"))
        .andExpect(header().string("X-Content-Type-Options", "nosniff"));
  }

  @Test
  void sinFotoDa404() throws Exception {
    when(fotos.leer(ENTREGA, FOTO)).thenReturn(Optional.empty());

    mvc.perform(get(RUTA)).andExpect(status().isNotFound());
  }

  @Test
  void loQueNoEsUnIdentificadorNoLlegaALogistica() throws Exception {
    mvc.perform(get("/fotos/una/cosa")).andExpect(status().isBadRequest());
  }
}
