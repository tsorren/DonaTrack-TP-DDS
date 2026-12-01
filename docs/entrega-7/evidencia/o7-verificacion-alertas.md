# O7: verificación de las alertas M26, M24 y M25 en Swarm

Tarea O7 del plan de E7: con el script de caos y el stack de Swarm, verificar que la alerta de reinicios (M26)
salta y que M24 (rechazos del rate limiting) y M25 (fallas de Redis) se ven en Grafana. Depende de O6 (#1020) y
O6b (#1021), que conectan los seis módulos a `otel-lgtm` por OTLP.

Las alertas son las de [`donatrack-alertas.yaml`](../../../observabilidad/grafana/provisioning/alerting/donatrack-alertas.yaml)
(O4); los ADR, el de [despliegue en Docker Swarm](../../adr/20261118-despliegue-en-docker-swarm-de-un-nodo-con-replicas.md)
("Prueba del autorestart") y el de [observabilidad](../../adr/20261118-observabilidad-con-opentelemetry-y-grafana-otel-lgtm.md)
("Alertas").

## Entorno

- 30/11/2026, entre las 21:13 y las 22:28 (hora de Buenos Aires): réplicas y M26. M24 y M25 se repitieron el
  01/12/2026, entre las 17:40 y las 17:54, con el stack desplegado de la misma forma, para guardar la salida
  completa de cada prueba.
- Docker Desktop 29.7.2 sobre Windows, Swarm de un nodo, 16 CPU y 15,3 GiB.
- Commit `a6dd4c39b` (rama de O6b, que incluía O6), desplegado con `DONATRACK_REPLICAS=2 scripts/swarm/desplegar.sh`.
- `scripts/swarm/verificar-replicas.sh --sin-desplegar`: todas las comprobaciones pasaron (12 réplicas sanas de los
  seis módulos, la sesión del cliente liviano pasa de una réplica a la otra). Memoria total del stack en esa muestra:
  5411 MiB.

`[VERIFIED]` El código probado equivale a `ENTREGA_7` después del merge de #1020 y #1021 (`76d92046`): la única
diferencia es `management.otlp.metrics.export.enabled=false` en el `application.properties` del cliente liviano,
que el preprod, y por lo tanto el stack, pisa con `MANAGEMENT_OTLP_METRICS_EXPORT_ENABLED=true`.

## Resumen

| Alerta | Cómo se provocó | Resultado |
|---|---|---|
| M26, reinicios | `caos.sh incentivos-service matar` | `[VERIFIED]` *Pending* y después *Firing* |
| M24, rate limiting | Dos ráfagas de 200 pedidos, cada una desde otra IP | `[VERIFIED]` *Firing* con la segunda ráfaga; la primera no la dispara (hallazgo) |
| M25, Redis | Redis en 0 réplicas y un pedido por segundo durante un minuto | `[VERIFIED]` *Firing*; los 60 pedidos dieron `200` y el gateway siguió sano |

## Las métricas llegan de los seis módulos

En Grafana, Explore, Prometheus:

```promql
count by (service_name, instance) (process_start_time_seconds)
```

`[VERIFIED]` 12 series con valor 1: `api-gateway`, `cliente-liviano`, `donaciones-service`, `incentivos-service`,
`logistica-service` y `notificaciones-service`, cada uno con `instance="1"` e `instance="2"`, más la de RabbitMQ.
`instance` es el slot de la tarea de Swarm (`service.instance.id={{.Task.Slot}}` en `docker-stack.override.yml`).

## M26: reinicios

```bash
scripts/swarm/caos.sh incentivos-service matar
```

Se corrió dos veces. Las dos terminaron en `Todo OK`:

| Corrida | Swarm sacó la réplica | Otra vez en 2/2 | Pedidos fallidos (liveness por la VIP) |
|---|---|---|---|
| 21:24 | al segundo | a los 28 s | 0 de 19 |
| 22:15 | al instante (`task: non-zero exit (137)`) | a los 27 s | 0 de 19 |

En Prometheus, después de la primera corrida:

- `time() - process_start_time_seconds{service_name="incentivos-service"}`: `[VERIFIED]` el tiempo vivo de la réplica
  con `instance="1"` cayó de unos 680 s a casi 0 a las 21:24; la de `instance="2"` siguió subiendo sin cortes.
- `changes(process_start_time_seconds{service_name="incentivos-service"}[10m])`: `[VERIFIED]` pasó de 0 a 1 en
  `instance="1"` y siguió en 0 en `instance="2"`.

La réplica nueva sigue en la misma serie porque hereda el slot. Con un id distinto en cada arranque, `changes()`
daría 0 y M26 no saltaría.

La consulta de la regla, `sum by (job, service_name, instance) (changes(process_start_time_seconds[10m]))`, dio 1
para `incentivos-service` de 21:24 a 21:33 y otra vez desde las 22:15. `[VERIFIED]` Después de la segunda corrida,
M26 pasó a *Pending* y, a las 22:16, a *Firing*.

`Insufficient evidence to determine` si M26 saltó también con la primera corrida: el Grafana de `otel-lgtm` no
mostró el historial de estados y, cuando se miró, la ventana de 10 minutos ya había pasado.

## M24: rechazos del rate limiting

Ráfaga de 200 lecturas desde una IP de prueba (la segunda ráfaga, igual con `198.19.7.8`), a una ruta pública (no necesita token con el JWT encendido en Swarm):

```bash
docker run --rm --network donatrack_preprod-network --entrypoint sh curlimages/curl -c 'for i in $(seq 200); do curl -s -o /dev/null -w "%{http_code}\n" -H "X-Forwarded-For: 198.19.7.7" http://api-gateway:8086/api/donaciones/contadores; done | sort | uniq -c'
```

Resultados del 01/12 (la corrida del 30/11 dio lo mismo: 128 `200` y 72 `429`, `increase` en 0 y después en 77,4):

| Ráfaga | IP | Respuestas | `sum(increase(donatrack_gateway_rate_limit_rechazos_total[5m]))` | M24 |
|---|---|---|---|---|
| 1.ª, 17:41 | `198.19.7.7` | 129 `200` y 71 `429` | 0 (a las 17:42) | *Normal* |
| 2.ª, 17:47 | `198.19.7.8` | 126 `200` y 74 `429` | 77,9 | *Pending* a las 17:48 y *Firing* desde las 17:49 |

Pasan unos 125 y no 120 (el cupo de lecturas por IP) porque la cubeta se recarga durante la ráfaga. Que haya `429`
confirma que Redis estaba conectado.

### Hallazgo: M24 no salta con la primera ráfaga después de un arranque

`[VERIFIED]` Con la primera ráfaga, la serie `donatrack_gateway_rate_limit_rechazos_total` aparece en Prometheus,
pero `increase(...[5m])` da 0 y M24 queda en *Normal*. Con la segunda ráfaga, la misma consulta da 77,4 (30/11) y 77,9 (01/12), y M24 salta. Pasó igual en las dos corridas.

`[INFERRED]` El contador se registra en `LimiteDeSolicitudes` con el primer `429` (ver
[`metricas-de-negocio.md`](../../arquitectura/metricas-de-negocio.md)). Las métricas se mandan cada 15 s, así que el
primer dato de la serie ya trae todos los rechazos de la ráfaga, y `increase` no cuenta el valor inicial de una serie
nueva. Pasa después de cada arranque o reemplazo de una réplica del gateway, y por cada combinación de etiquetas
(`ruta`, `cubeta`, `operacion`) que todavía no tuvo rechazos.

`[PROPOSED]` Registrar el contador en 0 al arrancar el gateway con sus etiquetas conocidas (son a lo sumo 16 series),
en vez de crearlo con el primer rechazo. Le corresponde a R3 (métricas M24 y M25).

## M25: Redis caído

```bash
docker service scale donatrack_redis=0
docker run --rm --network donatrack_preprod-network --entrypoint sh curlimages/curl -c 'for i in $(seq 60); do curl -s -o /dev/null -w "%{http_code}\n" http://api-gateway:8086/api/donaciones/contadores; sleep 1; done | sort | uniq -c'
docker service scale donatrack_redis=1
```

`[VERIFIED]` Resultados del 01/12:

- Los 60 pedidos con Redis en 0 réplicas (el último terminó a las 17:50:33): **60 `200`**. Ninguno recibió `429` ni error:
  el gateway deja pasar el tráfico sin límite (*fail-open*).
- Control del gateway a las 17:50:44, con Redis todavía en `0/0`: `donatrack_api-gateway` en **2/2**,
  `/actuator/health/liveness` y `/actuator/health/readiness` respondieron `200` con `{"status":"UP"}`.
- M25 pasó a *Firing* hacia las 17:51 y seguía así a las 17:54 (*Firing* for 3m), con las etiquetas
  `metrica=M25`, `severity=critical` y `subsistema=api-gateway`.

La corrida del 30/11 también llevó M25 a *Firing*.

## Lo que no se usó

`scripts/swarm/probar-rate-limit.sh` (R4) no se corrió. `[INFERRED]` Desde S3, `desplegar.sh` enciende la validación
del JWT por defecto, y el escenario de k6 pide `GET /api/categorias` sin token: recibiría `401`, que el escenario
cuenta como error. Para M24 alcanzó con la ráfaga a una ruta pública.
