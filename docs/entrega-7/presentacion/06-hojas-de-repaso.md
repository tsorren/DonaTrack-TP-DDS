# Hojas de repaso · defensa de la entrega 7

Una hoja por persona, con todo lo que necesitás: qué entender, qué decir y qué contestar.
Antes leé [`01-resumen-entrega-7.md`](01-resumen-entrega-7.md), que explica la entrega desde cero.

Cómo usar tu hoja:

- **Arriba está lo básico.** Con eso alcanza para exponer.
- **Abajo, "Para profundizar",** está tu bloque palabra por palabra y más preguntas.
- Las frases entre comillas se pueden decir tal cual. No hace falta memorizarlas: sirven de guía.
- Los bloques palabra por palabra duran menos que el tiempo que tenés asignado. Es a propósito: dejan margen para la demo, los pases y las pausas. Si en el ensayo te sobra tiempo, sumá un dato de "Más preguntas".
- Nico maneja la demo. Cuando te toca mostrar algo, se lo pedís en voz alta.
- Algunas frases nombran una captura de la diapositiva. Las capturas las carga Nico antes de la defensa: si la tuya no está, saltá esa frase.

---

## Tade · bloques 1 y 6 · 5 + 2 min

**Tu parte en una oración:** abrís y cerrás. Contás qué pedía la entrega, cómo cambió el sistema y, al final, qué quedó afuera.

**Orden:** abrís vos y le pasás a Ber. Al final recibís de Sofi y cerrás.

**Tus diapositivas:** portada · qué pedía la entrega y qué implementamos · cambios en el despliegue entre la entrega 6 y la 7 · componentes: lo nuevo de la entrega 7 · (al final) qué dejamos afuera y qué sigue · preguntas.

### Lo que tenés que entender

- La entrega pide cuatro cosas: ver métricas, trazas y logs; reiniciar solos los servicios; limitar los pedidos; y GraphQL o gRPC (dos formas de pedirle datos a un servicio).
- Pide tres entregables: los diagramas de componentes y despliegue, la implementación y un servicio web con GraphQL o gRPC.
- Antes todo corría con Docker Compose: una copia de cada cosa, sin reinicio automático y sin un panel para ver los logs.
- Ahora corre en Docker Swarm: dos copias de los seis módulos propios, reinicio automático y dos piezas nuevas: Redis, que lleva la cuenta de los pedidos, y otel-lgtm, donde se ven las métricas, las trazas y los logs.
- El diagrama de componentes muestra qué piezas hay y cómo se hablan. El de despliegue muestra dónde corre cada una.

### Qué decir, una frase por idea

1. **Arranque.** "Buenos días. Somos el grupo 5 y presentamos la entrega 7 de DonaTrack: observabilidad y seguridad."
2. **El pedido.** "El enunciado pedía cuatro cosas: ver métricas, trazas y logs; reiniciar solos los servicios que se caen; limitar los pedidos que entran; y una interfaz con GraphQL o gRPC."
3. **El orden.** "Las vamos a recorrer en ese orden, y cada una tiene su demostración en vivo."
4. **Lo que sumamos.** "Además agregamos tres medidas de seguridad que el enunciado no nombra: validación de tokens, encabezados de seguridad y un escaneo de vulnerabilidades."
5. **Antes y después.** "En la entrega 6 todo corría con Docker Compose: una copia de cada servicio y sin reinicio automático. Ahora corre en Docker Swarm: los seis módulos propios tienen dos copias y se reinician solos."
6. **Componentes.** "Este es el diagrama de componentes, parte del primer entregable. Lo nuevo de esta entrega es Redis, junto al gateway; el componente de observabilidad, que recibe las señales de todos los módulos; y GraphQL en Donaciones."
7. **Pase.** "Empieza Ber, con el despliegue."
8. **Cierre: lo que quedó afuera.** "Para cerrar: lo que quedó afuera fue una decisión. Kubernetes, porque Swarm cumple lo que pide el enunciado. Y el Key Broker, porque no lo pide esta entrega y quedó anotado como deuda." (El Key Broker es un servicio que guardaría claves de cifrado; está explicado en "Más preguntas".)
9. **Cierre: lo que sigue.** "Como trabajo futuro quedan los logs de todos los tramos por RabbitMQ, una carga de datos que tolere dos copias y Swarm en varias máquinas."
10. **Final.** "Eso es todo. Quedamos para las preguntas."

**Cifras para decir:** 4 requisitos · 6 módulos con 2 copias.

### Si te preguntan

- **¿Qué diferencia hay entre el diagrama de componentes y el de despliegue?** "El de componentes muestra qué piezas hay y cómo se comunican. El de despliegue muestra dónde corre cada pieza y cuántas copias tiene."
- **¿Por qué no Kubernetes, si es lo más usado?** "El enunciado pide 'Docker o similar' y reinicio automático. Swarm lo cumple y viene con Docker. Kubernetes nos sumaba piezas y no entraba en el plazo."
- **¿Cómo tomaron las decisiones?** "Con una matriz ponderada por decisión: criterios con peso y un puntaje por opción. Quedaron escritas en cuatro ADR."
- **¿Me muestran el diagrama más grande?** "Sí. Nico, ¿podés abrir el diagrama y ampliarlo?"
- **Si no sabés:** "Eso lo vio Ber (despliegue), Martín (observabilidad), Miri (seguridad) o Nico (GraphQL). Le paso."

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 510 palabras entre la apertura y el cierre: cerca de 4 min hablando sin apuro. Tenés 7 min en total: el resto es margen, no hace falta llenarlo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: portada.)*
>
> Buenos días. Somos el grupo 5 y presentamos la entrega 7 de DonaTrack: observabilidad y seguridad.
>
> *(Diapositiva: qué pedía la entrega y qué implementamos.)*
>
> El enunciado pedía cuatro cosas. La primera, poder ver métricas, trazas y logs del sistema. La segunda, vigilar la salud de los servicios y reiniciar solos los que se caen. La tercera, limitar los pedidos que entran. Y la cuarta, una interfaz con GraphQL o gRPC.
>
> En la columna de la derecha está lo que hicimos para cada una. Para ver métricas, trazas y logs usamos OpenTelemetry y Grafana. Para el reinicio automático, Docker Swarm con dos copias de cada módulo. Para limitar los pedidos, un tope en el API Gateway, con el contador en Redis. Y para la interfaz, GraphQL de solo lectura en el servicio de Donaciones.
>
> Las vamos a recorrer en ese orden, y cada una tiene su demostración en vivo.
>
> Además agregamos tres medidas de seguridad que el enunciado no nombra: validación de tokens, encabezados de seguridad y un escaneo de vulnerabilidades.
>
> *(Diapositiva: cambios en el despliegue entre la entrega 6 y la 7.)*
>
> Antes de entrar en cada tema, cómo cambió el sistema. En la entrega 6 todo corría con Docker Compose. Había una sola copia de cada servicio. Si un servicio se caía, nada lo volvía a levantar. Y los logs no tenían un panel donde verlos.
>
> Ahora corre en Docker Swarm. Los seis módulos propios tienen dos copias y se reinician solos. Los seis son el gateway, el cliente liviano y los cuatro servicios: Donaciones, Incentivos, Logística y Notificaciones. Lo que guarda datos sigue con una sola copia.
>
> Y aparecen dos piezas nuevas. Redis, que lleva la cuenta de los pedidos. Y otel-lgtm, que es donde vemos las métricas, las trazas y los logs.
>
> *(Diapositiva: componentes.)*
>
> Este es el diagrama de componentes, parte del primer entregable. Muestra qué piezas hay y cómo se comunican.
>
> A la izquierda está el navegador, que entra por el cliente liviano. El cliente le habla al API Gateway, y el gateway reparte los pedidos entre los cuatro servicios. A la derecha están las bases de datos, RabbitMQ y el almacenamiento de archivos.
>
> Lo nuevo de esta entrega son tres cosas. Redis, junto al gateway. El componente de observabilidad, abajo, que recibe las señales de todos los módulos. Y GraphQL en Donaciones.
>
> El otro diagrama, el de despliegue, lo muestra Ber. Empieza él, con el despliegue.
>
> *(Al final, después de Sofi. Diapositiva: qué dejamos afuera y qué sigue.)*
>
> Para cerrar: lo que quedó afuera fue una decisión.
>
> Dejamos afuera Kubernetes, porque Swarm ya cumple lo que pide el enunciado: "Docker o similar" y reinicio automático. Dejamos afuera el Key Broker y el borrado criptográfico. Son dos mecanismos para proteger datos personales con cifrado. Esta entrega no los pide; quedaron anotados como deuda técnica. Y en el entorno de pruebas previo, donde corren las pruebas de integración, no usamos el Keycloak real: la validación de tokens se prueba en Swarm.
>
> Como trabajo futuro quedan tres cosas. Ver los logs de todos los tramos que van por RabbitMQ: hoy está verificado el de Donaciones a Incentivos. Una carga inicial de datos que tolere dos copias. Y Swarm en varias máquinas, porque hoy es un solo nodo.
>
> *(Diapositiva: preguntas.)*
>
> Eso es todo. Quedamos para las preguntas.

#### Más preguntas y cifras de respaldo

- **¿Cómo se integró todo?** "Un cambio por tarea contra la rama de la entrega, con las pruebas automáticas en verde. Al final, una prueba de humo en Swarm."
- **¿Cuánto dio la matriz de Swarm?** "3,95 contra 3,45 de Kubernetes."
- **¿Cuánto trabajo ahorró Swarm?** "Unos 6 días de trabajo de una persona."
- **¿Qué es el Key Broker?** "Es un servicio que guardaría las claves con las que se cifran los datos personales. El borrado criptográfico es borrar los datos de una persona destruyendo su clave. Esta entrega no los pide; están anotados como deuda técnica, para después."
- **¿Qué es el entorno de pruebas previo?** "Es el entorno con Docker donde corren las pruebas de integración de punta a punta, antes de entregar."

#### La pregunta incómoda

- **¿Por qué la demo corre en la máquina de Nico?** "Con dos copias son 15 servicios en una sola máquina. En una máquina chica algunas copias no llegan a arrancar bien."

#### Respaldo

Si la demo falla, compartís la demo vos y Nico pasa las diapositivas.

---

## Ber · bloque 2a · 4,5 min

**Tu parte en una oración:** contás por qué elegimos Docker Swarm y cómo quedó desplegado el sistema.

**Orden:** recibís de Tade. Le pasás a Belén.

**Tus diapositivas:** elegimos Docker Swarm en lugar de Kubernetes · un nodo de Swarm con dos réplicas por módulo propio · despliegue: una máquina con un nodo de Swarm.

### Lo que tenés que entender

- **Docker Compose** levanta los contenedores y nada más. No los cuida.
- **Docker Swarm** los cuida: le decís cuántas copias querés de cada servicio y mantiene esa cantidad.
- **Nodo:** una máquina que forma parte de Swarm. Usamos uno solo.
- **Stack:** el conjunto de servicios que Swarm levanta junto. Se describe en un archivo.
- Lo que guarda datos corre con una sola copia, porque replicar una base pide otra técnica.
- Para que dos copias del cliente atiendan al mismo usuario, la sesión se guarda en la base y no en la memoria de una copia.

### Qué decir, una frase por idea

1. **Arranque: el problema.** "El enunciado pide vigilar la salud de los servicios y reiniciarlos solos. Con Docker Compose eso no pasaba: si un servicio se caía, quedaba caído."
2. **La decisión.** "Comparamos Docker Swarm con Kubernetes y elegimos Swarm. Cumple 'Docker o similar', reinicia solo lo que se cae y parte de los archivos que ya teníamos."
3. **Lo descartado.** "Kubernetes es lo más usado en la industria, pero nos sumaba piezas que mantener y no entraba en el plazo."
4. **Cómo quedó.** "Un script arma el archivo del stack a partir de los archivos de Compose. Los seis módulos propios corren con dos copias; lo que guarda datos, con una."
5. **Despliegue.** "Este es el diagrama de despliegue, la otra parte del primer entregable. Es una sola máquina con un nodo de Swarm. Abajo están el cliente y el gateway, con Redis y Keycloak. En el centro, los cuatro servicios. A la derecha, la infraestructura: las bases, RabbitMQ y la observabilidad."
6. **Demo.** "Nico, ¿podés mostrar los servicios de Swarm?" Cuando aparece: "Acá dice 2/2 en cada módulo propio: dos copias pedidas y dos corriendo."
7. **Pase.** "Belén muestra qué pasa cuando una de esas copias se cae."

**Cifras para decir:** 2/2 en cada módulo · 3,95 contra 3,45 en la matriz.

### Si te preguntan

- **¿Qué es Docker Swarm?** "Es la parte de Docker que mantiene vivos los servicios. Uno declara cuántas copias quiere y Swarm se ocupa de que siempre estén corriendo."
- **¿Qué diferencia hay con Compose?** "Compose levanta los contenedores. Swarm además los vigila, los repone si se caen y reparte los pedidos entre las copias."
- **¿Por qué Swarm y no Kubernetes?** "Swarm viene con Docker y parte de los archivos de Compose que ya teníamos. Kubernetes pedía más piezas y no entraba en el plazo."
- **¿Por qué las bases tienen una sola copia?** "Porque guardan datos. Replicarlas pide otra estrategia y la entrega no la pide."
- **¿Me lo mostrás?** "Sí. Nico, ¿podés correr `docker service ls`?" (Ese comando lista los servicios de Swarm y cuántas copias tiene cada uno.)
- **Si no sabés:** "Eso lo vio Belén, le paso." Para lo demás, Tade.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 300 palabras: cerca de 2,5 min hablando sin apuro, sin contar la demo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: elegimos Docker Swarm en lugar de Kubernetes.)*
>
> El enunciado pide vigilar la salud de los servicios y reiniciarlos solos cuando fallan. Con Docker Compose eso no pasaba. Los servicios tenían un chequeo de salud, pero si uno se caía, quedaba caído.
>
> Comparamos dos opciones: Docker Swarm y Kubernetes. Elegimos Swarm por tres motivos. Cumple lo que pide el enunciado, que dice "Docker o similar". Reinicia solo lo que se cae. Y parte de los archivos de Compose que ya teníamos.
>
> Kubernetes es la herramienta más usada en la industria. Pero nos sumaba piezas que mantener y no entraba en el plazo.
>
> Lo decidimos con una matriz con pesos: Swarm sacó 3,95 y Kubernetes 3,45. El costo que aceptamos es que lo probamos en un solo nodo, es decir, en una sola máquina.
>
> *(Diapositiva: un nodo de Swarm con dos réplicas por módulo propio.)*
>
> Así quedó. Swarm no usa los archivos de Compose tal cual, así que un script arma el archivo del stack a partir de ellos. El stack es el conjunto de servicios que Swarm levanta junto.
>
> Los seis módulos propios corren con dos copias: el gateway, el cliente liviano y los cuatro servicios. Lo que guarda datos corre con una sola: las bases, RabbitMQ, Keycloak, MinIO y Redis.
>
> Para que el cliente liviano pueda tener dos copias, la sesión del usuario se guarda en la base. Así cualquiera de las dos copias lo puede atender.
>
> *(Diapositiva: despliegue.)*
>
> Este es el diagrama de despliegue, la otra parte del primer entregable. Muestra dónde corre cada pieza.
>
> Es una sola máquina con un nodo de Swarm. Abajo están el cliente y el gateway, con Redis y Keycloak. En el centro, los cuatro servicios. Y a la derecha, la infraestructura: las bases, RabbitMQ y la observabilidad.
>
> Nico, ¿podés mostrar los servicios de Swarm?
>
> *(Nico corre `docker service ls`.)*
>
> Acá dice 2/2 en cada módulo propio: dos copias pedidas y dos corriendo.
>
> Belén muestra qué pasa cuando una de esas copias se cae.

#### Más preguntas y cifras de respaldo

- **¿Cómo funciona el cliente con dos copias?** "La sesión del usuario se guarda en la base. Así cualquiera de las dos copias lo puede atender."
- **¿Probaron Swarm antes de usarlo?** "Sí. Después de elegirlo hicimos una prueba de media jornada. Confirmó que reinicia las copias que fallan y que reparte el tráfico."
- **¿Probaron el tope de pedidos con dos copias?** "Sí, con una prueba de carga. La ráfaga recibe 429 y las dos copias comparten el tope."
- **¿Por qué un solo nodo?** "Porque la demo corre en una máquina. Swarm en varias máquinas quedó como trabajo futuro."
- **¿Cómo se cambia la cantidad de copias?** "Con una variable: una copia para desarrollar y dos para la defensa."
- **Pesos de la matriz:** plazo 35 %, cátedra 25 %, cantidad de piezas 20 % y aprendizaje 20 %.

#### Tu aporte

Hiciste el stack completo con dos réplicas, las métricas del tope de pedidos y la prueba de carga con k6.
El archivo del stack lo escribió el workflow de agentes, con vos como dueño. Si preguntan, decilo así.

---

## Belén · bloque 2b · 5 min

**Tu parte en una oración:** mostrás que un servicio caído vuelve solo, y contás cómo evitamos que dos copias hagan lo mismo dos veces.

**Orden:** recibís de Ber. Le pasás a Aylén.

**Tus diapositivas:** Swarm reemplaza una réplica muerta en menos de 30 segundos · con dos réplicas, ShedLock y un consumidor activo por cola.

### Lo que tenés que entender

- **Chequeo de salud:** una consulta que Docker le hace cada tanto a cada copia para saber si está viva.
- Si el chequeo falla o el programa se muere, Swarm crea una copia nueva. Mientras tanto atiende la otra.
- **Prueba de caos:** romper algo a propósito para ver si el sistema se recupera.
- **Tarea programada:** código que corre solo cada cierto tiempo. Con dos copias correría dos veces.
- **ShedLock:** un candado compartido. La copia que lo toma corre la tarea; la otra no hace nada.
- **Consumidor único activo:** en una cola, una sola copia recibe los mensajes. La otra espera.

### Qué decir, una frase por idea

1. **Arranque.** "Ber mostró dos copias de cada módulo. Yo muestro qué pasa cuando una se cae."
2. **Cómo funciona.** "Cada módulo tiene un chequeo de salud. Si el chequeo falla o el programa se muere, Swarm crea una copia nueva. Mientras tanto, la otra copia sigue atendiendo."
3. **Demo.** "Nico, ¿podés correr el script de caos sobre Incentivos?"
4. **Mientras vuelve.** "El script mata una copia de Incentivos y sigue mandando pedidos. En la prueba que registramos volvió a dos de dos en menos de 30 segundos, sin ningún pedido fallido."
5. **El problema nuevo.** "Tener dos copias trae un problema: las tareas programadas correrían dos veces y los mensajes se podrían procesar desordenados."
6. **La solución.** "Para las tareas usamos ShedLock, que funciona como un candado: la copia que lo toma corre la tarea y la otra no. Para los mensajes, en las colas donde importa el orden recibe una sola copia."
7. **Lo descartado.** "La alternativa era partir cada servicio en dos programas. La descartamos porque duplicaba la cantidad de servicios."
8. **Pase.** "El reinicio que acaban de ver dispara una alerta. Aylén muestra dónde se ve."

**Cifras para decir:** menos de 30 segundos · ningún pedido fallido.

### Si te preguntan

- **¿Qué es un chequeo de salud?** "Es una consulta que Docker le hace cada tanto a cada copia para saber si está viva. Usamos el que trae Spring Boot." (Spring Boot es el framework con el que están hechos los servicios.)
- **¿Qué pasa si un servicio se cae una y otra vez?** "Swarm lo sigue reiniciando, sin tope. Y la alerta de reinicios repetidos avisa en Grafana."
- **¿Qué es ShedLock?** "Una librería que hace de candado para las tareas programadas. Guarda el candado en una tabla de la base."
- **¿Por qué no separaron cada servicio en dos?** "Porque duplicaba la cantidad de servicios y de imágenes."
- **¿Lo mostrás de nuevo?** "Sí. Nico, ¿podés correr el caos otra vez?"
- **Si no sabés:** "Eso lo vio Ber, le paso." Por alertas, Aylén.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 270 palabras: cerca de 2,5 min hablando sin apuro, sin contar la demo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: Swarm reemplaza una réplica muerta en menos de 30 segundos.)*
>
> Ber mostró dos copias de cada módulo. Yo muestro qué pasa cuando una se cae.
>
> Cada módulo tiene un chequeo de salud. Es una consulta que Docker le hace cada tanto a cada copia, para saber si está viva. Si el chequeo falla, o si el programa se muere, Swarm crea una copia nueva. Mientras tanto, la otra copia sigue atendiendo.
>
> Lo probamos rompiendo algo a propósito. Eso se llama prueba de caos. Nico, ¿podés correr el script de caos sobre Incentivos?
>
> *(Nico corre el script. Mientras la copia vuelve, seguís hablando.)*
>
> El script mata una copia de Incentivos y, mientras tanto, sigue mandando pedidos. En la prueba que registramos, que está en la tabla, volvió a tener dos copias en 27 y 28 segundos. Y no falló ningún pedido: cero de diecinueve.
>
> *(Cuando vuelve a 2/2.)*
>
> Ahí volvió: otra vez dos de dos.
>
> *(Diapositiva: con dos réplicas, ShedLock y un consumidor activo por cola.)*
>
> Tener dos copias trae un problema nuevo. Hay tareas programadas, que son código que corre solo cada cierto tiempo. Con dos copias, cada tarea correría dos veces. Y los mensajes que llegan por RabbitMQ se podrían procesar desordenados.
>
> Para las tareas usamos ShedLock, que funciona como un candado compartido. La copia que toma el candado corre la tarea, y la otra no hace nada. Lo usan diez de las once tareas programadas.
>
> Para los mensajes usamos una opción de RabbitMQ. En las colas donde importa el orden, una sola copia recibe los mensajes y la otra espera. Son siete colas.
>
> La alternativa era partir cada servicio en dos programas: uno que atiende los pedidos y otro que hace el trabajo de fondo. La descartamos porque duplicaba la cantidad de servicios.
>
> El reinicio que acaban de ver dispara una alerta. Aylén muestra dónde se ve.

#### Más preguntas y cifras de respaldo

- **¿Y si la copia se cuelga en lugar de morirse?** "Swarm la saca cuando falla el chequeo de salud. En esa prueba tardó 65 segundos en volver, y fallaron 5 de 35 pedidos."
- **¿Dónde guarda ShedLock el candado?** "En una tabla de Postgres en Donaciones y en Incentivos, y en una colección de Mongo en Logística."
- **¿Todas las tareas usan el candado?** "10 de 11. La que reintenta enviar los mensajes pendientes no lo necesita."
- **¿En cuántas colas recibe una sola copia?** "En 7: las que llevan mensajes donde importa el orden."
- **Datos de la prueba de caos:** volvió a dos de dos en 27 y 28 segundos, con 0 de 19 pedidos fallidos.

#### Las preguntas incómodas

- **¿Siempre vuelve en menos de 30 segundos?** "Depende de la máquina y de la carga. En la prueba registrada tardó 27 y 28 segundos. En una máquina más chica, y con una ráfaga de pedidos al mismo tiempo, tardó mucho más. Por eso la demo corre en la máquina de Nico y no mezclamos la ráfaga con el caos."
- **¿La alerta de pedidos rechazados salta siempre?** "Después de un arranque, salta recién con la segunda ráfaga. Creemos que es por cómo se cuenta el primer dato; no lo terminamos de probar."

#### Tu aporte

Hiciste el chequeo de salud, el script de caos y la verificación de las alertas.
ShedLock y el consumidor único los escribió el workflow de agentes y los revisaste vos. Si preguntan, decilo así.

---

## Aylén · bloque 3a · 4,5 min

**Tu parte en una oración:** contás con qué herramientas vemos lo que pasa adentro del sistema, y mostrás un tablero y una alerta.

**Orden:** recibís de Belén. Le pasás a Martín.

**Tus diapositivas:** elegimos OpenTelemetry con la imagen otel-lgtm · tableros por servicio y cuatro alertas en Grafana.

### Lo que tenés que entender

- **Observabilidad:** poder ver desde afuera qué pasa adentro del sistema. Usa tres señales: métricas, trazas y logs.
- **OpenTelemetry:** un estándar abierto para sacar esas tres señales de un programa, todas con el mismo formato.
- **otel-lgtm:** una imagen que trae cuatro herramientas juntas. Prometheus guarda métricas, Tempo guarda trazas, Loki guarda logs y Grafana muestra todo.
- **Tablero:** una pantalla de Grafana con gráficos.
- **Alerta:** una regla que Grafana revisa sola. Cuando se cumple, avisa en su panel.
- Una alerta primero queda "en espera" (*Pending*) y después "disparada" (*Firing*).

### Qué decir, una frase por idea

1. **Arranque: el problema.** "El enunciado pide ver y analizar métricas, trazas y logs. Los servicios ya escribían logs, pero no había un lugar donde ver las tres cosas juntas."
2. **La decisión.** "Elegimos OpenTelemetry: los servicios mandan las tres señales con un mismo formato. Y todo llega a una sola imagen, otel-lgtm, que trae Grafana, Prometheus, Tempo y Loki."
3. **Lo descartado.** "La alternativa era seguir con las herramientas anteriores y sumar otras sueltas. Era un formato distinto por señal y más piezas que configurar."
4. **Tableros.** "En Grafana hay un tablero general y uno por servicio."
5. **Alertas.** "Y hay cuatro alertas: reinicios repetidos, Redis caído, pedidos rechazados por el tope y mensajes que no se pudieron procesar."
6. **Demo.** "Nico, ¿podés abrir el tablero general? ¿Y ahora las alertas?" Cuando aparece: "Esta es la alerta de reinicios. Saltó por la copia que mató Belén."
7. **Pase.** "Martín muestra qué medimos y cómo se sigue un pedido."

**Cifras para decir:** 4 alertas · una imagen en lugar de cuatro.

**Si la alerta todavía no se disparó:** "Todavía está en espera. Así se ve cuando se dispara", y mostrás la captura de la diapositiva.

### Si te preguntan

- **¿Qué es observabilidad?** "Es poder ver desde afuera qué pasa adentro del sistema, con tres señales: métricas, trazas y logs."
- **¿Qué hace cada herramienta?** "Prometheus guarda las métricas, Tempo las trazas, Loki los logs, y Grafana muestra todo."
- **¿Por qué no Zipkin, si ya usaban Brave?** "Hacía falta un formato por señal y un recolector de logs aparte. Con OpenTelemetry es un solo formato para todo." (Zipkin es otra herramienta para ver trazas. Brave es la librería de trazas que usábamos antes.)
- **¿Cómo sabe la alerta que hubo un reinicio?** "Mira la hora de arranque de cada copia. Si cambia, es que se reinició."
- **¿Me mostrás otra alerta?** "Sí. Nico, ¿podés abrir la lista de alertas?"
- **Si no sabés:** "Eso lo vio Martín, le paso." Para lo demás, Tade.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 250 palabras: cerca de 2 min hablando sin apuro, sin contar la demo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: elegimos OpenTelemetry con la imagen otel-lgtm.)*
>
> El enunciado pide ver y analizar métricas, trazas y logs. Eso es observabilidad: poder ver desde afuera qué pasa adentro del sistema.
>
> Los servicios ya escribían logs y ya tenían un identificador de traza. Pero no había métricas, ni un lugar donde ver las tres cosas juntas.
>
> Elegimos OpenTelemetry. Es un estándar abierto: los servicios mandan las tres señales con un mismo formato. Y todo llega a una sola imagen, que se llama otel-lgtm.
>
> Esa imagen trae cuatro herramientas. Prometheus guarda las métricas. Tempo guarda las trazas. Loki guarda los logs. Y Grafana muestra todo.
>
> La alternativa era seguir con las herramientas que ya teníamos y sumar otras sueltas. Eso era un formato distinto por señal y más piezas que configurar. En la matriz, nuestra opción sacó 4,15 y la otra 2,65.
>
> El costo que aceptamos es que esta imagen está pensada para desarrollo y demos, no para producción. Para un entorno académico nos alcanza.
>
> *(Diapositiva: tableros por servicio y cuatro alertas en Grafana.)*
>
> En Grafana armamos un tablero general y uno por servicio. Y definimos cuatro alertas. Una alerta es una regla que Grafana revisa sola y que avisa en su panel cuando se cumple.
>
> Las cuatro son: reinicios repetidos, Redis caído, pedidos rechazados por el tope y mensajes que no se pudieron procesar.
>
> Nico, ¿podés abrir el tablero general?
>
> *(Nico abre el tablero.)*
>
> Este es el tablero general. Cada servicio tiene además el suyo. ¿Y ahora las alertas?
>
> *(Nico abre las alertas. Si la de reinicios todavía está en espera, usás la frase de arriba y mostrás la captura.)*
>
> Esta es la alerta de reinicios. Saltó por la copia que mató Belén.
>
> Martín muestra qué medimos y cómo se sigue un pedido.

#### Más preguntas y cifras de respaldo

- **¿otel-lgtm sirve para producción?** "No. Grafana la publica para desarrollo y demos. La elegimos porque este es un entorno académico."
- **¿Las alertas mandan un mail?** "No. Se ven en el panel de Grafana."
- **¿Cómo entran las métricas de RabbitMQ?** "RabbitMQ tiene un complemento que publica sus propias métricas."
- **¿Grafana es pública?** "No. Pide usuario y clave."
- **¿Cuánto dio la matriz?** "4,15 contra 2,65."
- **Pesos de la matriz:** plazo 35 %, riesgo técnico 25 %, cantidad de piezas 20 % y seguridad 20 %.

#### Tu aporte

Armaste el stack otel-lgtm, los tableros y las alertas.
El paso de los servicios a OpenTelemetry lo hizo Tade. Si preguntan, decilo así.

---

## Martín · bloque 3b · 5 min

**Tu parte en una oración:** contás qué medimos y mostrás cómo se sigue un pedido de punta a punta.

**Orden:** recibís de Aylén. Le pasás a Miri.

**Tus diapositivas:** siete métricas de negocio además de las automáticas · un pedido conserva el mismo traceId en cuatro tramos.

### Lo que tenés que entender

- **Métricas automáticas:** las que salen solas. Por ejemplo, pedidos por segundo, memoria de cada copia y colas de RabbitMQ.
- **Métricas de negocio:** las que definimos nosotros, porque responden preguntas del dominio. Son siete.
- **Traza:** el recorrido de un pedido por todos los servicios. Cada parte del recorrido es un **tramo**.
- **traceId:** un número único por pedido. Lo acompaña en todo el recorrido.
- Un tramo puede ser **síncrono** (por HTTP: uno pide y espera la respuesta) o **asíncrono** (por RabbitMQ: uno deja un mensaje y sigue).
- Tempo muestra las trazas y Loki los logs. Los dos se buscan con el mismo traceId.

### Qué decir, una frase por idea

1. **Arranque.** "Aylén mostró dónde se ve todo. Yo muestro qué medimos y cómo seguimos un pedido."
2. **Métricas.** "Hay métricas que salen solas, como los pedidos por segundo o la memoria. A esas les sumamos siete métricas de negocio."
3. **Ejemplos.** "Por ejemplo: donaciones registradas por tipo, entregas fallidas, notificaciones por canal y pedidos rechazados por el tope."
4. **La traza.** "Lo segundo es la traza. Cada pedido lleva un número único, el traceId, y lo conserva en todo el recorrido."
5. **Los cuatro tramos.** "En este ejemplo son cuatro tramos: el gateway recibe el pedido, Donaciones lo registra, publica un evento en RabbitMQ e Incentivos lo consume."
6. **Demo.** "Nico, ¿podés abrir una traza en Tempo?" Señalás los cuatro tramos. "¿Y ahora sus logs en Loki?" Cuando aparecen: "Son los logs de ese mismo pedido, encontrados por el traceId."
7. **Verificación.** "Este recorrido completo lo verificamos en Swarm."
8. **Pase.** "Hasta acá, observabilidad. Miri sigue con el tope de pedidos."

**Cifras para decir:** 7 métricas de negocio · 4 tramos.

### Si te preguntan

- **¿Qué es una traza?** "Es el recorrido de un pedido por todos los servicios, con lo que tardó en cada uno."
- **¿Qué diferencia hay entre métrica, log y traza?** "La métrica es un número que se mide todo el tiempo. El log es un renglón que cuenta algo que pasó. La traza es el recorrido de un pedido."
- **¿Por qué solo siete métricas propias?** "Habíamos planeado más. En la revisión nos quedamos con las que responden preguntas del negocio. El resto sale solo."
- **¿Cómo viaja el traceId?** "En cada llamada HTTP y en cada mensaje de RabbitMQ."
- **¿Me mostrás otra?** "Sí. Nico, ¿podés abrir otra traza?"
- **Si no sabés:** "Eso lo vio Aylén, le paso." Para lo demás, Tade.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 260 palabras: cerca de 2 min hablando sin apuro, sin contar la demo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: siete métricas de negocio además de las automáticas.)*
>
> Aylén mostró dónde se ve todo. Yo muestro qué medimos y cómo seguimos un pedido.
>
> Hay métricas que salen solas, sin que escribamos nada. Por ejemplo, los pedidos HTTP con sus errores y su latencia, la memoria de cada copia y las colas de RabbitMQ.
>
> A esas les sumamos siete métricas de negocio. Son las que definimos nosotros, porque responden preguntas del dominio. Están en la tabla, por módulo.
>
> En Donaciones medimos las donaciones registradas, las entregas fallidas y los avisos de proveedores descartados. En Logística, las planificaciones de rutas. En Notificaciones, las notificaciones por canal y por estado. Y en el gateway, los pedidos rechazados por el tope y los errores de Redis.
>
> *(Diapositiva: un pedido conserva el mismo traceId en cuatro tramos.)*
>
> Lo segundo es la traza. Una traza es el recorrido de un pedido por todos los servicios. Cada pedido lleva un número único, el traceId, y lo conserva en todo el recorrido.
>
> En este ejemplo, que es el alta de una donación, son cuatro tramos. El gateway recibe el pedido. Donaciones lo registra. Donaciones publica un evento en RabbitMQ. E Incentivos lo consume.
>
> Los dos primeros tramos son síncronos: van por HTTP, uno pide y espera la respuesta. Los dos últimos son asíncronos: van por RabbitMQ, uno deja un mensaje y sigue.
>
> Nico, ¿podés abrir una traza en Tempo?
>
> *(Nico abre la traza. Señalás los cuatro tramos.)*
>
> Acá están los cuatro tramos, con lo que tardó cada uno. ¿Y ahora sus logs en Loki?
>
> *(Nico abre los logs.)*
>
> Son los logs de ese mismo pedido, encontrados por el traceId.
>
> Este recorrido completo lo verificamos en Swarm.
>
> Hasta acá, observabilidad. Miri sigue con el tope de pedidos.

#### Más preguntas y cifras de respaldo

- **¿El tramo por RabbitMQ aparece en la traza?** "Sí. El consumidor de Incentivos abre su propio tramo. Está verificado en Swarm."
- **¿Cada cuánto llegan las métricas?** "Cada 15 segundos."
- **¿El cliente liviano también manda métricas?** "Sí."
- **Las siete métricas de negocio:** donaciones registradas por tipo · entregas fallidas y replanificadas · avisos de proveedores descartados · planificaciones de rutas por resultado · notificaciones por canal y estado · pedidos rechazados por el tope · errores de Redis.
- Las dos últimas, las del gateway, las hizo Ber.

#### Las preguntas incómodas

- **¿Se ve todo el recorrido de cualquier pedido?** "El tramo de Donaciones a Incentivos está verificado. Los tramos hacia Logística y Notificaciones todavía no; es trabajo futuro."
- **¿Con dos copias se ven los cuatro tramos?** "El recorrido completo, con el tramo por RabbitMQ, lo verificamos en Swarm con una copia de cada servicio. Con dos copias verificamos las métricas, las trazas y los logs de los tramos por HTTP." No digas que los cuatro tramos están verificados con dos copias: no lo están.
- **¿Qué pasa con los datos de prueba con dos copias?** "Las dos copias de Notificaciones cargan datos al arrancar y una choca. Swarm la reinicia y se recupera sola. Es la carga de datos de prueba, no el sistema."

#### Tu aporte

Hiciste las métricas de negocio, conectaste los módulos y el cliente liviano a otel-lgtm, y verificaste las tres señales de punta a punta en Swarm.

---

## Miri · bloque 4a · 5 min

**Tu parte en una oración:** contás cómo limitamos los pedidos que entran y mostrás qué pasa cuando alguien se pasa.

**Orden:** recibís de Martín. Le pasás a Anush.

**Tus diapositivas:** el límite se cuenta en el gateway, con Redis y fail-open · al pasar el cupo, el gateway responde 429 con Retry-After.

### Lo que tenés que entender

- ***Rate limiting*:** un tope de pedidos por minuto para cada usuario.
- Se cuenta por **cuenta** si la persona inició sesión, o por **IP** (la dirección desde donde se conecta) si no.
- **Cubeta:** cada cuenta o IP tiene una cubeta de fichas. Cada pedido gasta una ficha, y las fichas se recargan con el tiempo. Sin fichas, el pedido se rechaza.
- **Redis** guarda el contador, para que las dos copias del gateway miren el mismo número.
- ***Fail-open*:** si Redis se cae, el gateway deja pasar los pedidos en lugar de bloquear a todos.
- **429** es el código que significa "demasiados pedidos". **Retry-After** dice cuántos segundos esperar.

### Qué decir, una frase por idea

1. **Arranque: el problema.** "El enunciado pide limitar los pedidos que entran, para proteger el sistema del abuso y de la sobrecarga."
2. **Dónde.** "Pusimos el tope en el gateway, que es la puerta de entrada. Así el pedido que sobra se frena antes de llegar a los servicios."
3. **Cómo se cuenta.** "Se cuenta por cuenta si la persona inició sesión, y por IP si no. Son cuatro topes por minuto, que están en la diapositiva."
4. **Por qué Redis.** "Como hay dos copias del gateway, el contador vive en Redis. Si cada copia contara por su lado, el tope real sería el doble."
5. **Si Redis falla.** "Si Redis se cae, el gateway deja pasar los pedidos y salta una alerta. Preferimos eso antes que bloquear a todos los usuarios."
6. **Demo.** "Nico, ¿podés mandar la ráfaga de pedidos?" Cuando aparece: "Los primeros pasan. Cuando se supera el tope, el gateway responde 429, con Retry-After, que dice cuántos segundos esperar."
7. **Tokens.** "Además, en Swarm está encendida la validación de tokens. Sin token, la respuesta es 401. Con token pero sin permiso, 403."
8. **Pase.** "Anush sigue con el resto de las medidas de seguridad."

**Cifras para decir:** las cuatro de la diapositiva. Leelas de ahí: 300 y 60 por cuenta, 120 y 30 por IP.

### Si te preguntan

- **¿Qué es *rate limiting* y para qué sirve?** "Es un tope de pedidos por minuto para cada usuario. Sirve para que uno solo, mandando demasiados pedidos, no deje sin servicio a los demás."
- **¿Por qué en el gateway y no en cada servicio?** "En cada servicio habría que repetir la lógica cuatro veces. Y el pedido ya habría gastado recursos del servicio cuando se lo rechaza."
- **¿Por qué dejar pasar si Redis se cae?** "Porque bloquear frenaría a todos los usuarios. Lo probamos: con Redis apagado los pedidos pasaron y saltó la alerta."
- **¿Qué diferencia hay entre 401 y 403?** "401 es 'no sé quién sos': falta el token. 403 es 'sé quién sos, pero no tenés permiso'."
- **¿Lo mostrás de nuevo?** "Sí. Nico, ¿podés repetir la ráfaga?"
- **Si no sabés:** "Eso lo vio Ber, le paso." Para tokens, Tade.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 260 palabras: cerca de 2 min hablando sin apuro, sin contar la demo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: el límite se cuenta en el gateway, con Redis y fail-open.)*
>
> El enunciado pide limitar los pedidos que entran, para proteger el sistema del abuso y de la sobrecarga. Eso se llama rate limiting: un tope de pedidos por minuto para cada usuario. Hasta ahora, solo el formulario de contacto tenía un tope.
>
> Pusimos el tope en el gateway, que es la puerta de entrada. Así el pedido que sobra se frena antes de llegar a los servicios.
>
> Se cuenta por cuenta si la persona inició sesión, y por IP si no. La IP es la dirección desde donde se conecta. Son cuatro topes por minuto, que están en la diapositiva. Por cuenta: 300 lecturas y 60 escrituras. Por IP: 120 lecturas y 30 escrituras.
>
> Como hay dos copias del gateway, el contador vive en Redis, que las dos copias consultan. Si cada copia contara por su lado, el tope real sería el doble.
>
> Si Redis se cae, el gateway deja pasar los pedidos y salta una alerta. Eso se llama fail-open. Preferimos eso antes que bloquear a todos los usuarios. Lo probamos con Redis apagado: los pedidos pasaron y la alerta saltó.
>
> *(Diapositiva: al pasar el cupo, el gateway responde 429 con Retry-After.)*
>
> Nico, ¿podés mandar la ráfaga de pedidos?
>
> *(Nico manda la ráfaga.)*
>
> Los primeros pasan. Cuando se supera el tope, el gateway responde 429, que significa "demasiados pedidos". La respuesta trae Retry-After, que dice cuántos segundos esperar, y el traceId, para poder buscar ese pedido.
>
> Además, en Swarm está encendida la validación de tokens. Sin token, la respuesta es 401. Con token pero sin permiso, 403.
>
> Anush sigue con el resto de las medidas de seguridad.

#### Más preguntas y cifras de respaldo

- **¿Por qué Redis y no la memoria de cada copia?** "Con dos copias, cada una contaría aparte y el tope se duplicaría."
- **¿Y por qué no la base de datos?** "Sería una escritura por cada pedido, en una base que es de otro servicio."
- **¿Cómo distinguen a un visitante sin cuenta?** "Por la IP. El cliente liviano le informa al gateway la IP del navegador."
- **¿Cómo se cambian los topes?** "Con variables de entorno del gateway, sin tocar el código."
- **¿Qué librería usaron?** "Bucket4j."
- **¿Qué trae la respuesta 429?** "Retry-After y el traceId, para poder buscar ese pedido."
- **Prueba de *fail-open*:** con Redis apagado, 60 pedidos respondieron bien y la alerta se disparó.
- **Prueba de tokens:** una ruta por servicio. Sin token 401, con token 200, con un rol sin permiso 403.

#### La pregunta incómoda

- **¿Ven la IP real de cada visitante?** "Detrás de Swarm, no. Los visitantes sin cuenta comparten el tope por IP. Las cuentas tienen su tope propio."

#### Para la demo

La ráfaga es con `curl` a `/api/donaciones/contadores`. No usar `probar-rate-limit.sh`: no sirve con la validación de tokens encendida.

#### Tu aporte

Hiciste el tope de pedidos en el gateway y la validación de tokens en Swarm.
El contador en Redis y el *fail-open* los agregó Tade dentro de tu cambio. Si preguntan, decilo así.

---

## Anush · bloque 4b · 4 min

**Tu parte en una oración:** contás las medidas de seguridad que sumamos además del tope de pedidos.

**Orden:** recibís de Miri. Le pasás a Nico.

**Tu diapositiva:** encabezados, escaneo con Trivy y revisión de seguridad.

### Lo que tenés que entender

- **Encabezado:** un dato extra que viaja con cada respuesta del servidor.
- **Encabezados de seguridad:** instrucciones para que el navegador se proteja. El gateway agrega siete: seis en todas las respuestas y uno más en las de la API.
- **Vulnerabilidad conocida:** una falla de seguridad ya publicada en una librería o en una imagen.
- **Trivy:** una herramienta que compara lo que usamos contra la lista de vulnerabilidades conocidas.
- El escaneo corre solo en GitHub, con cada cambio que subimos.
- Las fallas se ordenan por gravedad. La más grave es "crítica"; la siguiente, "alta".

### Qué decir, una frase por idea

1. **Arranque.** "El enunciado solo nombra el tope de pedidos. Como la entrega se llama 'seguridad', sumamos tres medidas más. Miri contó los tokens; yo cuento las otras."
2. **Encabezados.** "Primero, los encabezados de seguridad. El gateway agrega siete a las respuestas de la API. Son instrucciones para el navegador."
3. **Ejemplos.** "Por ejemplo, uno obliga a usar siempre conexión segura. Otro impide que otra página muestre la nuestra adentro."
4. **Escaneo.** "Segundo, el escaneo. Trivy revisa nuestras librerías y nuestras imágenes buscando fallas de seguridad conocidas. Corre solo con cada cambio."
5. **Resultado.** "Al 2 de diciembre no hay ninguna falla crítica. Quedan nueve de nivel alto, y siete ya tienen arreglo publicado."
6. **Revisión.** "Tercero, hicimos una revisión de seguridad del escaneo, del acceso a Keycloak y de la privacidad de un dato nuevo. No encontró nada que bloquee la entrega."
7. **Lo que se ve.** "En la captura están los encabezados de una respuesta real y el resultado del escaneo en GitHub."
8. **Pase.** "Con esto cerramos seguridad. Nico sigue con GraphQL."

**Cifras para decir:** 7 encabezados · 0 fallas críticas.

### Si te preguntan

- **¿Qué es un encabezado de seguridad?** "Es una instrucción que el servidor le manda al navegador con cada respuesta, para que se proteja."
- **¿Qué hace cada uno?** "Por ejemplo, HSTS obliga a usar conexión segura. X-Frame-Options impide meter nuestra página dentro de otra. X-Content-Type-Options evita que el navegador adivine el tipo de archivo."
- **¿Qué es Trivy?** "Una herramienta que busca fallas de seguridad conocidas en las librerías y en las imágenes que usamos."
- **¿Qué hacen con las fallas altas?** "Son nueve problemas distintos y siete tienen arreglo publicado. Las versiones se actualizan en un cambio aparte."
- **¿Me lo mostrás?** "Está en la captura de la diapositiva: los encabezados y el resultado del escaneo."
- **Si no sabés:** "Eso lo vio Miri, le paso." Para lo demás, Tade.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 300 palabras: cerca de 2,5 min hablando sin apuro. No tenés demo en vivo, así que te sobra tiempo: hablá despacio y señalá la captura. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: encabezados, escaneo con Trivy y revisión de seguridad.)*
>
> El enunciado solo nombra el tope de pedidos. Como la entrega se llama "seguridad", sumamos tres medidas más. Miri contó la validación de tokens. Yo cuento las otras: los encabezados, el escaneo y una revisión.
>
> Primero, los encabezados de seguridad. Un encabezado es un dato extra que viaja con cada respuesta del servidor. Los de seguridad son instrucciones para que el navegador se proteja. El gateway agrega siete a las respuestas de la API, y están en la diapositiva.
>
> Doy tres ejemplos. Uno obliga a usar siempre conexión segura. Otro impide que otra página muestre la nuestra adentro. Y otro evita que el navegador adivine el tipo de un archivo.
>
> Segundo, el escaneo. Usamos Trivy, una herramienta que revisa nuestras librerías y nuestras imágenes buscando fallas de seguridad conocidas. Corre sola en GitHub, con cada cambio que subimos. Los resultados quedan en la pestaña de seguridad del repositorio.
>
> Las fallas se ordenan por gravedad. Al 2 de diciembre no hay ninguna crítica, que es el nivel más grave. Quedan nueve de nivel alto, y siete de esas ya tienen arreglo publicado. Las versiones se actualizan en un cambio aparte.
>
> Una aclaración, por si miran GitHub: ahí aparecen 85 alertas de nivel alto. Son esos mismos nueve problemas, contados más de una vez.
>
> Tercero, hicimos una revisión de seguridad. Miró tres cosas: el resultado del escaneo, el acceso a Keycloak y la privacidad de un dato nuevo. No encontró nada que bloquee la entrega.
>
> Sobre Keycloak, lo que revisamos es su API de administración. A los usuarios comunes les responde con un rechazo, porque no tienen el permiso que pide. Solo lo tiene la cuenta de servicio. Está probado con 40 de 40 pruebas.
>
> *(Señalás la captura.)*
>
> En la captura están los encabezados de una respuesta real y el resultado del escaneo en GitHub.
>
> Con esto cerramos seguridad. Nico sigue con GraphQL.

#### Más preguntas y cifras de respaldo

- **¿Cuáles son los siete encabezados?** Están en la diapositiva: HSTS, CSP, X-Frame-Options, X-Content-Type-Options, Referrer-Policy, Permissions-Policy y Cache-Control. Los seis primeros van en todas las respuestas; Cache-Control se suma en las de la API.
- **¿Dónde se ven los resultados del escaneo?** "En la pestaña de seguridad del repositorio, en GitHub."
- **¿Por qué la API de administración de Keycloak responde 401?** "Porque los usuarios comunes no tienen el permiso que pide esa API. Solo lo tiene la cuenta de servicio. Está probado con 40 de 40 pruebas."
- **¿Por qué hay tantas alertas en el escaneo?** "Las 85 alertas altas son 9 problemas distintos."

#### Para estudiar

`docs/entrega-7/evidencia/s5-revision-seguridad.md`, el resumen y la sección 1.

#### Tu aporte

Los encabezados y el escaneo los escribió el workflow de agentes, con vos como dueña.
Revisaste el escaneo y el 401 de Keycloak, y aprobaste la decisión de la ruta `/donaciones-independientes`. Si preguntan, decilo así.

---

## Nico · bloque 5a · 5 min y la demo

**Tu parte en una oración:** contás por qué elegimos GraphQL y mostrás una consulta en vivo. Además manejás la demo toda la exposición.

**Orden:** recibís de Anush. Le pasás a Sofi.

**Tus diapositivas:** elegimos GraphQL de solo lectura en Donaciones en lugar de gRPC · cada consulta elige filtros y campos, dentro de límites fijos.

### Lo que tenés que entender

- **REST:** el servidor decide qué datos devuelve cada dirección.
- **GraphQL:** quien pide escribe una consulta con los campos exactos que quiere, y recibe solo eso.
- **gRPC:** una forma rápida de que los servicios se hablen entre sí, útil para datos en tiempo real. Era la otra opción.
- **Solo lectura:** por GraphQL se consulta. Las altas y los cambios siguen por REST.
- **Topes:** como el que consulta arma el pedido, una consulta mal hecha podría pedir demasiado. Por eso hay límites.
- **Esquema:** la lista de lo que se puede consultar y con qué campos.

### Qué decir, una frase por idea

1. **Arranque: el problema.** "El último requisito daba a elegir: gRPC entre servicios, o una interfaz GraphQL con filtros y selección de campos."
2. **La decisión.** "Elegimos GraphQL, de solo lectura, en el servicio de Donaciones."
3. **Lo descartado.** "gRPC nos servía para la posición del camión en tiempo real. Pero pasarlo por nuestro gateway tenía un costo extra, y era más riesgo para el plazo."
4. **Qué se consulta.** "Se pueden consultar donaciones, necesidades y entidades. No se expone ningún dato del donante. Las altas y los cambios siguen por REST."
5. **Demo.** "Esta consulta pide necesidades de tipo recurrente, de a cinco, y elige tres campos: la descripción, la cantidad y el nombre de la entidad. La respuesta trae solo eso."
6. **Topes.** "Como el que consulta arma el pedido, pusimos topes: 50 elementos por página y 5 segundos como máximo, entre otros."
7. **Pase.** "Sofi muestra una pantalla real que ya lo usa."

**Cifras para decir:** 50 elementos por página · 5 segundos.

### Si te preguntan

- **¿Qué es GraphQL y en qué se diferencia de REST?** "En REST, el servidor decide qué devuelve cada dirección. En GraphQL, el que pide elige los campos y recibe solo eso, en un solo pedido."
- **¿Por qué no gRPC?** "Servía para tiempo real, pero pasarlo por el gateway tenía un costo extra y era más riesgo para el plazo."
- **¿Cómo evitan que una consulta enorme tumbe el servicio?** "Con topes: profundidad 6, 100 campos, 5 consultas raíz y 5 segundos."
- **¿Por qué no se puede escribir por GraphQL?** "Las escrituras siguen por REST, que ya tiene sus validaciones. La entrega pide filtros y selección de campos."
- **¿Me cambiás la consulta?** "Sí." Sacás o agregás un campo y la corrés de nuevo.
- **Si no sabés:** "Eso lo vio Sofi, le paso." Para lo demás, Tade.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 230 palabras: cerca de 2 min hablando sin apuro, sin contar la demo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: elegimos GraphQL de solo lectura en Donaciones en lugar de gRPC.)*
>
> El último requisito daba a elegir entre dos opciones. Una era gRPC, para que los servicios se hablen entre sí en tiempo real. La otra era una interfaz GraphQL, con filtros y selección de campos.
>
> Elegimos GraphQL, de solo lectura, en el servicio de Donaciones.
>
> En GraphQL, el que pide escribe una consulta con los campos exactos que quiere, y recibe solo eso. En REST, en cambio, el servidor decide qué devuelve cada dirección.
>
> gRPC nos servía para la posición del camión en tiempo real. Pero pasarlo por nuestro gateway tenía un costo extra, y era más riesgo para el plazo.
>
> Por GraphQL se pueden consultar donaciones, necesidades y entidades. No se expone ningún dato del donante. Y es solo lectura: las altas y los cambios siguen por REST, como estaban.
>
> *(Diapositiva: cada consulta elige filtros y campos, dentro de límites fijos.)*
>
> Lo muestro en vivo.
>
> *(Abrís la consulta y la corrés.)*
>
> Esta consulta pide necesidades de tipo recurrente, de a cinco. Y elige tres campos: la descripción, la cantidad necesitada y el nombre de la entidad. La respuesta trae solo eso.
>
> Como el que consulta arma el pedido, una consulta mal hecha podría pedir demasiado. Por eso pusimos topes, que están en la tabla: 50 elementos por página, 5 segundos como máximo, y límites a la profundidad y a la cantidad de campos.
>
> La consulta pasa por el gateway, así que también cuenta en el tope de pedidos que mostró Miri.
>
> Sofi muestra una pantalla real que ya lo usa.

#### Más preguntas y cifras de respaldo

- **¿Cómo se controla quién ve las donaciones?** "Necesidades y entidades son públicas. Donaciones pide un rol, con la misma regla que el REST."
- **¿Qué es el problema N+1 y cómo lo evitan?** "Es pedir una lista y después hacer una consulta más por cada elemento. Lo evitamos cargando las relaciones por lotes."
- **¿La consulta pasa por el gateway?** "Sí, y cuenta en el tope de lecturas."
- **¿Por qué en Donaciones y no en Logística?** "El enunciado dejaba elegir. Elegimos Donaciones; Logística quedó abierta para más adelante."
- **¿Qué librería usaron?** "Spring for GraphQL."
- **Todos los topes:** 50 elementos por página · profundidad 6 · 100 campos · 5 consultas raíz · 5 segundos.

#### Para la demo

- Antes de entrar: levantás el stack y dejás abiertas las pestañas del cliente liviano, Grafana, Tempo, la terminal y la consulta GraphQL.
- Dejá también abiertos los dos diagramas, para ampliarlos si los piden.
- Si dos copias no quedan estables: una copia por servicio y el gateway con dos.

#### Tu aporte

Hiciste el GraphQL de Donaciones (esquema, consultas, topes, ruta y pruebas) y los diagramas UML.

---

## Sofi · bloque 5b · 4 min

**Tu parte en una oración:** mostrás una pantalla real del sistema que ya lee sus datos por GraphQL.

**Orden:** recibís de Nico. Le pasás a Tade, que cierra.

**Tu diapositiva:** la lista de entidades y necesidades pasó a leer por GraphQL.

### Lo que tenés que entender

- La pantalla es la lista pública de entidades y necesidades del cliente liviano.
- **Antes:** hacía dos pedidos REST y juntaba los datos en memoria.
- **Ahora:** hace un solo pedido GraphQL y trae solo los campos que muestra.
- **Adaptador:** la pieza del cliente que va a buscar los datos. Hay uno para REST y otro para GraphQL.
- Cuál se usa se elige con una línea de configuración. El armado de la pantalla es el mismo.
- Los datos llegan de a 50. Si hay más, se pide la parte que falta.

### Qué decir, una frase por idea

1. **Arranque.** "Nico mostró la interfaz. Yo muestro quién la usa."
2. **La pantalla.** "La pantalla pública de entidades y necesidades del cliente liviano ya lee sus datos por GraphQL."
3. **Antes y ahora.** "Antes hacía dos pedidos REST y juntaba los datos en memoria. Ahora hace un solo pedido y trae solo los campos que la pantalla muestra."
4. **Demo.** "Nico, ¿podés abrir la pantalla de entidades?" Cuando aparece: "Para el usuario se ve igual que antes. Lo que cambió es cómo llegan los datos."
5. **Volver atrás.** "El armado de la pantalla es el mismo para las dos formas. Volver a REST es cambiar una línea de configuración."
6. **Pase.** "Con esto recorrimos los cuatro requisitos. Cierra Tade."

**Cifras para decir:** un pedido en lugar de dos.

### Si te preguntan

- **¿Qué ganó la pantalla con GraphQL?** "Hace un pedido en lugar de dos, y trae solo los campos que muestra."
- **¿Qué pasa si hay más de 50 resultados?** "Vuelve a pedir solo la parte que falta, hasta un tope de pedidos."
- **¿Y si GraphQL devuelve un error?** "La pantalla muestra la página de falla de siempre."
- **¿Por qué solo esta pantalla?** "La elegimos con una configuración propia, para no tocar la portada ni el mapa."
- **¿Me la mostrás?** "Sí. Nico, ¿podés abrir la pantalla de entidades?"
- **Si no sabés:** "Eso lo vio Nico, le paso." Para lo demás, Tade.

### Para profundizar

#### Tu bloque, palabra por palabra

Unas 180 palabras: cerca de 1,5 min hablando sin apuro, sin contar la demo. Lo que está en cursiva son acciones: no se dice.

> *(Diapositiva: la lista de entidades y necesidades pasó a leer por GraphQL.)*
>
> Nico mostró la interfaz. Yo muestro quién la usa.
>
> La pantalla pública de entidades y necesidades del cliente liviano ya lee sus datos por GraphQL. Es la lista que ve cualquier visitante, sin iniciar sesión.
>
> Antes, esa pantalla hacía dos pedidos REST y juntaba los datos en memoria. Ahora hace un solo pedido GraphQL y trae solo los campos que la pantalla muestra.
>
> Nico, ¿podés abrir la pantalla de entidades?
>
> *(Nico abre la pantalla.)*
>
> Para el usuario se ve igual que antes. Lo que cambió es cómo llegan los datos.
>
> Los datos llegan de a 50, que es el tope de GraphQL. Si hay más, la pantalla vuelve a pedir solo la parte que falta.
>
> En el cliente hay dos adaptadores, que son las piezas que van a buscar los datos: uno para REST y otro para GraphQL. El armado de la pantalla es el mismo para los dos. Por eso volver a REST es cambiar una línea de configuración.
>
> Lo activamos solo en esta pantalla, para no tocar la portada ni el mapa. Y el adaptador tiene catorce pruebas automáticas.
>
> Con esto recorrimos los cuatro requisitos. Cierra Tade.

#### Más preguntas y cifras de respaldo

- **¿Por qué las subcategorías siguen por REST?** "Porque el esquema de GraphQL no las tiene."
- **¿Está probado?** "Sí. El adaptador tiene 14 pruebas automáticas."
- **¿Qué pide exactamente?** "Las entidades y las necesidades, de a 50, que es el tope."

#### Tu aporte

Hiciste que la pantalla de entidades y necesidades lea por GraphQL.
