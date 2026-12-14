# Mapa de aportes de la entrega 7 (interno)

Fuente `[OBSERVED]`: `gh pr list --base ENTREGA_7 --state merged` (35 PRs), commits por PR, pedidos de revisión y
comentarios; dueños del plan en el plan del workflow de agentes W1 (archivo local, fuera del repo) y en [`requerimientos-e7.md`](../../requerimientos/requerimientos-e7.md) (Q15 v3, Ronda S5).
Las tareas marcadas *workflow* las escribió el workflow de agentes que lanzó Tade y las abrió su cuenta; el dueño del
plan era el revisor. Donde no hay revisión registrada, el aporte del dueño va como `[INFERRED]`.

| Persona | Aporte | PRs | Evidencia |
|---|---|---|---|
| **Tade** | ADR de E7; borrador de componentes y despliegue; OpenTelemetry en common-lib (deja Brave); Redis y *fail-open* dentro del rate limiting; cubetas de latencia; span del consumidor de RabbitMQ; revisión de seguridad preparada e integración final con prueba de humo; integró los PRs de Ber (k6) y Belén (caos); lanzó el workflow de agentes | 987, 988, 996, 986 (commits), 1023, 1028, 1029, 1017, 1018 | `[OBSERVED]` autor y commits |
| **Nico** | GraphQL de solo lectura en Donaciones (esquema, consultas, límites, ruta y tests); diagramas UML como código (componentes, despliegue, clases, entidad-relación, secuencias) | 1015, 1026 | `[OBSERVED]` autor; 1026 revisado por Tade |
| **Ber** | Stack completo de Swarm con dos réplicas; métricas de rate limiting (rechazos y fallas de Redis); escenario de k6 con dos réplicas del gateway; dueño del archivo del stack (*workflow*) | 997, 1009, 1008→1017, 990 | `[OBSERVED]` autor de 997, 1009, 1008; 990 pidió su revisión (sin revisión registrada) |
| **Miri** | Rate limiting en el gateway (Bucket4j, cupos, `429` con `Retry-After`); validación JWT encendida en Swarm con prueba de humo | 986, 1007 | `[OBSERVED]` autora |
| **Belén** | Chequeo de salud *liveness*; script de caos y prueba del autorestart; verificación de las alertas en Swarm; revisora de ShedLock y del consumidor único (*workflow*) | 993, 1006→1018, 1024, 994, 995 | `[OBSERVED]` autora y revisiones registradas en 994 y 995 |
| **Martín** | Métricas de negocio propias; conexión de los módulos a `otel-lgtm`; métricas del cliente liviano; verificación de punta a punta (traza, logs y métricas) en Swarm | 998, 1020, 1021, 1027 | `[OBSERVED]` autor |
| **Aylén** | Stack `otel-lgtm`; RabbitMQ en Prometheus; tableros general y por servicio; las cuatro alertas | 1000, 1019 | `[OBSERVED]` autora; commits "O3" y "O4" suyos |
| **Sofi** | La pantalla de entidades y necesidades lee por GraphQL | 1022 | `[OBSERVED]` autora |
| **Anush** | Dueña de encabezados de seguridad y Trivy (*workflow*); revisión posterior al merge del escaneo y del `401` de Keycloak (30/11); aprobó la opción B del ADR de `/donaciones-independientes` (30/11) | 991, 992, 1014 | `[OBSERVED]` comentarios en 992 y 1014; revisión pedida en 991 y 992 |

## Correcciones a la tabla del brief

- **Rate limiting:** el escenario de k6 con dos réplicas (PR 1017) es de **Ber**; Tade solo lo integró.
- **Swarm y autorestart:** el script de caos (PR 1018) es de **Belén**; Tade solo lo integró.
- **Réplicas:** falta **Belén**, revisora de ShedLock y del consumidor único.
- **Trazas:** la verificación de punta a punta (PR 1027) es de **Martín**, no de Tade.

## Fuera del enunciado de E7 (sin bloque)

PRs 1005 (guía al código del cliente), 1011 a 1013 (pantallas de la guía), 1014 y 1025 (ruta `/donaciones-independientes`).
