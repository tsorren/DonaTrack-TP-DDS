# DonaTrack

Optimizacion logistica, trazabilidad transparente y fidelizacion de donantes para potenciar el impacto de las organizaciones sociales mediante una plataforma de software robusta, moderna y escalable.

> 📖 **Documentación y Gobernanza:** [Portal de Documentación](docs/README.md) · [Panel de Estado y Vigencia](docs/ESTADO_DOCUMENTACION.md) · [Router de Contexto para Agentes](docs/context-index.md) · [Reglas de Ingeniería AGENTS.md](AGENTS.md)

---

## Indice

* [Documentación y Gobernanza](docs/README.md)
* [Propuesta de Valor y Desafios Resolutivos](#propuesta-de-valor-y-desafios-resolutivos)
* [Soluciones Operativas de la Plataforma](#soluciones-operativas-de-la-plataforma)
* [Arquitectura Distribuida y Resiliencia](#arquitectura-distribuida-y-resiliencia)
* [Estructura del Repositorio](#estructura-del-repositorio)
* [Ecosistema Tecnologico](#ecosistema-tecnologico)
* [Garantias de Calidad y Estandares de Desarrollo](#garantias-de-calidad-y-estandares-de-desarrollo)
* [Guia de Instalacion y Validacion Local](#guia-de-instalacion-y-validacion-local)
* [Entrega final](#entrega-final)
* [Equipo de Ingenieria](#equipo-de-ingenieria)

---

## Propuesta de Valor y Desafios Resolutivos

La gestion diaria de donaciones materiales en el tercer sector requiere de un control riguroso para asegurar que la ayuda llegue a su destino en tiempo y forma. DonaTrack ha sido diseñada para transformar y optimizar esta operatoria, resolviendo tres problematicas criticas del sector social:

* **Trazabilidad y Auditoria Clara:** Asegura un registro inmutable de la ubicacion y estado fisico de los bienes donados, aportando total transparencia ante donantes y auditores de la organizacion.
* **Matchmaking Inteligente de Recursos:** Distribuye el stock disponible cruzando las necesidades declaradas por los centros con el inventario fisico. El sistema asigna los recursos priorizando activamente a las entidades que han recibido menor asistencia en el ultimo trimestre para evitar la sobre-atencion y el desperdicio.
* **Engagement del Colaborador:** Incentiva la participacion constante mediante misiones de ayuda secuenciales (rachas de donacion consecutivas, completitud de rubros de bienes y volumenes de stock) y el otorgamiento de insignias de impacto social.

---

## Soluciones Operativas de la Plataforma

DonaTrack resuelve las necesidades logisticas complejas mediante modulos tecnicos robustos que aseguran consistencia y escalabilidad:

* **Control de Inventario ininterrumpido:** Cada recurso ingresado transiciona de manera estrictamente controlada por una maquina de estados logica (desde deposito hasta su entrega final o retorno justificado), previniendo desvios en el stock fisico.
* **Procesamiento Semantico Protegido:** Clasifica las descripciones coloquiales de los bienes donados relacionandolas con alias oficiales de la organizacion, al tiempo que preserva inalterado el registro original ingresado por el donante para auditorias posteriores.
* **Despacho Multicanal Inteligente:** Envia notificaciones en tiempo real (WhatsApp, SMS o Correo) resolviendo el canal y formato de forma automatica en base a las preferencias y perfil del destinatario.
* **Orquestacion de Procesos Automatizada:** Integra las alertas y reconocimientos del sistema con redes sociales y plataformas externas mediante flujos visuales independientes, permitiendo flexibilizar las campañas de difusion sin alterar la logica central de la organizacion.

---

## Arquitectura Distribuida y Resiliencia

La plataforma se organiza bajo una arquitectura modular de servicios independientes desacoplados para asegurar una alta disponibilidad operativa:

* **Sitio web (cliente-liviano):** Las pantallas del visitante, el donante, la organización y la administración. Se arman en el servidor con Thymeleaf y HTMX, y guardan la sesión en PostgreSQL para poder correr en más de una copia.
* **API Gateway:** Entrada única del sitio a los servicios. Valida el token, limita los pedidos por cuenta o por IP (contador en Redis) y enruta también la consulta GraphQL de Donaciones.
* **Modulo de Donaciones:** Gestiona de forma transaccional el catalogo de bienes, inventarios y necesidades operativas, procesando normalizacion semantica y algoritmos de asignacion.
* **Modulo de Logistica:** Gestiona de forma reactiva y transaccional la flota de camiones, choferes, planificacion de rutas y ciclo de vida de entregas, publicando eventos asincronos.
* **Modulo de Incentivos:** Registra las metricas historicas de ayuda, procesa el cumplimiento de misiones y administra los rankings y fidelizacion.
* **Modulo de Notificaciones:** Sistema no bloqueante para el despacho multicanal de alertas (Email, SMS, WhatsApp) que mantiene replicas locales ligeras de los perfiles para garantizar autonomia.
* **Broker de Mensajeria (RabbitMQ):** Desacopla la comunicacion de transporte y eventos de entrega entre logistica y donaciones (`logistica.exchange` hacia colas `donaciones.ruta.*` y `donaciones.entrega.*`). Donaciones e incentivos publican eventos con el patron transactional outbox (con reintentos) y los consumidores aplican idempotencia para tolerar fallas.
* **Kernel Compartido (common-lib):** Biblioteca que centraliza persistencia generica en memoria (`CrudRepository`), jerarquia de excepciones, observabilidad (MDC/TraceId) y configuraciones transversales.

---

## Estructura del Repositorio

Organizacion del reactor multi-modulo y de los directorios principales del proyecto:

```text
DonaTrack-TP-DDS/
├── AGENTS.md                     # Núcleo de políticas operativas, Quality Gates y reglas de agentes
├── .agents/                      # Suite de skills modulares y tooling para desarrollo asistido
├── .github/                      # Flujos de integracion continua, reviews y calidad automatizada
├── docs/                         # Documentacion tecnica, arquitectura, testing y decisiones (ADRs)
├── n8n/                          # Workflows serializados para la integracion externa
├── postman/                      # Colecciones Postman y flujos E2E (fuente vigente)
├── persistencia/                 # Esquemas, init-db y arquitectura de persistencia PostgreSQL
├── scripts/                      # Utilidades de validacion (agent-check, enlaces de docs, contratos)
├── tests/                        # Tests de soporte del repositorio
├── docker-compose*.yml           # Stacks local, demo y preproduccion
├── run-preprod-tests*.sh         # Orquestadores de la suite de integracion
├── integration-tests/            # Suite de pruebas funcionales y de extremo a extremo (E2E)
├── common-lib/                   # Shared kernel: CrudRepository, logging estructurado y excepciones
├── donaciones-service/           # Modulo central de inventario, normalizacion y matchmaking (:8080)
├── notificaciones-service/       # Modulo de despacho de comunicaciones y alertas (:8081)
├── incentivos-service/           # Modulo de gamificacion, rankings e incentivos (:8082)
├── logistica-service/            # Modulo troncal de transporte, camiones, rutas y entregas (:8083)
├── api-gateway/                  # Entrada unica del sitio a los servicios: token, limite de pedidos y rutas (:8086)
├── cliente-liviano/              # Sitio web: Spring MVC, Thymeleaf y HTMX (:8090)
├── auth-service/                 # Keycloak (IdP): Dockerfile, realm y tema
├── observabilidad/               # Tableros y configuracion de metricas, trazas y registros
└── demo/                         # Carga de datos de demostracion (seeder)
```

---

## Ecosistema Tecnologico

La seleccion de tecnologias responde a la necesidad de construir un producto confiable, mantenible a largo plazo y facilmente adaptable:

* **Java 21 y Spring Boot 4.0.10:** Plataforma robusta y tipada que ofrece un rendimiento estable y una infraestructura segura para el desarrollo de servicios web transaccionales.
* **RabbitMQ (AMQP 3.13):** Broker de mensajeria asincrono para desacoplar eventos logisticos de alto volumen.
* **PostgreSQL, Flyway y MongoDB:** Persistencia relacional con migraciones versionadas (Flyway); `logistica-service` tambien cuenta con adaptadores para MongoDB.
* **Keycloak:** Proveedor de identidad (OAuth2/JWT) del sistema, en el modulo `auth-service`; la validacion del token en los servicios esta apagada por defecto.
* **Spring Cloud OpenFeign:** Cliente HTTP declarativo; hoy lo usa solo `incentivos-service` para invocar a `notificaciones-service` (el resto de la comunicacion inter-servicios es por RabbitMQ).
* **Docker y Docker Compose:** Virtualizacion de entornos que garantiza la portabilidad absoluta del sistema en preproduccion y desarrollo local.
* **n8n Workflow Engine:** Agilidad logica para automatizar integraciones mediante flujos de trabajo independientes, liberando a los microservicios de dependencias de APIs de terceros.
* **Spotless & SonarCloud:** Estandarizacion de formato y analisis estatico continuo de calidad de codigo.
* **ArchUnit y Pitest:** Reglas de capas de Clean Architecture verificadas como tests (ArchUnit) y pruebas de mutacion (Pitest) como fitness functions arquitectonicas.
* **Maven Reactor:** Reactor de compilacion unificado que simplifica la compilacion incremental y la administracion de dependencias.
* **Thymeleaf y HTMX:** Las pantallas del sitio se arman en el servidor; HTMX cambia una parte de la página sin recargarla.
* **Redis y Bucket4j:** Contador compartido del límite de pedidos del gateway.
* **GraphQL:** Consulta de solo lectura en `donaciones-service` (necesidades, organizaciones y donaciones).
* **OpenTelemetry y Grafana:** Métricas, trazas y registros de todos los servicios en un tablero.
* **Docker Swarm:** Despliegue en un servidor con más de una copia del sitio, del gateway y de los servicios. En ese despliegue Logística guarda en MongoDB y la validación del token está encendida.

---

## Garantias de Calidad y Estandares de Desarrollo

La integridad y estabilidad de DonaTrack se respalda en procesos de ingenieria rigurosos aplicados a lo largo de todo el ciclo de desarrollo:

* **Integracion Continua (CI/CD):** Flujos de ejecucion en GitHub Actions que compilan, formatean (Spotless) y validan de manera automatica el codigo en cada actualizacion, optimizando tiempos mediante la deteccion de cambios por modulos.
* **Monitoreo de Deuda Tecnica:** Integracion con SonarCloud para evaluar de forma automatica la salud del codigo, previniendo vulnerabilidades y asegurando una cobertura robusta de pruebas.
* **Suite de Pruebas Automatizadas E2E:** Verificacion automatica de extremo a extremo que simula solicitudes HTTP reales y tolera retrasos de red temporales, asegurando la robustez de las integraciones antes de promover cambios a produccion.
* **Pruebas por niveles:** Unitarias (JUnit, Mockito), de integracion con Testcontainers, de contrato (OpenAPI), de humo (smoke) y de mutacion (Pitest), ademas de la suite E2E.
* **Politica de Desarrollo Ordenado:** Uso de convenciones de ramas estrictas y hooks locales que previenen el registro de codigo que no cumpla con los estandares de formato y calidad exigidos.

---

## Guia de Instalacion y Validacion Local

### Prerrequisitos

* Java 21 (JDK)
* Maven 3.8 o superior
* Docker con Compose v2 (soporte para el parametro --wait)

### 1. Compilacion Manual de Componentes
Si se desea compilar y empaquetar de forma manual y limpia todos los modulos del reactor Maven:
```bash
mvn clean package -DskipTests
```

### 2. Despliegue del Entorno Local con Docker Compose
Para levantar manualmente el ecosistema virtualizado completo de microservicios y la plataforma n8n en segundo plano:
```bash
cp .env.example .env   # credenciales de Postgres, RabbitMQ y MinIO; o scripts/generar-env-db.sh para valores aleatorios
docker compose -f docker-compose.preprod.yml up --build -d
```
*Las contraseñas de Postgres, RabbitMQ y MinIO no están versionadas: compose las toma de `.env` (ver [`persistencia/README.md`](persistencia/README.md)). Un `.env` anterior que no tenga `RABBITMQ_PASS`, `MINIO_ROOT_*` o `INCENTIVOS_MINIO_PASSWORD`/`DONACIONES_MINIO_PASSWORD` hace fallar a compose: completarlo desde `.env.example`, o borrarlo y regenerarlo. Fuera de compose (`mvn spring-boot:run` contra un broker propio), exportar `RABBITMQ_PASS`: `application.properties` no trae contraseña por defecto.*
*Los contenedores utilizan healthchecks basados en Actuator (/actuator/health) para asegurar una secuencia de arranque ordenada y segura.*

### 3. Suite de Validacion y Pruebas de Integracion Automatizadas
El repositorio cuenta con dos scripts orquestadores en Bash diseñados para automatizar por completo el ciclo de construccion, ejecucion de infraestructura y pruebas de extremo a extremo:

* **run-preprod-tests.sh (Flujo Completo con Auto-cleanup):** Compila el proyecto, levanta la infraestructura esperando a que todos los servicios esten saludables, importa y activa de forma automatica los flujos de n8n, realiza un warm-up de las APIs HTTP para evitar timeouts iniciales, ejecuta los tests de integracion REST y destruye todos los contenedores al finalizar para liberar puertos y recursos de forma automatica.
* **run-preprod-tests-stay.sh (Flujo de Depuracion):** Realiza exactamente la misma secuencia de arranque y ejecucion de pruebas, pero mantiene el entorno Docker y los contenedores corriendo en segundo plano para permitir la depuracion o consulta manual de los endpoints, esperando la confirmacion del usuario antes de desmontar el stack.

#### Comandos de Ejecucion de la Suite:

```bash
# Ejecucion del flujo de pruebas estandarizado con limpieza automatica:
./run-preprod-tests.sh

# Ejecucion del flujo de pruebas manteniendo la infraestructura activa para depuracion:
./run-preprod-tests-stay.sh

# Saltar la fase de compilacion de Maven (util si ya se cuenta con los JARs actualizados en target/):
./run-preprod-tests.sh --skip-build

# Ejecutar una unica clase de test de integracion en particular:
./run-preprod-tests.sh --test NombreDeClaseIT
```
*Nota en Windows: son scripts Bash; ejecutarlos desde Git Bash o WSL (`bash ./run-preprod-tests.sh`), no con `powershell -File`.*

---

## Entrega final

| Qué | Dónde |
| :--- | :--- |
| Índice de la documentación de la entrega | [`docs/entrega-final/`](docs/entrega-final/README.md) |
| Casos de uso | [`07-casos-de-uso.md`](docs/entrega-final/07-casos-de-uso.md) |
| Diagramas de clases, datos, componentes y despliegue | [`02-diagramas.md`](docs/entrega-final/02-diagramas.md) |
| Decisiones de diseño | [`08-decisiones-de-diseno.md`](docs/entrega-final/08-decisiones-de-diseno.md) |
| Documentación de la API | [`09-documentacion-de-la-api.md`](docs/entrega-final/09-documentacion-de-la-api.md) |
| Bocetos de interfaz | [`10-bocetos-de-interfaz.md`](docs/entrega-final/10-bocetos-de-interfaz.md) |
| Casos de prueba | [`04-casos-de-prueba.md`](docs/entrega-final/04-casos-de-prueba.md) |
| Despliegue público | [`05-despliegue-azure.md`](docs/entrega-final/05-despliegue-azure.md) |
| Datos de demostración | [`docs/testing/demo-seeder.md`](docs/testing/demo-seeder.md) |

---

## Equipo de Ingenieria

### UTN-FRBA - Diseño de Sistemas (2026) - Grupo 5

| Nombre | Legajo | Correo |
| :--- | :---: | :--- |
| **Camila Aylen Suarez** | 214.170-0 | casuarez@frba.utn.edu.ar |
| **Camila Belén Lencina** | 215.042-6 | calencina@frba.utn.edu.ar |
| **Lara Anush Eriakian** | 213.678-8 | leriakian@frba.utn.edu.ar |
| **Martín Ilán Zajdenberg** | 209.501-4 | mzajdenberg@frba.utn.edu.ar |
| **Milton Christopher B. Estigarribia** | 208.731-5 | mestigarribia@frba.utn.edu.ar |
| **Miranda Rossi** | 208.818-6 | mirossi@frba.utn.edu.ar |
| **Nicolás Delorte** | 172.817-9 | ndelorte@frba.utn.edu.ar |
| **Sofia Maria Deane** | 210.350-3 | sdeane@frba.utn.edu.ar |
| **Tadeo Sorrentino** | 214.153-0 | tsorrentino@frba.utn.edu.ar |