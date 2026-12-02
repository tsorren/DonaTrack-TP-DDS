# I2: integración final en `ENTREGA_7` y prueba de humo

Tarea I2 del plan de E7 (dueño: Tadeo). Comprueba que `ENTREGA_7` está integrada y hace una prueba de humo del
stack de Swarm. No cambia código.

Fecha: 02/12/2026, sobre `ENTREGA_7` en `8560b0037` (merge del PR 1028).

## Resumen

| Parte | Resultado |
|---|---|
| Integración | `[OBSERVED en GitHub]` Sin PRs abiertos contra `ENTREGA_7`; el último merge es el PR 1028 |
| Compilación, tests e imágenes | `[OBSERVED en GitHub]` *DonaTrack Merge Pipeline* en verde sobre `8560b0037` (run 46814242493), incluido el preprod de Compose |
| Contrato del realm de Keycloak | `[VERIFIED]` `RealmTokenContractIT` 40 de 40 en local (ver [S5](s5-revision-seguridad.md) §2) |
| Prueba de humo en Swarm | Diferida: el stack no convergió en esta máquina (ver abajo) |
| Tramo por RabbitMQ del PR 1028 en Swarm | Diferida: sigue `[INFERRED]`, como lo deja el PR |

## Integración

- `[OBSERVED en GitHub]` `gh pr list --base ENTREGA_7 --state open` devuelve una lista vacía.
- `[OBSERVED]` Los últimos merges son los PRs 1026 (diagramas UML), 1027 (O5) y 1028 (span de consumidor en
  RabbitMQ y contexto de OpenTelemetry en `@Async`).

## Compilación, tests e imágenes (CI)

`[OBSERVED en GitHub]` *DonaTrack Merge Pipeline* sobre `8560b0037`, run 46814242493: todos los jobs en `success`.

| Job | Qué cubre |
|---|---|
| `build-and-verify` (6 módulos) | Compilación y tests de donaciones, incentivos, logística, notificaciones, cliente liviano y gateway |
| `auth-publish` y `docker-publish` (6) | Imágenes publicadas en GHCR con el tag `entrega_7` |
| `preprod-post-merge` | Preprod de Compose con el stack completo |
| `promote` | Promoción de la versión |

El reactor no se repitió en local: en esta máquina los Testcontainers fallan por entorno cuando corren varios
módulos juntos, y el CI ya corrió exactamente este commit.

## Prueba de humo en Swarm (diferida)

Docker estaba accesible, pero la infraestructura nunca quedó activa: por eso no es `[DEFERRED_NO_DOCKER]` en sentido
estricto, aunque vale lo mismo que pide AGENTS.md §11.3: el humo no se declara `[VERIFIED]`.

### Qué se hizo

1. Imágenes de GHCR resueltas con `BASE_TAG=entrega_7 scripts/resolver-imagenes-ghcr.sh`: los seis módulos
   creados el 02/12 a las 05:06 UTC, después del merge del PR 1028 (05:02 UTC), y Keycloak del 01/12.
2. `docker swarm init` y `DONATRACK_REPLICAS=1 scripts/swarm/desplegar.sh` a las 14:50 UTC. Docker 29.8.2,
   Docker Desktop sobre WSL 2 con 6 GB de memoria y 6 CPU.

### Qué pasó

- `[OBSERVED]` Después de 12 minutos, solo el gateway, Logística, MinIO, Mongo, RabbitMQ y Redis estaban en 1/1.
- `[OBSERVED]` Postgres se quedaba en `syncing data to disk` del `initdb` y Swarm lo mataba por el healthcheck
  (`exit 137: unhealthy container`): el `start_period` es de 5 s y los reintentos alcanzan para unos 35 s.
  Como no tiene volumen de datos, cada reinicio vuelve a inicializar la base. Keycloak, Donaciones, Incentivos,
  Notificaciones y el cliente liviano fallaban al conectarse (`Failed to obtain JDBC connection`).
- `[OBSERVED]` No era falta de memoria: `free -m` en la VM daba unos 4 GB disponibles.
- Se probaron dos ajustes del entorno, solo sobre el servicio en ejecución y sin tocar el repo:
  `POSTGRES_INITDB_ARGS=--no-sync` con `--health-start-period 180s` (Postgres llegó a 1/1 en 90 s) y después
  `--health-timeout 10s --health-retries 200`, porque Swarm lo seguía matando cada 2 o 3 minutos con la carga del
  arranque de los demás.
- Antes de que el último ajuste terminara de converger, dos cortes de luz reiniciaron la máquina, y el motor de
  Docker no respondió a tiempo para repetir la prueba antes del congelamiento.

`[INFERRED]` La causa es la escritura a disco lenta de Docker Desktop sobre WSL 2 en esta máquina, la misma que
se vio en el PR 1028. `[DOCUMENTED]` En la máquina de O5 (Docker 29.4.3, 7,6 GiB) el stack convergió en unos 105 s con dos
réplicas.

### Qué queda sin verificar

- `scripts/swarm/humo-jwt.sh` (401, 200 y 403 por servicio, encabezados del gateway). Su última corrida contra el
  stack real es del 25/11: 44 de 44 con una réplica y 48 de 48 con dos (`scripts/swarm/README.md`).
- El tramo por RabbitMQ del PR 1028: la línea de Incentivos `Evento donacion.segmentada recibido` en Loki con el
  `trace_id` del pedido, y el span de consumidor de `incentivos-service` en Tempo (procedimiento en la descripción
  del PR 1028).
- La prueba con dos réplicas, que es la configuración de la defensa.

### Cómo repetirla

En una máquina con el stack sano (por ejemplo, la de O5):

```bash
BASE_TAG=entrega_7 scripts/resolver-imagenes-ghcr.sh
docker compose -f docker-compose.preprod.yml pull --ignore-buildable
DONATRACK_REPLICAS=2 scripts/swarm/desplegar.sh
scripts/swarm/verificar-replicas.sh --sin-desplegar
scripts/swarm/humo-jwt.sh
```

Después, el tramo asíncrono de la [evidencia de O5](o5-verificacion-punta-a-punta.md) con un `X-Trace-Id` propio.

`[PROPOSED]` Si el healthcheck de Postgres en Swarm vuelve a fallar en otra máquina, darle un `start_period`
más largo en `docker-stack.override.yml`. Es un cambio del stack que no se hace en esta tarea.
