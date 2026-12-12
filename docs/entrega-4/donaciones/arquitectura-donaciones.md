# Arquitectura del Servicio de Donaciones

> Entregable 5 de la Entrega 4 (`docs/entregas/4/Enunciado-4.pdf`, pág. 24): documento explicativo de la arquitectura utilizada (patrones, capas, etc.), sin detalle de los componentes, pero justificando las decisiones tomadas.
>
> Estado descrito: integración de `ENTREGA_4` + `E4_donaciones_broker` + `E4_donaciones_redisenoRoles`.

## 1. Atributos de calidad

La arquitectura del servicio no se eligió pensando solo en qué funciones debe cumplir, sino en sus requerimientos no funcionales. Donaciones es el servicio con más reglas de negocio de la plataforma (personas, donaciones, necesidades, asignación) y el que origina casi todos los hechos que consumen los demás, así que se priorizaron:

- **Integridad del dominio:** ninguna donación puede saltar de estado sin respetar su ciclo de vida, ningún donante o entidad puede registrarse dos veces y ninguna referencia puede quedar colgada. Las reglas viven dentro de los objetos de negocio, no repartidas por los controladores.
- **Cambiabilidad y extensibilidad:** facilidad para sumar un criterio de asignación, un criterio de segmentación o un proveedor de logística sin modificar el código que ya funciona (principio Abierto/Cerrado).
- **Disponibilidad y tolerancia a fallos en la integración:** una caída de RabbitMQ o de un proveedor de logística no debe impedir aprobar una asignación ni perder el pedido de entrega.
- **Interoperabilidad:** contratos explícitos y versionados (REST con OpenAPI, mensajes con esquemas JSON y sufijo de versión), de modo que los demás servicios evolucionen sin romperse entre sí.
- **Idempotencia y trazabilidad:** un mismo aviso puede llegar más de una vez; el efecto debe ocurrir una sola vez, y cada flujo distribuido debe poder seguirse con un identificador de traza.
- **Privacidad:** la anonimización de una persona debe alcanzar a todos los roles que cumple, de manera que no pueda seguir operando.
- **Testeabilidad y portabilidad:** reglas de negocio probables en memoria, sin servidores ni bases, y un servicio empaquetado que corra igual en cualquier entorno.

## 2. Arquitectura orientada a servicios

El sistema adopta un estilo orientado a servicios. Donaciones es una unidad autónoma con responsabilidades delimitadas: conoce quién dona, qué se dona, qué necesitan las entidades beneficiarias y cómo se cruzan ambas cosas (normalización, segmentación y asignación). No gestiona rutas ni camiones (Logística), no calcula puntos ni medallas (Incentivos) y no envía mensajes a las personas (Notificaciones). Cada una de esas capacidades la dispara indirectamente publicando un hecho.

Esta separación responde a la alta cohesión y el bajo acoplamiento: un cambio en las reglas de asignación queda dentro de este servicio y no obliga a tocar el resto de la plataforma, y el servicio se puede desplegar y escalar de manera independiente.

Dos decisiones refuerzan esa autonomía:

- **Soberanía sobre sus datos.** Donaciones es la fuente de verdad de personas, donantes, entidades, donaciones y necesidades. Los otros servicios reciben copias de lo que necesitan (por ejemplo, los datos de contacto de una persona) a través de eventos y no consultan su estado por red.
- **Referencias entre agregados solo por identificador.** Un agregado nunca contiene a otro: se vinculan por `UUID`. Eso mantiene pequeños los límites de consistencia y es lo que permite, hacia adelante, mapearlos a tablas sin cargar grafos completos.

## 3. Arquitectura en capas e inversión de dependencias

El servicio se organiza en capas y aplica inversión de dependencias (puertos y adaptadores):

1. **Capa de presentación (controllers HTTP y disparadores programados).** Recibe la petición, valida el formato de los datos de entrada, delega en la capa de aplicación y devuelve una respuesta. No contiene lógica de negocio ni acceso directo a repositorios.
2. **Capa de aplicación (servicios).** Orquesta cada caso de uso: busca los agregados, le pide al modelo que ejecute la acción, guarda y avisa lo ocurrido. Las decisiones de negocio ("¿esta transición es legal?", "¿esta entidad puede recibir donaciones?") no se toman acá: se delegan al dominio.
3. **Capa de dominio (modelo).** Contiene agregados, objetos de valor, algoritmos y los contratos que necesita (puertos: repositorios, publicación de eventos, segmentador, cargador de donantes). Está libre de dependencias de transporte (HTTP, AMQP) y de persistencia. El dominio define *qué* necesita; la infraestructura se adapta.
4. **Capa de infraestructura.** Resuelve lo técnico: publicar y recibir mensajes de RabbitMQ, hablar con un proveedor HTTP, reintentar envíos, deduplicar avisos repetidos, leer archivos CSV de donantes y guardar los datos.

Las clases de dominio puras (algoritmos, segmentadores, gestor de propuestas) no llevan anotaciones del framework: se ensamblan en un único punto de composición, lo que mantiene el núcleo ajeno a Spring y probable con simples instancias.

**DDD táctico.** El modelo se organiza en agregados con una raíz pública y reglas propias: Persona (Humana/Jurídica), Donante, Donación (la carga original, inmutable), Donación Independiente (la unidad de stock con su ciclo de vida), Entidad Beneficiaria, Necesidad y Propuesta de asignación. Donante y Entidad Beneficiaria comparten la identidad de su persona, lo que garantiza unicidad por construcción y permite dar de baja el rol sin perder el historial.

## 4. Principios SOLID y patrones de diseño

Para que la separación en capas no se degrade con el tiempo, el diseño interno se apoya en SOLID y en patrones que resuelven problemas recurrentes:

- **State (Comportamiento) para el ciclo de vida de la donación.** Una donación independiente atraviesa siete estados (en depósito, asignación realizada, lista para entregar, en traslado, entregada, entrega fallida, vencida). Cada estado es una clase que define qué transiciones admite; cualquier otra se rechaza. Así se evita marcar como entregada una donación que nunca salió, y cada transición genera su registro histórico (estado anterior, nuevo, actor, fecha) y su evento de dominio.
- **Template Method y Strategy para la asignación.** Cruzar necesidades con stock es un algoritmo cuyo esqueleto es siempre el mismo (ordenar necesidades, filtrar candidatas, armar la propuesta) y cuyos criterios varían (compatibilidad semántica, prioridad a las entidades menos atendidas). El esqueleto se fija en una clase base y las variantes se enchufan; un gestor ejecuta varias estrategias y consolida sus resultados. Sumar un criterio nuevo no modifica los existentes.
- **Strategy también en normalización y segmentación.** Cómo se interpreta la descripción libre de un bien y cómo se parte una donación en unidades de stock son políticas intercambiables detrás de una interfaz.
- **Broker + Adapter + Strategy para la logística.** Un broker interno elige proveedor mediante una estrategia de selección y le habla a cada uno a través de un adapter propio de su transporte (mensajería o HTTP). Lo que cambia entre proveedores queda en el adapter; el broker, la estrategia y el outbox no se modifican al sumar uno.
- **Observer / publicación de eventos de dominio.** Los agregados registran hechos y la capa de aplicación los publica dentro del servicio. Los efectos secundarios (segmentar una donación ya normalizada, ejecutar una asignación aprobada, avisar a otros servicios) se enganchan como oyentes y no se llaman entre sí.
- **Repository, Mapper y Factory.** Los repositorios son contratos del dominio; los mappers traducen entre DTOs de frontera y dominio para que el vocabulario de transporte no se filtre al modelo; una factoría encapsula la creación de personas.
- **Transactional Outbox e Idempotent Consumer (patrones de integración).** El envío de pedidos a logística se registra primero y lo despacha un proceso aparte con reintentos; la recepción de avisos se deduplica por evento. Ver la sección siguiente.

## 5. Estrategia de integración

**Comunicación sincrónica (REST) para operaciones inmediatas.** Altas, consultas y modificaciones de personas, donantes, entidades, donaciones y necesidades, y la gestión de propuestas de asignación se exponen por HTTP porque quien opera necesita una confirmación inmediata de que los datos fueron validados y guardados, o un error claro. Las interfaces se documentan con OpenAPI.

**Comunicación asincrónica por cola de mensajes (RabbitMQ) para integrar servicios.** Cuando ocurre un hecho relevante (donante registrado o dado de baja, donación segmentada, asignada, en camino, recibida, vencida o con entrega fallida, persona sincronizada), Donaciones lo publica en un exchange propio y da por terminada su tarea. Los consumidores declaran sus propias colas: agregar un consumidor no requiere cambios en Donaciones. Si llamara de forma sincrónica a Notificaciones, Incentivos y Logística en cada operación, sería más lento y cualquier caída ajena rompería una operación propia. Con la cola se prioriza la disponibilidad: el mensaje queda resguardado hasta que el consumidor lo procese. Cada mensaje lleva su identificador único y el identificador de traza en las cabeceras, y los contratos están versionados.

**Broker de integración con logística.** Es el requisito central de la entrega: poder elegir entre más de un proveedor de logística (el propio y otro potencial). Se descartó resolverlo con la mensajería de hechos porque un exchange temático copia el mensaje a todos los interesados y no elige; si dos proveedores escucharan el mismo hecho, ambos crearían la entrega. La decisión fue:

- Un broker dentro de Donaciones, sin servicio nuevo que sea punto único de falla.
- La regla de ruteo: **los eventos se rutean por hecho; los comandos, por destinatario.** El hecho "donación asignada" sigue siendo limpio y lo escuchan quienes les interesa; el pedido de entrega es un comando dirigido al proveedor elegido.
- Una estrategia de selección configurable (preferido con reenvío al resto) que puede cambiarse en caliente por una API protegida.
- Una política de resultados que protege la integridad: solo se reenvía a otro proveedor ante un rechazo *seguro* (no hay cola, nack, conexión rechazada); ante un resultado *incierto* (timeout) se reintenta con el mismo proveedor para no dejar la donación con entregas en dos lugares; ante un error de contrato no se reintenta. Si todos rechazan, se repite la ronda con espera creciente hasta agotarla.
- Idempotencia como requisito de contrato: todo proveedor debe deduplicar por la donación.
- Camino de vuelta: el proveedor AMQP publica los mismos hechos que ya conocemos; el proveedor HTTP avisa por un callback protegido con clave y verificación de pertenencia. Ambos caminos convergen en la misma lógica idempotente.

**Idempotencia de la recepción.** Como en redes distribuidas un mensaje puede llegar más de una vez, los avisos de logística se registran como consumidos por (tipo de evento, identificador de negocio, donación). Un duplicado se descarta; un aviso que lleva a la donación a un estado en el que ya está también.

**Procesos programados y asíncronos.** Lo costoso no se hace en el hilo de la petición: la normalización de una donación recién cargada corre en segundo plano, y la generación de propuestas de asignación, la planificación de necesidades recurrentes y el vencimiento de donaciones perecederas corren como tareas programadas en horarios de baja demanda.

## 6. Persistencia

Este apartado distingue lo implementado de lo diseñado.

- **Implementado: acceso a datos detrás de puertos.** El dominio solo conoce interfaces de repositorio; hoy se resuelven con implementaciones en memoria. El mismo criterio vale para el outbox del broker y para el registro de eventos consumidos: están modelados por datos, de modo que pasar a una tabla no cambia el broker.
- **Diseñado y justificado (ADR en estado propuesto): mapeo objeto-relacional.** Persistencia en PostgreSQL con JPA/Hibernate, base por servicio (schema y usuario propios, sin acceso a los datos de otros servicios) y migraciones versionadas. Estrategia de herencia calibrada: `Persona` en tablas unidas (subtipos muy distintos), `Necesidad` en una sola tabla (80 % de columnas comunes y consultas de asignación sin join), el estado de la donación como valor convertido (sin una tabla por clase de estado), y `Direccion`, `Localidad` y `Bien` como objetos embebidos.
- **Modelo de datos (DER, [`der-donaciones.pdf`](der-donaciones.pdf)):** ya recoge esas decisiones y está desnormalizado a propósito para favorecer la persistencia (menos uniones y mapeo más directo): personas en tablas unidas (`Persona`, `Humana`, `Juridica`), necesidades en una tabla con discriminador, el estado de la donación independiente como columna enumerada con su historial en una tabla de solo agregado, y donante y entidad beneficiaria con la clave de su persona. Dentro del servicio las relaciones son claves foráneas; hacia otros servicios, ninguna.
- **Decisiones tomadas antes de persistir, porque son baratas ahora y caras después:** identidad compartida entre persona y rol (la clave del donante es la clave de la persona), baja lógica en lugar de borrado físico para no dejar referencias colgadas y referencias entre agregados solo por identificador.
- **Concurrencia e historial recomendados (decisión de diseño todavía abierta):** bloqueo optimista en los agregados donde se identificó una carrera real (donación independiente, por la escritura concurrente de Logística y de los algoritmos, y necesidad), y historial de estados de solo agregado, que sostiene la trazabilidad.
- **Consistencia entre servicios:** eventual, porque no hay claves foráneas hacia datos ajenos.

## 7. Estrategia y tipos de pruebas

La división en capas permitió una estrategia escalonada, desde lo más rápido y aislado hasta la integración:

1. **Unitarias de dominio y aplicación:** validan en memoria las transiciones válidas e inválidas de estado, los algoritmos de asignación, la fragmentación de stock, las reglas de los roles y las políticas del broker (con proveedores simulados para cada resultado posible).
2. **Capa web y contratos:** los controllers se prueban aislados (formato, códigos 400/404/409) y un test de contrato valida respuestas de ejemplo contra la especificación OpenAPI publicada (hoy cubre un conjunto acotado de respuestas).
3. **Adapters de infraestructura:** el adapter HTTP se prueba contra un servidor simulado y contra una red real; el adapter de mensajería se prueba contra un RabbitMQ real efímero (Testcontainers), incluido el caso de un mensaje sin cola de destino.
4. **Pruebas de arquitectura (ArchUnit):** reglas ejecutables que impiden que el dominio dependa de controllers o infraestructura, que los controllers accedan a repositorios, o que un test unitario levante el contexto de Spring.
5. **Integración entre servicios:** el flujo completo entre Donaciones, Logística y los demás vía RabbitMQ se valida en el módulo de integración.

## 8. Despliegue

1. **Contenerización (Docker):** el servicio se empaqueta en una imagen liviana multi-etapa, ejecutada con un usuario sin privilegios y límites de memoria relativos al contenedor. El mismo artefacto que se prueba es el que se ejecuta.
2. **Configuración externalizada por variables de entorno:** direcciones de RabbitMQ y de otros servicios, claves del callback y de administración del broker, proveedores y reintentos se inyectan al iniciar. Las claves por defecto están vacías, lo que significa "rechazar todo".
3. **Migraciones versionadas de base de datos:** previstas junto con la persistencia relacional (hoy no aplican, porque el almacenamiento es en memoria).

## 9. Decisiones diferidas y trade-offs asumidos

- La persistencia relacional y la durabilidad del outbox y de la deduplicación están diseñadas pero no implementadas: ante un reinicio se pierden los registros en memoria.
- El DER todavía no incluye la baja lógica de los roles ni las tablas de integración (solicitudes de entrega, outbox, eventos consumidos); se incorporan junto con la persistencia.
- La atomicidad entre "guardar el cambio" y "registrar lo que hay que enviar" llegará con la transacción de base de datos.
- La protección por clave del callback y de la administración del broker es mínima y de transición hasta el servicio de autenticación (Entrega 6).
- No hay failover por disponibilidad en la mensajería: si la cola existe, el mensaje espera a que el consumidor vuelva. Un envío incierto que nunca se resuelve termina como fallido y requiere revisión manual.
- Los ADR que respaldan varias de estas decisiones están en estado `proposed` hasta su aprobación por el revisor humano.
