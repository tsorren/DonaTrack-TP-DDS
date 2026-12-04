# La entrega 7 explicada desde cero

Para todo el grupo · se lee en 15 minutos · 03/12/2026.

**Cómo leerlo:** primero "Lo básico", completo. Después, tu hoja. "Para profundizar" es opcional.
Todo lo que está escrito acá se puede decir tal cual en la defensa.

---

## Lo básico

### La entrega en cuatro oraciones

- La entrega 7 se llama "Observabilidad y Seguridad".
- El enunciado no pide funciones nuevas para el usuario. Pide lo que hace falta para **operar** el sistema.
- Lo resumimos en tres cosas: ver qué pasa adentro, que se recupere solo si algo se cae y protegerlo del abuso.
- Además pide una forma nueva de consultar datos: GraphQL o gRPC. Son dos formas de pedirle datos a un servicio; están explicadas más abajo.

### Qué pedía la cátedra y quién lo cuenta

| Lo que pide el enunciado | Lo que hicimos | Quién lo cuenta |
|---|---|---|
| Ver métricas, trazas y logs de todos los servicios | Los servicios mandan todo a un panel, Grafana | Aylén y Martín |
| Vigilar la salud de los servicios y reiniciarlos solos | Docker Swarm, con dos copias de cada módulo | Ber y Belén |
| Limitar los pedidos que entran (*rate limiting*) | Un tope por minuto en la puerta de entrada | Miri |
| gRPC **o** GraphQL | GraphQL para consultar, en Donaciones | Nico y Sofi |

Si algún nombre de la tabla no te suena (Grafana, Docker Swarm, GraphQL), no importa: cada uno se explica más abajo, en su tema.

El enunciado pide tres entregables:

1. El **diagrama de componentes y el de despliegue**. Los muestran Tade y Ber.
2. La implementación de lo anterior. Se ve en la demo.
3. Un servicio web con gRPC o GraphQL. Es el GraphQL de Donaciones.

Además sumamos tres medidas de seguridad que el enunciado no nombra. Las cuentan Miri y Anush.

### Diez palabras que usamos todos

- **Servicio:** un programa que hace una parte del sistema. Tenemos cuatro: Donaciones, Logística, Incentivos y Notificaciones.
- **API Gateway:** la puerta de entrada. Todo pedido pasa primero por ahí, y el gateway lo manda al servicio que corresponde.
- **Cliente liviano:** la aplicación web que ve el usuario. Arma las pantallas y le pide los datos al gateway.
- **Módulos propios:** los seis programas que escribimos nosotros: el gateway, el cliente liviano y los cuatro servicios.
- **Contenedor:** una caja que trae un programa con todo lo que necesita para correr. Docker es la herramienta que crea y corre esas cajas.
- **Réplica:** una copia del mismo programa corriendo al mismo tiempo. Si una se cae, la otra sigue atendiendo.
- **RabbitMQ:** el correo interno. Un servicio deja un mensaje en una cola y otro lo recoge después, sin esperarse.
- **Keycloak:** el servicio de inicio de sesión. Conoce a los usuarios y les entrega un **token**: un pase firmado que dice quién sos y qué podés hacer.
- **Redis:** una base de datos muy rápida para datos simples. La usamos solo para contar pedidos.
- **ADR:** un documento corto que registra una decisión de arquitectura: el problema, las opciones y por qué elegimos una. En esta entrega escribimos cuatro.

### Tema 1 · Despliegue y reinicio solo · Ber y Belén

**Qué es.** Desplegar es poner a correr el sistema.
Hasta la entrega 6 usábamos Docker Compose: un archivo que levanta todos los contenedores, una copia de cada uno.

**Qué problema había.** Si un servicio se caía, nadie lo volvía a levantar. Y había una sola copia de cada cosa.

**Qué hicimos.**

- Pasamos a **Docker Swarm**. Swarm es la parte de Docker que mantiene vivos los servicios.
- Uno le dice "quiero dos copias de este servicio" y Swarm se ocupa de que siempre haya dos.
- Cada módulo tiene un **chequeo de salud**: Docker le pregunta cada tanto a cada copia si está viva.
- Si una copia no contesta, o el programa se muere, Swarm crea una copia nueva. Eso es el **autorestart**.
- Los seis módulos propios corren con dos copias. Lo que guarda datos corre con una: las bases, RabbitMQ, Keycloak, Redis y MinIO, que guarda archivos.

**El problema nuevo de tener dos copias.** Dos copias pueden hacer la misma tarea dos veces. Lo resolvimos así:

- **Tareas programadas** (las que corren solas cada cierto tiempo): usamos **ShedLock**, que funciona como un candado compartido. La copia que llega primero toma el candado y corre la tarea. La otra ve el candado y no hace nada.
- **Mensajes que tienen que ir en orden:** en esas colas, RabbitMQ le entrega los mensajes a una sola copia. La otra espera y toma su lugar si la primera se cae. Eso se llama **consumidor único activo**.

**Cómo se ve en la demo.** Un comando muestra "2/2" en cada módulo: dos copias pedidas, dos corriendo.
Después un script mata una copia a propósito y se ve cómo vuelve sola. En la prueba que registramos tardó menos de 30 segundos.

### Tema 2 · Observabilidad · Aylén y Martín

**Qué es.** Observabilidad es poder ver, desde afuera, qué está pasando adentro del sistema. Se apoya en tres señales:

- **Métrica:** un número que se mide todo el tiempo. Por ejemplo, cuántos pedidos llegan por segundo.
- **Log:** un renglón de texto que un servicio escribe cuando pasa algo. Por ejemplo, "se registró una donación".
- **Traza:** el recorrido de un pedido por todos los servicios, con lo que tardó en cada uno. Cada parte del recorrido es un **tramo**.

**Para qué sirve cada una.** La métrica avisa que algo anda mal. La traza muestra dónde. El log cuenta qué pasó.

**Cómo se sigue un pedido.** Cada pedido lleva un número único, el **traceId**, que lo acompaña por todos los servicios.
Con ese número se encuentra su traza y también sus logs.

**Qué problema había.** Los servicios ya escribían logs y ya pasaban el traceId. Pero no había métricas ni un lugar donde ver todo junto.

**Qué hicimos.**

- Los servicios mandan las tres señales con **OpenTelemetry**, un estándar abierto para sacar métricas, trazas y logs de un programa.
- Todo llega a una sola imagen, **otel-lgtm**, que trae cuatro herramientas: **Prometheus** guarda las métricas, **Tempo** las trazas, **Loki** los logs y **Grafana** muestra todo.
- En Grafana hay **tableros** (pantallas con gráficos): uno general y uno por servicio.
- Además de las métricas que salen solas, sumamos **siete métricas de negocio**. Por ejemplo, donaciones registradas por tipo.
- Hay **cuatro alertas**. Una alerta es una regla que Grafana revisa sola y que avisa en su panel cuando se cumple.

Las cuatro alertas avisan: reinicios repetidos de un servicio, Redis caído, muchos pedidos rechazados por el tope y mensajes que no se pudieron procesar (colas muertas).

**Cómo se ve en la demo.** Un tablero, la alerta de reinicios que salta después de matar una copia, y un pedido seguido de punta a punta en Tempo con sus logs en Loki.

### Tema 3 · Límite de pedidos y seguridad · Miri y Anush

**Qué es el *rate limiting*.** Es un tope de pedidos por minuto para cada usuario.
Si alguien se pasa, el sistema no lo atiende y le dice cuánto tiene que esperar.

**Para qué sirve.** Para que una persona o un programa que manda demasiados pedidos no deje sin servicio a los demás.

**Qué hicimos.**

- El tope se aplica en el **gateway**, antes de que el pedido llegue a los servicios.
- Se cuenta por **cuenta** si la persona inició sesión, o por **IP** (la dirección desde donde se conecta) si no.
- Son cuatro topes por minuto: 300 lecturas y 60 escrituras por cuenta, y 120 lecturas y 30 escrituras por IP.
- Si alguien se pasa, el gateway responde con el código **429**, que significa "demasiados pedidos", y con el dato **Retry-After**, que dice cuántos segundos esperar.

**Por qué usamos Redis.** Hay dos copias del gateway. Si cada una contara por su lado, el tope real sería el doble.
Por eso el contador vive en Redis, y las dos copias miran el mismo número.

**Qué pasa si Redis se cae.** El gateway deja pasar los pedidos en lugar de bloquear a todos, y salta una alerta. Eso se llama ***fail-open***.

**Las tres medidas de seguridad que sumamos.**

- **Validación de tokens.** En Swarm, las rutas protegidas revisan el token. Sin token responden 401 ("no sé quién sos"). Con token pero sin permiso, 403 ("sé quién sos, pero no podés").
- **Encabezados de seguridad.** Son instrucciones que el gateway agrega a las respuestas para que el navegador se proteja. Son siete: seis van en todas las respuestas y una más en las de la API. Por ejemplo, una obliga a usar conexión segura.
- **Escaneo con Trivy.** Trivy es una herramienta que busca fallas de seguridad conocidas en las librerías y en las imágenes que usamos. Corre sola en GitHub. Al 02/12 no encontró ninguna falla crítica.

**Cómo se ve en la demo.** Una ráfaga de pedidos seguidos que recibe el 429, y capturas de los encabezados y del escaneo.

### Tema 4 · GraphQL · Nico y Sofi

**Qué es.** Es otra forma de pedirle datos a un servicio.
Con REST, el servidor decide qué datos devuelve cada dirección.
Con GraphQL, quien pide escribe una consulta con los campos exactos que quiere, y recibe solo eso.

**Para qué sirve.** Para no traer datos de más y para no tener que hacer varios pedidos.

**Qué era la otra opción.** gRPC es una forma rápida de que los servicios se hablen entre sí, útil para datos en tiempo real. El enunciado dejaba elegir. Elegimos GraphQL.

**Qué hicimos.**

- GraphQL **de solo lectura** en Donaciones. Sirve para consultar; las altas y los cambios siguen por REST.
- Se pueden consultar donaciones, necesidades y entidades, con filtros y eligiendo los campos.
- No muestra ningún dato personal del donante.
- Tiene topes, porque una consulta mal armada podría pedir demasiado: 50 elementos por página y 5 segundos como máximo, entre otros.
- Una pantalla real ya lo usa: la lista pública de entidades y necesidades. Antes hacía dos pedidos REST; ahora hace uno solo.

**Cómo se ve en la demo.** Una consulta escrita en vivo, con filtros, y la pantalla del cliente liviano.

### Los dos diagramas

- **Diagrama de componentes:** muestra qué piezas tiene el sistema y cómo se hablan entre sí.
- **Diagrama de despliegue:** muestra dónde corre cada pieza y cuántas copias tiene.

Lo nuevo de esta entrega en los diagramas: Redis, otel-lgtm, GraphQL en Donaciones y las dos copias de cada módulo.

### Cómo es la exposición

- Son 45 minutos. Hablamos los nueve, en este orden: Tade, Ber, Belén, Aylén, Martín, Miri, Anush, Nico, Sofi y cierra Tade.
- Nico maneja la demo todo el tiempo. Cada uno le pide en voz alta lo que quiere mostrar.
- Si te preguntan algo que no sabés, pasá la pregunta con una frase: "eso lo hizo Ber, le paso".

| Tema | Contesta | Si no puede |
|---|---|---|
| Swarm, réplicas y reinicio solo | Ber | Belén |
| Tareas programadas y colas con dos copias | Belén | Ber |
| Grafana, tableros y alertas | Aylén | Martín |
| Métricas y trazas | Martín | Aylén |
| Tope de pedidos | Miri | Ber |
| Tokens | Miri | Tade |
| Encabezados y escaneo | Anush | Miri |
| GraphQL | Nico | Sofi |
| La pantalla que usa GraphQL | Sofi | Nico |
| Decisiones generales y diagramas | Tade | Nico |

---

## Para profundizar

### Cómo decidimos

Para cada decisión armamos una **matriz ponderada**: una tabla con criterios, un peso para cada criterio y un puntaje por opción. Gana la opción con mayor total.
Las decisiones quedaron escritas en cuatro ADR.

| Elegimos | Descartamos | Por qué | Qué nos cuesta |
|---|---|---|---|
| Docker Swarm | Kubernetes | El enunciado pide "Docker o similar" y reinicio solo. Swarm lo cumple y nos ahorró unos 6 días de trabajo de una persona | Lo probamos en una sola máquina |
| ShedLock y consumidor único | Partir cada servicio en dos programas | Partir duplicaba la cantidad de servicios y de imágenes | Una tabla de candados por servicio |
| OpenTelemetry con otel-lgtm | Las herramientas anteriores (Brave y Zipkin) más un recolector de logs | Un solo formato para las tres señales y una imagen en lugar de cuatro | La imagen está pensada para desarrollo y demos, no para producción |
| Contador en Redis, con *fail-open* | Contador en la memoria de cada copia | Con dos copias, el tope en memoria se duplica | Un contenedor más |
| GraphQL de solo lectura | gRPC | gRPC servía para la posición del camión en tiempo real, pero pasarlo por nuestro gateway tenía un costo extra y era más riesgo para el plazo | No hay cambios de datos ni tiempo real por GraphQL |

Puntajes de las dos matrices que se muestran: Swarm 3,95 contra 3,45 de Kubernetes; OpenTelemetry 4,15 contra 2,65.

Dos nombres de la tabla que no aparecen antes:

- **Kubernetes:** otra herramienta para correr contenedores con varias copias. Es la más usada en la industria y tiene más piezas que Swarm.
- **Brave y Zipkin:** las herramientas de trazas que usábamos antes. Brave es la librería y Zipkin, donde se veían.

### Qué mejora cada cosa

Es nuestra lectura, por si preguntan "¿qué atributo de calidad mejora?":

- **Réplicas y reinicio solo:** disponibilidad. El sistema sigue atendiendo aunque una copia se caiga.
- **Observabilidad:** encontrar y entender una falla más rápido.
- ***Rate limiting*:** seguridad y disponibilidad. Protege los recursos frente al abuso o la sobrecarga.
- **GraphQL:** flexibilidad y eficiencia en las consultas.

### Qué dejamos afuera a propósito

- **Kubernetes:** Swarm alcanza para lo que pide la entrega.
- **Key Broker y borrado criptográfico:** no los pide esta entrega. Quedaron anotados como deuda técnica. El borrado criptográfico es borrar los datos de una persona destruyendo la clave con la que están cifrados. El Key Broker es el servicio que guardaría esas claves.
- **Keycloak real en el entorno de pruebas previo** (el entorno con Docker donde corren las pruebas de integración antes de entregar)**:** lo reemplaza la validación de tokens encendida en Swarm, con su prueba.

**Trabajo futuro:** poder buscar en Loki los logs de todos los tramos que van por RabbitMQ, una carga inicial de datos que tolere dos copias y Swarm de varias máquinas (hoy la demo corre en una sola).

### Si preguntan algo incómodo

Son límites que encontramos en nuestras propias pruebas. No se muestran; se contestan si preguntan.

| Pregunta | Contesta | Respuesta corta |
|---|---|---|
| ¿Se ve todo el recorrido de un pedido? | Martín | "El tramo de Donaciones a Incentivos está verificado. Los tramos hacia Logística y Notificaciones todavía no; es trabajo futuro." |
| ¿La alerta de rechazos salta siempre? | Belén | "Después de un arranque, salta recién con la segunda ráfaga. Creemos que es por cómo se cuenta el primer dato; no lo terminamos de probar." |
| ¿Qué pasa con los datos de prueba con dos copias? | Martín | "Las dos copias de Notificaciones cargan datos al arrancar y una choca. Swarm la reinicia y se recupera sola. Es la carga de datos de prueba, no el sistema." |
| ¿Por qué la demo corre en la máquina de Nico? | Tade | "Con dos copias son 15 servicios en una sola máquina. En una máquina chica algunas copias no llegan a arrancar bien." |
| ¿Ven la IP real de cada visitante? | Miri | "Detrás de Swarm, no. Los visitantes sin cuenta comparten el tope por IP. Las cuentas tienen su tope propio." |

---

Fuentes: enunciado del TP (pág. 28); `docs/requerimientos/requerimientos-e7.md` §1 y §5; los cuatro ADR de la entrega en
`docs/adr/` (Swarm, observabilidad, rate limiting y GraphQL); evidencia en `docs/entrega-7/evidencia/`; los diagramas
en `docs/arquitectura/diagramas/sistema/`.
