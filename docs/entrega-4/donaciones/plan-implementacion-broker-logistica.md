# Plan de implementación — Broker de integración con Logística (Donaciones)

> Entregable de la Entrega 4, requerimiento de integración **«Broker de Integración con Logística»** (`docs/entregas/4/Enunciado-4.pdf`, pág. 24):
> *«Para la integración entre el servicio de donaciones y el servicio de logística deberá implementarse un broker. Este broker deberá permitir seleccionar entre más de 1 servicio de logística disponible, entendiendo que esta el propio servicio construido y otro servicio potencial que cumpla igual objetivo.»*
>
> Reemplaza a un tutorial previo (Google Docs) que partía de un estado anterior del código (Feign + `POST /api/entregas`). Este plan se apoya en el estado **actual de `ENTREGA_4`** y en las decisiones ya documentadas. Se conservan de aquel tutorial los patrones y la justificación de diseño, que siguen siendo válidos.
>
> **Rama de trabajo:** `E4_donaciones_broker`. `[OBSERVED]` Existe en `origin` y apunta al mismo commit que `ENTREGA_4` (`40a07571`); no necesita crearse. Toda la implementación de este plan se hace en esa rama.
>
> **Nivel de tarea:** ARCHITECTURAL (AGENTS.md §7.0): cambia comunicación entre servicios y un contrato AMQP, y revierte una decisión de la reunión del 15/9. Requiere spec, ADR `proposed` y `ENHANCED_REVIEW_REQUIRED`.
>
> **Etiquetas epistémicas (AGENTS.md §3):** `[OBSERVED]` leído en el código · `[DOCUMENTED]` en un ADR/doc · `[INFERRED]` deducido · `[PROPOSED]` no existe aún · `[A VERIFICAR]` supuesto que hay que confirmar antes de implementar.

### Decisiones tomadas por el equipo

| # | Decisión |
|---|---|
| D2 | **Logística deja de escuchar `donacion.asignada.v1`** y pasa a recibir el comando `entrega.solicitada.<id>.v1` (revierte lo del 15/9; se avisa al grupo). |
| D3 | Outbox del broker **en memoria detrás de un puerto**, con entradas basadas en datos, listo para pasar a JPA (§2.4). |
| D4 | Se implementan **los dos transportes: AMQP y HTTP**. |
| D5 | La estrategia base es **preferencia configurable + reenvío**. Las estrategias adicionales se **inventan para poder probar**, definidas **junto con el humano** y no solo por el agente (§2.1, Fase 1). |
| D6 | **Se implementa la protección** de los endpoints expuestos (controller admin y callback) con API key por configuración (§2.7). |
| D7 | El comando se dirige con **routing key** (`entrega.solicitada.<proveedorId>.v1`), no con un exchange por proveedor (§2.3). |
| D8 | Se publica con `mandatory=true`; **si RabbitMQ devuelve el mensaje por no poder ubicarlo en ninguna cola, el broker lo reintenta con otro proveedor** (§2.2). |
| D9 | Se agrega una **segunda instancia de `logistica-service`** al `docker-compose` para la demo (§2.8). |
| — | Se incluye un controller de administración para consultar y cambiar el proveedor preferido en caliente (§2.7). |

---

## 0. Estado de partida

### 0.1 Cómo funciona hoy (`[OBSERVED]`)

**Ida (Donaciones → Logística):**

```text
PropuestaDeAsignacionService.onPropuestaAprobada()
  └─ publicarDonacionAsignada()
       └─ DonacionesEventPublisher.publicarDonacionAsignada()
            └─ RabbitTemplate → donaciones.exchange, routingKey "donacion.asignada.v1"
                 ├─ cola notificaciones.*        → Notificaciones
                 └─ cola logistica.donaciones.asignadas → DonacionAsignadaEventListener (Logística)
                                                          └─ IEntregasService.crear(...)
```

**Vuelta (Logística → Donaciones):** `logistica.exchange` (`ruta.asignada`, `ruta.iniciada`, `entrega.exitosa`, `entrega.fallida`) → 4 colas de Donaciones → `LogisticaEventListener`, con idempotencia vía `IEventosConsumidosRepository`.

### 0.2 El problema

`[OBSERVED]` Donaciones **no elige** a quién le habla: publica un hecho público y quien quiera se suscribe. `donaciones-service` no tiene ningún `LogisticaFeignClient`, `LogisticaAsyncService` ni cliente HTTP hacia Logística (borrados en el commit `58654adf`); `donatrack.logistica.url` en `application.properties` quedó sin uso funcional.

Mientras Logística escuche el evento público `donacion.asignada.v1`, **no puede existir selección de proveedor**: si el broker eligiera otro proveedor, nuestra Logística crearía la entrega igual, y si dos proveedores se suscriben al mismo hecho, **los dos crean la entrega**. Por eso este plan **toca `logistica-service`** (D2).

### 0.3 Decisiones ya documentadas que este plan respeta o revierte

| Decisión | Fuente | Tratamiento |
|---|---|---|
| Un `TopicExchange` por servicio productor; Donaciones es dueña de `donaciones.exchange` | `[DOCUMENTED]` ADR `20260911-topologia-pubsub-amqp-...`, `matriz-productor-consumidor.md` | **Se respeta.** |
| *Routing key = hecho/intención, nunca «quién escucha»* | `[DOCUMENTED]` `matriz-productor-consumidor.md` | **Se respeta para eventos y se acota para comandos.** Regla a dejar escrita: *los eventos se rutean por hecho; los comandos, por destinatario.* `EntregaSolicitadaV1` es un comando (una orden a un destinatario concreto), por eso su routing key lleva el proveedor (§2.3). Debe quedar dicho en el ADR y en la matriz. |
| `EntregaSolicitadaV1` (comando a Logística) descartado el 15/9; Logística se suscribe a `donacion.asignada.v1` | `[DOCUMENTED]` `matriz-productor-consumidor.md`, bitácora de comunicaciones | **Se revierte (D2), con justificación explícita** en el ADR: el enunciado de E4 exige selección, y con un evento público es imposible. |
| Logística no invoca a Donaciones ni a Notificaciones | `[DOCUMENTED]` Enunciado E3 | **Se respeta.** El broker vive en Donaciones, que es quien origina el pedido. |
| Idempotencia en consumidores; `traceId` propagado | `[DOCUMENTED]` ADR `20260901-patron-de-idempotencia-...`, `logging-trazabilidad.md` | **Se respeta** (§2.6). |
| Convención `<entidad>Id` y contratos AMQP V1 sin `@JsonAlias` | `[DOCUMENTED]` ADR `20260919-convencion-canonica-...` | **Se respeta** en el contrato nuevo. |
| Hard cutover en lugar de convivencia de canales | `[DOCUMENTED]` ADR `20260911-topologia-pubsub-...` | **Se aplica**: un solo PR cambia ambos lados. |
| Acoplamiento temporal síncrono entre servicios a evitar | `[DOCUMENTED]` ADR `20260911-topologia-pubsub-...` | **Se respeta**: las llamadas HTTP salen siempre desde el relay del outbox, nunca desde el hilo de la petición, y no hay health checks hacia Logística (§2.2). |

> **Nota sobre el ADR de comunicación asimétrica** (`20260901-estrategia-de-comunicacion-asimetrica-...`): `[DOCUMENTED]` está `superseded`. No debe citarse como vigente en la justificación (el tutorial anterior lo hacía).

---

## 1. Diseño

### 1.1 Piezas y patrones

```text
PropuestaDeAsignacionService
   │  publica donacion.asignada.v1 (sin cambios: lo consume Notificaciones)
   │  y además llama a ──▶ ILogisticaBroker
   ▼
LogisticaBroker ──▶ IEstrategiaSeleccionProveedor   (ordena los proveedores)
   │   └ guarda la solicitud en el outbox (§2.4) y registra su estado
   ▼
LogisticaOutboxRelay  (publica las entradas pendientes)
   ├──────────────────────────────┐
   ▼                              ▼
ProveedorLogisticaAmqp          ProveedorLogisticaHttp
 (comando AMQP con routing key   (REST → servicio de logística)
  por proveedor)                  + traducción de contrato
```

| Pieza | Patrón | Por qué |
|---|---|---|
| `IProveedorLogistica` | **Puerto / Adapter** | Cada proveedor puede tener su protocolo y contrato. El broker solo conoce la interfaz: sumar un proveedor es configuración o una clase nueva (Open/Closed). |
| `ProveedorLogisticaAmqp` | Adapter | Publica el comando por AMQP con la routing key direccionada a ese proveedor (§2.3). Es **genérico**: se instancia una vez por cada proveedor configurado con transporte `amqp`. |
| `ProveedorLogisticaHttp` | Adapter + **Message Translator** | Para un proveedor que no habla nuestro AMQP: traduce el modelo canónico a su contrato y lo envía por REST. |
| `SolicitudEntregaLogistica` | **Canonical Data Model** | Donaciones habla un solo idioma; cada adapter traduce. |
| `LogisticaBroker` | **Broker** | Único punto que conoce a los proveedores: los ordena con la estrategia y reintenta con otro cuando uno falla o devuelve el mensaje. |
| `IEstrategiaSeleccionProveedor` | **Strategy** | El criterio puede cambiar. Es el mismo patrón que `[DOCUMENTED]` ya usan los algoritmos de asignación (`20260615-strategy-gestor-algoritmos`). |
| `LogisticaProveedorController` | Adaptador HTTP de entrada | Consulta y cambia el proveedor preferido en caliente. Solo adapta HTTP y delega (AGENTS.md §4.2). |
| `LogisticaCallbackController` | Adaptador HTTP de entrada | Recibe los avisos de un proveedor HTTP y los traduce a los eventos de siempre (§2.5). |

### 1.2 Por qué el broker vive en Donaciones

El enunciado de E3 prohíbe que Logística invoque a Donaciones. Quien decide a quién mandar es quien origina el pedido. Además, Logística pasa a ser «un proveedor más» desde el punto de vista de Donaciones.

### 1.3 Ubicación en capas (sigue las convenciones del servicio)

`[OBSERVED]` El servicio ya separa puertos y adaptadores así: `services/IDonacionesEventPublisher` (puerto) ↔ `infrastructure/events/DonacionesEventPublisher` (adaptador). Las interfaces llevan prefijo `I`. El plan replica ese idioma:

```text
donaciones-service/src/main/java/grupo5/donaciones/
├── services/
│   ├── ILogisticaBroker.java                       NUEVO  (puerto que usa PropuestaDeAsignacionService)
│   ├── IProveedorLogistica.java                    NUEVO  (puerto que implementan los adapters)
│   ├── IEstrategiaSeleccionProveedor.java          NUEVO
│   ├── ILogisticaOutbox.java                       NUEVO  (puerto del outbox del broker, basado en datos, §2.4)
│   └── impl/
│       ├── LogisticaBroker.java                    NUEVO  (lógica de aplicación: orden + reenvío)
│       └── SeleccionPorPreferenciaConFallback.java NUEVO  (estrategia base; otras: §2.1)
├── infrastructure/logistica/
│   ├── ProveedorLogisticaAmqp.java                 NUEVO  (genérico, uno por proveedor amqp configurado)
│   ├── ProveedorLogisticaHttp.java                 NUEVO  (REST + traducción)
│   ├── DevolucionSolicitudCallback.java            NUEVO  (ReturnsCallback → broker, §2.2)
│   └── ProcesadorEventosLogistica.java             NUEVO  (extraído de LogisticaEventListener, §2.5)
├── infrastructure/outbox/
│   ├── LogisticaOutboxEnMemoria.java               NUEVO  (impl interina; se reemplaza por JPA sin tocar el broker)
│   └── LogisticaOutboxRelay.java                   NUEVO  (@Scheduled: lee pendientes y publica)
├── models/repositories/ISolicitudesEntregaRepository.java  NUEVO (+ impl en memoria, patrón del servicio)
├── controllers/
│   ├── ILogisticaProveedorController.java          NUEVO
│   ├── ILogisticaCallbackController.java           NUEVO
│   └── impl/ {LogisticaProveedorController, LogisticaCallbackController}.java
├── config/ {RabbitMQConfig (CAMBIA), LogisticaProveedoresConfig (NUEVO), ApiKeyFilter (NUEVO)}
├── dto/comunicaciones/EventoEntregaSolicitadaV1.java   NUEVO (contrato AMQP)
├── dto/logistica/ {SolicitudEntregaLogistica, ProveedorLogisticaDTO, PreferenciaProveedorRequestDTO, AvisoProveedorRequestDTO}.java  NUEVOS
└── infrastructure/LogisticaEventListener.java      CAMBIA: delega en el procesador
```

`[OBSERVED]` Las reglas ArchUnit de `ArchitectureFitnessTest` exigen que las entidades de dominio no dependan de `controllers`/`infrastructure`, que los `@RestController` residan en `controllers..` y que no inyecten repositorios. Este diseño las cumple: el broker (aplicación) depende de puertos; los adapters (infraestructura) los implementan.

---

## 2. Decisiones de diseño

### 2.1 Selección de proveedor (D5)

`[PROPOSED]` **Estrategia base** `SeleccionPorPreferenciaConFallback`: primero el proveedor preferido; los demás quedan como orden de reenvío. Se configura con:

```properties
donatrack.logistica.proveedores=${LOGISTICA_PROVEEDORES:donatrack,externo}
donatrack.logistica.proveedor-preferido=${LOGISTICA_PROVEEDOR:donatrack}
donatrack.logistica.proveedor.donatrack.transporte=amqp
donatrack.logistica.proveedor.externo.transporte=http
donatrack.logistica.proveedor.externo.url=${LOGISTICA_EXTERNA_URL:http://localhost:8084}
```

`[OBSERVED]` `donatrack.logistica.url` ya existe en `application.properties` y quedó sin uso; se reemplaza por esta estructura. Un id que no esté en `donatrack.logistica.proveedores` se rechaza al configurar y al cambiarlo por el controller.

El valor del preferido en runtime se guarda en memoria (`AtomicReference`) inicializado desde la propiedad y se cambia por el controller (§2.7). **No persiste entre reinicios**; vuelve a la propiedad.

**Estrategias adicionales (a definir con el equipo, no solo con el agente).** Las demás estrategias **se inventan para poder probar el broker**: no hay una regla de negocio real que las respalde, y su criterio lo debe acordar el grupo antes de implementarlas (Fase 1). Candidatas, solo como punto de partida para esa conversación:

| Candidata | Idea | Qué permite probar |
|---|---|---|
| `PorPreferencia` (base) | Preferido por configuración; el resto como reenvío. | Selección fija y reenvío. |
| `RoundRobin` | Alterna proveedores entre solicitudes. | Reparto y que la elección cambie entre llamadas. |
| `PorCarga` | Elige el proveedor con menos solicitudes `ENVIADA` en curso (o con tope configurable). | Que la estrategia use el estado del registro de solicitudes. |
| `PorZona` | Elige según una característica del destino (p. ej. provincia o código postal). | Que la estrategia dependa del contenido de la solicitud. |

Cada estrategia es una clase chica con sus tests; se implementan solo las que el equipo acuerde.

### 2.2 Qué pasa cuando no hay a dónde enviar: `mandatory` + devolución → otro proveedor (D8)

**Problema `[OBSERVED]` + `[INFERRED]`:** un `TopicExchange` **descarta en silencio** un mensaje que no matchea ningún binding. Hoy no hay `mandatory`, `publisher-returns` ni *alternate exchange* en ninguno de los dos servicios, así que si se elige un proveedor AMQP cuya cola no existe, la entrega desaparece sin error en ningún log.

**Decisión:**

1. El adapter AMQP publica con **`mandatory=true`**. Si ninguna cola recibe el mensaje, RabbitMQ lo **devuelve** al publicador (`basic.return`).
2. Un `ReturnsCallback` recibe la devolución, identifica la solicitud (correlación por `donacionIndependienteId` + proveedor, a través de un header propio) y llama al broker.
3. El broker **marca ese proveedor como descartado para esa donación**, pide a la estrategia el siguiente y **reenvía**.
4. Si ya no quedan proveedores sin probar: la solicitud se registra como `FALLIDA` y se loguea a nivel `error`. Los reintentos por fallos transitorios (p. ej. cola aún no declarada) los maneja el outbox del broker (§2.4).

```text
broker ──publica(mandatory, RK donatrack)──▶ [donaciones.exchange] ──(sin cola)──▶ DEVUELTO
   ▲                                                                                  │
   └───────── ReturnsCallback: descarta "donatrack", reenvía al siguiente ◀───────────┘
```

**Detalles de implementación a resolver (`[A VERIFICAR]` en Fase 2):**

- **`mandatory` es de nivel template.** Si se activa en el `RabbitTemplate` compartido, también se devolverían eventos no ruteables de otros flujos (notificaciones, incentivos). Usar un `RabbitTemplate` dedicado para el comando, o `mandatoryExpression` por routing key, y filtrar en el callback por el prefijo `entrega.solicitada.`.
- Requiere `spring.rabbitmq.publisher-returns=true`.
- **La devolución es asíncrona:** el publish ya devolvió cuando el callback se dispara. El estado de la solicitud (`ENVIADA` → `REENVIADA` → `FALLIDA`) vive en el repositorio de solicitudes, y el reenvío se delega a un pool gobernado (ADR `20260901-aislamiento-concurrente-y-gobernanza-de-pools-de-hilos-async`) para no bloquear el hilo del cliente de RabbitMQ.
- **Idempotencia del reenvío:** si el mensaje fue devuelto, no llegó a ninguna cola, por lo que el reenvío a otro proveedor no duplica entrega.

**Transporte HTTP:** a diferencia de AMQP, un proveedor HTTP **sí falla de forma síncrona**: conexión rechazada, *timeout* o 5xx lanzan `ProveedorNoDisponibleException` y el broker reenvía al siguiente. Un 4xx (payload inválido) **no** dispara reenvío. Las llamadas HTTP salen siempre desde el relay del outbox, con *timeouts* cortos y explícitos.

**Sin health checks.** No se consulta `/actuator/health` de Logística desde Donaciones: reintroduciría un acoplamiento síncrono que el ADR `20260911` busca eliminar.

**Límites honestos (van al ADR):**

- `mandatory` solo detecta «no hay ninguna cola a la que ir». **No** detecta que el consumidor AMQP esté caído: si la cola existe, el mensaje se rutea bien y espera hasta que Logística vuelva. Eso es resiliencia por mensajería, no failover por disponibilidad.
- `[INFERRED]` Existe una carrera de primera vez: si Donaciones publica antes de que el proveedor haya declarado su cola por primera vez, el mensaje se devuelve. Con `mandatory` ahora es visible y se reintenta; hoy el mismo caso ya ocurre en silencio con `donacion.asignada.v1`.

**Relación con el outbox (§2.4):** el relay publica con `mandatory=true` y una devolución significa «no marcar `PUBLICADO`». `[INFERRED]` Sin `mandatory`, un `publisher confirm` confirma también los mensajes no ruteables, y el relay los daría por entregados. `[A VERIFICAR]` correlación del retorno con la entrada del outbox (p. ej. `CorrelationData`).

### 2.3 Contrato AMQP nuevo y topología (D7)

`[PROPOSED]` Nuevo mensaje `EntregaSolicitadaV1` publicado en `donaciones.exchange` (un único exchange, el del productor) con routing key **`entrega.solicitada.<proveedorId>.v1`**. Para el proveedor propio: **`entrega.solicitada.donatrack.v1`**. Solo se usa con proveedores de transporte AMQP; el proveedor HTTP no tiene routing key.

```text
                         ┌─ binding "entrega.solicitada.donatrack.v1" ─▶ [cola de Logística DonaTrack]
Donaciones ─▶ [ donaciones.exchange ]
                         └─ binding "entrega.solicitada.otra.v1"      ─▶ [cola de otro proveedor AMQP]
```

- **El broker cambia la etiqueta (routing key), no la infraestructura.** Una cola por consumidor, declarada y bindeada por el propio consumidor; Donaciones no declara colas ajenas (`[DOCUMENTED]` matriz y ADR `20260911`).
- **Alternativa descartada: un exchange por proveedor.** Mismo aislamiento con más infraestructura: cada proveedor nuevo obliga a declarar un exchange y plantea quién es su dueño (si Donaciones, se pierde el «0 líneas en Donaciones»; si el proveedor, contradice el criterio del ADR `20260911`).
- **Los bindings son exactos, nunca con comodín.** `[INFERRED]` Un binding `entrega.solicitada.*.v1` o `entrega.solicitada.#` recibiría las solicitudes de **todos** los proveedores y duplicaría entregas (`*` reemplaza una sola palabra, `#` cero o más; con claves de cuatro palabras, `entrega.solicitada.*` no matchea ninguna). Nada en RabbitMQ lo impide mientras los servicios compartan credenciales: la protección es la convención más un test. Ver recomendaciones para un entorno real en §4.
- **Cada instancia de Logística necesita su propio nombre de cola**, no solo su propia clave. Con el mismo nombre de cola y distinta clave quedaría **una cola con dos bindings** y las instancias competirían por ella, anulando la selección. Se parametriza por `LOGISTICA_INSTANCIA_ID` (default `donatrack`).

**Alias de tipo (`__TypeId__`) independiente de la routing key.** `[OBSERVED]` hoy el `idClassMapping` de cada servicio usa la routing key como alias (`ROUTING_KEY_DONACION_ASIGNADA → EventoDonacionAsignadaV1`). Con varias claves para una misma clase, el mapeo inverso (clase → alias) sería ambiguo. `[PROPOSED]` Un **único alias estable** `entrega.solicitada.v1 → EventoEntregaSolicitadaV1` en ambos `RabbitMQConfig`, separado de la routing key. `[A VERIFICAR]` con un test de serialización/deserialización.

**Payload:** `donacionIndependienteId`, `personaBeneficiariaId`, `destino`, `pesoTotalKG`, `volumenTotalM3` (los que `DonacionAsignadaEventListener` ya usa hoy; `[OBSERVED]` en `mapearACrearEntregaRequestDTO`) **más `fecha`**, la del hecho original, según el ADR `20260901-consistencia-temporal-y-normalizacion-semantica-de-eventos`. Nombres según la convención `<entidad>Id` (ADR `20260919`).

**Contrato JSON:** `[OBSERVED]` existe `docs/arquitectura/contratos/schemas/` con un schema por evento (p. ej. `evento-donacion-asignada-v1.schema.json`) y `scripts/validate-contracts.js`. Se agrega `evento-entrega-solicitada-v1.schema.json`, que debe pasar ese validador. El record se replica en cada servicio a propósito (`[OBSERVED]` comentario en el `pom.xml` raíz), sin `@JsonAlias`.

**En Logística (D2):** la cola pasa a bindearse a `entrega.solicitada.<LOGISTICA_INSTANCIA_ID>.v1` en lugar de `donacion.asignada.v1`. `DonacionAsignadaEventListener` → `EntregaSolicitadaEventListener`; el mapeo a `CrearEntregaRequestDTO` y la deduplicación por `existsByIdDonacion` quedan iguales.

**Cutover (`[INFERRED]` por semántica de RabbitMQ):** la cola vieja `logistica.donaciones.asignadas` es durable y mantiene su binding a `donacion.asignada.v1` aunque el código deje de declararla: seguiría acumulando mensajes que nadie consume. Si se reutilizara el nombre, el binding viejo también persistiría y el listener recibiría el tipo equivocado. El cutover incluye **eliminar la cola y el binding antiguos** en cada ambiente.

`donacion.asignada.v1` **no cambia** y queda con un solo consumidor: Notificaciones. Actualizar `catalogo-mensajes.md` y la matriz: logística sale de los consumidores de `donacion.asignada.v1` y se agrega la fila del comando, con la regla «eventos por hecho, comandos por destinatario».

### 2.4 Confiabilidad: el error final no se pierde (D3)

`[OBSERVED]` Hoy `publicarDonacionAsignada` (en `PropuestaDeAsignacionService`) atrapa cualquier excepción y solo la loguea: si falla, la donación queda asignada sin entrega y nadie se entera. El broker **no debe repetir ese patrón**:

- Si se agotan los proveedores (§2.2, paso 4), la solicitud queda `FALLIDA`, con log `error`.
- Se capturan **solo** excepciones tipadas de transporte; un error de validación (p. ej. un 4xx del adapter HTTP) **no** dispara reenvío a otro proveedor.

**Outbox del broker, en memoria ahora y persistente después.**

`[OBSERVED]` Existe `OutboxStore` / `OutboxRetryScheduler` (reintentos y dead-letter), pero guarda un **`Runnable`** por entrada (`entry.getAccion().run()`) en un `ConcurrentHashMap`. Una lambda no se puede persistir en una tabla, así que reutilizarlo tal cual obligaría a rediseñarlo el día de pasar a base de datos. `[DOCUMENTED]` El outbox transaccional real depende de la migración a PostgreSQL (`persistencia.md`, ADR `20260901-patron-transactional-outbox-...`, `proposed`).

`[PROPOSED]` El broker **no** reutiliza el `OutboxStore` actual. Define un outbox **basado en datos** detrás de un puerto:

- `ILogisticaOutbox` (puerto) + `LogisticaOutboxEnMemoria` (implementación interina) + `LogisticaOutboxRelay` (`@Scheduled`).
- Cada entrada guarda **datos**, no código: `id`, `donacionIndependienteId`, `proveedorId`, `payload` (JSON canónico), `intentos`, `maxIntentos`, `proximoIntento`, `estado` (`PENDIENTE` / `PUBLICADO` / `FALLIDO`) y el `traceId`. El adapter de cada proveedor deriva de ahí la routing key o la URL.
- Flujo: el broker guarda la entrada `PENDIENTE` → el relay la entrega al adapter del proveedor → AMQP: `ack` sin devolución marca `PUBLICADO`; una devolución la deja pendiente o crea la entrada del siguiente proveedor (§2.2) → HTTP: respuesta 2xx marca `PUBLICADO`; error de transporte reintenta o pasa al siguiente.
- El día de pasar a base de datos solo cambia la implementación (`LogisticaOutboxJpa`) y el relay pasa a leer con `SELECT ... FOR UPDATE SKIP LOCKED`, según el ADR. El broker y los tests no se tocan.

**Qué simula y qué no (va al ADR):** con el outbox en memoria se prueba el *comportamiento* (reintentos, backoff, dead-letter, reenvío). No hay todavía las dos *garantías* del patrón: **atomicidad** (estado y mensaje en una misma transacción) y **durabilidad** (los pendientes se pierden si el servicio se reinicia). Es deuda declarada en `DEUDA_TECNICA.md`.

### 2.5 Camino de vuelta (D4)

- **Proveedor AMQP (incluida otra instancia de nuestro `logistica-service`):** publica en `logistica.exchange` los mismos eventos de hoy y Donaciones los consume por `donacionIndependienteId`. Sin cambios en Donaciones. `[A VERIFICAR]` para un proveedor real distinto de nuestra imagen: quién es dueño de ese exchange queda como límite a registrar en el ADR.
- **Proveedor HTTP:** necesita una vía de vuelta; sin ella, el proveedor podría tomar la entrega y la donación nunca avanzaría de estado.
  1. Extraer de `LogisticaEventListener` la lógica de `aplicarCambioEstado` (con idempotencia) a `ProcesadorEventosLogistica`, para que **la misma idempotencia aplique a los dos caminos**.
  2. `LogisticaCallbackController` (`POST /api/logistica/proveedores/{proveedorId}/avisos`) traduce el aviso a los mismos records (`EventoRutaAsignada`, `EventoRutaIniciada`, `EventoEntregaExitosa`, `EventoEntregaFallida`) y delega en el procesador. Sin lógica de dominio (§4.2).
  3. Protegido con API key por proveedor (§2.7) y con una **verificación de pertenencia**: el aviso de un proveedor solo se acepta para una donación que el registro de solicitudes (§2.6) le asignó a ese mismo proveedor.

### 2.6 Idempotencia, correlación y trazabilidad

- **Clave de idempotencia:** `donacionIndependienteId`. `[OBSERVED]` Logística ya deduplica con `existsByIdDonacion` en el camino AMQP. `[A VERIFICAR]` si el camino REST (`POST /api/entregas`, `[OBSERVED]` `EntregasController`) deduplica igual: si no, un reintento del adapter HTTP tras un *timeout* podría crear la entrega dos veces.
- **Registro de la solicitud:** `ISolicitudesEntregaRepository` (en memoria, igual que el resto de los repositorios del servicio) guarda `donacionId`, proveedor actual, proveedores descartados y estado (`ENVIADA` / `REENVIADA` / `FALLIDA`). Sirve para el reenvío por devolución, para no reenviar una donación ya tomada, para validar el callback (§2.5) y para replanificación/auditoría.
- `traceId` se propaga por el header AMQP (`X-Trace-Id`, `[OBSERVED]` ya lo agrega `DonacionesEventPublisher`), por el mismo header en las llamadas HTTP y se conserva en el reenvío.

### 2.7 Controller de administración y protección de endpoints (D6)

`[PROPOSED]` (decisión del equipo: se incluye y se protege)

| Método | Ruta | Función | Protección |
|---|---|---|---|
| `GET` | `/api/logistica/proveedores` | Lista los proveedores configurados con `id`, transporte y cuál es el `preferido`. | API key de administración |
| `PUT` | `/api/logistica/proveedor-preferido` | Cambia el preferido en caliente. Body: `{ "proveedorId": "externo" }`. Id no configurado → error del catálogo (404/422 según ADR `20260903-estandarizacion-de-codigos-de-estado-http`). | API key de administración |
| `POST` | `/api/logistica/proveedores/{proveedorId}/avisos` | Callback del proveedor HTTP (§2.5). | API key **del proveedor** |

**Protección implementada (no solo recomendada):**

- Filtro `ApiKeyFilter` (en `config/`) que exige el header `X-API-Key` en estas rutas. **Sin dependencias nuevas**. `[A VERIFICAR]` si el proyecto ya incluye Spring Security y la convención de seguridad vigente; el `auth-service` es un placeholder (Entrega 6).
- Claves **por configuración** (`donatrack.logistica.admin-api-key` y `donatrack.logistica.proveedor.<id>.callback-api-key`), leídas de variables de entorno. **Nunca hardcodeadas** (AGENTS.md §4.3); los tests usan valores sintéticos.
- **Falla cerrado:** si no hay clave configurada, el endpoint rechaza todo.
- Comparación en tiempo constante (`MessageDigest.isEqual`). Errores `401` sin clave o con clave incorrecta; las claves no se loguean.
- La clave por proveedor da identidad real al callback: sin ella no se podría saber qué proveedor está avisando (§2.5, paso 3).

Esto no reemplaza al `auth-service` de la Entrega 6: es una protección mínima y declarada como tal en el ADR.

### 2.8 Demo sin proveedor real: una segunda instancia de Logística (D9)

`[PROPOSED]` «Otro servicio que cumple igual objetivo» se demuestra levantando una **segunda instancia de `logistica-service`** (`LOGISTICA_INSTANCIA_ID=externo`, su propio puerto) y configurándola como proveedor HTTP: Donaciones le habla por REST (`POST /api/entregas`) con la traducción del modelo canónico, por lo que usa un transporte y un contrato distintos al del proveedor `donatrack` (AMQP).

- `[OBSERVED]` En `docker-compose.yml` `logistica-service` usa la imagen local `donatrack/logistica-service:local`; la segunda instancia es otra entrada del compose con la misma imagen y otras variables de entorno. Se agrega por decisión del equipo (D9).
- **Alternar en vivo:** el controller admin cambia el preferido entre `donatrack` (AMQP) y `externo` (HTTP).
- **Reenvío por devolución (AMQP):** se agrega un proveedor AMQP `otra` a la configuración **sin levantar su instancia**: al elegirlo, RabbitMQ devuelve el mensaje y el broker reenvía al siguiente.
- **Reenvío por fallo HTTP:** se baja la instancia `externo` y se elige como preferido: la llamada falla y el broker reenvía.
- **Callback:** se simula con Postman llamando al endpoint de avisos con la API key del proveedor (la instancia propia publica por AMQP, así que no necesita el callback para funcionar).
- **Sin WireMock ni dependencias nuevas.** Los tests del adapter HTTP usan un servidor simulado de Spring (`[A VERIFICAR]` que `MockRestServiceServer` esté disponible con el `spring-boot-starter-test` actual).

---

## 3. Fases de implementación

> Cada fase es verificable e independiente. No se avanza sin baseline y sin cerrar la anterior. Siguiendo la regla del equipo: **se explica cada fase y se espera confirmación antes de tocar código.** Todo en la rama `E4_donaciones_broker`.

| Fase | Contenido | Validación |
|---|---|---|
| **0 — Preparación** | Traer y usar la rama `E4_donaciones_broker`. Spec corta (`Goal / Scope / Constraints / Validation`). ADR `proposed`. Baseline `mvn test -pl donaciones-service` y `-pl logistica-service` (`BASELINE_GREEN/RED`). | Baseline registrado |
| **1 — Núcleo sin cableado** | `ILogisticaBroker`/`LogisticaBroker`, `IProveedorLogistica`, `IEstrategiaSeleccionProveedor`, `SeleccionPorPreferenciaConFallback`, `SolicitudEntregaLogistica`, `ISolicitudesEntregaRepository` + impl en memoria, `ILogisticaOutbox` + `LogisticaOutboxEnMemoria` + `LogisticaOutboxRelay`. **Sesión con el equipo para definir y acordar las estrategias adicionales** (§2.1) y luego implementar las acordadas. Tests con proveedores fake y relay con reloj controlado: usa el preferido · si el mensaje es devuelto, reenvía con el siguiente · no reenvía al ya descartado · si todos son descartados queda `FALLIDA` y se loguea error · error de validación no reenvía · reintento con backoff · agotados los intentos queda `FALLIDO` · entrada devuelta no se marca `PUBLICADO` · no reenvía una donación ya tomada · cada estrategia acordada. | `mvn test -pl donaciones-service -Dtest=LogisticaBrokerTest` |
| **2 — Contrato, adapter AMQP y cutover** | `EventoEntregaSolicitadaV1` + schema JSON validado por `validate-contracts.js`; alias de tipo único en ambos `RabbitMQConfig`; `ProveedorLogisticaAmqp` con `mandatory`, `publisher-returns` y `DevolucionSolicitudCallback`; en Logística: `LOGISTICA_INSTANCIA_ID`, cola y binding exactos por instancia, `EntregaSolicitadaEventListener`; **eliminación de la cola y binding antiguos**. Un solo PR para ambos servicios. | Gate 2 de ambos módulos; test de serialización del alias; test de contrato AMQP; test de devolución con RabbitMQ real (Testcontainers) |
| **3 — Cableado** | `PropuestaDeAsignacionService` llama a `ILogisticaBroker` tras publicar `donacion.asignada.v1`. | Gate 2 + tests de `PropuestaDeAsignacionService` existentes sin debilitar; el broker se invoca una vez por fragmentación |
| **4 — Controller admin + protección** | `LogisticaProveedorController`, DTOs, `ApiKeyFilter`, configuración de claves. | `@WebMvcTest` (200 con clave, 401 sin clave/clave incorrecta, falla cerrado sin clave configurada) + ArchUnit |
| **5 — Adapter HTTP** | `ProveedorLogisticaHttp` (traducción del modelo canónico al contrato REST de Logística + `RestClient`, sin dependencias nuevas), configuración por propiedades, `LogisticaProveedoresConfig` que arma los proveedores configurados. | Tests del adapter (servidor simulado): 2xx · error de transporte reenvía · 4xx no reenvía · timeout |
| **6 — Vuelta del proveedor HTTP + protección** | `ProcesadorEventosLogistica` extraído, `LogisticaCallbackController`, API key por proveedor, verificación de pertenencia donación↔proveedor, tests de idempotencia compartida. | Tests existentes de `LogisticaEventListener` en verde; 401 sin clave; aviso de otro proveedor rechazado |
| **7 — Demo** | Segunda instancia de Logística en `docker-compose`, colección Postman, guion de defensa (alternar en vivo, reenvío por devolución y por fallo HTTP, callback). | Gate 4 (o `[DEFERRED_NO_DOCKER]`) |
| **8 — Cierre** | `catalogo-mensajes.md`, matriz, ADR, diagrama de componentes (entregable 4 de E4), `docs/README.md`, `ESTADO_DOCUMENTACION.md`, `DEUDA_TECNICA.md`, pre-flight SonarCloud, `mvn spotless:check`, Gate 3/4. | Checklist AGENTS.md §12 |

---

## 4. ADR requerido (Two-Gate Rule)

- **Gate A (decisión nueva):** sí. Introduce el patrón broker y revierte el descarte de `EntregaSolicitadaV1`.
- **Gate B (significancia):** sí. Afecta integración entre servicios y un contrato AMQP.
- ⇒ ADR `proposed` en la **raíz** de `docs/adr/` (toca dos servicios; `[OBSERVED]` los ADR transversales como `20260911-topologia-...` están ahí), p. ej. `2026MMDD-broker-de-integracion-con-logistica.md`. **Ningún agente puede promoverlo a `accepted`** (AGENTS.md §9.3).
- **Relaciones:** *evoluciona* `20260911-topologia-pubsub-amqp-y-desacoplamiento-notificaciones`; *revisa* la decisión del 15/9 registrada en `docs/entrega-4/donaciones/bitacora-comunicaciones.md`.

**Drivers:** cumplir la consigna (selección entre ≥2 proveedores), extensibilidad (proveedor nuevo = configuración o un adapter), higiene de contratos (el hecho de dominio no se contamina con datos de ruteo), mantener la asincronía con nuestra propia Logística.

**Alternativas a documentar:**

| Alternativa | Veredicto |
|---|---|
| `if/switch` por proveedor en `PropuestaDeAsignacionService` | ❌ Mezcla orquestación de negocio con integración; cada proveedor nuevo modifica el servicio. |
| Balanceo de infraestructura (Spring Cloud LoadBalancer, API Gateway) | ❌ Sirve para réplicas del mismo servicio con el mismo contrato; acá elegir es una decisión de negocio. |
| Consumidores competitivos en una sola cola | ❌ No hay control de quién toma cada entrega. |
| Mantener `donacion.asignada.v1` como único canal | ❌ No hay selección: se duplican las entregas. |
| Agregar un campo `proveedorLogistica` a `donacion.asignada.v1` y que cada proveedor filtre (*Message Filter*) | ❌ Mete datos de ruteo en un hecho que escucha Notificaciones y obliga a cada proveedor a filtrar. |
| Microservicio broker dedicado | ❌ Un servicio más, un punto único de falla y un salto de red adicional. |
| Un exchange por proveedor | ❌ Mismo aislamiento con más infraestructura y propiedad ambigua del exchange. |
| **Broker + Adapter + Strategy en Donaciones, un adapter por transporte (AMQP/HTTP), comando direccionado por routing key, `mandatory` + reenvío por devolución** ✅ | Selección explícita y testeable; un solo exchange; no se pierden entregas en silencio; cada proveedor usa su transporte natural; extensible por configuración. |

**Consecuencias negativas (van en el ADR):**
- Una capa más de indirección y un mensaje más en el catálogo.
- Se revierte una decisión del equipo y Logística deja de enterarse de la asignación «como hecho».
- **No hay failover por disponibilidad en AMQP:** el reenvío solo cubre «no hay cola» (§2.2). En HTTP sí hay reenvío por fallo de transporte.
- Contrato nuevo y cutover coordinado en dos servicios, con limpieza de la cola vieja.
- Hay que mantener una traducción por proveedor HTTP.
- Preferencia en memoria: vuelve a la propiedad al reiniciar.
- Outbox en memoria: sin atomicidad ni durabilidad hasta pasar a base de datos.
- Protección por API key: mínima y de transición hasta el `auth-service` (Entrega 6).
- Un proveedor AMQP que no sea nuestra imagen deja abierta la propiedad del exchange de vuelta.

**Recomendaciones para un entorno real (sección del ADR; solo recomendaciones, NO se implementan en esta tarea):**

> Contexto: con credenciales de RabbitMQ compartidas entre servicios, nada impide que un consumidor se bindee con comodín (`entrega.solicitada.#`) y reciba los pedidos de los demás proveedores. Riesgos: entregas duplicadas, exposición de datos (el comando lleva la dirección de destino y el id de la persona beneficiaria) y suplantación de pedidos. El riesgo ya existe hoy con `donacion.asignada.v1`; el broker lo hace más sensible porque el mensaje va dirigido a un destinatario. `[INFERRED]` Las medidas son funciones estándar de RabbitMQ, no probadas en este proyecto.

| Medida | Qué cubre |
|---|---|
| Un usuario de RabbitMQ por servicio o proveedor, en lugar de credenciales compartidas | Identidad propia de cada proveedor |
| Permisos *configure/write/read* por patrón de nombre de cola | Qué colas puede declarar y bindear cada usuario |
| *Topic permissions* por routing key | Cada proveedor solo puede leer (y publicar) las claves que le corresponden: aunque se bindee con `#`, no recibe lo ajeno |
| Topología provisionada desde definiciones versionadas | Los servicios no declaran bindings arbitrarios |
| TLS y un vhost por entorno | Cifrado del tráfico y separación de ambientes |
| Idempotencia en el consumidor (ya existe en Logística: `existsByIdDonacion`) | Defensa en profundidad si igual llegan duplicados |

**Para el alcance de esta entrega** la mitigación del lado de RabbitMQ es solo la convención (bindings exactos) más el test que verifica que la cola propia no recibe claves ajenas (Fase 2). La protección de los endpoints HTTP **sí** se implementa (§2.7).

---

## 5. Puntos abiertos a definir con el equipo

No quedan decisiones de diseño pendientes. Lo que sigue abierto se resuelve durante la implementación:

| Punto | Cuándo | Cómo |
|---|---|---|
| Qué estrategias adicionales de selección se implementan y con qué criterio exacto (§2.1) | Fase 1 | Sesión conjunta del equipo y el agente; solo se implementan las acordadas. |
| Si el camino REST de Logística deduplica por `donacionId` (§2.6) | Fase 5 | Verificar en el código; si no, decidir dónde se resuelve. |
| Si el proyecto ya incluye Spring Security y qué convención de seguridad rige (§2.7) | Fase 4 | Verificar en el `pom.xml` y la configuración. |
| Cómo se correlaciona la devolución con la entrada del outbox (§2.2) | Fase 2 | Prueba con RabbitMQ real. |

---

## 6. Riesgos

| Riesgo | Mitigación |
|---|---|
| Mensaje AMQP no ruteable perdido en silencio | `mandatory` + `ReturnsCallback` + reenvío con otro proveedor (§2.2) |
| `mandatory` global devolviendo eventos no ruteables de otros flujos | `RabbitTemplate` dedicado o `mandatoryExpression`; el callback filtra por prefijo `entrega.solicitada.` |
| Carrera de primera vez (cola aún no declarada) | La devolución se detecta y se reintenta; documentado como límite |
| Cola vieja `logistica.donaciones.asignadas` huérfana acumulando mensajes | Eliminar cola y binding en el cutover; verificación en la Fase 2 |
| Dos instancias de Logística con la misma cola compitiendo | Nombre de cola parametrizado por `LOGISTICA_INSTANCIA_ID` |
| Cutover parcial (un servicio actualizado y el otro no) | Un solo PR; test de contrato de `EntregaSolicitadaV1` en ambos módulos |
| Binding con comodín (`*` o `#`) que recibe solicitudes de otros proveedores | Bindings exactos; test que verifica que la cola propia no recibe claves ajenas; usuarios y permisos por proveedor en un entorno real (§4) |
| Alias de tipo ambiguo con varias routing keys para una misma clase | Alias único `entrega.solicitada.v1`; test de serialización en ambos servicios |
| El callback de devolución bloquea el hilo del cliente RabbitMQ | Delegar el reenvío a un pool gobernado |
| Entrega duplicada por reintento HTTP tras un *timeout* | Verificar y asegurar deduplicación por `donacionId` en el camino REST de Logística (§2.6) |
| Llamadas HTTP lentas que bloquean al relay | *Timeouts* cortos y explícitos; las llamadas salen siempre del relay, nunca del hilo de la petición |
| Callback falsificado o de un proveedor que no corresponde | API key por proveedor + verificación de pertenencia donación↔proveedor (§2.5, §2.7) |
| Claves en el código, los logs o los tests | Variables de entorno, falla cerrado, valores sintéticos en tests, nunca se loguean (AGENTS.md §4.3) |
| Outbox en memoria pierde pendientes al reiniciar y no ofrece atomicidad con el estado | Declarado como deuda; el puerto permite cambiar a `LogisticaOutboxJpa` sin tocar el broker |
| Reutilizar el `OutboxStore` actual (guarda un `Runnable`, no persistible) | El broker usa su propio outbox basado en datos (§2.4) |
| Reenvío que enmascara errores de validación | Solo se reenvía ante devolución o excepciones de transporte tipadas |
| `catch (Exception)` amplio (smell de SonarCloud) | Excepciones tipadas; pre-flight con `docs/IA/07-errores-frecuentes-sonarcloud-ia.md` |
| Estrategias inventadas que parecen reglas de negocio reales | Documentarlas como estrategias de prueba en el ADR y en el código |
| Cambio de valor de `donanteId`/`personaId` (tarea separada de identidad compartida) | Este plan **no** depende de esa tarea; mantener separadas en rama y PR |

---

## 7. Fuera de alcance

- Persistencia JPA de `donaciones-service` y la implementación transaccional del outbox (`LogisticaOutboxJpa`); el plan deja el puerto y la versión en memoria listos para esa evolución (§2.4).
- Cambios de identidad `Donante.id = personaId`.
- Failover por disponibilidad (health checks) hacia Logística.
- Seguridad de RabbitMQ por proveedor (usuarios, permisos, *topic permissions*, TLS): queda como recomendación en el ADR (§4), no se implementa.
- Autenticación real (Entrega 6): la API key de §2.7 es una protección mínima de transición.
- Integración con un servicio de logística de terceros real: el proveedor «externo» se simula con una segunda instancia de nuestra propia imagen.
- Cambios en la planificación de rutas del propio `logistica-service`.
