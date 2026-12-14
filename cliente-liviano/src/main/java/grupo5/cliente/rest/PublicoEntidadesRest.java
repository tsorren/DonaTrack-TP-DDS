package grupo5.cliente.rest;

import static grupo5.cliente.rest.Comun.ARGENTINA;

import grupo5.cliente.puertos.PublicoEntidadesPuerto;
import grupo5.cliente.vistas.PublicoEntidadesVista;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/**
 * Entidades y necesidades con los datos públicos de Donaciones por REST: las entidades activas
 * ({@code /api/entidades/publicas}, el total en {@code X-Total-Count}) y todas las necesidades
 * vigentes, en dos llamadas, y las destacadas del mes (las entregas de cada entidad). El armado de
 * la vista, lo que se muestra y lo que no, está en {@link ArmadoDeEntidadesPublicas}, compartido
 * con el adaptador GraphQL.
 */
// @Primary solo para el análisis estático (S9352): la propiedad ya deja un único adaptador activo.
@Component
@Primary
@ConditionalOnProperty(name = "cliente.datos.publico-entidades", havingValue = "rest")
class PublicoEntidadesRest implements PublicoEntidadesPuerto {

  /** El máximo que da {@code /api/entidades/publicas} en una página. */
  private static final String POR_PAGINA = "100";

  private final DonacionesApi api;
  private final Clock reloj;

  PublicoEntidadesRest(DonacionesApi api, Clock reloj) {
    this.api = api;
    this.reloj = reloj.withZone(ARGENTINA);
  }

  // ponytail: las primeras 100 entidades activas; con más, paginar por X-Total-Count.
  @Override
  public PublicoEntidadesVista entidades() {
    MultiValueMap<String, String> filtros = new LinkedMultiValueMap<>();
    filtros.add("page", "0");
    filtros.add("size", POR_PAGINA);
    ResponseEntity<List<DonacionesApi.EntidadPublica>> respuesta = api.entidadesPublicas(filtros);
    List<DonacionesApi.EntidadPublica> publicas =
        respuesta.getBody() == null ? List.of() : respuesta.getBody();
    List<DonacionesApi.NecesidadPublica> necesidades = api.necesidadesPublicas(null);
    return ArmadoDeEntidadesPublicas.vista(
        publicas,
        total(respuesta, publicas.size()),
        necesidades,
        ArmadoDeEntidadesPublicas.subcategorias(api),
        ArmadoDeEntidadesPublicas.entregas(api),
        LocalDate.now(reloj));
  }

  private static long total(ResponseEntity<?> respuesta, int enLaPagina) {
    String total = respuesta.getHeaders().getFirst("X-Total-Count");
    try {
      return total == null ? enLaPagina : Long.parseLong(total);
    } catch (NumberFormatException malEscrito) {
      return enLaPagina;
    }
  }
}
