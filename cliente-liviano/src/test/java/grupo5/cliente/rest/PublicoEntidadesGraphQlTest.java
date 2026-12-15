package grupo5.cliente.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import grupo5.cliente.vistas.PublicoEntidadesVista;
import grupo5.cliente.vistas.PublicoEntidadesVista.Entidad;
import grupo5.cliente.vistas.PublicoEntidadesVista.Pedido;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseActions;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Entidades y necesidades (público) por el GraphQL de Donaciones, contra respuestas de ejemplo. */
class PublicoEntidadesGraphQlTest {

  private static final String DONACIONES = "http://donaciones";
  private static final String GRAPHQL = DONACIONES + "/api/donaciones/graphql";
  private static final String COMEDOR = "6f1c2c1e-0000-4000-8000-0000000000e1";
  private static final String PARROQUIA = "6f1c2c1e-0000-4000-8000-0000000000e2";
  private static final String SIN_PEDIDOS = "6f1c2c1e-0000-4000-8000-0000000000e3";
  private static final String LEGUMBRES = "6f1c2c1e-0000-4000-8000-0000000000c1";
  private static final String NOMBRE_COMEDOR = "Comedor Barrio Ejemplo";
  private static final MediaType RESPUESTA_GRAPHQL =
      MediaType.parseMediaType("application/graphql-response+json");

  private static final String TRES_ENTIDADES =
      """
      {"elementos": [
         {"id": "%s", "razonSocial": "%s", "rubro": "Comedor"},
         {"id": "%s", "razonSocial": "Parroquia Ejemplo", "rubro": "Acción social"},
         {"id": "%s", "razonSocial": "Club Ejemplo", "rubro": "Club de barrio"}],
       "total": 3}
      """
          .formatted(COMEDOR, NOMBRE_COMEDOR, PARROQUIA, SIN_PEDIDOS);

  private static final String DOS_NECESIDADES =
      """
      {"elementos": [
         {"entidadId": "%s", "subcategoriaId": "%s", "descripcion": "Lentejas secas",
          "cantidadNecesitada": 40, "tipo": "RECURRENTE", "fechaFin": "2026-11-30"},
         {"entidadId": "%s", "subcategoriaId": "6f1c2c1e-0000-4000-8000-0000000000c2",
          "descripcion": "Frazadas", "cantidadNecesitada": 20, "tipo": "EXTRAORDINARIA",
          "fechaFin": null}],
       "total": 2}
      """
          .formatted(COMEDOR, LEGUMBRES, PARROQUIA);

  private MockRestServiceServer apis;
  private PublicoEntidadesGraphQl adaptador;

  @BeforeEach
  void armar() {
    RestClient.Builder builder = RestClient.builder();
    apis = MockRestServiceServer.bindTo(builder).build();
    Clock hoy = Clock.fixed(Instant.parse("2026-11-10T17:30:00Z"), ZoneOffset.UTC);
    adaptador =
        new PublicoEntidadesGraphQl(
            ClientesHttp.cliente(builder, DONACIONES, DonacionesGraphQlApi.class),
            ClientesHttp.cliente(builder, DONACIONES, DonacionesApi.class),
            hoy);
  }

  private ResponseActions pedidoGraphQl() {
    return apis.expect(requestTo(GRAPHQL)).andExpect(method(HttpMethod.POST));
  }

  private static String datos(String entidades, String necesidades) {
    return """
        {"data": {"entidades": %s, "necesidades": %s}}
        """
        .formatted(entidades, necesidades);
  }

  /** Sin sesión, ni las subcategorías; las entregas del mes (destacadas) vienen vacías. */
  private void sinSesion() {
    apis.expect(requestTo(DONACIONES + "/api/subcategorias"))
        .andRespond(withStatus(HttpStatus.UNAUTHORIZED));
    sinDestacadas(apis);
  }

  /** Las entregas de cada tarjeta salen de las destacadas del mes, por REST como en el REST. */
  private static void sinDestacadas(MockRestServiceServer servidor) {
    servidor
        .expect(requestTo(DONACIONES + "/api/donaciones/destacadas?periodo=MES&limite=50"))
        .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
  }

  @Test
  void unSoloPedidoTraeLasDosRaicesConSoloLosCamposDeLaPantalla() {
    pedidoGraphQl()
        .andExpect(
            jsonPath("$.query", Matchers.containsString("elementos { id razonSocial rubro }")))
        .andExpect(jsonPath("$.query", Matchers.not(Matchers.containsString("donaciones"))))
        .andExpect(jsonPath("$.variables.conEntidades").value(true))
        .andExpect(jsonPath("$.variables.conNecesidades").value(true))
        .andExpect(jsonPath("$.variables.paginaEntidades").value(0))
        .andExpect(jsonPath("$.variables.paginaNecesidades").value(0))
        .andExpect(jsonPath("$.variables.tamanio").value(50))
        .andRespond(withSuccess(datos(TRES_ENTIDADES, DOS_NECESIDADES), RESPUESTA_GRAPHQL));
    sinSesion();

    PublicoEntidadesVista vista = adaptador.entidades();

    apis.verify();
    assertEquals(2, vista.entidades().size());
    assertEquals(3, vista.total());
    assertEquals("10 de noviembre de 2026", vista.fecha());
    assertFalse(vista.conCategorias());
    Entidad comedor = vista.entidades().getFirst();
    assertEquals(COMEDOR, comedor.clave());
    assertEquals("Comedor", comedor.tipo());
    Pedido lentejas = comedor.pedidos().getFirst();
    assertEquals("Se repite; este período termina el 30 de noviembre", lentejas.cuando());
    assertEquals("Piden 40", lentejas.falta());
    assertEquals("recurrente", lentejas.tipo());
    Pedido frazadas = vista.entidades().get(1).pedidos().getFirst();
    assertEquals("Sin fecha de cierre", frazadas.cuando());
    assertEquals("extraordinaria", frazadas.tipo());
  }

  @Test
  void conSesionLasSubcategoriasSiguenPorRest() {
    pedidoGraphQl()
        .andRespond(withSuccess(datos(TRES_ENTIDADES, DOS_NECESIDADES), RESPUESTA_GRAPHQL));
    apis.expect(requestTo(DONACIONES + "/api/subcategorias"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(
            withSuccess(
                """
                [{"id": "%s", "nombre": "Legumbres",
                  "categoria": {"nombre": "Alimentos", "unidad": "KILOGRAMO"}}]
                """
                    .formatted(LEGUMBRES),
                MediaType.APPLICATION_JSON));
    sinDestacadas(apis);

    PublicoEntidadesVista vista = adaptador.entidades();

    apis.verify();
    assertTrue(vista.conCategorias());
    assertEquals("alimentos", vista.entidades().getFirst().cat());
    assertEquals("Piden 40 kg", vista.entidades().getFirst().pedidos().getFirst().falta());
  }

  @Test
  void conMasDeUnaPaginaVuelveAPedirSoloLaRaizQueFalta() {
    String primeras50 =
        IntStream.range(0, 50)
            .mapToObj(
                i ->
                    """
                    {"id": "6f1c2c1e-0000-4000-8000-%012d", "razonSocial": "Entidad %d",
                     "rubro": "Club"}"""
                        .formatted(100 + i, i))
            .collect(Collectors.joining(",", "{\"elementos\": [", "], \"total\": 51}"));
    pedidoGraphQl()
        .andExpect(jsonPath("$.variables.paginaEntidades").value(0))
        .andRespond(withSuccess(datos(primeras50, DOS_NECESIDADES), RESPUESTA_GRAPHQL));
    pedidoGraphQl()
        .andExpect(jsonPath("$.variables.conEntidades").value(true))
        .andExpect(jsonPath("$.variables.paginaEntidades").value(1))
        .andExpect(jsonPath("$.variables.conNecesidades").value(false))
        .andRespond(
            withSuccess(
                """
                {"data": {"entidades": {"elementos": [
                  {"id": "%s", "razonSocial": "%s", "rubro": "Comedor"}],
                  "total": 51}}}
                """
                    .formatted(COMEDOR, NOMBRE_COMEDOR),
                RESPUESTA_GRAPHQL));
    sinSesion();

    PublicoEntidadesVista vista = adaptador.entidades();

    apis.verify();
    assertEquals(51, vista.total());
    assertEquals(1, vista.entidades().size());
    assertEquals(NOMBRE_COMEDOR, vista.entidades().getFirst().nombre());
  }

  @Test
  void conErroresDeGraphQlLaLlamadaFallaComoUnaDeRest() {
    pedidoGraphQl()
        .andRespond(
            withSuccess(
                """
                {"errors": [{"message": "La consulta supera la profundidad máxima"}],
                 "data": null}
                """,
                RESPUESTA_GRAPHQL));

    RestClientException error = assertThrows(RestClientException.class, adaptador::entidades);

    assertTrue(error.getMessage().contains("profundidad máxima"));
  }

  @Test
  void sinEntidadesConPedidosLaListaVa() {
    String vacia = "{\"elementos\": [], \"total\": 0}";
    pedidoGraphQl().andRespond(withSuccess(datos(vacia, vacia), RESPUESTA_GRAPHQL));
    sinSesion();

    PublicoEntidadesVista vista = adaptador.entidades();

    apis.verify();
    assertTrue(vista.entidades().isEmpty());
    assertEquals(0, vista.total());
    assertNull(vista.periodo());
  }

  @Test
  void unaRespuestaSinCuerpoFalla() {
    pedidoGraphQl().andRespond(withSuccess());

    RestClientException error = assertThrows(RestClientException.class, adaptador::entidades);

    assertTrue(error.getMessage().contains("vacío"));
  }

  @Test
  void unaRespuestaSinLaRaizPedidaFalla() {
    pedidoGraphQl()
        .andRespond(
            withSuccess(
                "{\"data\": {\"entidades\": %s}}".formatted(TRES_ENTIDADES), RESPUESTA_GRAPHQL));

    RestClientException error = assertThrows(RestClientException.class, adaptador::entidades);

    assertTrue(error.getMessage().contains("no trajo lo pedido"));
  }

  @Test
  void unaListaDeErroresVaciaNoEsUnError() {
    pedidoGraphQl()
        .andRespond(
            withSuccess(
                """
                {"data": {"entidades": %s, "necesidades": %s}, "errors": []}
                """
                    .formatted(TRES_ENTIDADES, DOS_NECESIDADES),
                RESPUESTA_GRAPHQL));
    sinSesion();

    PublicoEntidadesVista vista = adaptador.entidades();

    apis.verify();
    assertEquals(2, vista.entidades().size());
  }

  /**
   * Si el total nunca se alcanza, corta a los {@code MAXIMO_DE_PEDIDOS} pedidos y muestra lo leído.
   */
  @Test
  void conUnTotalQueNuncaSeAlcanzaCortaAlMaximoDePedidos() {
    String siempreLaMisma =
        """
        {"data": {"entidades": {"elementos": [
           {"id": "%s", "razonSocial": "%s", "rubro": "Comedor"}], "total": 100000},
          "necesidades": {"elementos": [
           {"entidadId": "%s", "subcategoriaId": "%s", "descripcion": "Lentejas secas",
            "cantidadNecesitada": 40, "tipo": "RECURRENTE", "fechaFin": null}], "total": 100000}}}
        """
            .formatted(COMEDOR, NOMBRE_COMEDOR, COMEDOR, LEGUMBRES);
    apis.expect(ExpectedCount.times(PublicoEntidadesGraphQl.MAXIMO_DE_PEDIDOS), requestTo(GRAPHQL))
        .andRespond(withSuccess(siempreLaMisma, RESPUESTA_GRAPHQL));
    sinSesion();

    PublicoEntidadesVista vista = adaptador.entidades();

    apis.verify();
    assertEquals(100000, vista.total());
    assertEquals(
        PublicoEntidadesGraphQl.MAXIMO_DE_PEDIDOS, vista.entidades().getFirst().pedidos().size());
  }

  @Test
  void sinDatosNiErroresFalla() {
    pedidoGraphQl().andRespond(withSuccess("{\"data\": null}", RESPUESTA_GRAPHQL));

    RestClientException error = assertThrows(RestClientException.class, adaptador::entidades);

    assertTrue(error.getMessage().contains("no trajo lo pedido"));
  }

  @Test
  void sinLasEntidadesPedidasFalla() {
    pedidoGraphQl()
        .andRespond(
            withSuccess(
                "{\"data\": {\"necesidades\": %s}}".formatted(DOS_NECESIDADES), RESPUESTA_GRAPHQL));

    RestClientException error = assertThrows(RestClientException.class, adaptador::entidades);

    assertTrue(error.getMessage().contains("no trajo lo pedido"));
  }

  @Test
  void conMasNecesidadesQueEntidadesSigueSoloConLasNecesidades() {
    String primeraDeDos =
        """
        {"elementos": [
           {"entidadId": "%s", "subcategoriaId": "%s", "descripcion": "Lentejas secas",
            "cantidadNecesitada": 40, "tipo": "RECURRENTE", "fechaFin": "2026-11-30"}],
         "total": 2}
        """
            .formatted(COMEDOR, LEGUMBRES);
    pedidoGraphQl().andRespond(withSuccess(datos(TRES_ENTIDADES, primeraDeDos), RESPUESTA_GRAPHQL));
    pedidoGraphQl()
        .andExpect(jsonPath("$.variables.conEntidades").value(false))
        .andExpect(jsonPath("$.variables.conNecesidades").value(true))
        .andExpect(jsonPath("$.variables.paginaNecesidades").value(1))
        .andRespond(
            withSuccess(
                """
                {"data": {"necesidades": {"elementos": [
                   {"entidadId": "%s", "subcategoriaId": "%s", "descripcion": "Frazadas",
                    "cantidadNecesitada": 20, "tipo": "EXTRAORDINARIA", "fechaFin": null}],
                 "total": 2}}}
                """
                    .formatted(PARROQUIA, LEGUMBRES),
                RESPUESTA_GRAPHQL));
    sinSesion();

    PublicoEntidadesVista vista = adaptador.entidades();

    apis.verify();
    assertEquals(2, vista.entidades().size());
    assertEquals("Frazadas", vista.entidades().get(1).pedidos().getFirst().que());
  }

  @Test
  void unaFechaMalEscritaFallaComoUnaLlamadaRest() {
    pedidoGraphQl()
        .andRespond(
            withSuccess(
                datos(
                    TRES_ENTIDADES,
                    """
                    {"elementos": [
                       {"entidadId": "%s", "subcategoriaId": "%s", "descripcion": "Lentejas",
                        "cantidadNecesitada": 40, "tipo": "RECURRENTE", "fechaFin": "30/11/2026"}],
                     "total": 1}
                    """
                        .formatted(COMEDOR, LEGUMBRES)),
                RESPUESTA_GRAPHQL));

    RestClientException error = assertThrows(RestClientException.class, adaptador::entidades);

    assertTrue(error.getMessage().contains("fecha mal escrita"));
  }

  /**
   * Con los mismos datos, la pantalla es la misma por REST que por GraphQL: el armado es uno solo.
   */
  @Test
  void conLosMismosDatosLaVistaEsIgualQueLaDelRest() {
    pedidoGraphQl()
        .andRespond(withSuccess(datos(TRES_ENTIDADES, DOS_NECESIDADES), RESPUESTA_GRAPHQL));
    sinSesion();
    PublicoEntidadesVista porGraphQl = adaptador.entidades();
    apis.verify();

    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer rest = MockRestServiceServer.bindTo(builder).build();
    HttpHeaders total = new HttpHeaders();
    total.add("X-Total-Count", "3");
    rest.expect(requestTo(DONACIONES + "/api/entidades/publicas?page=0&size=100"))
        .andRespond(
            withSuccess(
                    """
                    [{"id": "%s", "razonSocial": "%s", "rubro": "Comedor"},
                     {"id": "%s", "razonSocial": "Parroquia Ejemplo", "rubro": "Acción social"},
                     {"id": "%s", "razonSocial": "Club Ejemplo", "rubro": "Club de barrio"}]
                    """
                        .formatted(COMEDOR, NOMBRE_COMEDOR, PARROQUIA, SIN_PEDIDOS),
                    MediaType.APPLICATION_JSON)
                .headers(total));
    rest.expect(requestTo(DONACIONES + "/api/necesidades/publicas"))
        .andRespond(
            withSuccess(
                """
                [{"idEntidad": "%s", "idSubcategoria": "%s", "descripcion": "Lentejas secas",
                  "cantidadNecesitada": 40, "tipo": "RECURRENTE", "fechaFin": "2026-11-30"},
                 {"idEntidad": "%s", "idSubcategoria": "6f1c2c1e-0000-4000-8000-0000000000c2",
                  "descripcion": "Frazadas", "cantidadNecesitada": 20,
                  "tipo": "EXTRAORDINARIA", "fechaFin": null}]
                """
                    .formatted(COMEDOR, LEGUMBRES, PARROQUIA),
                MediaType.APPLICATION_JSON));
    rest.expect(requestTo(DONACIONES + "/api/subcategorias"))
        .andRespond(withStatus(HttpStatus.UNAUTHORIZED));
    sinDestacadas(rest);
    PublicoEntidadesVista porRest =
        new PublicoEntidadesRest(
                ClientesHttp.cliente(builder, DONACIONES, DonacionesApi.class),
                Clock.fixed(Instant.parse("2026-11-10T17:30:00Z"), ZoneOffset.UTC))
            .entidades();

    assertEquals(porRest, porGraphQl);
  }
}
