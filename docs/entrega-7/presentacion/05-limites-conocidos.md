# Límites conocidos (interno, no se muestra)

Hallazgos de nuestras pruebas, con dueño y respuesta preparada. Solo se usan si la cátedra pregunta.

| Límite | Dueño | Qué pasa | Respuesta preparada | Fuente |
|---|---|---|---|---|
| Logs asíncronos en Loki | Martín | El tramo Donaciones → Incentivos ya se ve en Tempo y en Loki con el mismo id (PR 1028). Los tramos hacia Logística y Notificaciones no se verificaron. Las líneas que solo tienen el id en el MDC no llegan a Loki con él | "El tramo hacia Incentivos está verificado en Swarm. Los otros dos son trabajo futuro: el arreglo es que el appender de OTLP lea el id del MDC" | `o5-verificacion-punta-a-punta.md` (Hallazgos); `i2-integracion-y-humo.md` |
| La primera ráfaga no dispara la alerta de rechazos | Belén | Con dos ráfagas de 200 pedidos desde IPs distintas, solo la segunda dispara la alerta | "El contador se crea con el primer 429, así que su primer dato ya trae toda la ráfaga, y `increase` no cuenta el valor inicial de una serie nueva. Pasa después de cada arranque del gateway; la segunda ráfaga sí dispara la alerta" (explicación deducida en la evidencia, no probada) | `o7-verificacion-alertas.md` |
| Doble carga de datos de Notificaciones | Martín | Con dos réplicas, las dos cargan datos al arrancar y una choca (clave duplicada). Swarm la reinicia y se recupera sola | "Es la carga inicial de datos de prueba, no el sistema. Swarm la reinicia y vuelve. Hacerla idempotente es trabajo futuro" | `o5-verificacion-punta-a-punta.md` (Hallazgos) |
| Stack con dos réplicas inestable en una máquina chica | Tade | En una máquina de 6 CPU y 6 GB para Docker, algunas réplicas fallaron el chequeo de salud por la carga; la prueba de humo dio como máximo 46 de 48. En la máquina de la verificación de punta a punta (16 CPU, 7,6 GiB, 01/12) convergió en unos 105 s | "Con dos réplicas son 15 servicios en un solo nodo; depende de la máquina. Por eso la demo corre en la de Nico" | `i2-integracion-y-humo.md`; repetido el 03/12 en la máquina de Tade (8 CPU, 7,7 GB): con dos réplicas el caos no volvió a 2/2 en 300 s (26 de 53 pedidos fallidos, con una ráfaga corriendo a la vez); con una réplica y una ráfaga de 200 pedidos en paralelo, el gateway se reinició |
| IP real detrás de Swarm | Miri | El routing mesh oculta la IP del visitante: los visitantes sin cuenta comparten la cubeta por IP | "Las cuentas tienen su propia cubeta. En Linux con publicación en modo host se vería la IP; en la defensa usamos Docker Desktop" | ADR de rate limiting; `requerimientos-e7.md` (decisión S02b) |

## Antes de la defensa

- Belén: repasar el hallazgo de la primera ráfaga en `o7-verificacion-alertas.md`.
- En la demo, disparar dos ráfagas si se quiere mostrar la alerta de rechazos.
- Nico: si dos réplicas no quedan estables, usar una réplica por servicio y el gateway con dos.
