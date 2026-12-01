package grupo5.cliente.rest;

import grupo5.cliente.rest.DonacionesApi.EntidadPublica;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

/**
 * El GraphQL de solo lectura de Donaciones (SPEC-11; esquema en
 * docs/arquitectura/contratos/donaciones.graphqls), por el gateway. Es un POST con la consulta y
 * sus variables; los records copian solo los campos que pide cada consulta del cliente. Va aparte
 * de {@link DonacionesApi}, que es la API REST y la declara el esqueleto de SPEC-08.
 */
interface DonacionesGraphQlApi {

  @PostExchange(value = "/api/donaciones/graphql", contentType = MediaType.APPLICATION_JSON_VALUE)
  Respuesta<EntidadesYNecesidades> entidadesYNecesidades(@RequestBody Pedido pedido);

  /** El cuerpo de un pedido GraphQL sobre HTTP. */
  record Pedido(String query, Map<String, Object> variables) {}

  /** {@code data} y {@code errors}: con errores, GraphQL responde igual 200. */
  record Respuesta<T>(T data, List<ErrorGraphQl> errors) {}

  record ErrorGraphQl(String message) {}

  /** Las dos raíces públicas que lee Entidades y necesidades; la que no se pidió viene nula. */
  record EntidadesYNecesidades(PaginaEntidades entidades, PaginaNecesidades necesidades) {}

  record PaginaEntidades(List<EntidadPublica> elementos, int total) {}

  record PaginaNecesidades(List<Necesidad> elementos, int total) {}

  /** {@code fechaFin} llega como texto ISO (AAAA-MM-DD): el esquema no tiene escalares propios. */
  record Necesidad(
      UUID entidadId,
      UUID subcategoriaId,
      String descripcion,
      Integer cantidadNecesitada,
      String tipo,
      String fechaFin) {}
}
