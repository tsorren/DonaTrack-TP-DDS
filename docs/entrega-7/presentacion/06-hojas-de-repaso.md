# Hojas de repaso · defensa de la entrega 7

Una hoja por persona, para leer antes de entrar. El detalle está en los guiones.

---

## Tade · bloques 1 y 7 · 5 + 2 min

**Lo que tenés que decir**
- La entrega pedía cuatro cosas: observabilidad, autorestart, rate limiting y GraphQL o gRPC.
- De la entrega 6 a la 7: de Compose a Swarm, dos réplicas en los seis módulos propios, y dos piezas nuevas (Redis y otel-lgtm).
- Lo que quedó afuera fue a propósito: Kubernetes, Key Broker, Keycloak real en el entorno de pruebas previo y Swarm de varios nodos.

**Cifras:** 4 requisitos · 6 módulos con 2 réplicas · unos 6 días-persona ahorrados con Swarm.

**Respaldo:** si la demo falla, compartís la demo vos y Nico las diapositivas.

**Si no sabés:** despliegue → Ber · observabilidad → Martín · seguridad → Miri · GraphQL → Nico.

---

## Ber · bloque 2a · 4,5 min

**Lo que tenés que decir**
- Elegimos Swarm en lugar de Kubernetes: cumple "Docker o similar" y reinicia solo las réplicas caídas.
- Un script arma el archivo del stack a partir de los Compose.
- Seis módulos con dos réplicas; las piezas que guardan estado, con una.

**Cifras:** 3,95 contra 3,45 en la matriz · 2/2 réplicas por módulo.

**En vivo:** `docker service ls`.

**Tu aporte:** stack completo con dos réplicas, métricas del rate limiting y escenario de k6. El archivo del stack lo escribió el workflow de agentes, con vos como dueño.

**Si no sabés:** autorestart → Belén · el resto → Tade.

---

## Belén · bloque 2b · 5 min

**Lo que tenés que decir**
- Cada módulo tiene un chequeo de salud; si muere, Swarm crea otra réplica.
- En la prueba de caos volvió a 2 de 2 en menos de 30 segundos, sin pedidos fallidos.
- Con dos réplicas, ShedLock evita que las tareas programadas corran dos veces, y en las colas con orden consume una sola réplica.

**Cifras:** 27 y 28 s · 0 de 19 pedidos fallidos · 10 de 11 tareas con bloqueo · 7 colas.

**En vivo:** `caos.sh incentivos-service matar`.

**Tu aporte:** chequeo de salud, script de caos y verificación de las alertas. ShedLock y el consumidor único los escribió el workflow de agentes y los revisaste vos.

**Si no sabés:** Swarm → Ber · alertas → Aylén · el resto → Tade.

---

## Aylén · bloque 3a · 4,5 min

**Lo que tenés que decir**
- Elegimos OpenTelemetry con otel-lgtm: un protocolo para las tres señales y una imagen en lugar de cuatro.
- Tablero general y uno por servicio; RabbitMQ entra por su plugin.
- Cuatro alertas: reinicios repetidos, Redis caído, rechazos del rate limiting y colas muertas.

**Cifras:** 4,15 contra 2,65 en la matriz · 4 alertas.

**En vivo:** tablero y alerta de reinicios después del caos (si no llegó a Firing, mostrar la captura).

**Tu aporte:** stack otel-lgtm, tableros y alertas. El paso a OpenTelemetry en common-lib lo hizo Tade.

**Si no sabés:** métricas o trazas → Martín · el resto → Tade.

---

## Martín · bloque 3b · 5 min

**Lo que tenés que decir**
- Siete métricas de negocio propias, además de las automáticas.
- Un pedido conserva el mismo traceId en gateway, Donaciones, RabbitMQ e Incentivos.
- Verificaste las tres señales de punta a punta en Swarm con dos réplicas.

**Cifras:** 7 métricas propias · 4 tramos en la traza.

**En vivo:** una traza en Tempo y sus logs en Loki.

**Si no sabés:** stack o alertas → Aylén · el resto → Tade.

---

## Miri · bloque 4a · 5 min

**Lo que tenés que decir**
- El límite se cuenta en el gateway, por cuenta o por IP.
- El contador vive en Redis, así que las dos réplicas comparten el cupo; si Redis falla, deja pasar y salta una alerta.
- Al pasarse responde 429 con Retry-After. Los tokens de Keycloak se validan en Swarm.

**Cifras:** 300 y 60 por cuenta · 120 y 30 por IP · por minuto.

**En vivo:** ráfaga con curl a `/api/donaciones/contadores` (no `probar-rate-limit.sh`).

**Tu aporte:** rate limiting y validación de tokens en Swarm. Redis y fail-open los agregó Tade dentro de tu PR.

**Si no sabés:** k6 con dos réplicas → Ber · el resto → Tade.

---

## Anush · bloque 4b · 4 min

**Lo que tenés que decir**
- El gateway agrega siete encabezados de seguridad a cada respuesta.
- Trivy escanea dependencias e imágenes en cada corrida del CI.
- Un informe revisó el escaneo, el acceso a Keycloak y la privacidad de un dato nuevo, sin bloqueantes.

**Cifras:** 7 encabezados · 0 críticos · 9 problemas altos, 7 con arreglo.

**Para estudiar:** `docs/entrega-7/evidencia/s5-revision-seguridad.md` (resumen y §1).

**Tu aporte:** dueña de encabezados y escaneo (los escribió el workflow de agentes); revisaste el escaneo y el 401 de Keycloak, y aprobaste la ruta de `/donaciones-independientes`.

**Si no sabés:** tokens o rate limiting → Miri · el resto → Tade.

---

## Nico · bloque 5a · 5 min + demo

**Lo que tenés que decir**
- Elegimos GraphQL de solo lectura en Donaciones en lugar de gRPC.
- Se consultan donaciones, necesidades y entidades; ningún dato del donante.
- Cada consulta elige filtros y campos, dentro de límites fijos.

**Cifras:** 50 por página · profundidad 6 · 100 campos · 5 raíces · 5 s.

**En vivo:** una consulta con filtros. Manejás la demo durante toda la exposición.

**Si no sabés:** la pantalla → Sofi · el resto → Tade.

---

## Sofi · bloque 5b · 4 min

**Lo que tenés que decir**
- La lista de entidades y necesidades pasó de dos pedidos REST a uno solo de GraphQL.
- Pide solo los campos que muestra.
- Volver a REST es cambiar una línea de configuración.

**Cifras:** 1 pedido en lugar de 2 · páginas de 50 · 14 tests.

**En vivo:** la pantalla en el cliente liviano.

**Si no sabés:** el esquema o los límites → Nico · el resto → Tade.
