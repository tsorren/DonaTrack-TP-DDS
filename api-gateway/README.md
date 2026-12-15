# api-gateway — Entrada única a los servicios

> **Estado:** etapas 1 y 2 del [ADR-E6-02](../docs/adr/20261107-api-gateway-validacion-jwt-en-doble-capa-y-rutas-publicas.md) (`proposed`): rutas, `X-Trace-Id` y validación del JWT. **La validación viene apagada por defecto** (`GATEWAY_SEGURIDAD_HABILITADA=false`): con ella apagada, todas las rutas pasan sin token. Specs: [SPEC-07](../docs/specs/active/SPEC-07-api-gateway-etapa-1.md) (etapa 1) y [SPEC-06](../docs/specs/active/SPEC-06-auth-mvp-keycloak.md), iteración 4 (etapa 2).

## Qué hace

- El cliente usa una sola URL base (`http://localhost:8086`) y las mismas rutas de [`contratos-rest.md`](../docs/arquitectura/contratos-rest.md). El gateway no las reescribe.
- Spring Cloud Gateway Server WebMVC + `common-lib`: mismo `traceId`, mismos logs y mismo formato de error que los servicios.

## Rutas expuestas

La tabla de [`RutasGateway`](src/main/java/grupo5/gateway/RutasGateway.java) es la allowlist de lo que llega a los servicios. Lo que no figura da `404`.

| Servicio | Rutas |
|---|---|
| Donaciones | `/api/{categorias,donaciones,donantes,entidades,items-normalizados,necesidades,personas,asignaciones,subcategorias}/**`, `/api/logistica/proveedores`, `/api/logistica/proveedor-preferido`, `/donaciones-independientes` y `/donaciones-independientes/**` |
| Notificaciones | `/api/notificaciones/**`, `/api/contacto` y `/api/contacto/**` (HB-21) |
| Incentivos | `/api/incentivos/**` |
| Logística | `/api/{camiones,choferes,entregas,rutas}/**`, `/api/logistica/resultados`, `/api/logistica/callback/**`, `/api/logistica/planificaciones/**` |

- `/api/logistica` es de dos servicios: va por ruta completa. Una ruta nueva bajo ese prefijo hay que sumarla a mano.
- Afuera: los alias sin `/api` de Notificaciones, que repiten una ruta ya enrutada.
- `/donaciones-independientes` no lleva `/api` pero no es un alias: es la única ruta del recurso y se enruta tal cual ([ADR del 2026-11-26](../docs/adr/20261126-api-gateway-enruta-donaciones-independientes-sin-prefijo-api.md), `accepted`). Pide token como las demás.

## Rutas públicas

`donatrack.gateway.rutas-publicas` en [`application.yml`](src/main/resources/application.yml) lista lo que pasa sin token (D26), con el formato `"MÉTODO /ruta"`. Se aplica solo con la seguridad encendida. Si una pantalla pública suma una llamada, su ruta entra ahí **y** en el servicio, en el mismo cambio.

- **Se abre la ruta, no el método.** El gateway usa la misma cadena de seguridad de `common-lib` que los servicios, que decide por ruta. El método lo decide el `@PreAuthorize` del servicio (la segunda capa). Por eso `POST /api/contacto` es público y `GET /api/contacto` (el listado del ADMIN) pasa el gateway sin token y lo rechaza Notificaciones con `401`.
- **Las dos capas coinciden por test.** `scripts/tests/test_gateway_seguridad.py` exige que esta lista sea exactamente el conjunto de endpoints `@PreAuthorize(PUBLICO)` de los servicios, más la ruta de GraphQL y la de la foto de recepción (las dos con regla propia, ver abajo), y que cada ruta tenga una ruta expuesta.
- **GraphQL de Donaciones (E7, SPEC-11).** `POST /api/donaciones/graphql` está en la lista y lo enruta la entrada `/api/donaciones/**` de Donaciones, sin una ruta propia. La ruta es pública porque `necesidades` y `entidades` se leen sin token; `donaciones` pide rol, y lo decide el `@PreAuthorize` del resolver con el `Authorization` que el gateway reenvía intacto (`SeguridadGatewayTest` prueba los dos casos). Como se abre la ruta y no el método, `GET /api/donaciones/graphql` también pasa sin token. `[VERIFIED]` (2026-11-20) `test_gateway_seguridad.py` la trata como caso propio, porque detrás no hay un endpoint `@PreAuthorize(PUBLICO)` sino resolvers: exige que el servicio tenga algún resolver público y que ninguno quede sin `@PreAuthorize`. Contrato: [`donaciones-graphql.md`](../docs/arquitectura/contratos/donaciones-graphql.md).
- **Foto de recepción (SPEC-12).** `GET /api/entregas/*/fotos/*` es la única entrada con comodines: cada `*` es un segmento entero, en el lugar de un id. El navegador pide la foto sin token y Logística decide con su `@PreAuthorize`: la entrega sin token solo si la entrega ya se confirmó con esa foto. El test estático exige que una entrada con `*` corresponda a un endpoint con esa clase de regla, y que ninguna use `**`.
- Una entrada mal escrita (método desconocido, ruta sin `/`) corta el arranque.

## Validación del JWT

Con `GATEWAY_SEGURIDAD_HABILITADA=true` el gateway valida firma (JWKS), `exp`, `iss` y `aud` antes de enrutar. Sin token, o con uno inválido, responde `401` con el formato de error unificado; las rutas públicas pasan. El `Authorization` llega intacto al servicio, que vuelve a validarlo (doble capa). Las claves de Keycloak se cachean, así que un IdP caído no corta los pedidos con tokens vigentes.

- El issuer y las claves llegan por `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` y `_JWK_SET_URI`. No se definen en `application.yml`: con valor vacío Spring igual intenta armar el decoder y falla.
- Una ruta que no está en la tabla de arriba da `401` sin token y `404` con token.

- `POST /api/contacto` (HB-21): el cliente liviano manda la IP del navegador en `X-Forwarded-For`. Si el gateway agrega otra detrás, Notificaciones igual cuenta por la primera.

## Encabezados de seguridad

[`EncabezadosDeSeguridad`](src/main/java/grupo5/gateway/seguridad/EncabezadosDeSeguridad.java) (Q03 de E7) pone en todas las respuestas, con la seguridad encendida o apagada:

| Encabezado | Valor |
|---|---|
| `X-Content-Type-Options` | `nosniff` |
| `X-Frame-Options` | `DENY` |
| `Referrer-Policy` | `no-referrer` |
| `Content-Security-Policy` | `default-src 'none'; frame-ancestors 'none'` (el gateway solo devuelve JSON) |
| `Permissions-Policy` | `camera=(), microphone=(), geolocation=()` |
| `Cache-Control` | `no-store`, solo en `/api/**` |
| `Strict-Transport-Security` | `max-age=31536000`. En http el navegador lo ignora; vale cuando haya TLS |

- Es un filtro que corre antes que la cadena de Spring Security, así que el `401` también los lleva.
- Cada uno sale una sola vez y con este valor: el filtro ignora el que trae el servicio en una ruta enrutada y el que pone la cadena de `common-lib` (su `nosniff`, su `DENY` y, solo en `/api/**`, su `Cache-Control`). Fuera de `/api/**` el `Cache-Control` de la cadena pasa tal cual.
- Los valores son constantes de la clase, sin propiedades.

## Rate limiting

Requerimiento 3 de E7 ([ADR](../docs/adr/20261115-rate-limiting-en-el-api-gateway-por-cuenta-o-por-ip.md)). [`LimiteDeSolicitudes`](src/main/java/grupo5/gateway/LimiteDeSolicitudes.java) va primero en cada ruta: cada pedido consume una ficha de su cubeta (token bucket de Bucket4j, guardada en Redis por [`CubetasEnRedis`](src/main/java/grupo5/gateway/CubetasEnRedis.java)). Sin fichas, el gateway contesta `429` y el pedido no llega al servicio.

- **De quién es la cubeta.** De la cuenta (`sub` del JWT) si la seguridad está encendida y validó el token. Si no, de la IP de origen: la de la conexión o, si la conexión viene de un proxy confiable (`GATEWAY_LIMITE_PROXIES_CONFIABLES`, regex), la primera de `X-Forwarded-For`. El cliente liviano manda ahí la IP del navegador en todas las llamadas; sin esa regla, todos los visitantes compartirían la cubeta del cliente liviano.
- **Cupos por minuto**, con recarga gradual. Lecturas (`GET`, `HEAD`, `OPTIONS`) y escrituras por separado:

  | | Lecturas | Escrituras |
  |---|---|---|
  | Por cuenta | 300 | 60 |
  | Por IP | 120 | 30 |

- **La respuesta `429`** trae el error unificado (`ERR-CSR-429`), `Retry-After` en segundos y el `X-Trace-Id`. Las que pasan traen `X-RateLimit-Remaining`. El cliente liviano muestra su página `error/429`.
- Cada rechazo deja un log `[GATEWAY] [RATE-LIMIT]` con el tipo de cubeta (`usuario` o `ip`), sin la IP ni el `sub`.
- `/actuator/**` no consume fichas.
- **Las cubetas viven en Redis** (decisión Q11): todas las réplicas del gateway cuentan contra el mismo cupo. Redis no persiste nada (los contadores son descartables) y borra cada clave 10 s después de que su cubeta se recargó entera.
- **Si Redis no responde, el pedido pasa** (*fail-open*, Q11b). Cada operación (conectar, consumir) espera como máximo `GATEWAY_REDIS_TIMEOUT`. El gateway arranca aunque Redis esté caído y se conecta con el primer pedido. Si no conecta, no reintenta hasta pasado `GATEWAY_REDIS_REINTENTO`, y mientras tanto los pedidos pasan sin esperar. Queda un `WARN` `[GATEWAY] [RATE-LIMIT] [REDIS-NO-DISPONIBLE]`, uno por ventana como máximo, y la métrica M25 (abajo). La alerta del panel es de la tarea O4.
- **Métricas (R3).** Dos contadores de Micrometer, documentados también en [las métricas de negocio](../docs/arquitectura/metricas-de-negocio.md):

  | Id | Nombre | Etiquetas y valores | Qué cuenta |
  |---|---|---|---|
  | M24 | `donatrack.gateway.rate_limit.rechazos` | `ruta`: `donaciones`, `notificaciones`, `incentivos`, `logistica` · `cubeta`: `usuario`, `ip` · `operacion`: `lectura`, `escritura` | Cada pedido que recibió `429`. `cubeta` y `operacion` juntas son el nivel: cuál de los cuatro cupos se agotó |
  | M25 | `donatrack.gateway.redis.fallas` | `tipo`: `timeout`, `error` | Cada pedido que pasó sin límite porque Redis falló. `timeout` si en la cadena de causas hay un timeout (Bucket4j, Lettuce o la JDK); `error` para el resto, incluidos los pedidos que llegan mientras el gateway espera para reintentar la conexión |

  M25 cuenta pedidos, no caídas: mientras Redis está caído crece con el tráfico, así que la alerta va sobre `increase(...) > 0` en una ventana. La `ruta` es el nombre de la ruta del gateway (`RutasGateway`), no el path: así la cantidad de series queda fija (4 × 2 × 2). Una serie aparece la primera vez que se cuenta ese valor. En Prometheus se leen como `donatrack_gateway_rate_limit_rechazos_total` y `donatrack_gateway_redis_fallas_total`, los nombres que usan las alertas de O4 (`observabilidad/grafana/provisioning/alerting/donatrack-alertas.yaml`).

Para probarlo a mano (con los cupos por defecto, la escritura 31 de la misma IP en un minuto da `429`):

```bash
for i in $(seq 1 31); do curl -s -o /dev/null -w "%{http_code} " -X POST http://localhost:8086/api/contacto; done
```

## `X-Trace-Id`

- Si el cliente lo manda con 32 hex en minúscula, el gateway lo adopta, lo manda al servicio y lo devuelve.
- Si falta, el gateway genera uno con el mismo formato.
- Cada pedido deja un log `[GATEWAY]` con el método, la ruta, el servicio y el estado. Con los perfiles `json`, `preprod` o `prod` sale en NDJSON.

## Configuración

| Variable | Por defecto |
|---|---|
| `PORT` | `8086` |
| `DONACIONES_SERVICE_URL` | `http://localhost:8080` |
| `NOTIFICACIONES_SERVICE_URL` | `http://localhost:8081` |
| `INCENTIVOS_SERVICE_URL` | `http://localhost:8082` |
| `LOGISTICA_SERVICE_URL` | `http://localhost:8083` |
| `GATEWAY_SEGURIDAD_HABILITADA` | `false` |
| `GATEWAY_JWT_AUDIENCIA` | `donatrack-api` |
| `GATEWAY_LIMITE_HABILITADO` | `true` |
| `GATEWAY_LIMITE_VENTANA` | `1m` |
| `GATEWAY_LIMITE_LECTURAS_USUARIO` / `GATEWAY_LIMITE_ESCRITURAS_USUARIO` | `300` / `60` |
| `GATEWAY_LIMITE_LECTURAS_IP` / `GATEWAY_LIMITE_ESCRITURAS_IP` | `120` / `30` |
| `GATEWAY_LIMITE_PROXIES_CONFIABLES` | vacío (en Docker Compose: las redes privadas) |
| `GATEWAY_REDIS_HOST` / `GATEWAY_REDIS_PUERTO` | `localhost` / `6379` (en Docker Compose: `redis`) |
| `GATEWAY_REDIS_TIMEOUT` | `100ms` |
| `GATEWAY_REDIS_REINTENTO` | `5s` |

La ventana, los cupos y `GATEWAY_REDIS_TIMEOUT` tienen que ser positivos: con 0 o menos, el gateway no arranca. Para apagar el límite se usa `GATEWAY_LIMITE_HABILITADO=false`.

## Correr y probar

```bash
mvn clean test -pl api-gateway -am
```

`CubetasEnRedisContraRedisTest` levanta un Redis con Testcontainers; sin Docker se saltea (`[DEFERRED_NO_DOCKER]`).

```bash
docker compose up -d redis api-gateway
```

El gateway no depende de Redis para arrancar: sin `redis`, deja pasar todo (*fail-open*).
