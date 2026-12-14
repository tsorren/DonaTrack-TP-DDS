package grupo5.cliente.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import grupo5.cliente.maqueta.MaquetaConfig;
import grupo5.cliente.puertos.PublicoPuerto;
import grupo5.cliente.vistas.PublicoCifra;
import grupo5.cliente.vistas.PublicoEntregas;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Las páginas públicas con lo que da el puerto, no con los datos de ejemplo de la plantilla. */
@WebMvcTest({
  PublicoPortadaController.class,
  PublicoNosotrosController.class,
  PublicoDonacionesController.class
})
@ActiveProfiles("maqueta")
@Import({MaquetaConfig.class, Pantallas.class, PublicoPaginasControllerTest.DatosDeLaApi.class})
class PublicoPaginasControllerTest {

  @TestConfiguration
  static class DatosDeLaApi {

    @Bean
    PublicoPuerto publico() {
      List<PublicoCifra> cifras =
          List.of(
              new PublicoCifra("7", "Entregas confirmadas"),
              new PublicoCifra("3", "Entidades en el mapa"),
              new PublicoCifra("5", "Donantes con al menos una donación"));
      return new PublicoPuerto() {
        @Override
        public List<PublicoCifra> cifrasDePortada() {
          return cifras;
        }

        @Override
        public List<PublicoCifra> cifrasDeNosotros() {
          return cifras;
        }

        @Override
        public PublicoEntregas entregasConfirmadas() {
          return entregas;
        }
      };
    }
  }

  /** Lo que devuelve el puerto; cada test lo arma. */
  private static PublicoEntregas entregas;

  @Autowired private MockMvc mvc;

  private static PublicoEntregas conEntregas(PublicoEntregas.Entrega... lista) {
    return new PublicoEntregas(
        List.of(lista),
        "del 11 de octubre al 10 de noviembre de 2026",
        "del 3 al 10 de noviembre de 2026",
        "10 de noviembre de 2026, 14:30");
  }

  @Test
  void lasEntregasConfirmadasSonLasDelPuertoConSuPeriodoYSuFecha() throws Exception {
    entregas =
        conEntregas(
            new PublicoEntregas.Entrega(
                "Arroz, 5 kg",
                null,
                "Otra categoría",
                "Comedor Barrio Ejemplo",
                "Comedor Barrio Ejemplo",
                "9 de noviembre",
                "2026",
                "2026-11-09",
                true,
                "https://fotos/2.jpg",
                "Foto de Arroz, 5 kg"));

    mvc.perform(get("/publico-donaciones"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Otra categoría")))
        .andExpect(content().string(containsString("9 de noviembre de 2026")))
        .andExpect(content().string(containsString("del 11 de octubre al 10 de noviembre de 2026")))
        .andExpect(
            content().string(containsString("Actualizado el 10 de noviembre de 2026, 14:30")))
        .andExpect(content().string(not(containsString("Lentejas"))));
    mvc.perform(get("/publico-donaciones?periodo=semana"))
        .andExpect(content().string(containsString("del 3 al 10 de noviembre de 2026")));
  }

  /**
   * La fuente da de a 50: si en el mes hubo más, los frutos y la portada cuentan todas y la lista
   * dice cuántas muestra. La semana cuenta las suyas.
   */
  @Test
  void conMasEntregasQueLasDeLaListaLaCuentaEsElTotalDelMes() throws Exception {
    PublicoEntregas.Entrega arroz =
        new PublicoEntregas.Entrega(
            "Arroz, 5 kg",
            null,
            "Alimentos",
            "Comedor Barrio Ejemplo",
            "Comedor Barrio Ejemplo",
            "9 de noviembre",
            "2026",
            "2026-11-09",
            true,
            "https://fotos/2.jpg",
            "Foto de Arroz, 5 kg");
    PublicoEntregas.Entrega fideos =
        new PublicoEntregas.Entrega(
            "Fideos secos, 8 kg",
            null,
            "Alimentos",
            "Merendero Ejemplo Sur",
            "Merendero Ejemplo Sur",
            "2 de noviembre",
            "2026",
            "2026-11-02",
            false,
            "https://fotos/1.jpg",
            "Foto de Fideos secos, 8 kg");
    entregas =
        new PublicoEntregas(
            List.of(arroz, fideos),
            "del 11 de octubre al 10 de noviembre de 2026",
            "del 3 al 10 de noviembre de 2026",
            "10 de noviembre de 2026, 14:30",
            59);

    mvc.perform(get("/publico-donaciones"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("59 entregas confirmadas</strong>")))
        .andExpect(
            content()
                .string(
                    containsString(
                        "Mostrando las últimas 2 de 59 entregas confirmadas, de la última a la"
                            + " primera.")));
    mvc.perform(get("/publico-donaciones?periodo=semana"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("1 entrega confirmada</strong>")))
        .andExpect(content().string(containsString("Mostrando 1 entrega confirmada.")))
        .andExpect(content().string(not(containsString("59 entregas"))));
    mvc.perform(get("/publico-portada"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("59 entregas confirmadas</strong>")));
  }

  @Test
  void sinEntregasConfirmadasMuestraElEstadoVacio() throws Exception {
    entregas = conEntregas();

    mvc.perform(get("/publico-donaciones"))
        .andExpect(status().isOk())
        .andExpect(
            content()
                .string(containsString("Todavía no hay entregas confirmadas en el último mes.")));
  }

  @Test
  void laPortadaEnSusDosDireccionesMuestraLasCifrasDelPuerto() throws Exception {
    entregas = conEntregas();
    for (String ruta : List.of("/", "/publico-portada")) {
      mvc.perform(get(ruta))
          .andExpect(status().isOk())
          .andExpect(content().string(containsString("<b>7</b> <span>Entregas confirmadas</span>")))
          .andExpect(
              content()
                  .string(
                      containsString("<b>5</b> <span>Donantes con al menos una donación</span>")))
          // "Bajo tierra" cuenta las organizaciones con la cifra del mapa que da el puerto.
          .andExpect(content().string(containsString("organizaciones: hoy son 3 en el mapa.")))
          .andExpect(content().string(not(containsString("1.284"))));
    }
  }

  /**
   * La portada con las entregas del puerto: cada una con su foto real (sin "Foto de ejemplo") y
   * quien recibió es la organización (HG-03, DA-10); un fruto por entrega de la lista, con el
   * período y la fecha que trae el puerto. Sin entregas, el vacío.
   */
  @Test
  void laPortadaMuestraLasEntregasDelPuertoConUnFrutoPorCada() throws Exception {
    PublicoEntregas.Entrega arroz =
        new PublicoEntregas.Entrega(
            "Arroz, 5 kg",
            null,
            "Otra categoría",
            "Comedor Barrio Ejemplo",
            "Comedor Barrio Ejemplo",
            "9 de noviembre",
            "2026",
            "2026-11-09",
            true,
            "https://fotos/2.jpg",
            "Foto de Arroz, 5 kg");
    PublicoEntregas.Entrega fideos =
        new PublicoEntregas.Entrega(
            "Fideos secos, 8 kg",
            null,
            "Alimentos",
            "Merendero Ejemplo Sur",
            "Merendero Ejemplo Sur",
            "2 de noviembre",
            "2026",
            "2026-11-02",
            false,
            "https://fotos/1.jpg",
            "Foto de Fideos secos, 8 kg");
    entregas = conEntregas(arroz, fideos);

    mvc.perform(get("/publico-portada"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("src=\"https://fotos/2.jpg\"")))
        // Quién recibió, en el pie; el día, en el sello (pulido del 2026-12-12).
        .andExpect(content().string(containsString("Recibió: Comedor Barrio Ejemplo.")))
        .andExpect(content().string(containsString("Recibió: Merendero Ejemplo Sur.")))
        .andExpect(
            content()
                .string(
                    containsString(
                        "<span class=\"solo-lectores\">Entrega confirmada: </span>"
                            + "Recibida el 9 de noviembre</span>")))
        // Las del mes, con el lugar como en Entregas: la categoría (y el barrio, si llega).
        .andExpect(content().string(containsString("<p>Alimentos</p>")))
        .andExpect(content().string(containsString("2 entregas confirmadas")))
        .andExpect(
            content().string(containsString("del 11 de octubre al 10 de noviembre de 2026.")))
        .andExpect(
            content().string(containsString("Actualizado el 10 de noviembre de 2026, 14:30.")))
        .andExpect(content().string(not(containsString("Foto de ejemplo"))))
        .andExpect(content().string(not(containsString("Lentejas"))));

    entregas = conEntregas();
    mvc.perform(get("/publico-portada"))
        .andExpect(status().isOk())
        .andExpect(
            content().string(containsString("Todavía no hay entregas confirmadas este mes.")))
        .andExpect(content().string(not(containsString("class=\"etiqueta-entrega"))))
        .andExpect(content().string(containsString("<b>7</b> <span>Entregas confirmadas</span>")));
  }

  @Test
  void nosotrosMuestraLasCifrasDelPuerto() throws Exception {
    mvc.perform(get("/publico-nosotros"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("<strong>3</strong> entidades en el mapa")))
        .andExpect(content().string(not(containsString("318"))));
  }
}
