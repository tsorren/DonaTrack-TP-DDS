# Reparto de la defensa de la entrega 7

Viernes 4/12 · **45 min de exposición con la demo repartida** + 10 a 20 min de preguntas.
Nico maneja la demo desde su máquina durante toda la exposición. Cada dueño cuenta su parte y la muestra en vivo
dentro de su bloque. Si la demo falla, Tade comparte la demo y Nico las diapositivas.

| # | Bloque | Min | Dueño | Lo que se muestra en vivo |
|---|---|---|---|---|
| 1 | Contexto: qué pedía la entrega, antes/después de la arquitectura (E6 contra E7) y diagrama de componentes | 5 | Tade | — |
| 2a | Despliegue: Swarm en lugar de Kubernetes, el stack, las réplicas y el diagrama de despliegue | 4,5 | Ber | `docker service ls` con dos réplicas |
| 2b | Autorestart y réplicas que no se pisan (ShedLock y consumidor único) | 5 | Belén | script de caos: se mata un servicio y vuelve solo |
| 3a | Observabilidad: `otel-lgtm` en lugar de Brave o Zipkin, tableros y alertas | 4,5 | Aylén | tablero y alerta de reinicios disparada por el caos |
| 3b | Métricas propias y recorrido de una traza de punta a punta | 5 | Martín | una traza en Tempo y sus logs en Loki |
| 4a | Rate limiting con Redis y *fail-open*; tokens validados en Swarm | 5 | Miri | ráfaga con curl a `/api/donaciones/contadores` que recibe `429` con `Retry-After` |
| 4b | Seguridad: encabezados, escaneo con Trivy y revisión de seguridad | 4 | Anush | capturas (encabezados y resultado del escaneo) |
| 5a | GraphQL de solo lectura en lugar de gRPC: esquema, filtros y límites | 5 | Nico | consulta GraphQL con filtros y campos elegidos |
| 5b | La pantalla de entidades y necesidades que lee por GraphQL | 4 | Sofi | la pantalla en el cliente liviano |
| 6 | Límites y trabajo futuro | 2 | Tade | — |
| — | Transiciones y margen | 1 | — | — |
| | **Total** | **45** | | |

## Antes de entrar

- Nico levanta el stack completo **antes** de la defensa y corre `verificar-replicas.sh`.
- Si dos réplicas no quedan estables: en vivo, una réplica por servicio y el gateway con dos. Las dos réplicas
  completas se ven en el video de respaldo (pendiente de grabar).

## Preguntas

Cada uno responde lo de su bloque. Si no sabe, pasa la pregunta al dueño del tema (la hoja de repaso de cada uno dice a quién).
