package grupo5.cliente.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import grupo5.cliente.vistas.PublicoMapaVista;
import grupo5.cliente.vistas.PublicoMapaVista.Estacion;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** El mapa de entregadas contra respuestas de ejemplo del mapa público de Logística. */
class PublicoMapaRestTest {

  private static final String LOGISTICA = "http://logistica";

  /** El último mes hasta "hoy" (10 de noviembre de 2026), con el tope de 200. */
  private static final String MAPA_DEL_MES =
      LOGISTICA + "/api/entregas/mapa?desde=2026-10-11&hasta=2026-11-10&limite=200";

  private MockRestServiceServer apis;
  private PublicoMapaRest adaptador;

  @BeforeEach
  void armar() {
    RestClient.Builder builder = RestClient.builder();
    apis = MockRestServiceServer.bindTo(builder).build();
    Clock hoy = Clock.fixed(Instant.parse("2026-11-10T17:30:00Z"), ZoneOffset.UTC);
    adaptador =
        new PublicoMapaRest(ClientesHttp.cliente(builder, LOGISTICA, LogisticaApi.class), hoy);
  }

  /** Cuatro entregas del último mes: dos en el mismo lugar, una sin nombre y una sin fecha. */
  private PublicoMapaVista mapaConCuatroEntregas() {
    apis.expect(requestTo(MAPA_DEL_MES))
        .andRespond(
            withSuccess(
                """
                [{"idEntrega": "00000000-0000-4000-8000-000000000001", "latitud": -34.6037,
                  "longitud": -58.3816, "localidad": "Palermo", "provincia": "Buenos Aires",
                  "fechaEntrega": "2026-11-02T15:00:00Z", "pesoTotalKG": 12.5},
                 {"idEntrega": "00000000-0000-4000-8000-000000000002", "latitud": -34.60371,
                  "longitud": -58.38162, "localidad": "Palermo", "provincia": "Buenos Aires",
                  "fechaEntrega": "2026-11-09T15:00:00Z", "pesoTotalKG": 0},
                 {"idEntrega": "00000000-0000-4000-8000-000000000003", "latitud": -34.7,
                  "longitud": -58.5, "localidad": null, "provincia": null,
                  "fechaEntrega": "2026-10-20T15:00:00Z", "pesoTotalKG": 3},
                 {"idEntrega": "00000000-0000-4000-8000-000000000005", "latitud": -34.9,
                  "longitud": -58.7, "localidad": "Sin fecha", "fechaEntrega": null}]
                """,
                MediaType.APPLICATION_JSON));

    PublicoMapaVista mapa = adaptador.mapa(null);

    apis.verify();
    return mapa;
  }

  @Test
  void agrupaLasEntregasDelUltimoMesPorLugar() {
    PublicoMapaVista mapa = mapaConCuatroEntregas();

    assertEquals(2, mapa.estaciones().size());
    Estacion palermo = mapa.estaciones().getFirst();
    assertEquals(1, palermo.numero());
    assertEquals("Palermo", palermo.nombre());
    assertEquals("Buenos Aires", palermo.barrio());
    assertEquals(-34.6037, palermo.lat(), 0.0001);
    assertTrue(palermo.pide().isEmpty());
    assertEquals(2, palermo.entregas().size());
    assertEquals("Entrega confirmada", palermo.entregas().getFirst().que());
    assertEquals("9 de noviembre", palermo.entregas().getFirst().dia());
    assertEquals("Entrega de 12,5 kg", palermo.entregas().get(1).que());
    assertEquals("2026-11-02", palermo.entregas().get(1).fecha());
    assertNull(palermo.entregas().getFirst().foto());
    assertNull(palermo.entregas().getFirst().cat());
    Estacion sinNombre = mapa.estaciones().get(1);
    assertEquals(2, sinNombre.numero());
    assertEquals("Lugar sin nombre", sinNombre.nombre());
    assertEquals("", sinNombre.barrio());
  }

  @Test
  void diceElRangoLoQueNoSabeYCuantasEntregasHuboEnElPeriodo() {
    PublicoMapaVista mapa = mapaConCuatroEntregas();

    assertEquals(3, mapa.todas().size());
    assertEquals("del 11 de octubre al 10 de noviembre de 2026", mapa.rango());
    assertEquals("10 de noviembre de 2026, 14:30", mapa.actualizado());
    assertFalse(mapa.conEntidades());
    assertFalse(mapa.conCategorias());
    // Sin nota: lo que falta mostrar no se anuncia en la pantalla.
    assertNull(mapa.nota());
    assertEquals(3, mapa.delPeriodo());
    assertFalse(mapa.conTope());
  }

  @Test
  void conMasEntregasQueElTopeLaCifraUsaElTotalDeLaCabecera() {
    apis.expect(requestTo(MAPA_DEL_MES))
        .andRespond(
            withSuccess(
                    """
                    [{"idEntrega": "00000000-0000-4000-8000-000000000001", "latitud": -34.6037,
                      "longitud": -58.3816, "localidad": "Palermo", "provincia": "Buenos Aires",
                      "fechaEntrega": "2026-11-02T15:00:00Z", "pesoTotalKG": 12.5}]
                    """,
                    MediaType.APPLICATION_JSON)
                .header("X-Total-Count", "340"));

    PublicoMapaVista mapa = adaptador.mapa(null);

    apis.verify();
    assertEquals(340, mapa.delPeriodo());
    assertTrue(mapa.conTope());
    assertEquals(1, mapa.todas().size());
  }

  @Test
  void unaCabeceraMalEscritaCuentaLasQueLlegaron() {
    apis.expect(requestTo(MAPA_DEL_MES))
        .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON).header("X-Total-Count", "x"));

    assertEquals(0, adaptador.mapa(null).delPeriodo());
  }

  @Test
  void sinEntregasElMapaVaVacio() {
    apis.expect(requestTo(MAPA_DEL_MES)).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

    assertTrue(adaptador.mapa(null).estaciones().isEmpty());
  }

  @Test
  void conLogisticaCaidaLaFallaSale() {
    apis.expect(requestTo(MAPA_DEL_MES)).andRespond(withServerError());

    assertThrows(RestClientException.class, () -> adaptador.mapa(null));
  }
}
