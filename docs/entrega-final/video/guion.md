# Guion del video final

Generado desde guion.json con `grabar.cjs cronograma`; no se edita a mano. El video dura 24:20.

Cada uno lee su tramo en el apuntador: el video corre y la frase aparece a su tiempo. El minuto es desde que empieza tu tramo.

## Tade · El problema y la arquitectura (Apertura, 3:53)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Hola, soy Tade, del grupo cinco de Diseño de Sistemas. Les presentamos DonaTrack. |
| 0:06 | Una donación cualquiera: leche y cacao para un comedor | Pensemos en una donación cualquiera. Alguien junta leche y cacao en su edificio y quiere que llegue a un comedor del barrio. |
| 0:15 | En el camino intervienen muchas manos | En el camino intervienen varios: quien dona, la organización que recibe, quien arma la ruta y el camión que la lleva. |
| 0:24 | Sin seguimiento, se pierde, se duplica o llega tarde | Si nadie sabe en qué paso está la donación, se pierde, se duplica o llega tarde. Y quien donó no se entera de nada. |
| 0:35 | DonaTrack registra, asigna, planifica y avisa | DonaTrack ordena ese recorrido: registra cada donación, la asigna a una necesidad, planifica la entrega y avisa a cada uno cuando algo cambia. |
| 0:45 |  | El video tiene tres partes: primero el diseño, después una demo que sigue una donación de punta a punta, y al final el código. |
| 0:54 | Quién lo usa: cuatro tipos de usuario | Primero, quién lo usa. Un visitante sin cuenta ve las entregas y las necesidades. El donante dona y sigue sus entregas. La organización publica lo que le falta y confirma lo que recibe. Y la administración registra, aprueba y asigna. |
| 1:11 | Lo que más pesó: cuatro atributos de calidad | Lo que más pesó en el diseño: que si un servicio falla, ningún aviso se pierda ni se repita; que cada uno vea solo lo suyo; que el sistema siga si se cae una copia, y poder seguir cada pedido. Cada parte de lo que sigue trata uno de esos. |
| 1:31 | El stack: Java 21 y Spring Boot, en Docker | Está hecho en Java con Spring Boot. Los datos van en PostgreSQL y MongoDB, los mensajes por RabbitMQ, y las cuentas las maneja Keycloak. Todo corre en contenedores Docker. |
| 1:43 | Todo entra por el navegador al Cliente Liviano | Así está armado. Todo entra por el navegador al cliente liviano, una aplicación web que arma las pantallas en el servidor. |
| 1:53 | El API Gateway es la única puerta a los servicios | El cliente no habla con los servicios directamente. Todo pedido a un servicio pasa por el gateway, la única puerta hacia ellos. |
| 2:04 | Keycloak inicia la sesión y firma el token | Quién es cada uno lo resuelve Keycloak: inicia la sesión y firma un token con los roles de la cuenta. |
| 2:13 | Cuatro servicios, uno por parte del negocio | Detrás del gateway hay cuatro servicios, uno por parte del negocio. Donaciones registra y asigna, Logística planifica las entregas, Incentivos premia a quien dona con misiones, y Notificaciones avisa. |
| 2:26 | Entre servicios, comunicación asincrónica por RabbitMQ | Entre servicios la comunicación es asincrónica, por RabbitMQ: si uno está caído, el aviso lo espera en una cola. Solo el pedido del navegador es sincrónico. |
| 2:38 | Tres bases en PostgreSQL y Logística en MongoDB | Y cada servicio guarda sus datos en su propia base: Donaciones, Incentivos y Notificaciones en PostgreSQL, y Logística en MongoDB. |
| 2:47 | Antes: una sola base, un esquema por servicio | Al principio no era así. Teníamos una sola base con un esquema por servicio. Funcionaba, pero un permiso mal puesto alcanzaba para que un servicio leyera las tablas de otro. |
| 3:00 | Ahora: una base por servicio, en el mismo motor | Pasamos a una base por servicio en el mismo motor. PostgreSQL no cruza consultas entre bases, y cada base acepta solo a su dueño. |
| 3:11 | Un motor por servicio: más aislamiento, mucha más memoria | Descartamos un motor por servicio: aísla más, pero suma unos doscientos megas por motor a un sistema que ya era pesado. |
| 3:20 | El costo: un solo motor para todas las bases | El costo es que sigue habiendo un solo motor. Si se cae, se caen todas las bases. Para este alcance, lo aceptamos. |
| 3:29 | Una base por servicio, con su dueño | En el script que crea las bases se ve: una base por servicio con su dueño, más las de Keycloak y el cliente liviano. Logística tiene su base reservada, pero en el despliegue usa MongoDB. |
| 3:44 | Nadie más se puede conectar | Y al resto se le quita el permiso de conectarse. Nico sigue con cómo se avisan los servicios entre sí. |

## Nico · Mensajería: que nada se pierda ni se repita (Diseño, 2:38)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Nico. Les cuento cómo se comunican los servicios y qué problemas nos trajo. |
| 0:06 | Donaciones guarda el cambio y avisa a Logística | Cuando se aprueba una asignación, Donaciones guarda el cambio y después le avisa a Logística por RabbitMQ. |
| 0:14 | Si se cae entre guardar y avisar, el aviso se pierde | El problema está en el medio. Si el servicio se cae justo después de guardar, el aviso no sale nunca y la entrega no se planifica. |
| 0:26 | Bandeja de salida: el aviso se guarda en la misma transacción | Lo resolvimos con una bandeja de salida. El aviso se guarda en una tabla, en la misma transacción que el cambio: o quedan los dos, o ninguno. |
| 0:38 | El costo: consistencia eventual y algún aviso repetido | El costo es consistencia eventual: el aviso puede tardar unos segundos. Y si se publica y algo falla antes de marcarlo, sale dos veces. |
| 0:48 | Cada diez segundos, publica lo pendiente | Este es el proceso que vacía la bandeja: cada diez segundos toma lo pendiente y lo publica. |
| 0:57 | Un mismo aviso puede llegar dos veces | Eso nos lleva al segundo problema. RabbitMQ entrega cada mensaje por lo menos una vez, no exactamente una. |
| 1:06 | Dos mails iguales, o la misma donación contada dos veces | Si Notificaciones procesa dos veces el mismo aviso, quien donó recibe dos mails. Si lo hace Incentivos, cuenta dos veces la misma donación. |
| 1:15 | Cada aviso se anota antes de procesarlo | Cada mensaje lleva un identificador. En la misma transacción en que lo procesa, el que lo recibe lo anota en una tabla de eventos procesados. Si ya estaba, lo ignora; si el proceso falla, la anotación se deshace. |
| 1:31 | El costo: una escritura más por mensaje | El costo es una escritura más por cada mensaje y una tabla que crece. |
| 1:38 | Si la inserción no agrega filas, ya se había procesado | Es una sola consulta. Si la inserción no agrega ninguna fila, el aviso ya se había procesado y se descarta. |
| 1:47 | Transportistas que reciben pedidos de formas distintas | El tercer problema: queríamos poder sumar proveedores de transporte que reciben los pedidos de formas distintas. |
| 1:55 | Un selector de transportista elige y manda el pedido | Armamos un selector de transportista dentro de Donaciones. Elige el proveedor y le manda el pedido por RabbitMQ o por HTTP, según cuál sea. |
| 2:06 | Si no llega a ninguna cola, prueba con el siguiente | Por RabbitMQ, el envío espera el acuse. Si el mensaje no llega a ninguna cola, vuelve, y se prueba con el siguiente proveedor. |
| 2:17 | Si no hay respuesta a tiempo, reintenta con el mismo | Si la respuesta no llega a tiempo, no sabemos si llegó. Entonces reintenta con el mismo proveedor, y el que recibe descarta el repetido. |
| 2:26 | Lo dudoso queda fallido y se revisa a mano | Lo que pagamos: un pedido que sigue dudoso después de varios intentos queda como fallido y alguien lo revisa a mano. Miri sigue con la seguridad. |

## Miri · Seguridad y la puerta de entrada (Diseño, 1:57)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Miri. Me toca la seguridad y la puerta de entrada al sistema. |
| 0:05 | Donante, organización, administración y servicios | Hay cuatro tipos de cuenta que entran al sistema: donante, organización, administración y los propios servicios. Cada una puede hacer cosas distintas. |
| 0:14 | La identidad la maneja Keycloak | Para no programar el ingreso en cada servicio, la identidad la maneja Keycloak. El cliente liviano inicia la sesión con él. |
| 0:24 | Un token firmado con los roles viaja en cada pedido | Keycloak devuelve un token firmado con los roles, y cada pedido lleva ese token. |
| 0:31 | Lo valida el gateway y lo vuelve a validar cada servicio | El gateway lo valida primero y cada servicio lo vuelve a validar. Si alguien saltea el gateway, el servicio igual lo rechaza. |
| 0:42 | Lo que aceptamos: sin Keycloak, nadie inicia sesión | Lo que aceptamos: un poco de trabajo de más en cada pedido, y que sin Keycloak nadie pueda iniciar sesión. |
| 0:50 | Publicado: sin token 401, administración 200, sin el rol 403 | Lo probamos con un script sobre el despliegue publicado, con la validación encendida. Sin token, cuatrocientos uno. Con administración, doscientos. Con un token válido sin el rol, cuatrocientos tres. |
| 1:04 | El gateway limita los pedidos por minuto | El gateway también limita cuántos pedidos puede hacer cada cuenta por minuto. Así un error o un abuso no tira todo el sistema. |
| 1:14 | Con dos réplicas, cada una cuenta aparte: el límite se duplica | El problema apareció con las réplicas. Con dos copias del gateway, si cada una cuenta en su memoria, el límite real es el doble. |
| 1:25 | El contador vive en Redis, compartido | Por eso el contador vive en Redis, compartido por todas las copias. Hay un solo cupo, entre por donde entre el pedido. |
| 1:36 | A cambio: si Redis no responde, los pedidos pasan sin contar | A cambio, dependemos de Redis. Si no responde, el gateway deja pasar los pedidos sin contarlos: preferimos eso a cortar el sitio. |
| 1:46 | 300 lecturas y 60 escrituras por minuto por usuario | Son trescientas lecturas y sesenta escrituras por minuto por usuario, y un cupo más chico por dirección. Ber cuenta cómo lo desplegamos. |

## Ber · Despliegue, réplicas y fallas (Diseño, 2:37)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Ber. Les cuento cómo lo desplegamos y qué pasa cuando algo se cae. |
| 0:06 | Más disponibilidad: varias copias de cada servicio | Queríamos más disponibilidad: varias copias de cada servicio, para que si una se cae otra siga atendiendo. La pregunta era con qué herramienta. |
| 0:15 | Kubernetes: lo más completo, unos seis días de trabajo | Kubernetes era lo más completo, pero armarlo nos llevaba unos seis días de trabajo que el plan no tenía. |
| 0:24 | Docker Swarm en una máquina, con los archivos de siempre | Elegimos Docker Swarm en una sola máquina. Usa los mismos archivos de Compose que ya teníamos y reemplaza solo lo que se cae. |
| 0:35 | Servicios, gateway y cliente, con dos réplicas | Los cuatro servicios, el gateway y el cliente liviano corren con dos réplicas. Las bases, RabbitMQ y Keycloak, con una. |
| 0:44 | El costo: una sola máquina | El costo es que es una sola máquina: si se cae la máquina, se cae todo. |
| 0:52 | Réplicas de Incentivos, matadas y congeladas a propósito | Lo probamos matando y congelando a propósito réplicas de Incentivos, con un script de caos. |
| 0:59 | Matada: volvió en 27 s, sin pedidos fallidos | Una réplica muerta volvió en veintisiete segundos, sin pedidos fallidos. |
| 1:05 | Congelada: salió a los 28 s; fallaron 5 de 35 pedidos | Una congelada fue peor: Swarm la sacó a los veintiocho segundos, y en ese rato fallaron cinco pedidos de treinta y cinco. |
| 1:16 | Con dos réplicas, cada tarea programada corría dos veces | Las réplicas trajeron un problema nuevo. Hay tareas programadas, como la planificación de entregas de las dos de la mañana. Con dos copias, corrían dos veces. |
| 1:27 | Un candado compartido en MongoDB: una sola la corre | Usamos un candado compartido en MongoDB, con ShedLock. La primera réplica que lo toma hace la tarea; la otra la saltea. |
| 1:37 | Nos cuesta una colección y elegir cuánto dura el candado | Nos cuesta una colección más y decidir cuánto dura cada candado, por si se cae la réplica que lo tiene. |
| 1:46 | Una anotación con un nombre único por tarea | En el código es una anotación arriba de cada tarea, con un nombre único. |
| 1:53 | Con dos réplicas, los topes suman casi 12 GB | Por último, el sistema es pesado. Con dos réplicas, los topes de memoria suman casi doce gigas. |
| 2:01 | Publicado en Azure: 16 GB, con https y volúmenes | Lo publicamos en una máquina virtual de Azure de dieciséis gigas, con el plan para estudiantes. Adelante, Caddy pone el https, y las bases guardan sus datos en volúmenes. |
| 2:14 | Lo que resignamos: RabbitMQ sin volumen | Lo que resignamos: RabbitMQ no tiene volumen. La bandeja de salida cubre la caída de un servicio, no la de RabbitMQ: si se reinicia, lo que esperaba en una cola se pierde. |
| 2:27 |  | Ahora vamos a la demo, que arranca Sofi. Vamos a seguir una donación desde que un comedor la pide hasta que la recibe. |

## Sofi · La organización pide, la donante se suma (Demo, 2:14)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Sofi. Arranco la demo con una organización que pide ayuda y una donante que se suma. |
| 0:07 | La portada pública, sin iniciar sesión | Esta es la portada pública. Sin iniciar sesión, cualquiera entiende cómo funciona: llevás tu donación al depósito, el equipo la registra y ves a qué organización va. |
| 0:17 | El Comedor Los Pibes publica una necesidad | Ahora entramos como el Comedor Los Pibes, de Barracas. Desde su inicio va a Necesidades y elige publicar una nueva. |
| 0:28 | Cuarenta unidades de no perecederos, una sola vez | Primero dice qué hace falta: no perecederos, cuarenta kilos. Después, cuándo: una sola vez, con fecha límite dentro de tres semanas. Si fuera algo fijo, podría elegir cada semana. |
| 0:41 | El motivo: la merienda de los chicos | Y cuenta para qué la necesita: leche y cacao para la merienda de los chicos. Al costado ve cómo la van a leer los donantes. |
| 0:53 | Publicamos tu necesidad | Al publicarla, el sitio confirma que ya la ven los donantes y el catálogo público, sin sus datos de contacto. |
| 1:03 | La necesidad ya se ve en la página pública | Lo comprobamos desde la página pública de organizaciones: abrimos el Comedor Los Pibes y el pedido de leche y cacao ya aparece entre sus necesidades. |
| 1:14 | Una persona nueva se suma desde Quiero donar | Del otro lado están quienes donan. Una persona nueva, Valeria, entra a la portada y se suma desde el botón Quiero donar. |
| 1:25 | El registro lo hace Keycloak | El registro lo hace Keycloak, no nuestra aplicación: Valeria pone su correo, una clave, su nombre y su apellido. Así la clave nunca pasa por nuestros servicios. |
| 1:39 | Elige Persona donante y completa su perfil | Después elige cómo va a participar: como persona donante, como empresa u ONG que dona, o como organización que recibe. Valeria elige persona donante y completa su perfil: nombre, apellido y la aceptación de los términos y la política de privacidad. |
| 2:00 | Toda cuenta nueva nace como donante | Y listo, ya es donante: toda cuenta nueva nace con ese rol. Su inicio todavía está vacío, porque no donó nada. Cómo llega una donación a quien la necesita lo cuenta Belén. |

## Belén · La asignación (Demo, 2:06)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Belén, y me toca la asignación: cómo cada donación encuentra a quien la necesita. |
| 0:07 | La administración registra lo que se recibe | Las donaciones las registra la administración cuando llegan al depósito. Entramos como administración, en Donaciones, donde está la lista de todo lo recibido. |
| 0:17 | Primero, quién dona: Lucía Fernández | Primero, quién dona. Usamos a Lucía Fernández, que ya tenía cuenta, y la buscamos por apellido. Así la donación queda a su nombre y ella la puede seguir. |
| 0:32 | Qué se dona, cuánto y cuándo vence | Después, qué dona: doce cajas de leche larga vida. Como es un alimento, lleva su fecha de vencimiento, y el depósito donde queda guardada. Con eso, la asignación sabe qué se puede mandar y hasta cuándo. |
| 0:51 | Registraste la donación | La donación queda registrada en el Depósito Central, disponible para asignar. |
| 0:59 | La administración ve lo que espera una decisión | Volvemos al inicio de la administración, donde se ve todo lo que está esperando la decisión de una persona. |
| 1:10 | Cruza donaciones disponibles con necesidades publicadas | La asignación cruza las donaciones disponibles con las necesidades publicadas, y propone a qué organización va cada una. |
| 1:19 | Correr la asignación | Corremos la asignación, que revisa todas las donaciones disponibles de una vez. |
| 1:27 | No decide sola: deja propuestas para revisar | El sistema no decide solo. Deja propuestas, y una persona las revisa antes de aprobarlas. Cada propuesta dice qué donaciones van a qué organización. |
| 1:38 | Aprobaste la propuesta | Aprobamos una propuesta. Las que pedían la misma donación pasan a Conflictos, para resolverlas a mano. |
| 1:47 | El pedido de entrega queda en la bandeja de salida | Al aprobarla, Donaciones guarda la asignación y deja el pedido de entrega en la bandeja de salida que contó Nico. Logística lo recibe enseguida, y la donación sale cuando se arme la ruta. |
| 2:00 | Sigue Logística | De ahí en adelante sigue Martín, con el camión y la ruta. |

## Martín · El camión, la ruta y la recepción (Demo, 2:20)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Martín. Les muestro la parte de Logística: el camión, la ruta, el seguimiento y la recepción. |
| 0:07 | Los camiones, con su capacidad y su volumen | Logística necesita camiones. La administración los carga con su capacidad y su volumen, y ve cuáles están en ruta y cuáles disponibles. |
| 0:18 | 1500 kilos y 12 metros cúbicos | Agregamos uno nuevo: la patente, mil quinientos kilos de capacidad, doce metros cúbicos de volumen y su altura. Con esos datos, Logística sabe cuánto le entra. |
| 0:31 | Agregaste el camión | Queda disponible: entra en las próximas rutas. |
| 0:38 | A las dos de la mañana, Logística arma las rutas | Todas las noches, a las dos, Logística arma las rutas con los camiones disponibles y las entregas pendientes, según su capacidad. |
| 0:47 | Lucía sigue otra donación suya, ya en camino | Para no esperar a la noche, seguimos otra donación de Lucía que ya está en camino: un shampoo familiar para el mismo comedor. Lucía entra a sus donaciones, abre el detalle y va al seguimiento. |
| 1:05 | El estado de la entrega y el camión en el mapa | Ahí ve el recorrido paso a paso, registrada, asignada, preparada y en camino, y la posición del camión en el mapa. |
| 1:16 | El comedor confirma lo que recibió | Cuando el camión llega, el comedor entra a sus entregas y confirma la recepción. Ve qué llegó, de quién y para qué necesidad. |
| 1:26 | La foto de lo recibido y el número de remito | Sube una foto de lo que recibió y el número de remito. Los dos datos son obligatorios: la foto es la que después ve quien donó. |
| 1:39 | Recepción confirmada | Y la entrega queda confirmada. Lucía recibe el aviso con la foto. |
| 1:46 | Una escuela, cuando la entrega no pudo seguir | No todas las entregas salen bien. Otra organización de la demo, una escuela, tiene una entrega que no pudo seguir: unas sillas escolares, porque el camión no pudo llegar. |
| 2:00 | Qué sigue: sin fecha de nueva salida, y le avisan | Ve qué pasó y qué sigue: todavía no hay fecha de nueva salida, y por ahora no tiene que hacer nada. Cuando llegue, la confirma con la foto, como el comedor. |
| 2:14 | Sigue lo que pasa después de la entrega | Lo que pasa después de que una entrega llega lo cuenta Anush. |

## Anush · Avisos y misiones (Demo, 2:07)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Anush. Me toca lo que pasa después de la entrega: los avisos, las misiones y el contacto. |
| 0:08 | Las entregas confirmadas, a la vista de todos | La entrega confirmada aparece en la página pública de entregas, junto con las demás. Es la prueba, a la vista de cualquiera, de que la ayuda llegó a destino. |
| 0:21 | Lucía tiene una novedad en la campanita | Volvemos a Lucía. Tiene una novedad en la campanita: su entrega llegó. |
| 0:29 | Notificaciones guarda cada aviso una sola vez | Notificaciones recibió el aviso por RabbitMQ y lo guardó una sola vez, aunque le haya llegado repetido. |
| 0:38 | Su donación figura como Entrega confirmada | En sus donaciones, la de hoy ya figura como entrega confirmada, con la fecha en que el comedor la recibió. |
| 0:49 | En Misiones, cada entrega confirmada suma a su avance | Y en Misiones, Incentivos suma cada entrega confirmada a su avance. Cada misión muestra cuánto le falta para completarla. |
| 1:00 | Las misiones dan insignias | Al completar una misión, gana una insignia. La idea es que quien dona una vez vuelva a donar. |
| 1:09 | Cualquiera puede escribir sin cuenta | Los avisos también van para el otro lado. Cualquiera, sin cuenta, puede escribir por el formulario de contacto: elige sobre qué es, escribe el mensaje y deja un correo. |
| 1:22 | Una consulta sobre una entrega | Por ejemplo, para preguntar si la entrega de ayer al comedor llegó completa. El correo es para poder responderle: no hace falta crear una cuenta. |
| 1:38 | Recibimos tu mensaje, con su número | Al enviarlo, el sitio confirma que lo recibió y le da un número para seguirlo. |
| 1:47 | La administración lo ve en sus Novedades | Y la administración lo ve en sus novedades, con el tema y el número del mensaje, junto con los demás avisos del sistema. |
| 2:00 |  | Con esto cerramos la demo. Aylén les muestra cómo está hecho por dentro. |

## Aylén · El dominio, el código y las pruebas (Código, 4:09)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Soy Aylén. Les muestro el dominio, el código y cómo lo probamos. |
| 0:05 | El dominio: una donación con sus ítems | Empiezo por el dominio. En Donaciones, una donación tiene sus ítems, y cada ítem es un bien con su cantidad, su estado y su vencimiento. |
| 0:17 | Su estado avanza en orden y queda en un historial | Su estado avanza en un orden fijo: cargada, normalizada y segmentada. Cada cambio queda guardado en un historial. |
| 0:25 | Cada paso publica un evento | Y cada paso publica un evento, que es lo que escuchan los otros servicios. |
| 0:32 | Cada paso controla desde qué estado se llega | En el código, cada paso controla desde qué estado se puede llegar. Si no corresponde, la operación se rechaza. |
| 0:41 | Avanzar anota el cambio en el historial | Y avanzar de estado anota el cambio en el historial antes de actualizarlo. |
| 0:48 | En la base: donación, ítems e historial | En la base de datos queda así: la donación, sus ítems y el historial de estados, cada uno en su tabla. |
| 0:57 | Incentivos: misiones con objetivo e insignia | Incentivos es lo que fideliza a quien dona. Cada misión tiene un objetivo, por ejemplo donar varios meses seguidos, y al cumplirla da una insignia. |
| 1:09 | Cuatro tipos de misión, el mismo recorrido | Hay cuatro tipos de misión. Todas se evalúan igual; lo único que cambia es cómo calculan el progreso. |
| 1:17 | Método plantilla: evaluar está escrito una vez | Es un método plantilla. Evaluar el progreso está escrito una sola vez en la clase madre: si se llega al objetivo, se completa la misión y se entrega la insignia. |
| 1:30 | Cada tipo solo implementa el cálculo | Cada tipo de misión implementa solo este método. Sumar una misión nueva es sumar una clase. |
| 1:38 | Tres categorías, con dos misiones e insignias cada una | Las misiones se agrupan en tres categorías: colaborador, sostenedor y transformador. Cada una tiene dos misiones, y cada misión da su insignia, como Racha Inicial por donar tres meses seguidos. |
| 1:51 | Con todas sus misiones completas, sube de categoría | Cuando completa todas las misiones de su categoría, el donante sube a la siguiente. Cada misión cumplida y cada ascenso le llegan como aviso, por Notificaciones. |
| 2:03 | Ranking, rachas e inactividad, en tareas programadas | Y hay tareas programadas: el último día del mes se arma el ranking de donantes, el primero se revisan las rachas, y todos los días a las ocho se avisa a quien dejó de donar. |
| 2:17 | Controladores, servicios y puertos hacia afuera | Cada servicio sigue la misma forma: controladores que solo reciben y responden, servicios con la lógica y puertos hacia afuera. |
| 2:26 | Las pantallas piden datos a un puerto | Un ejemplo en el cliente liviano. Las pantallas piden los datos a un puerto, que tiene dos implementaciones. |
| 2:35 | Una de ejemplo y otra REST: una propiedad elige | Una devuelve datos de ejemplo y la otra llama a la API real. Una propiedad elige cuál se carga, así hicimos las pantallas antes que las APIs. |
| 2:46 | Seguir un pedido entre servicios era difícil | Con tantos servicios, seguir un pedido era difícil. Un error en Notificaciones podía venir de un clic en el cliente. |
| 2:54 | Cada pedido lleva un identificador de traza | Por eso cada pedido lleva un identificador de traza. Lo crea el cliente liviano, lo propaga el gateway y viaja también en los mensajes. |
| 3:05 | En Grafana: los registros del gateway y de Donaciones | En Grafana se busca ese identificador y aparecen los registros del gateway y de Donaciones. |
| 3:13 | A medias: en varios consumidores la traza se corta | Quedó a medias: en varios consumidores de mensajes, entre ellos Incentivos, la traza todavía se corta. |
| 3:21 | El gateway copia la traza al pedido del servicio | Acá el gateway copia el identificador en el pedido que le manda al servicio. |
| 3:28 | Unitarias, y Testcontainers contra bases y colas reales | Las pruebas van en capas. Unitarias para la lógica, y con Testcontainers probamos contra un PostgreSQL y un RabbitMQ de verdad. |
| 3:38 | Contrato: la API contra su especificación OpenAPI | Las pruebas de contrato comparan la API de cada servicio con su especificación. Si alguien cambia un campo, la prueba falla. |
| 3:48 | Punta a punta: todo levantado con Docker | Y una prueba de punta a punta levanta todo con Docker y recorre los flujos principales. |
| 3:56 | 21 casos documentados: 15 sobre el sitio y 6 automáticos | Además documentamos veintiún casos de prueba: quince se recorren sobre el sitio y seis corren solos. Lo que vieron en la demo sale de esos casos. Cierra Tade. |

## Tade · Cierre (Cierre, 0:16)

| Minuto | En pantalla | Decís |
|---|---|---|
| 0:00 |  | Eso es DonaTrack. Partimos de algo simple: que una donación llegue y que todos sepan dónde está. |
| 0:07 |  | En el camino tomamos decisiones con costos, y se los contamos tal cual. Gracias por escucharnos. |
