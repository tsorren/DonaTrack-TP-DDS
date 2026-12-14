# Guion del video final

Generado desde guion.json con `grabar.cjs cronograma`; no se edita a mano. El video dura 26:08.

Cada uno lee su tramo en el apuntador: el video corre y la frase aparece a su tiempo. El minuto es desde que empieza tu tramo.

## Tade · El problema y la arquitectura (Apertura, 4:33)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Hola, soy Tade, del grupo cinco de Diseño de Sistemas. Les presentamos DonaTrack. |
| 0:07 | Una donación cualquiera: leche y cacao para un comedor | Pensemos en una donación cualquiera. Alguien junta leche y cacao en su edificio y quiere que llegue a un comedor del barrio. |
| 0:17 | En el camino intervienen muchas manos | En el camino intervienen varios: quien dona, la organización que recibe, quien arma la ruta y el camión que la lleva. |
| 0:28 | Sin seguimiento, se pierde, se duplica o llega tarde | Si nadie sabe en qué paso está la donación, se pierde, se duplica o llega tarde. Y quien donó no se entera de nada. |
| 0:41 | DonaTrack registra, asigna, planifica y avisa | DonaTrack ordena ese recorrido: registra cada donación, la asigna a una necesidad, planifica la entrega y avisa a cada uno cuando algo cambia. |
| 0:52 |  | El video tiene tres partes: primero el diseño, después una demo que sigue una donación de punta a punta, y al final el código. |
| 1:04 | Quién lo usa: cuatro tipos de usuario | Primero, quién lo usa. Un visitante sin cuenta ve las entregas y las necesidades. El donante dona y sigue sus entregas. La organización publica lo que le falta y confirma lo que recibe. Y la administración registra, aprueba y asigna. |
| 1:23 | Lo que más pesó: cuatro atributos de calidad | Lo que más pesó en el diseño: que si un servicio falla, ningún aviso se pierda ni se repita; que cada uno vea solo lo suyo; que el sistema siga si se cae una copia, y poder seguir cada pedido. Cada parte de lo que sigue trata uno de esos. |
| 1:47 | El stack: Java 21 y Spring Boot, en Docker | Está hecho en Java con Spring Boot. Los datos van en PostgreSQL y MongoDB, los mensajes por RabbitMQ, y las cuentas las maneja Keycloak. Todo corre en contenedores Docker. |
| 2:02 | Todo entra por el navegador al Cliente Liviano | Así está armado. Todo entra por el navegador al cliente liviano, una aplicación web que arma las pantallas en el servidor. |
| 2:13 | El API Gateway es la única puerta a los servicios | El cliente no habla con los servicios directamente. Todo pedido a un servicio pasa por el gateway, la única puerta hacia ellos. |
| 2:25 | Keycloak inicia la sesión y firma el token | Quién es cada uno lo resuelve Keycloak: inicia la sesión y firma un token con los roles de la cuenta. |
| 2:36 | Cuatro servicios, uno por parte del negocio | Detrás del gateway hay cuatro servicios, uno por parte del negocio. Donaciones registra y asigna, Logística planifica las entregas, Incentivos premia a quien dona con misiones, y Notificaciones avisa. |
| 2:51 | Entre servicios, comunicación asincrónica por RabbitMQ | Entre servicios la comunicación es asincrónica, por RabbitMQ: si uno está caído, el aviso lo espera en una cola. Solo el pedido del navegador es sincrónico. |
| 3:05 | Tres bases en PostgreSQL y Logística en MongoDB | Y cada servicio guarda sus datos en su propia base: Donaciones, Incentivos y Notificaciones en PostgreSQL, y Logística en MongoDB. |
| 3:16 | Antes: una sola base, un esquema por servicio | Al principio no era así. Teníamos una sola base con un esquema por servicio. Funcionaba, pero un permiso mal puesto alcanzaba para que un servicio leyera las tablas de otro. |
| 3:31 | Ahora: una base por servicio, en el mismo motor | Pasamos a una base por servicio en el mismo motor. PostgreSQL no cruza consultas entre bases, y cada base acepta solo a su dueño. |
| 3:43 | Un motor por servicio: más aislamiento, mucha más memoria | Descartamos un motor por servicio: aísla más, pero suma unos doscientos megas por motor a un sistema que ya era pesado. |
| 3:54 | El costo: un solo motor para todas las bases | El costo es que sigue habiendo un solo motor. Si se cae, se caen todas las bases. Para este alcance, lo aceptamos. |
| 4:04 | Una base por servicio, con su dueño | En el script que crea las bases se ve: una base por servicio con su dueño, más las de Keycloak y el cliente liviano. Logística tiene su base reservada, pero en el despliegue usa MongoDB. |
| 4:22 | Nadie más se puede conectar | Y al resto se le quita el permiso de conectarse. Nico sigue con cómo se avisan los servicios entre sí. |

## Nico · Mensajería: que nada se pierda ni se repita (Diseño, 3:06)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Nico. Les cuento cómo se comunican los servicios y qué problemas nos trajo. |
| 0:07 | Donaciones guarda el cambio y avisa a Logística | Cuando se aprueba una asignación, Donaciones guarda el cambio y después le avisa a Logística por RabbitMQ. |
| 0:16 | Si se cae entre guardar y avisar, el aviso se pierde | El problema está en el medio. Si el servicio se cae justo después de guardar, el aviso no sale nunca y la entrega no se planifica. |
| 0:30 | Bandeja de salida: el aviso se guarda en la misma transacción | Lo resolvimos con una bandeja de salida. El aviso se guarda en una tabla, en la misma transacción que el cambio: o quedan los dos, o ninguno. |
| 0:45 | El costo: consistencia eventual y algún aviso repetido | El costo es consistencia eventual: el aviso puede tardar unos segundos. Y si se publica y algo falla antes de marcarlo, sale dos veces. |
| 0:57 | Cada diez segundos, publica lo pendiente | Este es el proceso que vacía la bandeja: cada diez segundos toma lo pendiente y lo publica. |
| 1:07 | Un mismo aviso puede llegar dos veces | Eso nos lleva al segundo problema. RabbitMQ entrega cada mensaje por lo menos una vez, no exactamente una. |
| 1:18 | Dos mails iguales, o la misma donación contada dos veces | Si Notificaciones procesa dos veces el mismo aviso, quien donó recibe dos mails. Si lo hace Incentivos, cuenta dos veces la misma donación. |
| 1:29 | Cada aviso se anota antes de procesarlo | Cada mensaje lleva un identificador. En la misma transacción en que lo procesa, el que lo recibe lo anota en una tabla de eventos procesados. Si ya estaba, lo ignora; si el proceso falla, la anotación se deshace. |
| 1:48 | El costo: una escritura más por mensaje | El costo es una escritura más por cada mensaje y una tabla que crece. |
| 1:56 | Si la inserción no agrega filas, ya se había procesado | Es una sola consulta. Si la inserción no agrega ninguna fila, el aviso ya se había procesado y se descarta. |
| 2:06 | Transportistas que reciben pedidos de formas distintas | El tercer problema: queríamos poder sumar proveedores de transporte que reciben los pedidos de formas distintas. |
| 2:15 | Un selector de transportista elige y manda el pedido | Armamos un selector de transportista dentro de Donaciones. Elige el proveedor y le manda el pedido por RabbitMQ o por HTTP, según cuál sea. |
| 2:28 | Si no llega a ninguna cola, prueba con el siguiente | Por RabbitMQ, el envío espera el acuse. Si el mensaje no llega a ninguna cola, vuelve, y se prueba con el siguiente proveedor. |
| 2:40 | Si no hay respuesta a tiempo, reintenta con el mismo | Si la respuesta no llega a tiempo, no sabemos si llegó. Entonces reintenta con el mismo proveedor, y el que recibe descarta el repetido. |
| 2:52 | Lo dudoso queda fallido y se revisa a mano | Lo que pagamos: un pedido que sigue dudoso después de varios intentos queda como fallido y alguien lo revisa a mano. Miri sigue con la seguridad. |

## Miri · Seguridad y la puerta de entrada (Diseño, 2:15)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Miri. Me toca la seguridad y la puerta de entrada al sistema. |
| 0:06 | Donante, organización, administración y servicios | Hay cuatro tipos de cuenta que entran al sistema: donante, organización, administración y los propios servicios. Cada una puede hacer cosas distintas. |
| 0:17 | La identidad la maneja Keycloak | Para no programar el ingreso en cada servicio, la identidad la maneja Keycloak. El cliente liviano inicia la sesión con él. |
| 0:28 | Un token firmado con los roles viaja en cada pedido | Keycloak devuelve un token firmado con los roles, y cada pedido lleva ese token. |
| 0:36 | Lo valida el gateway y lo vuelve a validar cada servicio | El gateway lo valida primero y cada servicio lo vuelve a validar. Si alguien saltea el gateway, el servicio igual lo rechaza. |
| 0:48 | Lo que aceptamos: sin Keycloak, nadie inicia sesión | Lo que aceptamos: un poco de trabajo de más en cada pedido, y que sin Keycloak nadie pueda iniciar sesión. |
| 0:58 | Publicado: sin token 401, administración 200, sin el rol 403 | Lo probamos con un script sobre el despliegue publicado, con la validación encendida. Sin token, cuatrocientos uno. Con administración, doscientos. Con un token válido sin el rol, cuatrocientos tres. |
| 1:14 | El gateway limita los pedidos por minuto | El gateway también limita cuántos pedidos puede hacer cada cuenta por minuto. Así un error o un abuso no tira todo el sistema. |
| 1:26 | Con dos réplicas, cada una cuenta aparte: el límite se duplica | El problema apareció con las réplicas. Con dos copias del gateway, si cada una cuenta en su memoria, el límite real es el doble. |
| 1:39 | El contador vive en Redis, compartido | Por eso el contador vive en Redis, compartido por todas las copias. Hay un solo cupo, entre por donde entre el pedido. |
| 1:51 | A cambio: si Redis no responde, los pedidos pasan sin contar | A cambio, dependemos de Redis. Si no responde, el gateway deja pasar los pedidos sin contarlos: preferimos eso a cortar el sitio. |
| 2:02 | 300 lecturas y 60 escrituras por minuto por usuario | Son trescientas lecturas y sesenta escrituras por minuto por usuario, y un cupo más chico por dirección. Ber cuenta cómo lo desplegamos. |

## Ber · Despliegue, réplicas y fallas (Diseño, 3:02)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Ber. Les cuento cómo lo desplegamos y qué pasa cuando algo se cae. |
| 0:07 | Más disponibilidad: varias copias de cada servicio | Queríamos más disponibilidad: varias copias de cada servicio, para que si una se cae otra siga atendiendo. La pregunta era con qué herramienta. |
| 0:18 | Kubernetes: lo más completo, unos seis días de trabajo | Kubernetes era lo más completo, pero armarlo nos llevaba unos seis días de trabajo que el plan no tenía. |
| 0:28 | Docker Swarm en una máquina, con los archivos de siempre | Elegimos Docker Swarm en una sola máquina. Usa los mismos archivos de Compose que ya teníamos y reemplaza solo lo que se cae. |
| 0:41 | Servicios, gateway y cliente, con dos réplicas | Los cuatro servicios, el gateway y el cliente liviano corren con dos réplicas. Las bases, RabbitMQ y Keycloak, con una. |
| 0:51 | El costo: una sola máquina | El costo es que es una sola máquina: si se cae la máquina, se cae todo. |
| 1:00 | Réplicas de Incentivos, matadas y congeladas a propósito | Lo probamos matando y congelando a propósito réplicas de Incentivos, con un script de caos. |
| 1:08 | Matada: volvió en 27 s, sin pedidos fallidos | Una réplica muerta volvió en veintisiete segundos, sin pedidos fallidos. |
| 1:15 | Congelada: salió a los 28 s; fallaron 5 de 35 pedidos | Una congelada fue peor: Swarm la sacó a los veintiocho segundos, y en ese rato fallaron cinco pedidos de treinta y cinco. |
| 1:27 | Con dos réplicas, cada tarea programada corría dos veces | Las réplicas trajeron un problema nuevo. Hay tareas programadas, como la planificación de entregas de las dos de la mañana. Con dos copias, corrían dos veces. |
| 1:41 | Un candado compartido en MongoDB: una sola la corre | Usamos un candado compartido en MongoDB, con ShedLock. La primera réplica que lo toma hace la tarea; la otra la saltea. |
| 1:52 | Nos cuesta una colección y elegir cuánto dura el candado | Nos cuesta una colección más y decidir cuánto dura cada candado, por si se cae la réplica que lo tiene. |
| 2:02 | Una anotación con un nombre único por tarea | En el código es una anotación arriba de cada tarea, con un nombre único. |
| 2:10 | Con dos réplicas, los topes suman casi 12 GB | Por último, el sistema es pesado. Con dos réplicas, los topes de memoria suman casi doce gigas. |
| 2:20 | Publicado en Azure: 16 GB, con https y volúmenes | Lo publicamos en una máquina virtual de Azure de dieciséis gigas, con el plan para estudiantes. Adelante, Caddy pone el https, y las bases guardan sus datos en volúmenes. |
| 2:35 | Lo que resignamos: RabbitMQ sin volumen | Lo que resignamos: RabbitMQ no tiene volumen. La bandeja de salida cubre la caída de un servicio, no la de RabbitMQ: si se reinicia, lo que esperaba en una cola se pierde. |
| 2:51 |  | Ahora vamos a la demo, que arranca Sofi. Vamos a seguir una donación desde que un comedor la pide hasta que la recibe. |

## Sofi · La organización pide, la donante se suma (Demo, 2:14)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Sofi. Arranco con la organización que pide y la donante que se suma. |
| 0:07 | La portada pública, sin iniciar sesión | Esta es la portada pública. Cualquiera, sin iniciar sesión, ve qué organizaciones hay y qué necesitan. |
| 0:17 | El Comedor Los Pibes publica una necesidad | Entramos como el Comedor Los Pibes, de Barracas. En Necesidades, publica una nueva. |
| 0:28 | Cuarenta unidades de no perecederos, una sola vez | Pide cuarenta unidades de no perecederos, una sola vez, para dentro de tres semanas. |
| 0:41 | El motivo: la merienda de los chicos | Y cuenta para qué: leche y cacao para la merienda de los chicos. |
| 0:53 | Publicamos tu necesidad | Al publicarla, la necesidad queda a la vista de todos. |
| 1:03 | La necesidad ya se ve en la página pública | Desde la página pública de organizaciones, cualquiera ya ve el pedido del comedor. |
| 1:14 | Una persona nueva se suma desde Quiero donar | Del otro lado están quienes donan. Una persona nueva, Valeria, se suma desde Quiero donar. |
| 1:25 | El registro lo hace Keycloak | El registro lo hace Keycloak: correo, nombre, apellido y una clave. |
| 1:39 | Elige Persona donante y completa su perfil | Después elige qué es, en este caso persona donante, y completa su perfil con sus datos de contacto. |
| 2:00 | Toda cuenta nueva nace como donante | Y listo, ya es donante: toda cuenta nueva nace con ese rol. Cómo llega una donación a quien la necesita lo cuenta Belén. |

## Belén · La asignación (Demo, 2:06)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Belén. Me toca la asignación: cómo una donación encuentra a quién la necesita. |
| 0:07 | La administración registra lo que se recibe | Las donaciones las registra la administración cuando las recibe. Entramos en Donaciones. |
| 0:17 | Primero, quién dona: Lucía Fernández | Primero, quién dona. Usamos a Lucía Fernández, que ya tenía cuenta, y la buscamos por apellido. |
| 0:32 | Qué se dona, cuánto y cuándo vence | Después, qué dona: doce cajas de leche larga vida, con su fecha de vencimiento. |
| 0:51 | Registraste la donación | La donación queda registrada y disponible para asignar. |
| 0:59 | La administración ve lo que espera una decisión | Volvemos al inicio de la administración, donde se ve lo que está esperando una decisión. |
| 1:10 | Cruza donaciones disponibles con necesidades publicadas | La asignación cruza las donaciones disponibles con las necesidades publicadas, y propone a quién va cada una. |
| 1:19 | Correr la asignación | Corremos la asignación. |
| 1:27 | No decide sola: deja propuestas para revisar | El sistema no decide solo. Deja propuestas, y una persona las revisa antes de aprobarlas. |
| 1:38 | Aprobaste la propuesta | Aprobamos la propuesta. |
| 1:47 | El pedido de entrega queda en la bandeja de salida | Al aprobarla, Donaciones guarda la asignación y deja el pedido de entrega en la bandeja de salida que contó Nico. Unos segundos después, Logística lo recibe. |
| 2:00 | Sigue Logística | De ahí en adelante sigue Martín, con el camión. |

## Martín · El camión, la ruta y la recepción (Demo, 2:20)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Martín. Les muestro la parte de Logística: el camión, la ruta y la recepción. |
| 0:07 | Los camiones, con su capacidad y su volumen | Logística necesita camiones. La administración los carga con su capacidad y su volumen. |
| 0:18 | 1500 kilos y 12 metros cúbicos | Agregamos uno: patente, mil quinientos kilos y doce metros cúbicos. |
| 0:31 | Agregaste el camión | Queda disponible para planificar. |
| 0:38 | A las dos de la mañana, Logística arma las rutas | Todas las noches, a las dos, Logística arma las rutas con los camiones disponibles y las entregas pendientes. |
| 0:47 | Lucía sigue otra donación suya, ya en camino | Para no esperar a la noche, seguimos otra donación de Lucía que ya está en camino. Entra al detalle y ve dónde está el camión. |
| 1:05 | El estado de la entrega y el camión en el mapa | Ahí se ve el estado de la entrega y la posición del camión en el mapa. |
| 1:16 | El comedor confirma lo que recibió | Cuando el camión llega, el comedor confirma la recepción. |
| 1:26 | La foto de lo recibido y el número de remito | Sube una foto de lo que recibió y el número de remito. |
| 1:39 | Recepción confirmada | Y la entrega queda confirmada. |
| 1:46 | Una escuela, cuando la entrega no pudo seguir | No todas las entregas salen bien. Otra organización de la demo, una escuela, tiene una entrega que no pudo seguir. |
| 2:00 | Qué sigue: sin fecha de nueva salida, y le avisan | Ve qué pasó y qué sigue: todavía no hay fecha de nueva salida, y le avisan cuando la haya. |
| 2:14 | Sigue lo que pasa después de la entrega | Lo que pasa después de una entrega lo cuenta Anush. |

## Anush · Avisos y misiones (Demo, 2:07)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Anush. Me toca lo que pasa después de la entrega: los avisos y las misiones. |
| 0:08 | Las entregas confirmadas, a la vista de todos | La entrega confirmada aparece en la página pública de entregas. Es la prueba de que la ayuda llegó. |
| 0:21 | Lucía tiene una novedad en la campanita | Lucía tiene una novedad en la campanita. |
| 0:29 | Notificaciones guarda cada aviso una sola vez | Notificaciones recibió el aviso por RabbitMQ y lo guardó una sola vez, aunque le haya llegado repetido. |
| 0:38 | Su donación figura como Entrega confirmada | En sus donaciones, la de hoy ya figura como entregada. |
| 0:49 | En Misiones, cada entrega confirmada suma a su avance | Y en Misiones, Incentivos suma cada entrega confirmada a su avance. |
| 1:00 | Las misiones dan insignias | Las misiones dan insignias. La idea es que quien dona una vez vuelva a donar. |
| 1:09 | Cualquiera puede escribir sin cuenta | Los avisos también van para el otro lado. Cualquiera, sin cuenta, puede escribir por el formulario de contacto. |
| 1:22 | Una consulta sobre una entrega | Por ejemplo, para preguntar si la entrega de ayer al comedor llegó completa. |
| 1:38 | Recibimos tu mensaje, con su número | El mensaje queda registrado con un número para seguirlo. |
| 1:47 | La administración lo ve en sus Novedades | Y la administración lo ve en sus novedades, con el tema y el número del mensaje. |
| 2:00 |  | Con esto cerramos la demo. Aylén les muestra cómo está hecho por dentro. |

## Aylén · El dominio, el código y las pruebas (Código, 4:04)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Aylén. Les muestro el dominio, el código y cómo lo probamos. |
| 0:06 | El dominio: una donación con sus ítems | Empiezo por el dominio. En Donaciones, una donación tiene sus ítems, y cada ítem es un bien con su cantidad, su estado y su vencimiento. |
| 0:20 | Su estado avanza en orden y queda en un historial | Su estado avanza en un orden fijo: cargada, normalizada y segmentada. Cada cambio queda guardado en un historial. |
| 0:30 | Cada paso publica un evento | Y cada paso publica un evento, que es lo que escuchan los otros servicios. |
| 0:37 | Cada paso controla desde qué estado se llega | En el código, cada paso controla desde qué estado se puede llegar. Si no corresponde, la operación se rechaza. |
| 0:48 | Avanzar anota el cambio en el historial | Y avanzar de estado anota el cambio en el historial antes de actualizarlo. |
| 0:56 | En la base: donación, ítems e historial | En la base de datos queda así: la donación, sus ítems y el historial de estados, cada uno en su tabla. |
| 1:07 | Incentivos: misiones con objetivo e insignia | Incentivos es lo que fideliza a quien dona. Cada misión tiene un objetivo, por ejemplo donar varios meses seguidos, y al cumplirla da una insignia. |
| 1:20 | Cuatro tipos de misión, el mismo recorrido | Hay cuatro tipos de misión. Todas se evalúan igual; lo único que cambia es cómo calculan el progreso. |
| 1:30 | Método plantilla: evaluar está escrito una vez | Es un método plantilla. Evaluar el progreso está escrito una sola vez en la clase madre: si se llega al objetivo, se completa la misión y se entrega la insignia. |
| 1:45 | Cada tipo solo implementa el cálculo | Cada tipo de misión implementa solo este método. Sumar una misión nueva es sumar una clase. |
| 1:54 | Controladores, servicios y puertos hacia afuera | Cada servicio sigue la misma forma: controladores que solo reciben y responden, servicios con la lógica y puertos hacia afuera. |
| 2:05 | Las pantallas piden datos a un puerto | Un ejemplo en el cliente liviano. Las pantallas piden los datos a un puerto, que tiene dos implementaciones. |
| 2:15 | Una de ejemplo y otra REST: una propiedad elige | Una devuelve datos de ejemplo y la otra llama a la API real. Una propiedad elige cuál se carga, así hicimos las pantallas antes que las APIs. |
| 2:29 | Seguir un pedido entre servicios era difícil | Con tantos servicios, seguir un pedido era difícil. Un error en Notificaciones podía venir de un clic en el cliente. |
| 2:39 | Cada pedido lleva un identificador de traza | Por eso cada pedido lleva un identificador de traza. Lo crea el cliente liviano, lo propaga el gateway y viaja también en los mensajes. |
| 2:52 | En Grafana: los registros del gateway y de Donaciones | En Grafana se busca ese identificador y aparecen los registros del gateway y de Donaciones. |
| 3:00 | A medias: en varios consumidores la traza se corta | Quedó a medias: en varios consumidores de mensajes, entre ellos Incentivos, la traza todavía se corta. |
| 3:09 | El gateway copia la traza al pedido del servicio | Acá el gateway copia el identificador en el pedido que le manda al servicio. |
| 3:17 | Unitarias, y Testcontainers contra bases y colas reales | Las pruebas van en capas. Unitarias para la lógica, y con Testcontainers probamos contra un PostgreSQL y un RabbitMQ de verdad. |
| 3:29 | Contrato: la API contra su especificación OpenAPI | Las pruebas de contrato comparan la API de cada servicio con su especificación. Si alguien cambia un campo, la prueba falla. |
| 3:40 | Punta a punta: todo levantado con Docker | Y una prueba de punta a punta levanta todo con Docker y recorre los flujos principales. |
| 3:50 | 21 casos documentados: 15 sobre el sitio y 6 automáticos | Además documentamos veintiún casos de prueba: quince se recorren sobre el sitio y seis corren solos. Lo que vieron en la demo sale de esos casos. Cierra Tade. |

## Tade · Cierre (Cierre, 0:19)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Eso es DonaTrack. Partimos de algo simple: que una donación llegue y que todos sepan dónde está. |
| 0:09 |  | En el camino tomamos decisiones con costos, y se los contamos tal cual. Gracias por escucharnos. |
