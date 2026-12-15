# Índice General de Documentación — DonaTrack

> **Portal de Documentación y Arquitectura del Sistema**  
> UTN-FRBA — Diseño de Sistemas (2026) — Grupo 5  
> Última actualización: **2026-10-30**  
> Punto de entrada del repositorio: [`Readme.md`](../Readme.md)

---

## 🗺️ Mapa de Navegación de docs/

El portal de documentación está organizado de forma modular según su área de competencia:

```text
docs/
├── ESTADO_DOCUMENTACION.md                # Panel central de auditoría y vigencia técnica
├── README.md                              # Este índice de navegación
├── context-index.md                       # 🤖 Routing de contexto para coding agents (qué leer por tarea)
│
├── auditoria/                             # Sistema de aseguramiento y verificación adversarial
│   ├── README.md                          # 🟢 Portal y catálogo de auditorías y directivas
│   ├── plan-revisor-critico.md            # Plan de auditoría, checklists y matriz de evaluación
│   ├── revision-critica-devops-ci.md      # 🟢 Revisión crítica y auditoría de CI/CD, Dockerfiles y scripts
│   └── auditoria-directivas-agentes.md    # 🤖 Auditoría de repositorio bajo directivas de agentes IA (Maturity Scorecard)
│
├── arquitectura/                          # Especificaciones de dominio, DDD y Shared Kernel
│   ├── README.md                          # 🟢 Portal e índice canónico de arquitectura y agregados
│   ├── principios-diseno-arquitectura.md  # Fundamentación teórica, 8 atributos, SOLID, GRASP, GoF, DDD
│   ├── shared-kernel.md                   # CrudRepository, eventos de dominio y OpenAPI
│   ├── logging-trazabilidad.md            # Observabilidad distribuida, MDC y traceId
│   ├── metricas-de-negocio.md             # Contadores de Micrometer de negocio (M01, M04, M13, M16, M10r) para tableros
│   ├── analisis-arquitectonico.md         # Diagnóstico estructural del monorepo
│   ├── guia-patrones-diseno.md            # Catálogo de patrones de diseño aplicados
│   ├── catalogo-errores.md                # ⚠️ Catálogo unificado de códigos de error (ERR-INF, ERR-VAL, etc.)
│   ├── aggregates-donaciones.md           # Aggregates DDD, 7 estados de DI y Propuesta
│   ├── aggregates-incentivos.md           # Aggregates de gamificación, Insignia y Rankings
│   ├── aggregates-logistica.md            # Aggregates de transporte, rutas y camiones
│   ├── aggregates-notificaciones.md       # Réplica ligera y contratos REST sincrónicos
│   ├── contratos-rest.md                  # Contratos REST consolidados, OpenAPI 3.0 y Swagger UI
│   ├── eventos-amqp.md                    # Topología RabbitMQ y contratos de eventos asíncronos
│   ├── seguridad/matriz-permisos.md       # Matriz de permisos E6: rol, permiso y pertenencia por endpoint (borrador)
│   ├── contratos/                         # Especificaciones OpenAPI 3.0 (YAML), esquema y contrato GraphQL de Donaciones (SPEC-11), Schemas JSON y guía de migración E4
│   ├── diagramas/                         # Diagramas UML de E7 como código (PlantUML + SVG, estética Lucid): componentes, despliegue, clases, DER y secuencias
│   └── diseno/                            # Bitácoras de refactor por oleadas, diagramas PUML y anexos
│       ├── README.md                      # 🟢 Portal de diseño y anexos técnicos
│       ├── donaciones/                # Diagrama de clases, DER implementado (V1-V12), cambios al DER y componentes de persistencia
│       ├── incentivos/
│       ├── logistica/
│       ├── notificaciones/
│       ├── common/                        # Estilos compartidos donatrack-style.puml
│       └── anexos-tecnicos/               # Modelos técnicos de build autogenerados por Maven
│
├── testing/                               # Pruebas automatizadas y contratos
│   ├── README.md                          # 🟢 Portal general y mapa de testing
│   ├── auditoria-arquitectura-testing.md  # 🏛️ Auditoría integral y Blueprint de Arquitectura de Testing y QA (Documento Maestro)
│   ├── integration-tests.md               # Arquitectura de tests E2E y clientes tipados
│   ├── testing-performance.md             # Optimización de compilación, surefire, slices WebMvc y TIA
│   ├── demo-seeder.md                     # Seeder de demo: seis meses de historia y lo de hoy (SPEC-10)
│   ├── ensayo-importacion-20000.md        # Ensayo de importación de 20.000 donantes: cómo se corre y qué alcanza (R11-03)
│   ├── plan-auditoria-y-blueprint-qa.md   # Plan de auditoría y arquitectura target de testing y QA
│   ├── decisiones-diseno-auditoria-qa.md  # Decisiones de diseño y justificación de alternativas descartadas
│   ├── preprod-fiel.md                    # Criterio de preprod fiel, estado de CI/CD e integración y brechas
│   ├── preprod-fiel-arquitectura-objetivo.md # Alternativas por brecha, entorno, pipeline y estratos objetivo
│   ├── preprod-fiel-roadmap.md            # Roadmap por entrega (E5–E7), rediseño de la SPEC-05 y estado de implementación
│   ├── diagnostico-integration-tests-e5.md # Diagnóstico de integration-tests en E5: línea base, hallazgos y propuestas
│   ├── demo-publica-tunel.md              # Demo pública por túnel: stack en una PC + Quick Tunnels de Cloudflare (E6)
│   ├── auditoria/                         # 🧪 Compendio de auditoría de testing y arquitectura target (6 docs + README)
│   └── postman/                           # LEGADO: copia anterior; la fuente vigente es ../postman/ (raíz del repo)
│
├── cicd/                                  # Automatización, CI/CD y políticas de PR
│   ├── README.md                          # 🟢 Portal de CI/CD y automatización
│   ├── DonaTrack-CICD.md                  # Documentación de pipelines y workflows de GitHub Actions
│   └── assignment_reminders_plan.md       # Recordatorios de inactividad de PRs en Discord
│
├── IA/                                    # Lineamientos de ingeniería con Inteligencia Artificial
│   ├── README.md                          # Mapa de prompts y normas de uso
│   ├── 01-principios-de-uso.md … 05
│   ├── 06-contexto-base-donatrack.md      # Snippet de contexto para asistentes de IA
│   ├── 07-errores-frecuentes-sonarcloud-ia.md # Prevención y checklist pre-flight SonarCloud
│   ├── review/
│   │   └── evaluator.md                  # 🤖 Política Generator/Evaluator, Review Contract, vectores V1–V9
│   ├── evals/                             # 🧪 Suite de evaluación del harness (Wave 9)
│   │   ├── README.md                      # Output Contract v1, Critical Failures, A/B methodology, execution policy
│   │   ├── scenarios/                     # 11 scenarios E01–E11 (golden + adversariales integrados)
│   │   ├── scorecards/                    # Plantilla de scorecard por run
│   │   └── results/                       # Resultados de runs (no versionados individualmente)
│   ├── history/                           # Histórico: AGENTS-v3.5.md y el harness de interfaz anterior (harness-ui-2026-11/)
│   └── prompts/                           # Prompts especializados por rol de equipo
│
├── herramientas/                          # Aplicaciones web y utilidades locales
│   ├── README.md                          # 🟢 Portal de herramientas y utilidades
│   ├── documentador/                      # Generador interactivo de minutas y ADRs
│   └── hub/                               # Visor web de documentación y PDFs de entregas
│
├── adr/                                   # 🔒 Registros de Decisión de Arquitectura (Log4brains)
│   ├── README.md                          # ⚖️ Fuente canónica de ADR governance (Two-Gate Rule, lifecycle, MADR)
│   ├── index.md                           # 🟢 Base de conocimientos local de Log4brains
│   ├── DEUDA_TECNICA.md                   # Registro de deuda técnica (DTI-01 a DTI-57) con ADRs enlazados
│   └── donaciones, notificaciones, etc.   # Decisiones de arquitectura por microservicio (Log4brains)
│
├── specs/                                 # 📋 Especificaciones técnicas y funcionales (SDD)
│   ├── README.md                          # Normas de ciclo de vida de especificaciones
│   ├── active/                            # Specs en curso de diseño o implementación (SPEC-03 a SPEC-12, R11-p1-importador, R11-p2-actividad, R11-p2-listas-restantes)
│   └── completed/                         # Specs cerradas y verificadas (SPEC-01, SPEC-02, R11-p0-api-listados y las cinco de R11-p1)
│
├── generated/                              # 🤖 Conocimiento generado mecánicamente del repositorio (Generated Knowledge)
│   ├── README.md                          # Visión general y reglas de regeneración
│   ├── endpoints-catalog.md               # Catálogo unificado de 100 endpoints REST
│   ├── events-catalog.md                  # Catálogo unificado de eventos AMQP y schemas
│   ├── architecture-graph.md              # Topología y grafo de dependencias entre microservicios
│   └── contracts-summary.json             # Sumario estructurado de contratos en formato JSON
│
├── agentes/                               # 🧠 Informes de investigación en desarrollo con agentes IA
│   ├── README.md                          # 🟢 Portal de investigación en ingeniería con agentes
│   ├── informe-agent-friendly-repository-architecture.md
│   ├── informe-harness-engineering-pi-gentle-pi.md
│   ├── informe-agent-graphs.md
│   ├── informe-orquestadores-control-planes-coding-agents.md
│   └── evals-agentes-resumen.md
│
├── requerimientos/                        # 📋 Requerimientos por entrega
│   ├── requerimientos-e6.md               # RF/RNF de E6 y decisiones D1–D33 (insumo de ADRs; D1 cerrada con Keycloak)
│   ├── plan-e6-trabajo-sin-auth.md        # Trabajo de E6 que avanza sin auth ni estilos (priorizado)
│   ├── plan-e6-cliente-datos-reales-y-gateway.md # Cliente con datos reales, gateway y base para auth (alternativas y fases)
│   ├── brechas-de-datos-por-pantalla-e6.md # Qué pantallas conectan hoy y qué le falta al backend (insumo de F2)
│   └── requerimientos-e7.md               # Rondas de decisión de E7 (observabilidad, autorestart, rate limiting, gRPC o GraphQL); Rondas 1 a 4 respondidas (GraphQL en Donaciones, stack Grafana, todo en Kubernetes con kind y Kustomize, revisado el 2026-11-18 a Docker Swarm de un nodo con réplicas en la revisión de simplificación (§5, rondas S1 a S5: Swarm, nginx (revertido el mismo día después de la prueba de Swarm: sin proxy delante), otel-lgtm con OTLP, seis métricas propias, GraphQL sin el donante y consumido por una pantalla existente), rate limiting en el gateway con Redis), Ronda 5 (GraphQL) y Ronda 6 (diagramas, ADR y consultas a la cátedra) respondidas, con Q15 (reparto del trabajo) en su versión 2 del 2026-11-17 (reparto por tarea con dedicación por persona, sprint de cluster, parciales y punto de control del 22/11; CPM vivo; defensa el 4/12) a la espera del ajuste del resto del grupo y Q02 cerrada (Key Broker diferido, E7-S04d)
│
├── interfaz/                              # 🎨 Proceso de diseño de la interfaz del cliente liviano (E6)
│   ├── README.md                          # Proceso en 6 pasos, quién decide, listo para entregar, cómo extender
│   ├── bocetos-e1.md · mapa-del-sitio.md  # Insumos: inventario de bocetos de E1 y mapa con niveles
│   ├── roadmap-vistas-enunciado.md        # Vistas del enunciado que faltan y las fases para terminarlas
│   ├── direccion-de-arte.md               # Ambición gráfica con piso de accesibilidad, libertad creativa y oficio
│   ├── patrones-y-microcopy.md            # Componentes, estados, avisos, textos y heurísticas
│   ├── tono-y-comunicacion.md             # Voz, tono, estados, cifras y filtro de tono, comunes a todo el sitio
│   ├── temas-ab.md · bitacora.md          # Catálogo de temas A/B y decisiones de diseño
│   ├── guia/                              # E7: la guía «Huerta y galpón» versionada (guia-y-pantallas.html), sus partes y el armado
│   ├── backlog-guia-al-codigo.md          # E7: la guía al código por olas (C0, C1, ORG, DON, PUB1, ADM1, PUB2, ADM2 y Z), con decisiones e ítems
│   ├── backlog-guia-al-codigo.*.manifiesto.json # Manifiestos oleada-ui/1 de cada ola (c0, c1, org, don, pub1, adm1, pub2, adm2 y z)
│   ├── identidad/                         # El brief de la identidad del sitio (Raíces) y sus referencias
│   ├── flujos/ · evidencia/               # Fichas de flujo aprobadas y capturas de las decisiones
│   ├── historico/                         # Identidades retiradas el 2026-11-03; no es guía para diseñar
│   ├── encargos/                          # Histórico: encargos de la corrida creativa del harness anterior
│   └── plantillas/                        # Ficha de flujo (construir-ui), brief de identidad y manifiesto de oleada (oleada-ui)
│
├── entrega-4/                             # 🟢 Documentación de Entrega 4 (índice: README.md)
│   ├── README.md                          # Índice de los .md de la entrega
│   ├── integracion/                       # Catálogo de mensajes y matriz productor-consumidor
│   ├── donaciones/                        # Bitácoras, plan y guion del broker de logística
│   ├── arquitectura/principios.md         # Reglas comunes de persistencia, outbox, aislamiento e idempotencia
│   ├── arquitectura/entregable-5/         # Entregable 5: informe .docx/.pdf, fuente y constructor
│   ├── arquitectura/arquitectura-sistema.md # Respaldo técnico verificado del entregable 5
│   ├── arquitectura/anexo-servicios.md     # Anexo por servicio del documento de arquitectura (entregable 3)
│   └── arquitectura/diagramas/            # Diagramas complementarios (PlantUML + PNG)
│       └── rabbit/                        # Topología RabbitMQ por flujo (exchanges, colas, DLQ)
│
├── entrega-7/
│   ├── arquitectura/diagramas/            # Borrador de componentes y despliegue en Docker Swarm (PlantUML + PNG)
│   ├── evidencia/                         # Evidencia de pruebas de E7 (O7: alertas; O5: punta a punta; S5: seguridad; I2: integración)
│   └── presentacion/                      # Material de la defensa oral de E7 (resumen, reparto, hojas de repaso, límites, ensayo)
│
├── entrega-final/                         # Entrega final: video, diagramas, entregables, casos de prueba, despliegue, guion, casos de uso, decisiones, API, bocetos e índice de la carpeta
│
└── entregas/                              # 🔒 Enunciados oficiales y diagramas entregados
    ├── README.md                          # 🎓 Matriz curricular e índice de entregas 1 a 7
    ├── 1/ … 4/                            # PDFs de requerimientos de cátedra
    ├── Enunciado-TP-Anual-2026.pdf        # Enunciado completo y final (entregas 1 a 7)
    └── 1/interfaz/                        # Bocetos Figma y mapa de navegación (dentro de la entrega 1)
```

---

## 🛠️ Comandos de Compilación del Monorepo (Maven)

* **Build completo del reactor:** `mvn clean test`
* **Compilación de un módulo específico:** Utilizar siempre el flag `-am` (`--also-make`) para resolver dependencias internas del reactor (`common-lib`):
  ```bash
  mvn test -pl notificaciones-service -am
  ```
  *(Nota: ejecutar `mvn test -pl notificaciones-service` sin `-am` requerirá que `common-lib` haya sido previamente instalada en el repositorio local vía `mvn install -DskipTests -pl common-lib`).*

---

## 📌 Enlaces Rápidos

* 🤖 **Context Router para Agentes** *(qué leer por tipo de tarea)*: [context-index.md](context-index.md)
* 🔍 **Diagnóstico de Vigencia y Auditoría:** [ESTADO_DOCUMENTACION.md](ESTADO_DOCUMENTACION.md)
* 🏛️ **Portal de Arquitectura y Agregados:** [arquitectura/README.md](arquitectura/README.md)
* 🧪 **Portal de Testing y Estrategia de Pruebas:** [testing/README.md](testing/README.md)
* 🛡️ **Portal de Auditoría y Aseguramiento:** [auditoria/README.md](auditoria/README.md)
* 🚀 **Portal de CI/CD e Integración Continua:** [cicd/README.md](cicd/README.md)
* 🛠️ **Portal de Herramientas y Utilidades:** [herramientas/README.md](herramientas/README.md)
* 🧠 **Portal de Investigación de Agentes IA:** [agentes/README.md](agentes/README.md)
* 🛡️ **Plan de Auditoría y Marco Revisor Crítico:** [auditoria/plan-revisor-critico.md](auditoria/plan-revisor-critico.md)
* 🤖 **Auditoría de Repositorio bajo Directivas de Agentes IA:** [auditoria/auditoria-directivas-agentes.md](auditoria/auditoria-directivas-agentes.md)
* 📋 **Especificaciones Técnicas y Funcionales (SDD):** [specs/README.md](specs/README.md)
* 🗂️ **Conocimiento Generado del Repositorio:** [generated/README.md](generated/README.md)
* 📐 **Principios de Diseño y Arquitectura (Documento Maestro):** [arquitectura/principios-diseno-arquitectura.md](arquitectura/principios-diseno-arquitectura.md)
* 🧩 **Guía de Patrones de Diseño Aplicados:** [arquitectura/guia-patrones-diseno.md](arquitectura/guia-patrones-diseno.md)
* ⚠️ **Catálogo Unificado de Errores:** [arquitectura/catalogo-errores.md](arquitectura/catalogo-errores.md)
* 🏗️ **Dominio y Persistencia Compartida:** [arquitectura/shared-kernel.md](arquitectura/shared-kernel.md)
* 🔄 **Guía de Migración de Contratos E4 (Notificaciones):** [arquitectura/contratos/guia-migracion-notificaciones-e4.md](arquitectura/contratos/guia-migracion-notificaciones-e4.md)
* 📊 **Trazabilidad y Formato de Logs:** [arquitectura/logging-trazabilidad.md](arquitectura/logging-trazabilidad.md)
* 🎓 **Matriz Curricular de Entregas:** [entregas/README.md](entregas/README.md)
* 📋 **Requerimientos de Entrega 6 (cliente liviano, autenticación y gateway):** [requerimientos/requerimientos-e6.md](requerimientos/requerimientos-e6.md)
* 📋 **Requerimientos de Entrega 7 (observabilidad y seguridad; rondas de decisión):** [requerimientos/requerimientos-e7.md](requerimientos/requerimientos-e7.md)
* 🔎 **GraphQL de solo lectura en Donaciones (E7, tareas G1 a G4, implementadas en la rama `E7_graphql`, PR pendiente):** [SPEC-11](specs/active/SPEC-11-graphql-de-solo-lectura-en-donaciones.md) · [contrato](arquitectura/contratos/donaciones-graphql.md) · [esquema](arquitectura/contratos/donaciones.graphqls) · [manifiesto del frente](specs/active/SPEC-11-graphql.manifiesto.json) · [guía del workflow `frente-backend`](IA/prompts/orquestacion-frente-backend.md) (primera corrida real: este frente) · lo que queda: [DTI-46](adr/DEUDA_TECNICA.md#dti-46)
* 🧭 **ADRs de E7 (`proposed`, PR de los ADR):** [despliegue en Docker Swarm de un nodo, con réplicas](adr/20261118-despliegue-en-docker-swarm-de-un-nodo-con-replicas.md) · [observabilidad con OpenTelemetry y `otel-lgtm`](adr/20261118-observabilidad-con-opentelemetry-y-grafana-otel-lgtm.md) · [proxy HTTPS y volúmenes en el despliegue público de Swarm](adr/20261211-proxy-https-y-volumenes-en-el-despliegue-publico-de-swarm.md) · [rate limiting en el gateway](adr/20261115-rate-limiting-en-el-api-gateway-por-cuenta-o-por-ip.md) · [GraphQL de solo lectura en Donaciones](adr/donaciones-service/20261117-graphql-de-solo-lectura-en-donaciones.md)
* 🖼️ **El cliente sirve las fotos de las páginas públicas (`proposed`):** [ADR del proxy de fotos del cliente](adr/20261211-lectura-publica-de-fotos-de-entregas-confirmadas.md)
* 🧾 **HG-03, quien recibió una entrega (propuesta):** [SPEC-HG03](specs/active/SPEC-HG03-nombre-de-quien-recibio.md) · [ADR del nombre de quien recibió (`proposed`)](adr/logistica-service/20261125-nombre-de-quien-recibio-la-entrega.md)
* 📊 **HG-04, avance de una necesidad en unidades (propuesta):** [SPEC-HG04](specs/active/SPEC-HG04-avance-en-unidades.md) · contrato: `avance` en [`openapi-donaciones.yaml`](arquitectura/contratos/openapi-donaciones.yaml) (1.14.0)
* 🗺️ **Diagramas de E7 (borrador de componentes y de despliegue en Docker Swarm):** [entrega-7/arquitectura/diagramas/](entrega-7/arquitectura/diagramas/README.md)
* 🧩 **Diagramas UML del sistema (componentes, despliegue, clases, DER y secuencias, estética Lucid):** [arquitectura/diagramas/](arquitectura/diagramas/README.md)
* 🚨 **Evidencia de O7 (alertas M26, M24 y M25 verificadas en Swarm):** [entrega-7/evidencia/o7-verificacion-alertas.md](entrega-7/evidencia/o7-verificacion-alertas.md)
* 🔗 **Evidencia de O5 (pedidos seguidos por trazas, logs y métricas en Swarm):** [entrega-7/evidencia/o5-verificacion-punta-a-punta.md](entrega-7/evidencia/o5-verificacion-punta-a-punta.md)
* 🛡️ **Revisión de seguridad de S5 (Trivy, 401 de Keycloak y ADR del PR 1012), lista para el visto:** [entrega-7/evidencia/s5-revision-seguridad.md](entrega-7/evidencia/s5-revision-seguridad.md)
* 🎤 **Material de la defensa oral de E7 (la entrega explicada desde cero, reparto, hojas de repaso con el guion de cada integrante, límites conocidos y guía del ensayo):** [entrega-7/presentacion/](entrega-7/presentacion/README.md)
* 🧪 **Integración final de E7 (I2), con la prueba de humo en Swarm (una réplica verificada; dos, parcial) y el diagnóstico de Postgres y de las réplicas en Swarm:** [entrega-7/evidencia/i2-integracion-y-humo.md](entrega-7/evidencia/i2-integracion-y-humo.md)
* 🎬 **Entrega final (opciones de video, diagramas, estado de los entregables, calendario, casos de prueba y despliegue en Azure):** [entrega-final/README.md](entrega-final/README.md) · [pasos del despliegue](entrega-final/05-despliegue-azure.md) · [guion del video](entrega-final/06-guion-video.md) · [casos de uso](entrega-final/07-casos-de-uso.md) · [decisiones de diseño](entrega-final/08-decisiones-de-diseno.md) · [documentación de la API](entrega-final/09-documentacion-de-la-api.md) · [bocetos](entrega-final/10-bocetos-de-interfaz.md) · [video final](entrega-final/video/README.md) · [grabación de la pantalla](entrega-final/12-grabacion.md) · [índice de la carpeta](entrega-final/11-indice-de-la-carpeta.md) · [documento de entrega](entrega-final/13-entrega-final.html)
* 🧭 **Plan de trabajo de E6 sin autenticación ni estilos:** [requerimientos/plan-e6-trabajo-sin-auth.md](requerimientos/plan-e6-trabajo-sin-auth.md)
* 🔌 **Plan del cliente liviano con datos reales y gateway (alternativas y fases):** [requerimientos/plan-e6-cliente-datos-reales-y-gateway.md](requerimientos/plan-e6-cliente-datos-reales-y-gateway.md) · brechas por pantalla: [requerimientos/brechas-de-datos-por-pantalla-e6.md](requerimientos/brechas-de-datos-por-pantalla-e6.md)
* 🎨 **Proceso de diseño de la interfaz (UX, identidad visual y vistas):** [interfaz/README.md](interfaz/README.md) · reglas del módulo: [../cliente-liviano/AGENTS.md](../cliente-liviano/AGENTS.md)
* 🌱 **Guía «Huerta y galpón» al código (E7):** [la guía versionada](interfaz/guia/guia-y-pantallas.html) · [backlog por olas](interfaz/backlog-guia-al-codigo.md) · [manifiesto de C0](interfaz/backlog-guia-al-codigo.c0.manifiesto.json) · [manifiesto de C1](interfaz/backlog-guia-al-codigo.c1.manifiesto.json) · [manifiesto de ORG](interfaz/backlog-guia-al-codigo.org.manifiesto.json) y la [ficha del buzón](interfaz/flujos/guia-org-buzon.md) · [manifiesto de DON](interfaz/backlog-guia-al-codigo.don.manifiesto.json) y sus fichas de [Misiones](interfaz/flujos/guia-don-misiones.md) y del [inicio de la persona](interfaz/flujos/guia-don-inicio-persona.md) · [manifiesto de PUB1](interfaz/backlog-guia-al-codigo.pub1.manifiesto.json) · [manifiesto de ADM1](interfaz/backlog-guia-al-codigo.adm1.manifiesto.json) y sus fichas de [Ranking](interfaz/flujos/guia-adm-ranking.md) y de [los gráficos del inicio](interfaz/flujos/guia-adm-inicio-graficos.md) · [manifiesto de PUB2](interfaz/backlog-guia-al-codigo.pub2.manifiesto.json) · [manifiesto de ADM2](interfaz/backlog-guia-al-codigo.adm2.manifiesto.json) · [manifiesto de Z](interfaz/backlog-guia-al-codigo.z.manifiesto.json), el cierre · [ADR `proposed` «Huerta y galpón»](adr/cliente-liviano/20261122-huerta-y-galpon-la-guia-como-sistema-visual-y-un-esqueleto-por-rol.md) · deuda de C0: [DTI-56](adr/DEUDA_TECNICA.md#dti-56), de C1: [DTI-47](adr/DEUDA_TECNICA.md#dti-47), de ORG: [DTI-48](adr/DEUDA_TECNICA.md#dti-48) de DON: [DTI-49](adr/DEUDA_TECNICA.md#dti-49) de PUB1: [DTI-50](adr/DEUDA_TECNICA.md#dti-50) de ADM1: [DTI-51](adr/DEUDA_TECNICA.md#dti-51) de PUB2: [DTI-52](adr/DEUDA_TECNICA.md#dti-52), de ADM2: [DTI-53](adr/DEUDA_TECNICA.md#dti-53) y de Z: [DTI-54](adr/DEUDA_TECNICA.md#dti-54) (los huecos sin conectar y lo que queda fuera de Z)
* 📚 **Índice de documentación de Entrega 4:** [entrega-4/README.md](entrega-4/README.md)
* 📜 **Principios Arquitectónicos de Entrega 4:** [entrega-4/arquitectura/principios.md](entrega-4/arquitectura/principios.md)
* 🏗️ **Documento de Arquitectura del Sistema (Entrega 4, entregable 5):** [entrega-4/arquitectura/entregable-5/](entrega-4/arquitectura/entregable-5/README.md) · respaldo técnico: [arquitectura-sistema.md](entrega-4/arquitectura/arquitectura-sistema.md) · topología RabbitMQ: [diagramas/rabbit/](entrega-4/arquitectura/diagramas/rabbit/README.md)
* 🏛️ **Auditoría Integral y Blueprint de Testing y QA (Documento Maestro):** [testing/auditoria-arquitectura-testing.md](testing/auditoria-arquitectura-testing.md)
* 🧪 **Guía de Pruebas de Integración:** [testing/integration-tests.md](testing/integration-tests.md)
* ⚡ **Optimización de Compilación y Testing (TIA):** [testing/testing-performance.md](testing/testing-performance.md)
* 🖼️ **Fotos de recepción públicas al confirmar la entrega (propuesta):** [SPEC-12](specs/active/SPEC-12-fotos-de-recepcion-publicas-al-confirmar.md)
* 🎬 **Seeder de demo (propuesta):** [SPEC-10](specs/active/SPEC-10-seeder-de-demo.md) · [testing/demo-seeder.md](testing/demo-seeder.md)
* 🕒 **Hora estimada de llegada en el seguimiento (HG-02, Logística 1.12.0):** [spec](specs/active/HG-02-hora-estimada-de-llegada-spec.md) · [contratos REST](arquitectura/contratos-rest.md)
* 📏 **Ensayo de importación de 20.000 donantes:** [testing/ensayo-importacion-20000.md](testing/ensayo-importacion-20000.md)
* 📄 **Listados paginados y cifras de Donaciones (R11-01, implementada en la oleada P0):** [spec del lote p0-api-listados](specs/completed/R11-p0-api-listados-spec.md) · [backlog de la revisión del 2026-11-11](interfaz/backlog-revision-2026-11-11.md) · ADRs `proposed`: [listados siempre paginados](adr/donaciones-service/20261111-listados-paginados-de-donaciones-sin-lista-completa.md), [búsqueda sin tildes](adr/donaciones-service/20261111-busqueda-sin-tildes-con-unaccent-en-el-esquema-del-servicio.md), [SQL nativo y lectura por lote](adr/donaciones-service/20261111-consultas-de-listado-en-sql-nativo-y-lectura-por-lote.md), [cifras del admin como conteos](adr/donaciones-service/20261111-cifras-del-admin-como-conteos-en-un-resumen.md) y [`fecha_alta` y últimos importados](adr/donaciones-service/20261111-fecha-de-alta-del-donante-y-ultimos-importados-en-el-archivo.md) · deuda: [DTI-39](adr/DEUDA_TECNICA.md#dti-39) y [DTI-40](adr/DEUDA_TECNICA.md#dti-40)
* 📥 **Pantalla de importaciones del admin (R11-20, construida 2026-11-12):** [spec del lote p1-importaciones](specs/completed/R11-p1-importaciones-spec.md) · [ficha de flujo](interfaz/flujos/r11-p1-importaciones.md)
* 📄 **Entidades y Mis donaciones del donante con filtros en el servidor (R11-12, R11-13 y R11-18, implementada):** [spec del lote p1-donante-listas](specs/completed/R11-p1-donante-listas-spec.md)
* 📄 **Asignaciones con el algoritmo y el puesto de cada propuesta (R11-24, propuesta, implementada):** [spec del lote p1-asignaciones](specs/completed/R11-p1-asignaciones-spec.md) · [ficha de flujo](interfaz/flujos/r11-p1-asignaciones.md)
* 🗂️ **Donantes y Donaciones como bandeja, y la búsqueda de las asignaciones decididas (R11-34 y R11-35, construida en `p2-admin-bandeja`):** [ficha de flujo](interfaz/flujos/r11-p2-admin-bandeja.md) · contrato: búsqueda de las decididas, `motivoDescarte` y `decididasSinFecha` en [`openapi-donaciones.yaml`](arquitectura/contratos/openapi-donaciones.yaml) (1.12.0), migración `V26`
* 🏠 **Portada y públicas con la sesión iniciada, y Bajo tierra sin rótulos pisados (R11-15 y R11-17, construida 2026-11-12):** [ficha de flujo](interfaz/flujos/r11-p1-portada.md) · deuda: [DTI-42](adr/DEUDA_TECNICA.md#dti-42), ítem 1
* 🪟 **Ventanas que bloquean el fondo y publicar una necesidad en 3 pasos (R11-32 y R11-31, construida en `p2-ventanas`):** [ficha de flujo](interfaz/flujos/r11-p2-ventanas.md) · [ADR `proposed`](adr/cliente-liviano/20261112-ventanas-que-bloquean-el-fondo-con-showmodal-sobre-el-dialogo-con-popover.md)
* 🔐 **Contraseña provisoria cifrada en la sesión (Spring Session JDBC):** [ADR `proposed`](adr/cliente-liviano/20261113-contrasena-provisoria-cifrada-en-la-sesion-con-aes-gcm.md)
* 🎨 **Sin Pico.css: la base es CSS propio con tokens (kit de listas R11-B04):** [ADR `proposed`](adr/cliente-liviano/20261114-sin-pico-css-en-el-cliente-liviano.md)
* 🧭 **Harness de interfaz de la opción A: sistema cerrado y tres skills cortas (`construir-ui`, `revisar-ui`, `explorar-ui`):** [ADR `proposed`](adr/cliente-liviano/20261115-harness-de-interfaz-con-sistema-cerrado-y-tres-skills-cortas.md) · [spec del paso 3](specs/active/harness-ui-paso-3-skills-spec.md) · [spec del paso 4: workflow `oleada-ui`](specs/active/harness-ui-paso-4-workflow-spec.md), con su [guía](IA/prompts/orquestacion-oleada-ui.md) y la [plantilla de manifiesto](interfaz/plantillas/manifiesto-oleada.ejemplo.json) · [harness anterior, archivado](IA/history/harness-ui-2026-11/README.md) · deuda: [DTI-44](adr/DEUDA_TECNICA.md#dti-44), ítems 15 y 16
* 🔎 **Entidades y necesidades por el GraphQL de Donaciones (E7, P1 a P3):** [ADR `proposed`](adr/cliente-liviano/20261130-adaptador-graphql-de-entidades-y-necesidades-con-clave-propia-y-armado-compartido.md): clave propia `cliente.datos.publico-entidades` y armado de la vista compartido con el REST
* 📝 **Ver y corregir la solicitud mientras se espera (R11-41, construida en `p2-pendiente-solicitud`):** [ficha de flujo](interfaz/flujos/r11-p2-pendiente-solicitud.md) · contrato: `GET` y `PUT /api/personas/{id}/solicitud-entidad` en [`openapi-donaciones.yaml`](arquitectura/contratos/openapi-donaciones.yaml) (1.11.0) y `ERR-EST-115` en el [catálogo de errores](arquitectura/catalogo-errores.md) · deuda que salda: [DTI-41](adr/DEUDA_TECNICA.md#dti-41), ítem 4, y el `aria-current` de [DTI-42](adr/DEUDA_TECNICA.md#dti-42), ítem 1
* 📄 **ADRs de la oleada P1 de R11 (`proposed`, escritos después del código):** [cuentas de administración en el realm](adr/auth-service/20261112-cuentas-de-administracion-marcadas-en-el-realm-y-alta-desde-el-sitio.md) · [autor de la decisión desde el token](adr/donaciones-service/20261112-autor-de-la-decision-de-una-propuesta-desde-el-token.md) · [historial de importaciones](adr/donaciones-service/20261112-historial-de-importaciones-con-nombre-y-fecha-de-subida-en-el-archivo.md) · [entidades vistas por un donante](adr/donaciones-service/20261112-entidades-vistas-por-un-donante-en-un-recurso-propio-con-la-marca-ya-le-dono.md) · [bandeja paginada](adr/notificaciones-service/20261112-bandeja-por-persona-paginada-con-busqueda-sin-tildes-por-translate.md) · [mapa por período y con tope](adr/logistica-service/20261112-mapa-publico-por-periodo-y-con-tope.md) · [sugerencias de cada algoritmo](adr/donaciones-service/20261112-propuestas-con-la-sugerencia-de-cada-algoritmo-y-su-situacion-calculada-en-donaciones.md) · deuda: [DTI-42](adr/DEUDA_TECNICA.md#dti-42)
* 📋 **Tablero del inicio de la empresa donante, tres columnas paginadas (R11-25, aprobado y construido en el lote `p2-tablero`):** [ficha de flujo](interfaz/flujos/r11-p2-tablero.md)
* 📥 **Importador de donantes por partes (R11-B08, implementada; ensayo verificado en el cierre de P2):** [spec del lote p1-importador](specs/completed/R11-p1-importador-spec.md) · [ensayo de 20.000 filas](testing/ensayo-importacion-20000.md) · deuda: [DTI-40](adr/DEUDA_TECNICA.md#dti-40)
* 🗂️ **Registro de actividad de administración (R11-26, construida 2026-11-12):** [spec del lote p2-actividad](specs/completed/R11-p2-actividad-spec.md) · [ficha de flujo](interfaz/flujos/r11-p2-actividad.md) · [ADR `proposed`](adr/donaciones-service/20261112-registro-de-actividad-de-administracion-en-donaciones.md) · deuda: [DTI-42](adr/DEUDA_TECNICA.md#dti-42), ítem 2, y [DTI-43](adr/DEUDA_TECNICA.md#dti-43), ítem 2
* 📄 **Las listas que faltan (R11-43, implementada y verificada con el stack propio):** [spec del lote p2-listas-restantes](specs/completed/R11-p2-listas-restantes-spec.md): seguimientos de Logística e historial del ranking de a una página, conteos y filtros de organizaciones en Donaciones, y las pantallas de la organización sin leer 100 asignadas · ADRs `proposed`: [seguimientos e historial paginados](adr/20261112-seguimientos-de-logistica-e-historial-del-ranking-paginados-por-defecto.md) · [cifras de la organización](adr/donaciones-service/20261112-cifras-de-la-organizacion-como-conteos-y-orden-de-lo-que-hay-que-atender.md)
* 🔔 **Campanita con desplegable y avisos de la administración (R11-29 y R11-30, construida, con la bandeja real del admin):** [spec del lote p2-campanita](specs/completed/R11-p2-campanita-spec.md) · [ficha de flujo](interfaz/flujos/r11-p2-campanita.md) · [ADR `proposed`](adr/20261112-aviso-de-importacion-terminada-por-evento-amqp-a-la-bandeja-compartida-de-la-administracion.md)
* 📈 **Gráficos del inicio del admin (R11-42, construidos en `p2-admin-graficos`):** [sección de la ficha](interfaz/flujos/raices-entidad-navegable.md#r11-42--los-últimos-12-meses-en-gráficos) · [ADR `proposed`](adr/donaciones-service/20261112-evolucion-del-admin-en-un-recurso-aparte-contada-por-mes-con-limites-como-parametros.md)
* 📄 **Oleada P2 de R11, lo que queda:** [estado al cierre](interfaz/backlog-revision-2026-11-11.md#estado-de-p2-al-cierre-de-la-oleada-2026-11-12) · deuda: [DTI-43](adr/DEUDA_TECNICA.md#dti-43)
* 🎯 **Auditoría y Backlog Crítico de QA:** [testing/auditoria/README.md](testing/auditoria/README.md)
* 🧭 **Preprod fiel — criterio, estado y brechas de CI/CD e integración:** [testing/preprod-fiel.md](testing/preprod-fiel.md)
* 🏗️ **Preprod fiel — arquitectura objetivo de entorno, pipeline y suite:** [testing/preprod-fiel-arquitectura-objetivo.md](testing/preprod-fiel-arquitectura-objetivo.md)
* 🗺️ **Preprod fiel — roadmap por entrega y decisiones:** [testing/preprod-fiel-roadmap.md](testing/preprod-fiel-roadmap.md)
* 🩺 **Diagnóstico de integration-tests (E5):** [testing/diagnostico-integration-tests-e5.md](testing/diagnostico-integration-tests-e5.md)
* 🌐 **Demo pública por túnel (E6):** [testing/demo-publica-tunel.md](testing/demo-publica-tunel.md)
* 🛡️ **Escaneo de seguridad con Trivy en el CI (E7):** [testing/escaneo-seguridad-ci.md](testing/escaneo-seguridad-ci.md)
* 🚀 **Pipeline de CI/CD y Workflows:** [cicd/DonaTrack-CICD.md](cicd/DonaTrack-CICD.md)
* 🤖 **Protocolo y Prompts de IA:** [IA/README.md](IA/README.md)
* 🛡️ **Pre-Flight SonarCloud para IA:** [IA/07-errores-frecuentes-sonarcloud-ia.md](IA/07-errores-frecuentes-sonarcloud-ia.md)
* 🔍 **Política Generator/Evaluator — Review Contract y vectores:** [IA/review/evaluator.md](IA/review/evaluator.md)
* 🔍 **Skill Canónica de Review de PRs (GrepAI-Powered):** [../.agents/skills/review-pr/SKILL.md](../.agents/skills/review-pr/SKILL.md)
* 🧪 **Harness Evals — Output Contract, Critical Failures, A/B:** [IA/evals/README.md](IA/evals/README.md)
* ⚖️ **ADR Governance — Two-Gate Rule, lifecycle, MADR:** [adr/README.md](adr/README.md)
* 📝 **Índice de Deuda Técnica:** [adr/DEUDA_TECNICA.md](adr/DEUDA_TECNICA.md)
* 🗄️ **Arquitectura de Persistencia (PostgreSQL y MongoDB de logística):** [../persistencia/README.md](../persistencia/README.md)
* ⚙️ **Workflows y Webhooks de n8n:** [../n8n/README.md](../n8n/README.md)
* 📮 **Colecciones Postman y Newman CLI:** [../postman/README.md](../postman/README.md)
* 🔒 **Auth Service (Keycloak configurado):** [../auth-service/README.md](../auth-service/README.md) · [ADR del proveedor de identidad](adr/auth-service/20261104-proveedor-de-identidad-keycloak.md) · [ADR del vínculo cuenta-persona (`personaId` en Keycloak)](adr/auth-service/20261110-vinculo-cuenta-persona-personaid-en-keycloak.md) · [SPEC-06, backlog del MVP](specs/active/SPEC-06-auth-mvp-keycloak.md)
* 🔌 **Conexión de pantallas del cliente liviano a las APIs (E6, propuesta):** [SPEC-08](specs/active/SPEC-08-conexion-de-pantallas.md) · [brechas de datos por pantalla](requerimientos/brechas-de-datos-por-pantalla-e6.md)
* 🏁 **Cierre de E6, demo punta a punta (propuesta):** [SPEC-09](specs/active/SPEC-09-cierre-e6-demo-punta-a-punta.md) · [ADR del estado `EN_PUERTA` de la entrega (`proposed`)](adr/logistica-service/20261111-estado-en-puerta-de-la-entrega.md) · [DTI-38](adr/DEUDA_TECNICA.md#dti-38)
* 🚪 **API Gateway (etapa 1: rutas y `X-Trace-Id`, sin JWT):** [../api-gateway/README.md](../api-gateway/README.md) · [SPEC-07](specs/active/SPEC-07-api-gateway-etapa-1.md) · [ADR-E6-02](adr/20261107-api-gateway-validacion-jwt-en-doble-capa-y-rutas-publicas.md) · [ADR de `/donaciones-independientes` en el gateway (`accepted`, E7)](adr/20261126-api-gateway-enruta-donaciones-independientes-sin-prefijo-api.md)
* 🚦 **Rate limiting en el gateway (E7, requerimiento 3):** [ADR por cuenta o por IP (`proposed`, en el PR de los ADR de E7)](adr/20261115-rate-limiting-en-el-api-gateway-por-cuenta-o-por-ip.md) · [../api-gateway/README.md](../api-gateway/README.md#rate-limiting)
* 💻 **Cliente Liviano (interfaz web de E6):** [../cliente-liviano/README.md](../cliente-liviano/README.md)
* 🗄️ **Scripts de Inicialización de Base de Datos (PostgreSQL):** [../persistencia/init-db/01-init-schemas-roles.sql](../persistencia/init-db/01-init-schemas-roles.sql) y [../persistencia/init-db/02-set-role-passwords.sh](../persistencia/init-db/02-set-role-passwords.sh) (contraseñas desde `.env`, ver [../.env.example](../.env.example))
* 🗄️ **Base para la entrega final (estructura, volcado y prueba de carga):** [../persistencia/entrega/README.md](../persistencia/entrega/README.md)
* 🪣 **MinIO de Donaciones (padrones CSV y fotos de bienes):** [entrega-4/donaciones/bitacora-minio.md](entrega-4/donaciones/bitacora-minio.md) · plan: [entrega-4/donaciones/plan-minio-csv-y-fotos.md](entrega-4/donaciones/plan-minio-csv-y-fotos.md) · usuarios por servicio: [../persistencia/minio/init-usuarios.sh](../persistencia/minio/init-usuarios.sh)

