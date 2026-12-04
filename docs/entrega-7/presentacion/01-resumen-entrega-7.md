# Entrega 7 en una página

Borrador para el grupo · 03/12/2026 · fuentes al pie.

## Qué pedía la cátedra

El tema es **observabilidad y seguridad**. Cuatro requisitos y tres entregables:

| Requisito | En palabras simples |
|---|---|
| Observabilidad | Juntar, **ver y analizar** métricas, trazas y logs de todos los servicios, en tiempo real |
| Monitoreo con autorestart | Vigilar la salud de cada servicio y **reiniciarlo solo** si se cae |
| Rate limiting | Limitar el tráfico que entra, para frenar abusos o sobrecarga |
| gRPC **o** GraphQL | gRPC entre servicios en tiempo real, **o** una interfaz GraphQL en Donaciones o Logística con filtros y selección de campos |

Entregables: diagramas de **componentes y despliegue**, la implementación de lo anterior y un web service gRPC o GraphQL.

## Qué hicimos

| Requisito | Qué quedó andando |
|---|---|
| **Despliegue** | Todo corre en **Docker Swarm** de un nodo. Gateway, cliente liviano y los cuatro servicios van con **dos réplicas**; las bases, RabbitMQ, Keycloak, MinIO y Redis, con una |
| **Autorestart** | Cada módulo tiene un chequeo de salud. Si falla o se muere, Swarm lo **levanta solo**. Un script de caos mata un servicio y muestra la vuelta |
| **Réplicas sin pisarse** | Las tareas programadas se coordinan con **ShedLock** (10 de 11 corren en una sola réplica). En las colas donde importa el orden, consume **una réplica por vez** (*single active consumer*) |
| **Observabilidad** | Los servicios mandan las tres señales por **OpenTelemetry** a una sola imagen (`otel-lgtm`): **Grafana** con Prometheus (métricas), Tempo (trazas) y Loki (logs). Hay tableros general y por servicio, siete métricas de negocio propias y **cuatro alertas** (reinicios, Redis caído, rechazos del rate limiting y colas muertas) |
| **Rate limiting** | En el **API Gateway**. Cuatro cupos por minuto: lecturas y escrituras, por cuenta o por IP. El contador vive en **Redis** y se comparte entre las dos réplicas. Si se pasa: **`429` con `Retry-After`**. Si Redis se cae, **deja pasar** (*fail-open*) y avisa con una alerta |
| **Seguridad extra** | Validación de los **tokens de Keycloak encendida** en Swarm, con una prueba de acceso por rol. **Encabezados de seguridad** en el gateway. **Escaneo con Trivy** de dependencias e imágenes en el CI (0 críticos al 02/12) |
| **GraphQL** | Interfaz **de solo lectura** en Donaciones: donaciones, necesidades y entidades, con filtros, selección de campos, paginación y límites de profundidad y complejidad. La pantalla de **entidades y necesidades** del cliente ya lee por GraphQL |
| **Diagramas** | Componentes y despliegue en UML (PlantUML), más clases, entidad-relación y secuencias del sistema |

## Qué decidimos y por qué

| Decisión | Alternativa descartada | Razón principal |
|---|---|---|
| Docker Swarm | Kubernetes | El enunciado pide "Docker o similar" y autorestart; Swarm lo cumple y ahorró unos 6 días-persona |
| `otel-lgtm` (todo en una imagen) con OpenTelemetry | Brave con Zipkin; cuatro contenedores separados | Una pieza en lugar de cuatro, sin recolector de logs aparte |
| Rate limiting en el gateway con Redis y *fail-open* | Contador en memoria de cada réplica | Con dos réplicas, el cupo en memoria se duplica |
| GraphQL de solo lectura | gRPC | Las escrituras siguen por REST; las consultas ganan filtros y campos a elección |
| ShedLock y consumidor único | Partir cada servicio en API y *worker* | Menos piezas para funcionar con réplicas |

## Qué dejamos afuera a propósito

- **Kubernetes:** Swarm alcanza para lo que pide la entrega.
- **Key Broker y borrado criptográfico:** no son requisito de esta entrega; quedan como deuda registrada.
- **Cadena de tokens con Keycloak real en el entorno de pruebas previo:** la reemplaza la validación encendida en Swarm con su prueba.
- **Swarm de varios nodos:** la demo corre en una sola máquina.

**Trabajo futuro:** logs asíncronos buscables en Loki por `traceId` en todos los tramos, siembra de datos que tolere dos réplicas, Key Broker y Swarm de varios nodos.

---
Fuentes: `docs/requerimientos/requerimientos-e7.md` §1 y §5; ADR de E7 en `docs/adr/` (Swarm, observabilidad, rate limiting, GraphQL); evidencia en `docs/entrega-7/evidencia/`; PRs mergeados en `ENTREGA_7` (986 a 1029).
