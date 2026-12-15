# Decisiones de diseño: las doce principales

> **Estado:** resumen del 2026-12-12 sobre la rama `ENTREGA_7`. Cada decisión enlaza a su registro
> completo en [`docs/adr/`](../adr/README.md), donde están el contexto, la comparación y las consecuencias.

El repositorio tiene unos 180 registros de decisión. Este documento junta las doce que más pesan en cómo
quedó armado el sistema, y al final cuatro patrones del dominio.

**Cómo leer el estado.** «Aceptada» quiere decir que el grupo la revisó y la aprobó al integrar el
cambio. «Propuesta» quiere decir que esa revisión formal todavía no se hizo: no dice nada sobre si está
hecha. Por eso la tabla tiene una columna aparte para el código. Hoy hay 49 aceptadas y 120 propuestas; el resto fueron reemplazadas o rechazadas.

| # | Decisión | Estado | En el código |
|---|---|---|---|
| 1 | Microservicios por contexto, con el dominio separado de la persistencia | Propuesta | Sí |
| 2 | Una base por servicio, en el mismo motor | Aceptada | Sí |
| 3 | Los servicios se avisan por mensajes | Aceptada | Sí |
| 4 | Outbox para no perder un mensaje | Propuesta | En parte |
| 5 | Logística guarda documentos en MongoDB | Propuesta | Sí |
| 6 | Las pantallas se arman en el servidor | Propuesta | Sí |
| 7 | Keycloak para las cuentas | Propuesta | Sí |
| 8 | El token se valida dos veces | Propuesta | Sí |
| 9 | Límite de pedidos en el gateway | Propuesta | Sí |
| 10 | GraphQL solo para leer | Propuesta | Sí |
| 11 | Métricas, trazas y registros en un solo contenedor | Propuesta | Sí |
| 12 | Docker Swarm en un servidor, con un proxy adelante | Propuesta | Sí, sin probar en el servidor público |

## 1. Microservicios por contexto, con el dominio separado de la persistencia

- **Elegimos:** cuatro servicios (Donaciones, Logística, Incentivos y Notificaciones). Adentro de cada
  uno, las clases de negocio no conocen la base: hay una entidad de persistencia aparte y un mapeador
  entre las dos.
- **Descartamos:** capas clásicas con las entidades de la base dentro del dominio; una arquitectura
  hexagonal estricta, con un módulo por capa; y un monolito modular.
- **Por qué:** las entregas 3 y 4 pedían poder desplegar Logística sola y aislar sus fallas, y el
  monolito no lo permite. La hexagonal estricta multiplicaba módulos y mapeos en cuatro servicios.
- **Lo que cuesta:** cada agregado se escribe dos veces, como clase de negocio y como entidad, más el
  mapeador.
- **Registro:** [estilo de microservicios con capas y puertos y adaptadores](../adr/20261009-estilo-de-microservicios-con-capas-y-puertos-y-adaptadores.md).

## 2. Una base por servicio, en el mismo motor

- **Elegimos:** un solo PostgreSQL con una base para cada servicio. Cada base tiene su rol dueño, y los
  demás roles no pueden conectarse.
- **Descartamos:** una sola base con un esquema por servicio, que era lo que había; y un motor
  PostgreSQL por servicio.
- **Por qué:** aísla mejor que los esquemas y deja más cerca el paso a un motor por servicio. Un motor
  por servicio hacía más pesadas las pruebas automáticas.
- **Lo que cuesta:** los tres servicios siguen dependiendo del mismo proceso de base.
- **Registro:** [base de datos por servicio en el mismo motor PostgreSQL](../adr/20261028-base-de-datos-por-servicio-en-el-mismo-motor-postgresql.md).

## 3. Los servicios se avisan por mensajes

- **Elegimos:** RabbitMQ. Un servicio publica lo que pasó y no sabe quién lo escucha.
- **Descartamos:** que Donaciones le pregunte a Logística cada tanto si hubo cambios.
- **Por qué:** la consigna pide que Logística no llame a los otros servicios. Con mensajes, además, si
  un servicio está caído los avisos lo esperan en la cola.
- **Lo que cuesta:** lo que se ve en un servicio puede tardar en verse en otro, y un mensaje puede llegar
  repetido. Notificaciones guarda el identificador de cada mensaje que procesó, y Logística revisa si ya
  tiene una entrega para esa donación.
- **Registro:** [uso de RabbitMQ entre Logística y los demás servicios](../adr/logistica-service/20260703-uso-de-rabbitmq-para-la-comunicacion-entre-logistica-y-los-demas-servicios.md).

## 4. Outbox para no perder un mensaje

- **Elegimos:** guardar el mensaje en una tabla de la misma base, dentro de la misma transacción que el
  cambio. Un proceso aparte lee esa tabla y lo manda a RabbitMQ, con reintentos.
- **Descartamos:** publicar directo y deshacer a mano si falla; y leer el registro de cambios de
  PostgreSQL con una herramienta externa.
- **Por qué:** si se publica directo, puede quedar el cambio guardado y el mensaje sin salir, o al revés.
- **Lo que cuesta:** el mensaje sale unos segundos después. Y no todo pasa por ahí: lo usan el pedido de
  entrega de Donaciones a Logística y los eventos de Incentivos. El aviso de que una donación se
  segmentó sale sin outbox, después de confirmar la transacción, y Logística publica directo.
- **Registro:** [patrón transactional outbox](../adr/20260901-patron-transactional-outbox-para-consistencia-eventual.md).

## 5. Logística guarda documentos en MongoDB

- **Elegimos:** MongoDB con Spring Data MongoDB. La entrega y la ruta son documentos con sus partes
  adentro.
- **Descartamos:** Couchbase y las bases documentales propias de un proveedor de nube; y, para hablar
  con la base, el driver nativo y Morphia.
- **Por qué:** la entrega 5 pedía que un servicio usara una base documental con un mapeador de objetos.
  MongoDB es la que se ve en la materia y se levanta en Docker para las pruebas.
- **Lo que cuesta:** dos tecnologías de persistencia en el sistema. Las transacciones que tocan más de
  un documento necesitan que MongoDB corra como conjunto de réplicas. La persistencia relacional de la
  entrega 4 quedó en el código, sin uso en el despliegue.
- **Registro:** [persistencia documental de Logística en MongoDB](../adr/logistica-service/20261025-persistencia-documental-de-logistica-en-mongodb.md).

## 6. Las pantallas se arman en el servidor

- **Elegimos:** Spring MVC con Thymeleaf, y HTMX para cambiar una parte de la página sin recargarla.
- **Descartamos:** una aplicación aparte en el navegador (React o Vue) y un servidor en Node.
- **Por qué:** la entrega 6 pedía vistas generadas con un motor de plantillas, y Thymeleaf se integra
  con la seguridad de Spring. Node era una herramienta nueva para el grupo. Además, el navegador nunca
  recibe el token: queda del lado del servidor.
- **Lo que cuesta:** cada interacción es un pedido al servidor. Para tener dos copias del sitio, la
  sesión se guarda en PostgreSQL.
- **Registro:** [stack del cliente liviano](../adr/cliente-liviano/20261030-stack-del-cliente-liviano-thymeleaf-htmx-pico-tokens-y-mapas.md).

## 7. Keycloak para las cuentas

- **Elegimos:** Keycloak configurado, sin un servicio propio de autenticación.
- **Descartamos:** escribir el servidor de autorización con Spring Authorization Server; y Keycloak
  detrás de un servicio propio que le hiciera de fachada.
- **Por qué:** era la forma más corta de tener ingreso, registro y recuperación de contraseña, y la de
  menor riesgo: guardar contraseñas y emitir tokens no es algo para escribir a mano.
- **Lo que cuesta:** se ve menos diseño propio en esa parte, y es un contenedor más.
- **Registro:** [proveedor de identidad: Keycloak configurado](../adr/auth-service/20261104-proveedor-de-identidad-keycloak.md).

## 8. El token se valida dos veces

- **Elegimos:** el gateway valida el token y cada servicio lo vuelve a validar. El gateway tiene una
  lista corta de rutas que se pueden pedir sin token.
- **Descartamos:** que solo valide el gateway y los servicios confíen; y no tener gateway.
- **Por qué:** si alguien llega a un servicio sin pasar por el gateway, el servicio igual lo rechaza.
- **Lo que cuesta:** la validación se escribe dos veces, en el gateway y en cada servicio. Viene apagada
  por defecto y se enciende por configuración.
- **Registro:** [validación del token en doble capa y rutas públicas](../adr/20261107-api-gateway-validacion-jwt-en-doble-capa-y-rutas-publicas.md).

## 9. Límite de pedidos en el gateway

- **Elegimos:** un cupo por cuenta para quien ingresó y por dirección IP para quien no: 300 lecturas y
  60 escrituras por minuto con cuenta, 120 y 30 sin cuenta. El contador está en Redis.
- **Descartamos:** limitar solo por IP; poner el límite en cada servicio; y el limitador que trae Spring
  Cloud Gateway, que es de su variante reactiva.
- **Por qué:** por IP sola, todos los visitantes que pasan por el sitio compartían un cupo. En cada
  servicio, la lógica se repetía cuatro veces.
- **Lo que cuesta:** el gateway depende de Redis. Si Redis no responde, deja pasar y avisa.
- **Registro:** [rate limiting en el api-gateway](../adr/20261115-rate-limiting-en-el-api-gateway-por-cuenta-o-por-ip.md).

## 10. GraphQL solo para leer

- **Elegimos:** GraphQL en Donaciones, para tres consultas: necesidades, organizaciones y donaciones.
  No modifica nada.
- **Descartamos:** gRPC con la posición del camión en vivo, por plazo. Ponerlo en Logística quedó abierto para más adelante.
- **Por qué:** la entrega 7 daba a elegir entre las dos tecnologías. Donaciones ya tenía los listados
  con filtros, y GraphQL suma elegir qué campos se piden. El esquema no tiene al donante: una consulta
  no puede traer datos de la persona.
- **Lo que cuesta:** hay dos formas de pedir datos. Cada consulta tiene un tope de 50 resultados.
- **Registro:** [GraphQL de solo lectura en Donaciones](../adr/donaciones-service/20261117-graphql-de-solo-lectura-en-donaciones.md).

## 11. Métricas, trazas y registros en un solo contenedor

- **Elegimos:** la imagen `grafana/otel-lgtm`, que trae el colector de OpenTelemetry, Prometheus,
  Tempo, Loki y Grafana juntos.
- **Descartamos:** esas piezas en cuatro contenedores; Prometheus con Zipkin; Elastic; y Spring Boot
  Admin.
- **Por qué:** es lo que menos pesa para tener las tres señales con tableros.
- **Lo que cuesta:** no es para producción. No tiene réplicas ni guarda los datos mucho tiempo.
- **Registro:** [observabilidad con OpenTelemetry y otel-lgtm](../adr/20261118-observabilidad-con-opentelemetry-y-grafana-otel-lgtm.md).

## 12. Docker Swarm en un servidor, con un proxy adelante

- **Elegimos:** Docker Swarm en un solo servidor, con más de una copia del sitio, del gateway y de los
  servicios. Para el despliegue público se suma un proxy que pone el HTTPS y discos para las bases.
- **Descartamos:** Kubernetes, que era el plan original.
- **Por qué:** en la comparación pesó sobre todo el plazo. Swarm usa los controles de salud que ya
  estaban escritos para Docker.
- **Lo que cuesta:** un solo servidor: si se cae, se cae todo. El despliegue público con el proxy está
  preparado y todavía no se probó en un servidor.
- **Registros:** [despliegue en Docker Swarm de un nodo](../adr/20261118-despliegue-en-docker-swarm-de-un-nodo-con-replicas.md)
  y [proxy HTTPS y volúmenes](../adr/20261211-proxy-https-y-volumenes-en-el-despliegue-publico-de-swarm.md).

## Patrones del dominio

Las cuatro están aceptadas.

| Dónde | Qué se eligió | Qué se descartó | Registro |
|---|---|---|---|
| Algoritmos de asignación | Una clase base tiene el recorrido completo y cada algoritmo escribe solo cómo ordena y cómo filtra | Que cada algoritmo escribiera el recorrido entero | [Template Method](../adr/donaciones-service/20260615-template-method-algoritmo-asignacion.md) |
| Estados de la donación | Una clase por estado, y un tipo que dice cuál es para poder filtrar en la base | Preguntar por la clase del estado | [identificación del estado](../adr/donaciones-service/20260616-identificacion-estado-donacion-independiente.md) |
| Estados de la entrega | Un enumerado, métodos con nombre de negocio y un historial de cambios | Una clase por estado | [ciclo de vida de la entrega](../adr/logistica-service/20260630-manejo-de-transiciones-y-ciclo-de-vida-de-entrega.md) |
| Medios de contacto | La notificación le pasa el mensaje al medio, y el medio se presenta ante un enrutador que elige el canal | Preguntar en un servicio si el medio es correo o teléfono | [medios de contacto](../adr/notificaciones-service/20260521-desacoplamiento-de-medios-de-contacto-mediante-double-dispatch-y-router.md) |

La donación y la entrega resuelven lo mismo de dos formas, y fue a propósito: en la donación cada
estado decide qué se puede hacer desde él; en la entrega pesaron más la simplicidad y dejar
registro de cada cambio.

## Otros documentos

- [Arquitectura del sistema](../entrega-4/arquitectura/arquitectura-sistema.md): el documento largo de
  la entrega 4, con el índice de decisiones de ese momento.
- [Justificaciones de la entrega 1](../entregas/1/Justificaciones-de-Decisiones.pdf).
- [Deuda técnica aceptada](../adr/DEUDA_TECNICA.md): lo que se sabe que falta y por qué se dejó.
