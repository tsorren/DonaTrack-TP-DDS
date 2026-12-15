# O5: verificación de punta a punta en Swarm

Tarea O5 del plan de E7: con el stack de Swarm y dos réplicas, seguir pedidos reales por las tres señales (trazas en
Tempo, logs en Loki y métricas en Prometheus). Depende de O6 (#1020) y O6b (#1021), que conectan los módulos a
`otel-lgtm` por OTLP, de #1022 (Entidades lee por el GraphQL de Donaciones) y de #1023 (cubetas de los histogramas).
No cambia código.

El ADR de referencia es el de [observabilidad](../../adr/20261118-observabilidad-con-opentelemetry-y-grafana-otel-lgtm.md);
cómo se arma el `traceId` está en [`logging-trazabilidad.md`](../../arquitectura/logging-trazabilidad.md).

## Entorno

- 01/12/2026, pedidos entre las 20:18 y las 20:25 (hora de Buenos Aires).
- Docker 29.4.3 sobre Windows, Swarm de un nodo, 16 CPU y 7,6 GiB.
- Imágenes de GHCR `:entrega_7` resueltas con `scripts/resolver-imagenes-ghcr.sh`: los seis módulos del 01/12 entre
  las 21:47:31 y las 21:47:47 UTC, posteriores al merge de #1023; Keycloak del 28/11 (`auth-service/` no cambió desde
  el 27/11).
- Commit `8d61f5ec5` (esta rama: `ENTREGA_7` en `6cb859e44` más el arreglo de Loki descripto en Hallazgos),
  desplegado con `DONATRACK_REPLICAS=2 scripts/swarm/desplegar.sh`. Convergió en unos 105 s.
- `scripts/swarm/verificar-replicas.sh --sin-desplegar`: todas las comprobaciones pasaron. Memoria total del stack:
  5614 MiB, sin `OOMKilled`.

Las consultas se hicieron desde el contenedor de `otel-lgtm` (`docker exec ... curl`), contra Prometheus (9090),
Tempo (3200) y Loki (3100). Los pedidos internos salieron de un contenedor `curlimages/curl` en
`donatrack_preprod-network`.

## Resumen

| Señal o escenario | Cómo | Resultado |
|---|---|---|
| Métricas de los seis módulos | `process_start_time_seconds` | `[VERIFIED]` 12 series, réplicas 1 y 2; cubetas de #1023 presentes |
| Trazas y logs por servicio | Valores de `service.name` en Tempo y `service_name` en Loki | `[VERIFIED]` cinco módulos; el cliente liviano solo manda métricas (O6b) |
| Control (4c) | `GET /api/donaciones/contadores` por el gateway, con `X-Trace-Id` propio | `[VERIFIED]` un árbol gateway → Donaciones; logs de las mismas réplicas |
| Traza principal (4a) | `GET /publico-entidades` en el cliente liviano | `[VERIFIED]` gateway → Donaciones con la operación GraphQL; mismo id en la respuesta, Tempo, Loki |
| Tramo asíncrono (4b) | Alta de donación y reclasificación de su ítem por el gateway | `[VERIFIED]` Donaciones publica con el id; Incentivos consume sin él (hallazgo) |

## Las tres señales de todos los servicios

```promql
count by (service_name, instance) (process_start_time_seconds)
count by (le) (http_server_requests_seconds_bucket)
```

`[VERIFIED]` 12 series de los seis módulos, cada uno con `instance="1"` e `instance="2"`, más RabbitMQ. `le` tiene 9
valores (de 0.025 a 5 y `+Inf`) en los seis, así que las imágenes traen #1023.

```text
GET /api/search/tag/service.name/values      (Tempo)
GET /loki/api/v1/label/service_name/values   (Loki)
```

`[VERIFIED]` Los dos devuelven `api-gateway`, `donaciones-service`, `incentivos-service`, `logistica-service` y
`notificaciones-service`. Falta `cliente-liviano` por diseño: O6b le dio solo métricas OTLP.

Para buscar un `traceId` en Loki hay que filtrar por la metadata estructurada, porque el id no está en el texto del log:

```logql
{service_name=~".+"} | trace_id="<traceId>"
```

`[VERIFIED]` Con `|= "<traceId>"` las mismas búsquedas devuelven 0 resultados.

## Control

```bash
T3=$(openssl rand -hex 16)
docker run --rm --network donatrack_preprod-network curlimages/curl -s -o /dev/null -D - \
  -H "X-Trace-Id: $T3" http://api-gateway:8086/api/donaciones/contadores
```

`T3=49b1f99b067722dcaec237232a2dabed`. `[VERIFIED]` Respuesta `200` con el mismo `X-Trace-Id`.

- Tempo (`/api/traces/<T3>`): 12 spans en un solo árbol, `http get /api/donaciones/**` del gateway (réplica 2) y
  `http get /api/donaciones/contadores` de Donaciones (réplica 1), cada uno con sus spans de Spring Security.
- Loki: 1 línea del gateway (réplica 2) y 2 de Donaciones (réplica 1), todas con `trace_id` igual a `T3`.

La raíz del gateway tiene un padre que no está en la traza. Es lo esperado: `XTraceIdPropagator` adopta el
`X-Trace-Id` armando un padre remoto con un `spanId` nuevo, como explica su javadoc.

## Traza principal

`TraceIdFiltro` del cliente liviano genera el `traceId` en cada pedido del navegador (no adopta uno entrante) y
`ClientesHttp` lo pasa al gateway en `X-Trace-Id`.

```bash
curl -s -o /dev/null -D - http://localhost:8090/publico-entidades
```

`T1=8fcebbabe80c4172aa847e3a15865258`. `[VERIFIED]` Respuesta `200` sin sesión.

Tempo, 24 spans con dos raíces, una por cada llamada del cliente liviano al gateway:

| Raíz | Servicios y réplicas | Resultado |
|---|---|---|
| `http post /api/donaciones/**` | gateway 1 → Donaciones 2 (`/api/donaciones/graphql`) | `200`, 2722 ms; spans `graphql query`, `graphql field entidades` y `graphql field necesidades` |
| `http get` | gateway 1 (`/api/subcategorias`, `uri=UNKNOWN`) | `401`, esperado: un visitante no ve subcategorías (`ArmadoDeEntidadesPublicas`) |

- Loki: 1 línea del gateway (réplica 1) y 3 de Donaciones (réplica 2), con `trace_id` igual a `T1`.
- Prometheus: `http_server_requests_seconds_count` vale 1 en `cliente-liviano` (`/publico-entidades`), en el gateway
  (`/api/donaciones/**` y el `401` con `uri="UNKNOWN"`) y en `donaciones-service` (`/api/donaciones/graphql`), en las
  mismas réplicas que Tempo. `graphql_request_seconds_count` y `graphql_datafetcher_seconds_count` (`entidades` y
  `necesidades`) valen 1 en Donaciones, réplica 2.

`increase(...[5m])` da 0 en estas series porque nacieron con estos mismos pedidos: es el mismo efecto que el hallazgo
de M24 en la [evidencia de O7](o7-verificacion-alertas.md).

`[VERIFIED]` `T1` es el mismo en la respuesta, en Tempo y en Loki.

## Tramo asíncrono

Token ADMIN de `donatrack-pruebas` pedido como `pedir_token` de `scripts/swarm/humo-jwt.sh` (secreto por stdin, sin
imprimirlo). No había donantes sembrados: se crearon una persona y un donante con los cuerpos del setup de
[`postman/flujo-3-donacion-normalizacion-segmentacion.json`](../../../postman/flujo-3-donacion-normalizacion-segmentacion.json).

1. `POST /api/donaciones` por el gateway, con un ítem "Frutas" y `X-Trace-Id: T2`
   (`T2=45e0dcdc94e395a5357bc9d5d489d987`): `201`, mismo id devuelto. La normalización corre en
   `ProcesadorDeDonaciones.procesar` (`@Async`) y el ítem quedó pendiente de revisión.
2. Camino B de la misma colección: `PATCH /api/items-normalizados/{id}` con `RECHAZADO` y la subcategoría Frutas,
   con el mismo `T2`: `200`. Donaciones segmenta y publica en ese pedido.

Resultados:

- Tempo: dos raíces del gateway (réplica 2), una por pedido, cada una con su hijo en Donaciones (réplicas 1 y 2). No
  hay spans de RabbitMQ ni de Incentivos. `[VERIFIED]`
- Loki con `trace_id` igual a `T2`: gateway y Donaciones, incluida
  `Publicando evento en donaciones.exchange con routingKey=donacion.segmentada.v1`. `[VERIFIED]`
- Incentivos (réplica 1) consumió el evento: `Evento donacion.segmentada recibido (donante 50cb9c85-…)`, el donante
  creado para la prueba. La línea no tiene `trace_id` en Loki ni `traceId` en la consola. `[VERIFIED]`
- `donatrack_donaciones_registradas_total{perecedera="si"}` (M01) vale 1 en Donaciones, réplica 1, la que atendió el
  alta en Tempo. `[VERIFIED]`

## Hallazgos

### Loki no contestaba consultas en Swarm (resuelto en este PR)

`[VERIFIED]` Con el puerto 3000 de `otel-lgtm` publicado en modo `ingress`, Loki recibía logs pero no contestaba
consultas, ni por la API ni desde Grafana. La primera interfaz del contenedor era la de la red `ingress` y Loki
anunciaba su scheduler en esa IP, que no es alcanzable desde el propio contenedor: 0 queriers conectados. En compose
hay una sola red y no pasa. El commit `8d61f5ec5` publica el 3000 en modo `host` en `docker-stack.override.yml`; Loki
pasa a anunciar la IP del overlay y las consultas contestan en milisegundos. Volver a `ingress` reproduce la falla.

### El tramo asíncrono no se sigue por `traceId` en Loki

`[VERIFIED]` El id viaja en el encabezado `X-Trace-Id` del mensaje (`DonacionesEventPublisher`), pero en Loki solo
se encuentra lo que corre dentro de un span de OpenTelemetry:

- El `OpenTelemetryAppender` de `common-lib/src/main/resources/logback-spring.xml` toma `trace_id` del contexto de
  OpenTelemetry y no lee el MDC.
- La línea `@Async` del paso 1 sale en la consola con `traceId` igual a `T2` (hilo `task-2`: `MdcTaskDecorator`
  propaga el MDC), pero en Loki sin `trace_id` ni ningún campo con el id.
- `IncentivosEventosListener` ni siquiera restaura el `X-Trace-Id` en el MDC.

`[INFERRED]` Los listeners que sí lo restauran (`EntregaSolicitadaEventListener` de Logística y `CuentaEventListener`
de Notificaciones) lo hacen solo en el MDC, así que su línea aparece con el id en `docker service logs`, pero no en
Loki. No se disparó el flujo Donaciones → Logística, que necesita una asignación completa.

`[PROPOSED]` Dos arreglos, los dos en common-lib (dueño a definir por Tadeo):

1. El más barato: que el appender OTLP capture el `traceId` del MDC, para buscar los logs asíncronos en Loki.
2. Encender la observación de Spring AMQP solo en Donaciones → Logística y Donaciones → Notificaciones, con un
   `RabbitTemplate` y una fábrica de listeners observados que se inyectan donde hacen falta, apagados por defecto, y
   el `X-Trace-Id` manual en un único `MessagePostProcessor`. El tramo aparecería en Tempo.

### Siembra de Notificaciones con dos réplicas

`[VERIFIED]` En el arranque, una réplica de `notificaciones-service` falló con `duplicate key ... persona_pkey`: las dos
siembran datos a la vez y una choca. Swarm reinició la tarea y se recuperó sola. `[PROPOSED]` Documentarlo en
`scripts/swarm/README.md` o hacer idempotente la siembra.

## Lo que no se verificó

- Los tramos Donaciones → Logística y Donaciones → Notificaciones: su conclusión es `[INFERRED]` (ver Hallazgos).
- Trazas y logs del cliente liviano: no los exporta (O6b).
- Los pedidos dejaron en el preprod la persona y el donante de prueba y la donación `4f39c362-…`.
