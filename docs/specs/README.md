# Especificaciones Técnicas y Funcionales (Specs) — DonaTrack

> **Catálogo Canónico de Especificaciones de Software (SDD)**  
> **Alineación Normativa:** [`AGENTS.md`](../../AGENTS.md) §2, §7, [`docs/context-index.md`](../context-index.md) y [`informe-agent-friendly-repository-architecture.md`](../agentes/informe-agent-friendly-repository-architecture.md).

---

## 1. Propósito

Este directorio constituye la **fuente de verdad (*System of Record*)** para los requerimientos funcionales y el diseño técnico detallado de tareas medianas y grandes en DonaTrack.

En consonancia con la disciplina **Spec-Driven Development (SDD)**:
* Ninguna tarea `STANDARD` o `ARCHITECTURAL` se implementa sin un spec previo.
* Las decisiones de alcance acordadas con el usuario y los trade-offs analizados quedan plasmados aquí para transferir contexto entre distintas sesiones de agentes o desarrolladores humanos.

---

## 2. Estructura de Directorios

```text
docs/specs/
├── README.md              # Este documento normativo
├── active/                # Especificaciones en curso de diseño o implementación
└── completed/             # Especificaciones implementadas, verificadas y cerradas
```

---

## 3. Ciclo de Vida de una Spec

```text
[Requerimiento] ──► skill: define-spec
                         │
                         ▼
        docs/specs/active/<task-id>-spec.md  (Status: APPROVED_BY_USER)
                         │
                         ▼ (si es ARCHITECTURAL)
                    skill: design-spec
                         │
                         ▼
                    skill: design-review (Status: DESIGN_APPROVED)
                         │
                         ▼
                    skill: implement-task
                         │
                         ▼
                    skill: implementation-review (Status: PASS)
                         │
                         ▼
       docs/specs/completed/<task-id>-spec.md
```

---

## 4. Convención de Nomenclatura

Los archivos deben seguir el formato:
* `docs/specs/active/SPEC-<id>-<nombre-descriptivo>.md`
* Ejemplo: `docs/specs/active/SPEC-01-donaciones-mision-validacion.md`

Al completar la implementación y pasar todos los Quality Gates, el archivo se traslada a `docs/specs/completed/` como registro histórico inmutable del desarrollo.

---

## 5. Índice de Especificaciones Activas

| ID | Título y Enlace | Nivel | Estado | Alcance / Propósito Principal |
|:---:|---|:---:|:---:|---|
| **SPEC-03** | [`SPEC-03-topologia-amqp-y-desacoplamiento-notificaciones.md`](active/SPEC-03-topologia-amqp-y-desacoplamiento-notificaciones.md) | ARCHITECTURAL | `ACTIVE` | Topología AMQP Pub/Sub canónica DDD, colas segregadas, clúster Dead Letter (`notificaciones.dlx`), envelope nativo y Hard Cutover inter-servicios. |
| **SPEC-04** | [`SPEC-04-broker-integracion-logistica.md`](active/SPEC-04-broker-integracion-logistica.md) | ARCHITECTURAL | `APPROVED_BY_USER` | Broker de Integración con Logística (Entrega 4): selección entre ≥ 2 proveedores (AMQP/HTTP), comando `entrega.solicitada.<id>.v1`, `mandatory` + acuse, outbox basado en datos. |
| **SPEC-05** | [`SPEC-05-preprod-fiel-rediseno-y-rm01-rm08.md`](active/SPEC-05-preprod-fiel-rediseno-y-rm01-rm08.md) | ARCHITECTURAL | `APPROVED_BY_USER` | Rediseño del roadmap de preprod fiel (base por servicio, despliegue sin Render, contratos vivos con política de aviso en el PR y bloqueo en el post-merge) e implementación de RM-01 a RM-08. |
| **SPEC-06** | [`SPEC-06-auth-mvp-keycloak.md`](active/SPEC-06-auth-mvp-keycloak.md) | ARCHITECTURAL | `APPROVED_BY_USER` | MVP de autenticación con Keycloak (login con email y clave, registro de donante, menú por rol y logout) y backlog de las etapas siguientes (gateway, Google, entidades, CSV). |
| **SPEC-07** | [`SPEC-07-api-gateway-etapa-1.md`](active/SPEC-07-api-gateway-etapa-1.md) | ARCHITECTURAL | `APPROVED_BY_USER` | API gateway, etapa 1 (ADR-E6-02): módulo `api-gateway` con Spring Cloud Gateway WebMVC, rutas sin reescritura (también `/api/logistica/**`), allowlist escrita y `X-Trace-Id`; sin JWT (F5). |
| **SPEC-08** | [`SPEC-08-conexion-de-pantallas.md`](active/SPEC-08-conexion-de-pantallas.md) | ARCHITECTURAL | `PROPOSED` | Conexión de las pantallas del cliente liviano a las APIs (E6): esqueleto compartido, frentes por rol con lista cerrada de archivos, huecos aditivos (HB-21 Contacto, HB-23 camiones deshabilitados) y lo que queda fuera. |
| **SPEC-09** | [`SPEC-09-cierre-e6-demo-punta-a-punta.md`](active/SPEC-09-cierre-e6-demo-punta-a-punta.md) | ARCHITECTURAL | `PROPOSED` | Cierre de la E6 para la demo punta a punta: S2083, pantallas sin controller (F2), estado `EN_PUERTA` con ADR `proposed` (HB-22), tipo y referencia de la notificación (HB-09), token del cliente hacia todos los servicios (F5), demo en el preprod (F6) y barrido de Sonar. |
| **SPEC-10** | [`SPEC-10-seeder-de-demo.md`](active/SPEC-10-seeder-de-demo.md) | ARCHITECTURAL | `PROPOSED` | Seeder de demo: seis meses de historia en todos los servicios más lo que pasa hoy (camión en ruta, entrega en la puerta, pendientes del admin), con la seguridad prendida o apagada. Solo agrega `demo/seeder/` y el overlay `docker-compose.seed.yml`. |
| **SPEC-11** | [`SPEC-11-graphql-de-solo-lectura-en-donaciones.md`](active/SPEC-11-graphql-de-solo-lectura-en-donaciones.md) | ARCHITECTURAL | `APPROVED_BY_USER` | GraphQL de solo lectura en Donaciones (E7, tareas G1 a G4): esquema sin el tipo Donante, resolvers sobre los servicios de aplicación con carga por lotes, límites y M08, ruta pública en el gateway y test de contrato. Se ejecuta con el workflow `frente-backend` y su [manifiesto](active/SPEC-11-graphql.manifiesto.json). `[OBSERVED]` (2026-11-20) Implementada en la rama `E7_graphql`, con PASS en la auditoría de G1 a G4; queda en `active/` hasta que se integre el PR. Contrato: [`donaciones-graphql.md`](../arquitectura/contratos/donaciones-graphql.md); lo que queda, en [DTI-46](../adr/DEUDA_TECNICA.md#dti-46). |
| **SPEC-12** | [`SPEC-12-fotos-de-recepcion-publicas-al-confirmar.md`](active/SPEC-12-fotos-de-recepcion-publicas-al-confirmar.md) | ARCHITECTURAL | `PROPOSED` | Fotos de recepción: la lectura no pide token cuando la entrega ya se confirmó con esa foto; antes de confirmar, solo su entidad dueña. Abre la ruta en el gateway y en Logística |
| **SPEC-HG03** | [`SPEC-HG03-nombre-de-quien-recibio.md`](active/SPEC-HG03-nombre-de-quien-recibio.md) | ARCHITECTURAL | `PROPOSED` | HG-03 de la guía al código: nombre opcional de quien recibió una entrega, privado en Logística (DA-10) |
| **SPEC-HG04** | [`SPEC-HG04-avance-en-unidades.md`](active/SPEC-HG04-avance-en-unidades.md) | ARCHITECTURAL | `PROPOSED` | HG-04 de la guía al código: avance de una necesidad en unidades (llegaron, asignadas sin llegar y sin asignar), aditivo en Donaciones |
| **R11-B04-kit-listado** | [`R11-B04-kit-listado-spec.md`](active/R11-B04-kit-listado-spec.md) | ARCHITECTURAL | `ACTIVE` | Kit de listas de la opción A del harness de frontend (R11-B04, 2026-11-15): toda lista con búsqueda o filtros usa `componentes/listado`, un nombre por campo, cerco en `InterfazFitnessTest` y Pico.css fuera del stack. Escrita después del código. |
| **harness-ui-paso-3-skills** | [`harness-ui-paso-3-skills-spec.md`](active/harness-ui-paso-3-skills-spec.md) | ARCHITECTURAL | `ACTIVE` | Paso 3 del harness de frontend de la opción A (2026-11-15): 3 skills cortas de interfaz, el harness anterior archivado, regla y `AGENTS.md` del módulo con tope, y los cercos de sincronía y tamaño en `agent-check`. |
| **harness-ui-paso-4-workflow** | [`harness-ui-paso-4-workflow-spec.md`](active/harness-ui-paso-4-workflow-spec.md) | ARCHITECTURAL | `ACTIVE` | Paso 4 del harness de frontend de la opción A (2026-11-15): workflow genérico `oleada-ui` con decisiones del usuario trazables por ID, revisión de interfaz bloqueante y hoja de contacto, la plantilla de manifiesto y el check `UI_WAVE_MANIFEST`. |

---

## 6. Índice de Especificaciones Completadas

| ID | Título y Enlace | Nivel | Estado | Alcance / Propósito Principal |
|:---:|---|:---:|:---:|---|
| **SPEC-01** | [`SPEC-01-consolidacion-nivel-4-agent-first.md`](completed/SPEC-01-consolidacion-nivel-4-agent-first.md) | ARCHITECTURAL | `COMPLETED` | Consolidación del repositorio a Nivel 4 (Agent-First Pleno): arnés SDD, suite de 7 skills, generated knowledge, benchmark evals y governance checks. |
| **SPEC-02** | [`SPEC-02-harness-skill-review-pr-adversarial-grepai.md`](completed/SPEC-02-harness-skill-review-pr-adversarial-grepai.md) | ARCHITECTURAL | `COMPLETED` | Implementación de la skill canónica `review-pr`, protocolo GrepAI-First, scripts CLI de contexto y ADR de formalización. |
| **R11-p0-api-listados** | [`R11-p0-api-listados-spec.md`](completed/R11-p0-api-listados-spec.md) | ARCHITECTURAL | `IMPLEMENTADA` | Lote `p0-api-listados` del backlog R11 (2026-11-11): los listados de Donaciones paginan, buscan sin tildes, filtran y cuentan en la base; resumen del admin como conteos. Cerrada el 2026-11-12 con C3, C9 y C10 sin verificar ([DTI-40](../adr/DEUDA_TECNICA.md#dti-40)). |
| **R11-p1-importaciones** | [`R11-p1-importaciones-spec.md`](completed/R11-p1-importaciones-spec.md) | ARCHITECTURAL | `IMPLEMENTADA` | Lote `p1-importaciones` del backlog R11 (R11-20): `GET /api/donantes/archivos` paginado, con búsqueda por nombre y filtros por estado y fecha; nombre y fecha de subida en el archivo (`V22`); pantalla `admin-importaciones`, descarga de las filas con error y el avance que pasa a `ERROR` sin filas (DTI-40, ítem 7). Cerrada el 2026-11-12 (cierre de P1, [DTI-42](../adr/DEUDA_TECNICA.md#dti-42)). |
| **R11-p1-notificaciones** | [`R11-p1-notificaciones-spec.md`](completed/R11-p1-notificaciones-spec.md) | STANDARD (ruta CONTRATO) | `IMPLEMENTADA` | Lote `p1-notificaciones` del backlog R11 (R11-14): la bandeja por persona de Notificaciones pagina, busca sin tildes, filtra por tipo y ordena en la base, con el total en `X-Total-Count` (mismo contrato que R11-p0) y el índice `V6`; el cliente pide de a 20 y dibuja sin leer y leídas según la decisión del usuario. Cerrada el 2026-11-12 (cierre de P1, [DTI-42](../adr/DEUDA_TECNICA.md#dti-42)). |
| **R11-p1-admins** | [`R11-p1-admins-spec.md`](completed/R11-p1-admins-spec.md) | ARCHITECTURAL | `IMPLEMENTADA` | Lote `p1-admins` del backlog R11 (R11-10): cuentas de administración marcadas en el realm, alta de un admin desde el sitio con contraseña provisoria, Mi perfil del admin y el autor de la decisión de una propuesta desde el token (V22). Cerrada el 2026-11-12 (cierre de P1, [DTI-42](../adr/DEUDA_TECNICA.md#dti-42)). |
| **R11-p1-donante-listas** | [`R11-p1-donante-listas-spec.md`](completed/R11-p1-donante-listas-spec.md) | ARCHITECTURAL | `IMPLEMENTADA` | Lote `p1-donante-listas` del backlog R11 (R11-12, R11-13 y R11-18): Entidades y Mis donaciones del donante con búsqueda, categoría y "Ya doné" resueltos en Donaciones (`GET /api/donantes/{id}/entidades`). Cerrada el 2026-11-12 (cierre de P1, [DTI-42](../adr/DEUDA_TECNICA.md#dti-42)). |
| **R11-p1-asignaciones** | [`R11-p1-asignaciones-spec.md`](completed/R11-p1-asignaciones-spec.md) | ARCHITECTURAL | `IMPLEMENTADA` | Lote `p1-asignaciones` del backlog R11 (R11-24): qué algoritmo sugirió cada propuesta y en qué puesto (V24), situación calculada en Donaciones, resumen y tres pestañas. Cerrada el 2026-11-12 (cierre de P1, [DTI-42](../adr/DEUDA_TECNICA.md#dti-42)). |
| **R11-p1-importador** | [`R11-p1-importador-spec.md`](completed/R11-p1-importador-spec.md) | STANDARD | `IMPLEMENTADA` | Lote `p1-importador` del backlog R11 (R11-B08): el importador lee el CSV de donantes de a tandas de 500 sin cargarlo entero y Notificaciones reintenta el aviso de bienvenida cuando la persona todavía no llegó, antes de mandarlo a la cola de mensajes muertos. Sin cambios de contrato. Cerrada el 2026-11-12 en el cierre de P2: el ensayo de 20.000 filas cumple C8 y C9 ([DTI-42](../adr/DEUDA_TECNICA.md#dti-42), ítem 14). |
| **R11-p2-listas-restantes** | [`R11-p2-listas-restantes-spec.md`](completed/R11-p2-listas-restantes-spec.md) | STANDARD (ruta CONTRATO) | `IMPLEMENTADA` | Lote `p2-listas-restantes` del backlog R11 (R11-43): los seguimientos de Logística y el historial del ranking de Incentivos se piden de a una página; Donaciones suma filtros a `/api/entidades`, el orden `ATENCION` y `GET /donaciones-independientes/conteos`; las pantallas de la organización dejan de leer 100 asignadas. Sin migraciones. Cerrada el 2026-11-12 (cierre de P2, [DTI-43](../adr/DEUDA_TECNICA.md#dti-43), ítem 7), con dos ADR `proposed` escritos después del código. |
| **R11-p2-campanita** | [`R11-p2-campanita-spec.md`](completed/R11-p2-campanita-spec.md) | STANDARD (ruta CONTRATO) | `IMPLEMENTADA` | Lote `p2-campanita` del backlog R11 (R11-29 y R11-30): la campanita con desplegable de las 5 sin leer y la bandeja real de la administración, con el aviso de importación terminada por un evento nuevo `importacion.terminada.v1`. Ningún endpoint REST cambia. Cerrada el 2026-11-12 (cierre de P2, [DTI-43](../adr/DEUDA_TECNICA.md#dti-43), ítem 9), con un ADR `proposed` escrito después del código. |
| **R11-p2-actividad** | [`R11-p2-actividad-spec.md`](completed/R11-p2-actividad-spec.md) | ARCHITECTURAL | `IMPLEMENTADA` | Lote `p2-actividad` del backlog R11 (R11-26): registro de la actividad de administración en Donaciones (`V25`) con el `sub` del token, `GET /api/actividad` paginado con filtros, `POST /api/actividad` para lo que pasa por Keycloak y Logística, y la pantalla `admin-actividad`. Ficha: [r11-p2-actividad](../interfaz/flujos/r11-p2-actividad.md). Cerrada el 2026-11-12 (cierre de P2, [DTI-43](../adr/DEUDA_TECNICA.md#dti-43), ítem 2). |


