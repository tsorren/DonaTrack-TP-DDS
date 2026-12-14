package grupo5.cliente.rest;

import static grupo5.cliente.rest.Comun.ARGENTINA;

import grupo5.cliente.puertos.PublicoEntidadesPuerto;
import grupo5.cliente.rest.DonacionesApi.EntidadPublica;
import grupo5.cliente.rest.DonacionesApi.NecesidadPublica;
import grupo5.cliente.rest.DonacionesGraphQlApi.EntidadesYNecesidades;
import grupo5.cliente.rest.DonacionesGraphQlApi.Necesidad;
import grupo5.cliente.rest.DonacionesGraphQlApi.Pedido;
import grupo5.cliente.rest.DonacionesGraphQlApi.Respuesta;
import grupo5.cliente.vistas.PublicoEntidadesVista;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

/**
 * Entidades y necesidades con el GraphQL de solo lectura de Donaciones (SPEC-11): un solo POST pide
 * las dos raíces públicas, {@code entidades} y {@code necesidades}, con solo los campos que muestra
 * la pantalla. El REST hacía dos llamadas. Cada raíz da hasta 50 por página: mientras falte alguna,
 * se vuelve a pedir solo la que falta. Las subcategorías siguen por REST, porque el esquema no las
 * tiene; el armado de la vista es el mismo que el del REST ({@link ArmadoDeEntidadesPublicas}).
 */
@Component
@ConditionalOnProperty(name = "cliente.datos.publico-entidades", havingValue = "graphql")
class PublicoEntidadesGraphQl implements PublicoEntidadesPuerto {

  private static final Logger LOG = LoggerFactory.getLogger(PublicoEntidadesGraphQl.class);

  /** El tope de {@code tamanio} de las consultas raíz (SPEC-11, G3). */
  static final int POR_PAGINA = 50;

  /**
   * Cuántos pedidos como mucho por pantalla: hasta 1000 entidades y 1000 necesidades. Si una API
   * con un total que nunca se alcanza respondiera siempre lo mismo, la pantalla no queda colgada.
   */
  static final int MAXIMO_DE_PEDIDOS = 20;

  /**
   * Las dos raíces en un pedido. {@code @include} deja afuera la que ya se leyó entera; el orden lo
   * fija el servicio (entidades por razón social, necesidades por descripción). Es idéntica a la
   * publicada en {@code docs/arquitectura/contratos/consultas-del-cliente/}, que Donaciones valida
   * contra su esquema y sus límites (DTI-46, ítem 15).
   */
  static final String CONSULTA =
      """
      query EntidadesYNecesidades(
        $conEntidades: Boolean!, $paginaEntidades: Int!,
        $conNecesidades: Boolean!, $paginaNecesidades: Int!, $tamanio: Int!
      ) {
        entidades(pagina: $paginaEntidades, tamanio: $tamanio) @include(if: $conEntidades) {
          elementos { id razonSocial rubro }
          total
        }
        necesidades(pagina: $paginaNecesidades, tamanio: $tamanio) @include(if: $conNecesidades) {
          elementos { entidadId subcategoriaId descripcion cantidadNecesitada tipo fechaFin }
          total
        }
      }
      """;

  private final DonacionesGraphQlApi graphQl;
  private final DonacionesApi api;
  private final Clock reloj;

  PublicoEntidadesGraphQl(DonacionesGraphQlApi graphQl, DonacionesApi api, Clock reloj) {
    this.graphQl = graphQl;
    this.api = api;
    this.reloj = reloj.withZone(ARGENTINA);
  }

  @Override
  public PublicoEntidadesVista entidades() {
    List<EntidadPublica> entidades = new ArrayList<>();
    List<NecesidadPublica> necesidades = new ArrayList<>();
    long total = 0;
    boolean faltanEntidades = true;
    boolean faltanNecesidades = true;
    int paginaEntidades = 0;
    int paginaNecesidades = 0;
    for (int pedidos = 0;
        (faltanEntidades || faltanNecesidades) && pedidos < MAXIMO_DE_PEDIDOS;
        pedidos++) {
      EntidadesYNecesidades datos =
          consultar(faltanEntidades, paginaEntidades, faltanNecesidades, paginaNecesidades);
      if (faltanEntidades) {
        var pagina = datos.entidades();
        entidades.addAll(pagina.elementos());
        total = pagina.total();
        faltanEntidades = !pagina.elementos().isEmpty() && entidades.size() < pagina.total();
        paginaEntidades++;
      }
      if (faltanNecesidades) {
        var pagina = datos.necesidades();
        pagina.elementos().stream()
            .map(PublicoEntidadesGraphQl::necesidad)
            .forEach(necesidades::add);
        faltanNecesidades = !pagina.elementos().isEmpty() && necesidades.size() < pagina.total();
        paginaNecesidades++;
      }
    }
    if (faltanEntidades || faltanNecesidades) {
      LOG.warn(
          "Entidades y necesidades cortó a los {} pedidos: se muestran {} entidades y {} necesidades",
          MAXIMO_DE_PEDIDOS,
          entidades.size(),
          necesidades.size());
    }
    return ArmadoDeEntidadesPublicas.vista(
        entidades,
        total,
        necesidades,
        ArmadoDeEntidadesPublicas.subcategorias(api),
        ArmadoDeEntidadesPublicas.entregas(api),
        LocalDate.now(reloj));
  }

  /**
   * Un pedido. GraphQL responde 200 aun con errores (un límite superado, un campo que falló): con
   * cualquier error, o sin la raíz pedida, la llamada falla como una de REST y la pantalla muestra
   * su página de falla.
   */
  private EntidadesYNecesidades consultar(
      boolean conEntidades, int paginaEntidades, boolean conNecesidades, int paginaNecesidades) {
    Respuesta<EntidadesYNecesidades> respuesta =
        graphQl.entidadesYNecesidades(
            new Pedido(
                CONSULTA,
                Map.of(
                    "conEntidades", conEntidades,
                    "paginaEntidades", paginaEntidades,
                    "conNecesidades", conNecesidades,
                    "paginaNecesidades", paginaNecesidades,
                    "tamanio", POR_PAGINA)));
    if (respuesta == null) {
      throw new RestClientException("El GraphQL de Donaciones respondió vacío");
    }
    if (respuesta.errors() != null && !respuesta.errors().isEmpty()) {
      throw new RestClientException(
          "El GraphQL de Donaciones respondió con errores: "
              + respuesta.errors().getFirst().message());
    }
    EntidadesYNecesidades datos = respuesta.data();
    if (datos == null
        || (conEntidades && datos.entidades() == null)
        || (conNecesidades && datos.necesidades() == null)) {
      throw new RestClientException("El GraphQL de Donaciones no trajo lo pedido");
    }
    return datos;
  }

  /**
   * La necesidad con la forma de la REST; {@code fechaFin} llega como texto ISO. Una fecha mal
   * escrita falla como una llamada REST, con la página de falla, y no como un error interno.
   */
  private static NecesidadPublica necesidad(Necesidad n) {
    return new NecesidadPublica(
        null,
        n.entidadId(),
        n.subcategoriaId(),
        n.descripcion(),
        n.cantidadNecesitada(),
        n.tipo(),
        fecha(n.fechaFin()));
  }

  // llega como string, no datatype en el json o en GraphQL
  private static LocalDate fecha(String iso) {
    if (iso == null) {
      return null;
    }
    try {
      return LocalDate.parse(iso);
    } catch (DateTimeParseException malEscrita) {
      throw new RestClientException(
          "El GraphQL de Donaciones trajo una fecha mal escrita: " + iso, malEscrita);
    }
  }
}
