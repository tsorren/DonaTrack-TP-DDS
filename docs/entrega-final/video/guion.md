# Guion del video final

Generado desde guion.json con `grabar.cjs cronograma`; no se edita a mano. El video dura 31:48.

Cada uno lee su tramo en el apuntador: el video corre y la frase aparece a su tiempo. El minuto es desde que empieza tu tramo.

## Tade · El problema, los requerimientos y la arquitectura (Apertura, 3:19)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | Somos el grupo cinco de Diseño de Sistemas, y este es DonaTrack | Somos el grupo cinco de Diseño de Sistemas, y este es DonaTrack. Es una plataforma para que las donaciones lleguen a quien las necesita y se puedan seguir hasta su entrega. |
| 0:13 | En el video, cada uno cuenta la parte del sistema en la… | En el video, cada uno cuenta la parte del sistema en la que trabajó, siguiendo el camino de una donación. |
| 0:21 | Pensemos en una donación cualquiera | Pensemos en una donación cualquiera: alguien junta leche y cacao en su edificio y quiere que llegue a un comedor del barrio. |
| 0:30 | En el camino intervienen varios, entre quien dona, la organización que recibe,… | En el camino intervienen varios, entre quien dona, la organización que recibe, quien arma la ruta y el camión que la lleva. |
| 0:40 | Si nadie sabe en qué paso está, la donación se pierde, se… | Si nadie sabe en qué paso está, la donación se pierde, se duplica o llega tarde, y quien donó no se entera de nada. |
| 0:50 | DonaTrack ordena ese recorrido | DonaTrack ordena ese recorrido: registra cada donación, la asigna a una necesidad, planifica la entrega y avisa a cada uno cuando algo cambia. |
| 1:00 | Lo usan cuatro tipos de persona | Lo usan cuatro tipos de persona. Un visitante sin cuenta ve las entregas y las necesidades, y el donante dona y sigue sus entregas. La organización publica lo que le falta y confirma lo que recibe, y la administración registra, aprueba y asigna. |
| 1:18 | Entre los atributos de calidad, el que más pesó fue la confiabilidad,… | Entre los atributos de calidad, el que más pesó fue la confiabilidad, para que ningún aviso se pierda ni se repita. Después, la seguridad, para que cada uno vea solo lo suyo. También la disponibilidad, para seguir andando si se cae una copia, y la observabilidad, para seguir cada pedido. |
| 1:38 | Está hecho en Java con Spring Boot, con los datos en PostgreSQL… | Está hecho en Java con Spring Boot, con los datos en PostgreSQL y MongoDB y los mensajes por RabbitMQ. Las cuentas las maneja Keycloak, y todo corre en contenedores Docker, del desarrollo a la nube. |
| 1:52 | Los casos de uso los separamos en dos diagramas | Los casos de uso los separamos en dos diagramas. En este están el visitante y el donante, y sin cuenta ya se pueden ver las entregas con su mapa, recorrer las organizaciones y registrarse. |
| 2:06 | Con cuenta, el donante consulta sus donaciones, sigue sus entregas, lee sus… | Con cuenta, el donante consulta sus donaciones, sigue sus entregas, lee sus avisos y mira sus misiones e insignias. |
| 2:14 | En el segundo están la organización y la administración | En el segundo están la organización y la administración. La organización publica sus necesidades, sigue las entregas que va a recibir y confirma la recepción con fotos. |
| 2:25 | La administración registra las donaciones, importa donantes desde un archivo, aprue… | La administración registra las donaciones, importa donantes desde un archivo, aprueba las propuestas de asignación y las organizaciones nuevas, y administra los camiones. |
| 2:34 | La arquitectura es de microservicios, y todo entra por el navegador al… | La arquitectura es de microservicios, y todo entra por el navegador al cliente liviano, una aplicación web que arma las pantallas en el servidor. |
| 2:45 | El cliente nunca habla directo con los servicios | El cliente nunca habla directo con los servicios: todo pedido pasa por el API Gateway, que es la única puerta hacia ellos. |
| 2:56 | Quién es cada uno lo resuelve Keycloak, que inicia la sesión y… | Quién es cada uno lo resuelve Keycloak, que inicia la sesión y firma un token con los roles de la cuenta. |
| 3:06 | Detrás del gateway hay cuatro servicios, uno por parte del negocio | Detrás del gateway hay cuatro servicios, uno por parte del negocio. Donaciones registra y asigna, Logística planifica las entregas, Incentivos premia a quien dona con misiones, y Notificaciones avisa. |

## Ber · Comunicación, datos y la puerta de entrada (Arquitectura, 3:27)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | Entre los servicios la comunicación es asincrónica, por RabbitMQ, así que si… | Entre los servicios la comunicación es asincrónica, por RabbitMQ, así que si uno está caído, el aviso lo espera en una cola. Lo único sincrónico es el pedido que llega del navegador. |
| 0:14 | Y cada servicio guarda sus datos en su propia base | Y cada servicio guarda sus datos en su propia base: Donaciones, Incentivos y Notificaciones en PostgreSQL, y Logística en MongoDB. |
| 0:23 | Lo que viaja por RabbitMQ son eventos | Lo que viaja por RabbitMQ son eventos. Cada paso de una donación sale como un evento, cuando se asigna, cuando sale y cuando llega. |
| 0:33 | Notificaciones los escucha para escribirle al donante, e Incentivos para contar las… | Notificaciones los escucha para escribirle al donante, e Incentivos para contar las donaciones de sus misiones. |
| 0:40 | Cada evento lleva su versión en el nombre, como donación punto asignada… | Cada evento lleva su versión en el nombre, como donación punto asignada punto v1. Así lo podemos cambiar sin romper a quien ya lo escucha, y con eso cuidamos la mantenibilidad. |
| 0:52 | Con las bases no empezamos así | Con las bases no empezamos así. Al principio había una sola base con un esquema por servicio. Pero un permiso mal puesto alcanzaba para que un servicio leyera las tablas de otro. |
| 1:06 | Entonces pasamos a una base por servicio, en el mismo motor de… | Entonces pasamos a una base por servicio, en el mismo motor de PostgreSQL, y cada base acepta solo a su dueño. Con esto cuidamos la seguridad. |
| 1:17 | También pensamos en un motor por servicio, que aísla todavía más, pero… | También pensamos en un motor por servicio, que aísla todavía más, pero suma unos doscientos megas por motor a un sistema que ya era pesado. |
| 1:28 | Aceptamos que siga habiendo un solo motor | Aceptamos que siga habiendo un solo motor: si se cae, se caen todas las bases. |
| 1:35 | En el script que crea las bases se ve la decisión | En el script que crea las bases se ve la decisión: una base por servicio con su dueño, más las de Keycloak y el cliente liviano. |
| 1:47 | Y al resto de los usuarios se le quita el permiso de… | Y al resto de los usuarios se le quita el permiso de conectarse. |
| 1:53 | En la entrada también decidimos limitar los pedidos | En la entrada también decidimos limitar los pedidos. El API Gateway controla cuántos puede hacer cada cuenta por minuto, así un error o un abuso no tira todo el sistema. |
| 2:06 | El problema apareció con las réplicas, porque con dos copias del gateway,… | El problema apareció con las réplicas, porque con dos copias del gateway, si cada una cuenta en su memoria, el límite real es el doble. |
| 2:18 | Por eso el contador vive en Redis, compartido por todas las copias,… | Por eso el contador vive en Redis, compartido por todas las copias, y hay un solo cupo, entre por donde entre el pedido. |
| 2:29 | Aceptamos depender de Redis | Aceptamos depender de Redis. Si no responde, el gateway deja pasar los pedidos sin contarlos, porque preferimos eso antes que cortar el sitio: priorizamos la disponibilidad. |
| 2:40 | Quedó en trescientas lecturas y sesenta escrituras por minuto por usuario, más… | Quedó en trescientas lecturas y sesenta escrituras por minuto por usuario, más un cupo más chico por dirección. |
| 2:50 | Con tantos servicios, seguir un pedido se volvió difícil, porque un error… | Con tantos servicios, seguir un pedido se volvió difícil, porque un error en Notificaciones podía venir de un clic en el cliente. |
| 2:59 | Para la trazabilidad, cada pedido lleva un identificador de traza | Para la trazabilidad, cada pedido lleva un identificador de traza. Lo crea el cliente liviano, lo propaga el gateway y viaja también en los mensajes. |
| 3:10 | Después, en Grafana, buscamos ese identificador y aparecen juntos los registros del… | Después, en Grafana, buscamos ese identificador y aparecen juntos los registros del gateway y de Donaciones. |
| 3:18 | En el código del gateway se ve cómo copia ese identificador en… | En el código del gateway se ve cómo copia ese identificador en el pedido que le manda al servicio. |

## Nico · El servicio de Donaciones por dentro (Donaciones, 3:24)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | El servicio de Donaciones es el más grande, así que lo dividimos… | El servicio de Donaciones es el más grande, así que lo dividimos en paquetes por tema: donantes, donaciones, necesidades, propuestas, algoritmos de asignación, categorías y beneficiarios. |
| 0:11 | Cada paquete agrupa sus clases, y así el modelo se puede leer… | Cada paquete agrupa sus clases, y así el modelo se puede leer de a una parte. Ahora vamos al centro del modelo, que es la donación. |
| 0:21 | La donación la modelamos como un agregado | La donación la modelamos como un agregado: tiene sus ítems, y cada ítem es un bien con su cantidad, su estado y su vencimiento. |
| 0:32 | Su estado avanza en un orden fijo, de cargada a normalizada y… | Su estado avanza en un orden fijo, de cargada a normalizada y a segmentada, y cada cambio queda guardado en un historial. |
| 0:42 | Además, cada paso registra un evento de dominio, que es lo que… | Además, cada paso registra un evento de dominio, que es lo que después escuchan los otros servicios. |
| 0:50 | En el código, la propia donación protege sus estados | En el código, la propia donación protege sus estados. Por ejemplo, marcarNormalizada solo funciona si la donación está cargada, y si no, tira una excepción. |
| 1:01 | Y todos los cambios pasan por avanzarEstado, que deja el registro en… | Y todos los cambios pasan por avanzarEstado, que deja el registro en el historial antes de cambiar el estado. |
| 1:10 | En la base, la donación, sus ítems y el historial de estados… | En la base, la donación, sus ítems y el historial de estados van cada uno en su tabla. Se unen por el identificador de la donación. |
| 1:22 | Algo que decidimos fue partir cada donación, porque puede traer cosas para… | Algo que decidimos fue partir cada donación, porque puede traer cosas para distintas necesidades. Entonces, al asignarla, la dividimos en donaciones independientes, cada una para una sola necesidad. |
| 1:34 | Y como varias personas pueden tocar una donación independiente al mismo tiempo,… | Y como varias personas pueden tocar una donación independiente al mismo tiempo, esa tabla lleva un campo de versión, para que dos cambios no se pisen. |
| 1:44 | Para elegir a dónde va cada donación usamos un método plantilla | Para elegir a dónde va cada donación usamos un método plantilla. La clase base recorre las necesidades y arma las propuestas, y cada algoritmo decide el orden y qué donaciones le sirven. |
| 1:57 | Prioridad a subatendidos pone primero a las organizaciones que menos recibieron en… | Prioridad a subatendidos pone primero a las organizaciones que menos recibieron en el último trimestre. Compatibilidad semántica, en cambio, prefiere las donaciones cuya descripción comparte más palabras con lo pedido. |
| 2:10 | Un planificador los corre solo, según un horario, y una persona aprueba… | Un planificador los corre solo, según un horario, y una persona aprueba o rechaza cada propuesta. Sumar un criterio nuevo es sumar una subclase, y con eso cuidamos la extensibilidad. |
| 2:22 | En el código, prioridad a subatendidos redefine un solo paso, ordenarNecesidades, q… | En el código, prioridad a subatendidos redefine un solo paso, ordenarNecesidades, que ordena por cuántas donaciones recibió cada organización, de menor a mayor. Todo lo demás lo hace la clase base. |
| 2:34 | Cuando se aprueba una asignación, Donaciones guarda el cambio y después le… | Cuando se aprueba una asignación, Donaciones guarda el cambio y después le avisa a Logística por RabbitMQ. |
| 2:42 | Pero si se cae justo entre las dos cosas, el aviso nunca… | Pero si se cae justo entre las dos cosas, el aviso nunca sale, y entonces esa entrega no se planifica nunca. |
| 2:52 | Para eso usamos el patrón outbox | Para eso usamos el patrón outbox: el aviso se guarda en una tabla, en la misma transacción que el cambio. Así se guardan los dos o ninguno. |
| 3:04 | Con esto cuidamos la confiabilidad | Con esto cuidamos la confiabilidad. Aceptamos que el aviso llegue unos segundos tarde, o que salga dos veces si algo falla justo después de publicarlo. |
| 3:15 | El proceso que vacía esa tabla corre cada diez segundos | El proceso que vacía esa tabla corre cada diez segundos: toma lo pendiente y lo publica. |

## Belén · Necesidades y carga de donantes (Necesidades, 1:52)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | El Comedor Los Pibes publica una necesidad | Ahora entramos como el Comedor Los Pibes, una organización de Barracas. Desde su inicio vamos a Necesidades y elegimos publicar una nueva. |
| 0:11 | Cuarenta unidades de no perecederos, una sola vez | Primero decimos qué hace falta, no perecederos, cuarenta kilos. Después, cuándo: una sola vez, con fecha límite dentro de tres semanas. |
| 0:22 | El motivo: la merienda de los chicos | Y contamos para qué la necesita, leche y cacao para la merienda de los chicos. Al costado se ve cómo la van a leer los donantes. |
| 0:36 | Publicamos tu necesidad | Publicamos, y el sitio confirma que ya la ven los donantes y el catálogo público, sin los datos de contacto del comedor. |
| 0:46 | Por eso una necesidad puede ser de dos tipos | Por eso una necesidad puede ser de dos tipos. La extraordinaria, como esta, tiene una fecha límite, y la recurrente se repite cada cierto tiempo, por ejemplo cada quince días. |
| 0:59 | Las dos piden una subcategoría y una cantidad, que es lo que… | Las dos piden una subcategoría y una cantidad, que es lo que mira después la asignación para proponer. |
| 1:06 | La necesidad ya se ve en la página pública | Lo comprobamos desde la página pública de organizaciones: abrimos el Comedor Los Pibes, y el pedido de leche y cacao ya aparece entre sus necesidades. |
| 1:19 | Cuando hay muchos donantes para dar de alta, la administración los carga… | Cuando hay muchos donantes para dar de alta, la administración los carga juntos con un archivo CSV. |
| 1:27 | El archivo se guarda en el almacenamiento con una clave propia, nunca… | El archivo se guarda en el almacenamiento con una clave propia, nunca con el nombre con que llegó, y después se lee fila por fila. |
| 1:37 | Una fila con error no frena la carga | Una fila con error no frena la carga: queda listada con su motivo para corregirla. Aceptamos que, si la base falla después de guardar el archivo, quede un archivo suelto, porque entre los dos no hay transacción. |

## Sofi · El sitio, la donante y la asignación (El sitio, 3:50)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | El sitio es un cliente liviano | El sitio es un cliente liviano: las páginas se arman en el servidor con Thymeleaf. Después htmx cambia solo la parte que hace falta, sin una aplicación aparte en el navegador. |
| 0:12 | Antes de programar dibujamos los bocetos de cada pantalla | Antes de programar dibujamos los bocetos de cada pantalla. Después armamos un sistema visual cerrado, donde los colores, las letras y los espacios salen de un solo archivo. La regla es que ninguna pantalla escriba un color a mano. |
| 0:28 | Así todas las pantallas se ven iguales, aunque las hicimos entre varios,… | Así todas las pantallas se ven iguales, aunque las hicimos entre varios, y con eso cuidamos la usabilidad. |
| 0:36 | Además hay una página de estilos con todos los componentes, y cada… | Además hay una página de estilos con todos los componentes, y cada pantalla nueva se arma con esos. |
| 0:43 | La portada pública, sin iniciar sesión | Esta es la portada pública. Sin iniciar sesión se entiende cómo funciona: llevás tu donación al depósito, el equipo la registra y ves a qué organización va. |
| 0:55 | Una persona nueva se suma desde Quiero donar | Del otro lado están los que donan. Valeria, una persona nueva, entra a la portada y se suma desde el botón Quiero donar. |
| 1:07 | El registro lo hace Keycloak | El registro lo hace Keycloak y no nuestra aplicación. Valeria pone su correo, una clave, su nombre y su apellido, y la clave nunca pasa por nuestros servicios. |
| 1:22 | Elige Persona donante y completa su perfil | Después elige cómo va a participar: como persona donante, como empresa u ONG que dona, o como organización que recibe. Elige persona donante y completa su perfil, con la aceptación de los términos y la política de privacidad. |
| 1:42 | Toda cuenta nueva nace como donante | Y ya es donante, porque toda cuenta nueva nace con ese rol. Su inicio todavía está vacío, porque no donó nada. Cuando le registremos una donación, va a aparecer ahí. |
| 1:56 | La administración registra lo que se recibe | Ahora entramos como administración, que es quien registra las donaciones cuando llegan al depósito, y vamos a Donaciones, donde está todo lo recibido. |
| 2:08 | Primero, quién dona: Lucía Fernández | Primero buscamos quién dona: Lucía Fernández, una donante que ya tenía cuenta. Así la donación queda a su nombre y la puede seguir desde su inicio. |
| 2:22 | Qué se dona, cuánto y cuándo vence | Después cargamos qué dona, doce cajas de leche larga vida. Como es un alimento, le ponemos la fecha de vencimiento y el depósito donde queda, que es lo que usa la asignación. |
| 2:41 | Registraste la donación | Guardamos, y la donación queda en el Depósito Central, lista para asignar. |
| 2:48 | La administración ve lo que espera una decisión | Volvemos al inicio de la administración, donde se ve todo lo que espera la decisión de una persona. |
| 2:57 | Cruza donaciones disponibles con necesidades publicadas | La asignación cruza las donaciones disponibles con las necesidades publicadas, y propone a qué organización va cada una. |
| 3:06 | Correr la asignación | La corremos ahora, sin esperar al horario, y revisa todas las donaciones disponibles de una vez. |
| 3:16 | No decide sola: deja propuestas para revisar | El sistema no decide solo: deja propuestas, y una persona las revisa antes de aprobarlas. Cada propuesta dice qué donaciones van a qué organización. |
| 3:27 | Aprobaste la propuesta | Aprobamos una, y las que pedían la misma donación pasan a Conflictos, para resolverlas a mano. |
| 3:37 | El pedido de entrega queda en la bandeja de salida | Al aprobarla, Donaciones guarda la asignación y deja el pedido de entrega en el outbox. Así Logística lo recibe enseguida, y la donación sale cuando se arme la ruta. |

## Martín · Logística por dentro (Logística, 3:21)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | En Logística decidimos guardar cada entrega como un solo documento en MongoDB,… | En Logística decidimos guardar cada entrega como un solo documento en MongoDB, con todo lo que hace falta para mostrarla adentro. |
| 0:09 | En el diagrama se ve | En el diagrama se ve: el destino, la asignación al camión, las fotos de recepción y el historial de estados van como subdocumentos de la entrega. |
| 0:20 | Así, el seguimiento de una entrega es una sola lectura, sin uniones,… | Así, el seguimiento de una entrega es una sola lectura, sin uniones, y cuidamos el rendimiento. La donación y la organización quedan solo como identificadores, porque esos datos son de Donaciones. |
| 0:32 | Una entrega pasa por pendiente, en traslado, en la puerta y entregada,… | Una entrega pasa por pendiente, en traslado, en la puerta y entregada, o queda como no recibida si no había nadie. |
| 0:41 | Cada noche a las dos, Logística arma las rutas | Cada noche a las dos, Logística arma las rutas: reparte las entregas entre los camiones según la capacidad que les queda, y después las ordena. |
| 0:51 | Mientras el camión viaja, una tarea guarda su posición, y cuando llega,… | Mientras el camión viaja, una tarea guarda su posición, y cuando llega, la entrega pasa sola a en la puerta para que la organización confirme. |
| 1:01 | En el código, el reparto mira peso y volumen | En el código, el reparto mira peso y volumen. Cada entrega va al primer camión al que todavía le entra, y se descuenta de lo que le queda. |
| 1:13 | Si no entra en ninguno, esa noche se queda sin camión | Si no entra en ninguno, esa noche se queda sin camión. |
| 1:18 | Las réplicas trajeron un problema con esa planificación de las dos de… | Las réplicas trajeron un problema con esa planificación de las dos de la mañana, porque con dos copias corría dos veces. |
| 1:28 | Para eso usamos ShedLock, un lock compartido en MongoDB, y la primera… | Para eso usamos ShedLock, un lock compartido en MongoDB, y la primera réplica que lo agarra hace la tarea mientras la otra la saltea. |
| 1:39 | Aceptamos tener que elegir cuánto dura el lock | Aceptamos tener que elegir cuánto dura el lock: si es muy largo y se cae la réplica que lo tiene, la tarea se atrasa. |
| 1:49 | En el código es una anotación arriba de cada tarea, con un… | En el código es una anotación arriba de cada tarea, con un nombre único por tarea y el tiempo máximo que puede durar el lock. |
| 2:00 | Otra decisión fue poder sumar servicios externos de logística, que reciben los… | Otra decisión fue poder sumar servicios externos de logística, que reciben los pedidos de formas distintas. |
| 2:08 | Para eso armamos un selector dentro de Donaciones | Para eso armamos un selector dentro de Donaciones. Elige el servicio externo y le manda el pedido por RabbitMQ o por HTTP, según cuál sea. |
| 2:19 | Por RabbitMQ, el envío espera el acuse, y si el mensaje no… | Por RabbitMQ, el envío espera el acuse, y si el mensaje no llega a ninguna cola, vuelve y se prueba con el siguiente. |
| 2:30 | Si la respuesta no llega a tiempo, no sabemos si llegó, entonces… | Si la respuesta no llega a tiempo, no sabemos si llegó, entonces reintenta con el mismo, y el que recibe descarta el repetido. |
| 2:39 | Con esto cuidamos la interoperabilidad | Con esto cuidamos la interoperabilidad. Aceptamos que un pedido que sigue dudoso después de varios intentos quede como fallido, para que alguien lo revise a mano. |
| 2:51 | Las fotos, como las de recepción, no van a las bases sino… | Las fotos, como las de recepción, no van a las bases sino a MinIO, un almacenamiento de archivos compatible con S3, en un bucket privado. |
| 3:02 | Para subir la foto de un bien, Donaciones le da al navegador… | Para subir la foto de un bien, Donaciones le da al navegador un enlace firmado. El navegador la sube directo, sin que el servicio maneje la imagen. |
| 3:13 | En la base queda solo la clave del archivo, y lo mismo… | En la base queda solo la clave del archivo, y lo mismo pasa con los archivos CSV de donantes. |

## Aylén · Logística en el sitio y las pruebas (Logística, 3:57)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | Los camiones, con su capacidad y su volumen | Ahora vamos al sitio. Entramos como administración a Camiones, donde se cargan con su capacidad y su volumen, y se ve cuáles están en ruta y cuáles disponibles. |
| 0:13 | 1500 kilos y 12 metros cúbicos | Agregamos uno nuevo con su patente, mil quinientos kilos de capacidad, doce metros cúbicos de volumen y su altura. Eso es lo que usa Logística para saber cuánto le entra. |
| 0:29 | Agregaste el camión | Guardamos, y queda disponible para las próximas rutas. |
| 0:35 | A las dos de la mañana, Logística arma las rutas | Esta noche a las dos ya entra en el armado de rutas, junto con las entregas pendientes. |
| 0:41 | Lucía sigue otra donación suya, ya en camino | Para no esperar a la noche, seguimos otra donación de Lucía que ya está en camino, un shampoo familiar para el mismo comedor. Entramos como Lucía, abrimos el detalle y vamos al seguimiento. |
| 1:00 | El estado de la entrega y el camión en el mapa | Ahí se ve el recorrido paso a paso, en depósito, asignada, lista para entregar y en camino, y la posición del camión en el mapa. La posición la actualiza una tarea que le pregunta a un simulador dónde está cada camión. |
| 1:18 | El comedor confirma lo que recibió | Cuando el camión llega, entramos como el comedor a sus entregas para confirmar la recepción. Ahí se ve qué llegó, de quién y para qué necesidad. |
| 1:34 | La foto de lo recibido y el número de remito | Subimos una foto de lo que recibió y el número de remito. Los dos son obligatorios, porque la foto es la que después ve quien donó. La foto va a MinIO, y la entrega guarda solo su clave. |
| 1:55 | Recepción confirmada | Confirmamos, y la entrega queda confirmada. Si justo en ese momento el camión informa que llegó, gana la confirmación del comedor, y la llegada se saltea. |
| 2:10 | Una escuela, cuando la entrega no pudo seguir | No todas las entregas salen bien. Entramos como la Escuela número doce, que tiene una entrega de sillas escolares que no se pudo completar. |
| 2:22 | Qué sigue: sin fecha de nueva salida, y le avisan | Ahí ve qué pasó y qué sigue: todavía no hay fecha de nueva salida, y por ahora no tiene que hacer nada. Cuando llegue, la confirma con foto, como el comedor. |
| 2:36 | Por dentro, cada servicio sigue la misma forma | Por dentro, cada servicio sigue la misma forma: controladores que solo reciben y responden, servicios con la lógica y puertos hacia afuera. |
| 2:46 | En el cliente liviano, por ejemplo, las pantallas piden los datos a… | En el cliente liviano, por ejemplo, las pantallas piden los datos a un puerto que tiene dos implementaciones. |
| 2:55 | Una devuelve datos de ejemplo y la otra llama a la API… | Una devuelve datos de ejemplo y la otra llama a la API real, y una propiedad elige cuál se carga. Así pudimos hacer las pantallas antes que las APIs. |
| 3:07 | Todo esto lo probamos en capas | Todo esto lo probamos en capas. Hay pruebas unitarias para la lógica, y con Testcontainers probamos contra un PostgreSQL y un RabbitMQ de verdad. |
| 3:18 | Las pruebas de contrato comparan la API de cada servicio con su… | Las pruebas de contrato comparan la API de cada servicio con su especificación, así que si alguien cambia un campo, la prueba falla. |
| 3:29 | Y una prueba de punta a punta levanta todo con Docker y… | Y una prueba de punta a punta levanta todo con Docker y recorre los flujos principales. |
| 3:38 | Además documentamos veintiún casos de prueba, quince que se recorren sobre el… | Además documentamos veintiún casos de prueba, quince que se recorren sobre el sitio y seis que corren solos. Lo que se vio en esta demo sale de esos casos. |
| 3:51 | Y las pruebas corren en cada pull request, junto con el análisis… | Y las pruebas corren en cada pull request, junto con el análisis de SonarCloud. |

## Anush · Notificaciones y seguridad (Notificaciones, 3:27)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | Las entregas confirmadas, a la vista de todos | La entrega confirmada aparece en la página pública de entregas, junto con las demás. Es la prueba, a la vista de cualquiera, de que la ayuda llegó. |
| 0:13 | Lucía tiene una novedad en la campanita | Volvemos a Lucía, que tiene una novedad en la campanita: su entrega llegó. |
| 0:20 | Notificaciones guarda cada aviso una sola vez | Notificaciones recibió ese aviso por RabbitMQ y lo guardó una sola vez, aunque le haya llegado repetido. |
| 0:27 | Su donación figura como Entrega confirmada | En sus donaciones, la de hoy ya figura como entrega confirmada, con la fecha en que el comedor la recibió. |
| 0:38 | Por dentro, Notificaciones escucha los eventos de los otros servicios | Por dentro, Notificaciones escucha los eventos de los otros servicios: donación asignada, en camino y recibida, misión cumplida, subió de categoría y donante inactivo. |
| 0:48 | Cada persona tiene sus medios de contacto, con uno predeterminado | Cada persona tiene sus medios de contacto, con uno predeterminado. Medio de contacto es una clase abstracta: teléfono y correo mandan su mensaje cada uno a su manera. |
| 0:59 | Con esto cuidamos la extensibilidad, porque sumar otro medio es sumar una… | Con esto cuidamos la extensibilidad, porque sumar otro medio es sumar una subclase sin tocar la notificación. |
| 1:07 | En el código, cada medio le pide al emisor que le mande… | En el código, cada medio le pide al emisor que le mande a él, por ejemplo el correo llama a enviarA consigo mismo. |
| 1:17 | Es un doble despacho | Es un doble despacho: el emisor sabe mandar a un correo o a un teléfono, y la notificación nunca pregunta de qué tipo es. |
| 1:26 | Que un aviso llegue repetido fue justamente un problema, porque RabbitMQ garantiza… | Que un aviso llegue repetido fue justamente un problema, porque RabbitMQ garantiza que el mensaje llega al menos una vez, pero no exactamente una. |
| 1:37 | Si Notificaciones procesa dos veces el mismo aviso, el donante recibe dos… | Si Notificaciones procesa dos veces el mismo aviso, el donante recibe dos mails, y si lo hace Incentivos, cuenta dos veces la misma donación. |
| 1:47 | Para eso usamos el patrón inbox | Para eso usamos el patrón inbox. Cada mensaje trae un identificador, y el que lo recibe lo anota en una tabla de procesados, en la misma transacción en que lo procesa. Si ya estaba anotado, lo ignora. |
| 2:03 | Con esto cuidamos la confiabilidad, y aceptamos una escritura más por mensaje… | Con esto cuidamos la confiabilidad, y aceptamos una escritura más por mensaje y una tabla que va creciendo. |
| 2:11 | En el código es una sola consulta | En el código es una sola consulta: si la inserción no agrega ninguna fila, el aviso ya se había procesado y se descarta sin hacer nada. |
| 2:23 | La seguridad también la trabajamos acá | La seguridad también la trabajamos acá. Hay cuatro tipos de cuenta que entran al sistema, donante, organización, administración y los propios servicios, y cada una puede hacer cosas distintas. |
| 2:35 | Para no programar el ingreso en cada servicio, la identidad la maneja… | Para no programar el ingreso en cada servicio, la identidad la maneja Keycloak, y el cliente liviano inicia la sesión con él. |
| 2:45 | Keycloak devuelve un token firmado con los roles, y cada pedido lleva… | Keycloak devuelve un token firmado con los roles, y cada pedido lleva ese token. |
| 2:52 | El gateway lo valida primero y cada servicio lo vuelve a validar,… | El gateway lo valida primero y cada servicio lo vuelve a validar, así que si alguien saltea el gateway, el servicio igual lo rechaza. |
| 3:03 | Con esto cuidamos la seguridad, y aceptamos un poco de trabajo de… | Con esto cuidamos la seguridad, y aceptamos un poco de trabajo de más en cada pedido, y que sin Keycloak nadie pueda iniciar sesión. |
| 3:13 | Lo probamos con un script sobre el despliegue publicado | Lo probamos con un script sobre el despliegue publicado. Sin token da cuatrocientos uno y con administración da doscientos. Con un token válido pero sin el rol, cuatrocientos tres. |

## Belén · Despliegue y fallas (Despliegue, 1:46)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | Para la disponibilidad queríamos varias copias de cada servicio, así si una… | Para la disponibilidad queríamos varias copias de cada servicio, así si una se cae, otra sigue atendiendo. |
| 0:07 | Primero pensamos en Kubernetes, pero armarlo nos llevaba unos seis días que… | Primero pensamos en Kubernetes, pero armarlo nos llevaba unos seis días que el plan no tenía. |
| 0:15 | Entonces fuimos con Docker Swarm en una sola máquina | Entonces fuimos con Docker Swarm en una sola máquina. Usa los mismos archivos de Compose que ya teníamos y reemplaza solo lo que se cae. |
| 0:26 | Los servicios, el gateway y el cliente liviano corren con dos réplicas,… | Los servicios, el gateway y el cliente liviano corren con dos réplicas, y las bases, RabbitMQ y Keycloak, con una. |
| 0:35 | Aceptamos que sea una sola máquina | Aceptamos que sea una sola máquina: si se cae la máquina, se cae todo. |
| 0:42 | Para ver si aguantaba, matamos y congelamos réplicas de Incentivos a propósito,… | Para ver si aguantaba, matamos y congelamos réplicas de Incentivos a propósito, con un script de caos. |
| 0:50 | Una réplica muerta volvió en veintisiete segundos, sin ningún pedido fallido | Una réplica muerta volvió en veintisiete segundos, sin ningún pedido fallido. |
| 0:56 | La congelada fue el caso feo | La congelada fue el caso feo: Swarm tardó veintiocho segundos en sacarla, y en ese rato fallaron cinco de treinta y cinco pedidos. Esto muestra que Swarm se da cuenta enseguida cuando algo se muere, pero tarda más cuando se cuelga. |
| 1:13 | Todo esto es pesado | Todo esto es pesado: con dos réplicas, los topes de memoria suman casi doce gigas. |
| 1:20 | Lo publicamos en una máquina virtual de Azure de dieciséis gigas, con… | Lo publicamos en una máquina virtual de Azure de dieciséis gigas, con el plan para estudiantes. Adelante, Caddy pone el https, y las bases guardan sus datos en volúmenes. |
| 1:33 | Aceptamos que RabbitMQ no tenga volumen | Aceptamos que RabbitMQ no tenga volumen. El outbox cubre la caída de un servicio, pero no la de RabbitMQ: si se reinicia, se pierde lo que esperaba en una cola. |

## Miri · Incentivos y cierre (Incentivos, 3:23)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 | Volvemos a la cuenta de Lucía, ahora en Misiones | Volvemos a la cuenta de Lucía, ahora en Misiones. Incentivos suma cada entrega confirmada a su avance, y cada misión muestra cuánto le falta para completarla. |
| 0:12 | Al completar una misión gana una insignia, con su imagen y su… | Al completar una misión gana una insignia, con su imagen y su descripción, y la idea es que quien dona una vez vuelva a donar. |
| 0:22 | Para modelarlo, cada misión tiene un objetivo, por ejemplo donar varios meses… | Para modelarlo, cada misión tiene un objetivo, por ejemplo donar varios meses seguidos, y al cumplirla da una insignia. |
| 0:32 | Hay cuatro tipos de misión, racha, completitud, donador hábil y donaciones exitosas… | Hay cuatro tipos de misión, racha, completitud, donador hábil y donaciones exitosas, y todas se evalúan igual. Lo único que cambia es cómo calculan el progreso. |
| 0:43 | Por eso es un método plantilla | Por eso es un método plantilla. Evaluar el progreso está escrito una sola vez en la clase madre, que completa la misión y entrega la insignia si se llega al objetivo. |
| 0:56 | Cada tipo implementa solo este método, así que sumar una misión nueva… | Cada tipo implementa solo este método, así que sumar una misión nueva es sumar una clase, y con eso cuidamos la extensibilidad. |
| 1:06 | Las misiones se agrupan en tres categorías, colaborador, sostenedor y transformador… | Las misiones se agrupan en tres categorías, colaborador, sostenedor y transformador, con dos misiones cada una, como Racha Inicial, que pide donar tres meses seguidos. |
| 1:17 | Cuando completa todas las misiones de su categoría, el donante sube a… | Cuando completa todas las misiones de su categoría, el donante sube a la siguiente, y cada misión cumplida y cada ascenso le llegan como aviso. |
| 1:28 | Además hay tareas programadas | Además hay tareas programadas: el último día del mes se arma el ranking y el primero se revisan las rachas. Y todos los días a las ocho se avisa a quien dejó de donar. |
| 1:42 | En el código del ascenso, si todas las misiones de su categoría… | En el código del ascenso, si todas las misiones de su categoría están completas y todavía no es transformador, sube a la siguiente. |
| 1:52 | Guarda el cambio en su historial y registra un evento, que después… | Guarda el cambio en su historial y registra un evento, que después escucha Notificaciones. |
| 1:58 | El ranking del mes lo calcula un gestor con todos los donantes… | El ranking del mes lo calcula un gestor con todos los donantes del período, según las misiones que completaron. |
| 2:06 | El resultado lo guardamos como un agregado propio, con sus entradas y… | El resultado lo guardamos como un agregado propio, con sus entradas y su podio, que son los tres primeros del mes. |
| 2:15 | Las tareas de Incentivos usan ShedLock, igual que Logística, así que con… | Las tareas de Incentivos usan ShedLock, igual que Logística, así que con dos réplicas corren una sola vez. |
| 2:23 | Y cada corrida arranca su propia traza, para poder seguirla en Grafana | Y cada corrida arranca su propia traza, para poder seguirla en Grafana. |
| 2:29 | El ranking y las insignias también se publican afuera, con n8n, una… | El ranking y las insignias también se publican afuera, con n8n, una herramienta para armar automatizaciones como flujos visuales. |
| 2:37 | Cuando un donante gana una insignia, o sale el ranking del mes,… | Cuando un donante gana una insignia, o sale el ranking del mes, Incentivos llama a n8n por un webhook. |
| 2:46 | El flujo arma el texto con hashtags, genera la imagen y la… | El flujo arma el texto con hashtags, genera la imagen y la publica en una red social. Esa red es simulada: el pedido va a un servicio de prueba que devuelve lo que recibe. |
| 2:59 | Así, cambiar el texto de la publicación se hace en el flujo,… | Así, cambiar el texto de la publicación se hace en el flujo, sin tocar el código de Incentivos ni volver a desplegarlo. |
| 3:08 | Eso es DonaTrack | Eso es DonaTrack. Lo que más aprendimos como grupo es que cada decisión tiene un costo. Diseñar es elegir cuál aceptar, como en cada problema que contamos. |
| 3:19 | Gracias por mirarlo | Gracias por mirarlo. |
