# Guiones por integrante · defensa de la entrega 7

Cada guion trae las diapositivas, lo que hay que decir y qué hacer si llega una pregunta que no sabés.
Las notas del orador de cada diapositiva tienen el detalle y la fuente de cada dato.
Nico maneja la demo desde su máquina; cada uno le pide en voz alta lo que tiene que mostrar.

---

## Tade · Contexto (5 min) y límites (2 min)

**Diapositivas:** portada, qué pedía la entrega, antes/después, límites y trabajo futuro.

**Ideas clave**
1. La entrega pedía cuatro cosas: observabilidad, autorestart, rate limiting y GraphQL o gRPC. Cada una tiene su bloque.
2. De la entrega 6 a la 7: de Compose a Swarm, dos réplicas en los seis módulos propios, y dos piezas nuevas (Redis y otel-lgtm).
3. Las decisiones se tomaron con matriz ponderada y quedaron en cuatro ADR.
4. Lo que dejamos afuera fue a propósito: Kubernetes, Key Broker, Keycloak real en el entorno de pruebas previo y Swarm de varios nodos.

**Preguntas probables**
- *¿Por qué no Kubernetes, si es lo estándar?* El enunciado pide "Docker o similar" y autorestart; Swarm lo cumple y liberó unos 6 días-persona. La matriz dio 3,95 contra 3,45.
- *¿Qué pasa con el Key Broker?* No lo pide esta entrega; está registrado como deuda técnica, reprogramado para después.
- *¿Cómo se integró todo?* Un PR por tarea contra la rama de la entrega, con CI en verde y una prueba de humo final en Swarm (44 de 44 con una réplica; con dos réplicas, como máximo 46 de 48 en una máquina chica).

**Si no sabés:** despliegue → Ber · observabilidad → Martín · seguridad → Miri · GraphQL → Nico.

---

## Ber · Despliegue en Swarm (4,5 min)

**Diapositivas:** Swarm en lugar de Kubernetes; un nodo con dos réplicas.

**Ideas clave**
1. Swarm forma parte de Docker y reinicia solo las réplicas que fallan el chequeo de salud.
2. Después de elegirlo y antes de implementarlo, una prueba de media jornada confirmó que reinicia y reparte el tráfico entre réplicas.
3. `docker stack` no acepta el Compose tal cual: un script arma el archivo del stack.
4. Seis módulos con dos réplicas; las piezas que guardan estado quedan con una.

**En vivo:** pedirle a Nico `docker service ls` y señalar el 2/2.

**Preguntas probables**
- *¿Por qué las bases tienen una sola réplica?* Guardan estado; replicarlas pide otra estrategia y no la pide la entrega.
- *¿Cómo funciona el cliente con dos réplicas?* La sesión vive en la base, así que cualquier réplica atiende al mismo usuario.
- *¿Probaron el rate limiting con dos réplicas?* Sí, con un escenario de k6 que hiciste vos: la ráfaga recibe 429 y el cupo se comparte. Se corrió el 24/11, con la validación de tokens apagada.

*Sobre tu aporte:* hiciste el stack completo con dos réplicas, las métricas del rate limiting y el escenario de k6. El archivo del stack (script que lo arma, despliegue y override) lo escribió el workflow de agentes con vos como dueño del plan. Si preguntan, decilo así.

**Si no sabés:** autorestart → Belén · cualquier otra → Tade.

---

## Belén · Autorestart y réplicas (5 min)

**Diapositivas:** Swarm reemplaza la réplica caída; ShedLock y consumidor único.

**Ideas clave**
1. Cada módulo tiene un chequeo de salud (*liveness*); si falla o el proceso muere, Swarm crea otra réplica.
2. En la prueba de caos volvió a 2 de 2 en 27 y 28 segundos, sin pedidos fallidos.
3. Con dos réplicas, 10 de las 11 tareas programadas usan ShedLock para correr en una sola (el reintento del outbox no lo necesita).
4. En las 7 colas donde importa el orden, consume una réplica por vez (*single active consumer*).

*Sobre tu aporte:* hiciste el chequeo de salud, el script de caos y la verificación de las alertas. ShedLock y el consumidor único los escribió el workflow de agentes y los revisaste vos (PRs 994 y 995): si preguntan, decilo así.

**En vivo:** pedirle a Nico `caos.sh incentivos-service matar` y mirar cómo vuelve.

**Preguntas probables**
- *¿Qué pasa si un servicio se cae una y otra vez?* Swarm lo sigue reiniciando sin tope, y la alerta de reinicios repetidos avisa en Grafana.
- *¿Por qué no separaron cada servicio en API y worker?* Duplicaba la cantidad de servicios y de imágenes.
- *¿Dónde guarda ShedLock el bloqueo?* En una tabla de Postgres creada con Flyway en Donaciones e Incentivos, y en una colección de Mongo en Logística.
- *¿Y si la réplica se congela en lugar de morir?* Swarm la saca cuando falla el chequeo de salud; en la prueba del ADR volvió a 2 de 2 a los 65 s, con 5 de 35 pedidos fallidos.

**Si no sabés:** Swarm → Ber · alertas → Aylén · cualquier otra → Tade.

---

## Aylén · Observabilidad: stack, tableros y alertas (4,5 min)

**Diapositivas:** OpenTelemetry con otel-lgtm; tableros y alertas.

**Ideas clave**
1. Los servicios mandan métricas, trazas y logs por un solo protocolo (OTLP).
2. Una imagen trae Grafana, Prometheus, Tempo y Loki: una pieza en lugar de cuatro.
3. Hay un tablero general y uno por servicio; RabbitMQ entra por su plugin de métricas.
4. Cuatro alertas: reinicios repetidos, Redis caído, rechazos del rate limiting y colas muertas.

**En vivo:** después del caos de Belén, mostrar un tablero y la alerta de reinicios. En las pruebas la alerta tardó en pasar a Firing: tener a mano la captura por si no llegó.

*Sobre tu aporte:* armaste el stack otel-lgtm, los tableros y las alertas. El paso de los servicios a OpenTelemetry en common-lib lo hizo Tade (PR 996). Si preguntan, decilo así.

**Preguntas probables**
- *¿otel-lgtm sirve para producción?* No; Grafana la publica para desarrollo y demos. El ADR lo justifica como entorno académico.
- *¿Por qué no Zipkin, si ya estaba Brave?* Hacía falta un formato por señal y un recolector de logs con el socket de Docker. OTLP dio 4,15 contra 2,65.
- *¿Las alertas mandan mail?* No; viven en el panel de Grafana, sin canal externo.

**Si no sabés:** métricas o trazas → Martín · cualquier otra → Tade.

---

## Martín · Métricas y recorrido de una traza (5 min)

**Diapositivas:** siete métricas de negocio; un pedido en cuatro tramos.

**Ideas clave**
1. Además de las automáticas (HTTP, JVM, RabbitMQ, GraphQL) hay siete métricas de negocio propias: las seis del ADR y las planificaciones de Logística.
2. Conectaste los módulos y el cliente liviano a otel-lgtm.
3. Un pedido conserva el mismo traceId en el gateway, en Donaciones, en RabbitMQ y en Incentivos.
4. Verificaste las tres señales de punta a punta en Swarm con dos réplicas.

**En vivo:** mostrar una traza en Tempo y sus logs en Loki.

**Preguntas probables**
- *¿Por qué tan pocas métricas propias?* En la revisión de simplificación quedaron las que responden preguntas del dominio; las demás salen solas.
- *¿El tramo por RabbitMQ aparece en la traza?* Sí, el consumidor de Incentivos abre su propio tramo; está verificado en Swarm.
- *¿Y hacia Logística o Notificaciones?* Todavía no se verificaron; es trabajo futuro.

**Si no sabés:** stack o alertas → Aylén · cualquier otra → Tade.

---

## Miri · Rate limiting (5 min)

**Diapositivas:** el límite en el gateway con Redis; 429 con Retry-After.

**Ideas clave**
1. Implementaste el rate limiting en el gateway con Bucket4j, por cuenta o por IP.
2. Cuatro cupos por minuto: 300 lecturas y 60 escrituras por cuenta, 120 y 30 por IP.
3. El contador vive en Redis, así las dos réplicas comparten el cupo. Si Redis falla, deja pasar y avisa.
4. Al pasarse responde 429 con Retry-After y el traceId.
5. También dejaste la validación de tokens de Keycloak encendida en Swarm, con su prueba de humo.

**En vivo:** pedirle a Nico la ráfaga con curl a `/api/donaciones/contadores` (como en la verificación de alertas) y señalar el 429. No usar `probar-rate-limit.sh`: pide una ruta sin token y con la validación encendida recibe 401.

*Sobre tu aporte:* hiciste el rate limiting en el gateway y la validación de tokens en Swarm. El contador en Redis y el fail-open los agregó Tade dentro de tu PR (986). Si preguntan, decilo así.

**Preguntas probables**
- *¿Por qué fail-open y no bloquear?* Si Redis se cae, bloquear frenaría a todos los usuarios. Se probó: con Redis apagado, 60 pedidos dieron 200 y saltó la alerta.
- *¿Y la IP real detrás de Swarm?* El routing mesh la oculta: los visitantes sin cuenta comparten la cubeta por IP. Las cuentas tienen su propia cubeta.
- *¿Cómo se cambian los valores?* Por variables de entorno del gateway.

**Si no sabés:** k6 con dos réplicas → Ber · cualquier otra → Tade.

---

## Anush · Seguridad (4 min)

**Diapositiva:** encabezados, escaneo con Trivy y revisión de seguridad.

**Ideas clave**
1. El gateway agrega siete encabezados de seguridad a cada respuesta.
2. Trivy escanea dependencias e imágenes en cada corrida del CI: al 02/12, 0 críticos.
3. Revisaste el escaneo y el cambio del 401 de Keycloak (30/11) y aprobaste la decisión de la ruta `/donaciones-independientes`.

*Sobre tu aporte:* los encabezados y el escaneo los escribió el workflow de agentes con vos como dueña. Revisaste el escaneo y el 401 de Keycloak después del merge, y aprobaste la ruta de `/donaciones-independientes`. Si preguntan, decilo así.

**Para estudiar antes:** `docs/entrega-7/evidencia/s5-revision-seguridad.md` (resumen y §1) y la descripción de los PRs 991 y 992.

**Preguntas probables**
- *¿Qué hacen los encabezados?* Por ejemplo, HSTS obliga a usar HTTPS, X-Frame-Options impide meter la página en un iframe y X-Content-Type-Options evita que el navegador adivine el tipo de archivo.
- *¿Qué hacen con los hallazgos altos?* Son 9 problemas distintos y 7 tienen arreglo publicado; las versiones se actualizan en un PR aparte.
- *¿Por qué un 401 en la API de administración de Keycloak?* Los usuarios no tienen el permiso que pide esa API; solo la cuenta de servicio lo pide. Está probado con 40 de 40 tests.

**Si no sabés:** tokens o rate limiting → Miri · cualquier otra → Tade.

---

## Nico · GraphQL (5 min) y manejo de la demo

**Diapositivas:** GraphQL en lugar de gRPC; filtros, campos y límites.

**Ideas clave**
1. Elegimos la opción 2 del enunciado: GraphQL de solo lectura en Donaciones.
2. Se consultan donaciones, necesidades y entidades; no se expone ningún dato del donante.
3. Cada consulta elige filtros y campos, con límites: 50 por página, profundidad 6, 100 campos, 5 raíces y 5 s.
4. Las relaciones se cargan por lotes para evitar consultas N+1.

**En vivo:** correr una consulta con filtros y campos elegidos. Durante toda la exposición manejás la demo.

**Preguntas probables**
- *¿Por qué no gRPC?* Serviría para la posición del camión, pero el gateway no lo enruta de forma nativa y el riesgo de plazo era mayor.
- *¿Por qué no hay mutaciones?* Las escrituras siguen por REST, que ya tiene sus validaciones; la entrega pide filtros y selección de campos.
- *¿Cómo se controla quién ve las donaciones?* Necesidades y entidades son públicas; donaciones pide rol, con la misma regla que el REST.

**Si no sabés:** la pantalla → Sofi · cualquier otra → Tade.

---

## Sofi · La pantalla que usa GraphQL (4 min)

**Diapositiva:** la lista de entidades y necesidades lee por GraphQL.

**Ideas clave**
1. La pantalla pública de entidades y necesidades pasó de dos pedidos REST a uno solo de GraphQL.
2. Pide solo los campos que muestra.
3. El armado de la vista lo comparten los dos adaptadores; volver a REST es cambiar una línea de configuración.

**En vivo:** abrir la pantalla en el cliente liviano.

**Preguntas probables**
- *¿Qué pasa si hay más de 50 resultados?* Vuelve a pedir solo la parte que falta, hasta un tope de pedidos.
- *¿Y si GraphQL devuelve un error?* La pantalla muestra la página de falla de siempre.
- *¿Por qué las subcategorías siguen por REST?* El esquema no las tiene.

**Si no sabés:** el esquema o los límites → Nico · cualquier otra → Tade.
