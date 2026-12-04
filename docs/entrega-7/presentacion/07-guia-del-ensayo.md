# Guía del ensayo cronometrado · noche del 3/12

Duración total: unos 75 min (45 de exposición, 15 de preguntas y 15 de ajustes).

## Antes de empezar (10 min)

1. Nico levanta el stack con dos réplicas y corre `verificar-replicas.sh`. Si no queda estable: una réplica por servicio y el gateway con dos.
2. Nico abre en pestañas: cliente liviano, Grafana (tablero general y alertas), Tempo, la terminal, la consulta GraphQL y los dos diagramas (componentes y despliegue), para ampliarlos si los piden.
3. Alguien cronometra y anota los tiempos en la tabla de abajo.
4. Todos con su hoja de repaso a mano.

## Pasada completa (45 min)

Sin cortar, aunque algo salga mal. Quien cronometra avisa con la mano cuando falta 1 minuto del bloque.

| # | Bloque | Dueño | Meta | Real | Demo salió |
|---|---|---|---|---|---|
| 1 | Contexto y antes/después | Tade | 5:00 | | — |
| 2a | Swarm | Ber | 4:30 | | `docker service ls` |
| 2b | Autorestart y réplicas | Belén | 5:00 | | caos |
| 3a | Stack, tableros y alertas | Aylén | 4:30 | | alerta de reinicios |
| 3b | Métricas y traza | Martín | 5:00 | | traza en Tempo |
| 4a | Rate limiting | Miri | 5:00 | | ráfaga con 429 |
| 4b | Seguridad | Anush | 4:00 | | capturas |
| 5a | GraphQL | Nico | 5:00 | | consulta |
| 5b | Pantalla GraphQL | Sofi | 4:00 | | pantalla |
| 6 | Límites y trabajo futuro | Tade | 2:00 | | — |
| | **Total** | | **44:00 + 1 de margen** | | |

## Ronda de preguntas (15 min)

- Cada uno le hace a otro dos preguntas de su hoja de repaso, sin avisar a quién.
- Practicar el pase: "eso lo hizo Ber, le paso".
- Practicar las preguntas incómodas del doc de límites (logs asíncronos, primera ráfaga, máquina chica).

## Ajustes (15 min)

- Quien se pasó más de 30 s recorta una idea, no habla más rápido.
- Si una demo falló, decidir: repetirla, usar la captura o pasar al video de respaldo.
- Anotar qué se cambia en las diapositivas y avisar antes de las 23 h.

## Plan B de la demo

| Falla | Qué hacer |
|---|---|
| El stack no levanta | Tade comparte la demo desde su máquina; Nico pasa diapositivas |
| Una demo puntual no sale | El dueño muestra la captura de su diapositiva y sigue |
| Falla todo | Video de respaldo; el dueño de cada parte la narra en vivo |
