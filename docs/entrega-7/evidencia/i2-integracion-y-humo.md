# I2: integración final en `ENTREGA_7` y prueba de humo

Tarea I2 del plan de E7 (dueño: Tadeo). Comprueba que `ENTREGA_7` está integrada y hace una prueba de humo del
stack de Swarm. El único cambio de código es el ajuste de Postgres en el stack de Swarm (03/12, al final).

Fecha: 02/12/2026, sobre `ENTREGA_7` en `8560b0037` (merge del PR 1028).

## Resumen

| Parte | Resultado |
|---|---|
| Integración | `[OBSERVED en GitHub]` Sin PRs abiertos contra `ENTREGA_7`; el último merge es el PR 1028 |
| Compilación, tests e imágenes | `[OBSERVED en GitHub]` *DonaTrack Merge Pipeline* en verde sobre `8560b0037` (run 46814242493), incluido el preprod de Compose |
| Contrato del realm de Keycloak | `[VERIFIED]` `RealmTokenContractIT` 40 de 40 en local (ver [S5](s5-revision-seguridad.md) §2) |
| Prueba de humo en Swarm, una réplica | `[VERIFIED]` 44 de 44 en `humo-jwt.sh`, con Postgres ajustado en caliente (ver "Segundo intento"); el ajuste quedó en el stack el 03/12 |
| Tramo por RabbitMQ del PR 1028 en Swarm | `[VERIFIED]` span de consumidor de Incentivos en la traza del pedido y su línea en Loki con el mismo `trace_id` |
| Prueba con dos réplicas (la de la defensa) | Parcial: `verificar-replicas.sh` pasó una vez y `humo-jwt.sh` dio como máximo 46 de 48; el stack no se sostuvo estable en esta máquina |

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

## Prueba de humo en Swarm

### Primer intento (02/12, tarde)

Docker estaba accesible, pero el stack nunca quedó entero en 1/1: el humo de este intento no se declara
`[VERIFIED]` (AGENTS.md §11.3).

1. Imágenes de GHCR resueltas con `BASE_TAG=entrega_7 scripts/resolver-imagenes-ghcr.sh`: los seis módulos
   creados el 02/12 a las 05:06 UTC, después del merge del PR 1028 (05:02 UTC), y Keycloak del 01/12.
2. `docker swarm init` y `DONATRACK_REPLICAS=1 scripts/swarm/desplegar.sh` a las 14:50 UTC. Docker 29.8.2,
   Docker Desktop sobre WSL 2 con 6 GB de memoria y 6 CPU.

Qué pasó:

- `[OBSERVED]` Después de 12 minutos, solo el gateway, Logística, MinIO, Mongo, RabbitMQ y Redis estaban en 1/1.
- `[OBSERVED]` Postgres se quedaba en `syncing data to disk` del `initdb` y Swarm lo mataba por el healthcheck
  (`exit 137: unhealthy container`): el `start_period` es de 5 s y los reintentos alcanzan para unos 35 s.
  Como no tiene volumen de datos, cada reinicio vuelve a inicializar la base. Keycloak, Donaciones, Incentivos,
  Notificaciones y el cliente liviano fallaban al conectarse (`Failed to obtain JDBC connection`).
- `[OBSERVED]` No era falta de memoria: `free -m` en la VM daba unos 4 GB disponibles.
- Se probaron dos ajustes del entorno, solo sobre el servicio en ejecución y sin tocar el repo:
  `POSTGRES_INITDB_ARGS=--no-sync` con `--health-start-period 180s` (Postgres llegó a 1/1 en 90 s) y después
  `--health-timeout 10s --health-retries 200`, porque Postgres seguía cayéndose cada 2 o 3 minutos con la carga
  del arranque de los demás (el segundo intento muestra que esas caídas no eran del healthcheck, ver abajo).
- Antes de que el último ajuste terminara de converger, dos cortes de luz reiniciaron la máquina, y el motor de
  Docker no respondió a tiempo para repetir la prueba antes del congelamiento.

### Segundo intento: diagnóstico y humo (02/12, noche)

Misma máquina, mismas imágenes `:entrega_7`, de 00:00 a 01:55 UTC del 03/12. Los ajustes se aplicaron con
`docker service update` sobre el servicio en ejecución: el repo no cambió. Al final se bajó el stack
(`docker stack rm`) y se dejó Swarm inactivo (`docker swarm leave --force`). Los datos salen de la salida de los
comandos en la sesión: los informes de `target/swarm/` (ignorados por git) se sobrescriben en cada corrida.

**El disco.** `[VERIFIED]` `pg_test_fsync` dentro de un contenedor `postgres:16-alpine` da unas 30 escrituras
sincronizadas por segundo (`fdatasync` de 8 kB en 33 ms). En reposo eso alcanza: el `initdb` con sincronización
tarda 4 s y el arranque completo de Postgres con los scripts de `persistencia/init-db`, 13 s, también con el límite de
384 MiB del override. No hay un valor de referencia medido en otra máquina.

**Cuatro modos de falla** con `DONATRACK_REPLICAS=1 scripts/swarm/desplegar.sh`. Las muertes de tareas y sus
códigos son `[VERIFIED]`. El mecanismo de la fila 3 sale del entrypoint de la imagen (`[OBSERVED]`). El de la
fila 4 (que las JVM juntas superan la ventana del healthcheck) es `[INFERRED]` de los tiempos:

| # | Qué pasa | Evidencia |
|---|---|---|
| 1 | Con los 15 servicios arrancando juntos, `syncing data to disk` del `initdb` pasa de menos de 1 s a más de 35 s. El healthcheck de Postgres (`start_period` 5 s, 10 reintentos cada 3 s) lo declara `unhealthy` a los ~41 s y Swarm lo mata (`exit 137`). Sin volumen, la tarea nueva vuelve a empezar el `initdb` | Tres tareas seguidas muertas en `syncing data to disk ...`, a los 41, 51 y 40 s de arrancar |
| 2 | Con un healthcheck tolerante, el `initdb` termina, pero el entrypoint de la imagen detiene el servidor temporal con `pg_ctl -m fast -w stop`, que espera 60 s. El checkpoint de apagado tarda más y el contenedor sale con `exit 1` (`pg_ctl: server does not shut down`). Ningún valor del healthcheck lo evita | Dos veces; el checkpoint de apagado, ya resuelto, tardó 39 s con 6.521 buffers |
| 3 | `pg_isready` sin `-h` usa el socket Unix, que también contesta el servidor temporal de la inicialización: la tarea figura sana (`Running`) mientras todavía inicializa | El entrypoint arranca el servidor temporal con `listen_addresses=''` (solo socket); tareas en `Running` que después salieron con `exit 1` del punto 2 |
| 4 | `generar-stack.js` quita, entre otros campos, los `depends_on`. En el compose son 8 servicios con 17 condiciones `service_healthy`. Sin ellos, Swarm arranca todo a la vez. Con varias JVM nuevas juntas, cada réplica tarda más que la ventana de su healthcheck (`start_period` 120 s y 3 reintentos de 5 s). Swarm la mata (`exit 137`, sin `OOMKilled`) y las reemplazantes vuelven a arrancar juntas | Al pedir dos réplicas de golpe, las cuatro segundas réplicas de los servicios murieron dos veces; escalando de a una, cada una llegó a 2/2 en 43 a 69 s |

Con `PGCTLTIMEOUT=600`, el healthcheck `pg_isready -h 127.0.0.1 -U admin -d donatrack` y `--health-start-period
300s --health-interval 10s --health-timeout 10s --health-retries 30` (en el stack quedó `start_period: 600s`, ver
"Ajuste de Postgres en el stack"), Postgres terminó la inicialización en un
solo intento las dos veces que arrancó (unos 3 y 8 minutos desde que se creó la tarea, sin reinicios). `POSTGRES_INITDB_ARGS=--no-sync` no
hizo falta.

Además, `[OBSERVED]` a las 01:13 UTC el motor de Docker se reinició solo, sin que se reiniciara la VM de WSL 2:
todos los contenedores salieron con `137` y el registro de eventos de Docker empieza de nuevo a las 01:16:45. La
causa queda sin determinar (Insufficient evidence to determine): Docker Desktop no deja el log de `dockerd` en un
archivo legible.

**Humo con una réplica.**

- `[VERIFIED]` `scripts/swarm/humo-jwt.sh`: 44 de 44 (00:42 UTC, commit `d9afd94e3`).
- `[VERIFIED]` Tramo por RabbitMQ del PR 1028. Datos sintéticos por el gateway con un token ADMIN y
  `X-Trace-Id: 0b3d9939ae7e82ac3ea10c99bd6227d6`: categoría, subcategoría con un alias, persona, donante y una
  donación cuyo ítem coincide con el alias (camino A de
  [`postman/flujo-3-donacion-normalizacion-segmentacion.json`](../../../postman/flujo-3-donacion-normalizacion-segmentacion.json)),
  todos `201`.
  - Tempo devuelve una sola traza de 75 spans con ese id, y en ella el span `SPAN_KIND_CONSUMER`
    `incentivos.donacion-segmentada receive` de `incentivos-service`, además de los consumidores
    `incentivos.persona-sincronizada`, `incentivos.donante-ciclo-de-vida` y `notificaciones.donaciones`.
  - Loki, con `{service_name="incentivos-service"} | trace_id="<id>"`, devuelve
    `Evento donacion.segmentada recibido (donante e5cf0101-…)` y el `onDonacionSegmentada` del listener. El
    hallazgo de O5 (Incentivos consumía sin el id) queda resuelto en Swarm.

**Dos réplicas.**

- `[VERIFIED]` Escalando los seis módulos de a uno con `docker service scale`, el stack llega a 2/2 (de 33 a
  218 s por servicio). No se redesplegó, para que Postgres conservara el ajuste.
- `verificar-replicas.sh --sin-desplegar`, tres corridas:
  - `[VERIFIED]` Recién escalado, fallaron 2 comprobaciones de salud por *timeout* de 10 s.
  - `[VERIFIED]` Cinco minutos después pasó, con salida 0, incluida la sesión del cliente liviano compartida entre
    réplicas.
  - `[OBSERVED]` La tercera, después del reinicio del motor, falló porque el stack se estaba cayendo (ver abajo).
- `humo-jwt.sh` con dos réplicas, dos corridas con informe:
  - `[VERIFIED]` Recién escalado: 44 de 48, con 4 fallas por *timeout* de 10 s (`000`).
  - `[VERIFIED]` Cinco minutos después: 46 de 48. Fallaron el `200` con token ADMIN en una réplica del gateway por
    su IP, por *timeout*, y los encabezados de esa misma respuesta.
  - `[OBSERVED]` La tercera corrida de `humo-jwt.sh`, con el stack cayéndose, no dejó informe nuevo.
- `[OBSERVED]` El stack con dos réplicas no se sostuvo. Con la carga de las comprobaciones, el load average fue de
  10 a 16 en 6 CPU. Algunas réplicas fallaron el healthcheck (timeout de 3 s). Las reemplazantes arrancaron juntas
  y se repitió el modo de falla 4.

`[INFERRED]` La causa es una mezcla. El disparador es el disco y la CPU de esta máquina con 15 servicios
arrancando a la vez. Lo que convierte un arranque lento en un ciclo sin fin son tres cosas del sistema:

- el healthcheck de Postgres, pensado para Compose, donde un contenedor `unhealthy` no se reinicia;
- el límite de 60 s de `pg_ctl` en la inicialización;
- el arranque sin orden en Swarm.

La falta de volumen solo hace que cada caída vuelva a empezar desde el `initdb`. `[DOCUMENTED]` En la máquina de
O5 (Docker 29.4.3, 7,6 GiB) el stack convergió en unos 105 s con dos réplicas.

### Qué queda sin verificar

- La prueba con dos réplicas estable, que es la configuración de la defensa: 48 de 48 en `humo-jwt.sh` y
  `verificar-replicas.sh` sin reemplazos.
- Un valor de referencia de `pg_test_fsync` en la máquina de O5, para comparar el disco.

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

Para comparar el disco, antes del despliegue:

```bash
docker run --rm --entrypoint sh postgres:16-alpine -c 'pg_test_fsync -s 2 -f /var/lib/postgresql/data/f | head -12'
```

En una máquina más lenta, las segundas réplicas, de a un servicio por vez (`docker service scale donatrack_<servicio>=2`).

### Ajuste de Postgres en el stack (03/12)

El ajuste en caliente del segundo intento quedó en `docker-stack.override.yml`, solo para Swarm (Compose y el CI
no cambian): `PGCTLTIMEOUT=600` y el healthcheck `pg_isready -h 127.0.0.1 -U admin -d donatrack` con `interval`
y `timeout` de 10 s, `retries: 30` y `start_period: 600s`.

- `[VERIFIED]` Al juntar archivos, `docker stack config` suma las listas `test` del compose y del override (quedaban
  dos `CMD-SHELL`). Por eso `scripts/swarm/generar-stack.js` borra el `healthcheck.test` de Postgres del compose
  (`TEST_EN_OVERRIDE`), con un test en `generar-stack.test.js` (16 de 16).
- `[VERIFIED]` Primer despliegue en frío con `start_period: 300s` (una réplica): Postgres llegó a 1/1 a los 615 s,
  en una sola tarea. `[INFERRED]` Quedó justo en el límite en que Swarm lo habría matado: unos 600 s (300 s más
  30 reintentos de 10 s).
- `[VERIFIED]` Con `start_period: 600s`, segundo despliegue en frío: Postgres 1/1 a los 660 s, en una sola tarea, y
  el stack entero con una réplica a los 956 s. El apagado del servidor temporal tardó 3 min 46 s
  (`shutting down` a las 03:59:22 y `database system is shut down` a las 04:03:08 UTC). `[INFERRED]` Sin
  `PGCTLTIMEOUT` habría salido con `exit 1` (el entrypoint espera 60 s), y con el `start_period` anterior Swarm lo
  habría matado antes de los 660 s.
- `[DOCUMENTED]` `start_period` solo cuenta hasta el primer chequeo sano (referencia de `HEALTHCHECK` de Docker): no
  cambia cuánto tarda en detectarse una caída después. `[INFERRED]` Esa detección tarda hasta unos 5 min (30
  reintentos de 10 s). Sin volumen, reiniciar Postgres igual borra sus datos.

`[PROPOSED]` Escalonar el arranque en `scripts/swarm/desplegar.sh` (infraestructura, Keycloak y los módulos de a
uno). No se hace en esta tarea: en la máquina de O5 el stack convergió sin eso.
