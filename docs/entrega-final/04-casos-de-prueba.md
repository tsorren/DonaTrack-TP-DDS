# Casos de prueba de la entrega final

> **Estado:** preparación de las pruebas, sin ejecutar. Cada caso se armó leyendo el código y los
> datos de demo: nadie lo corrió todavía. La [planilla de ejecución](#planilla-de-ejecución) está
> vacía a propósito: se completa al grabar. Lo que hay que confirmar en la primera corrida está
> marcado con «A confirmar».
>
> Para el grupo: se cotejó contra la rama `ENTREGA_7`, commit `0b97e2a6c`.

El profesor pidió tener documentadas las pruebas que después se ejecutan y se muestran en el video.
Este documento es esa preparación y, a la vez, el guion de la demo: los casos van en el orden en que
conviene grabarlos.

Hay dos grupos:

- **CP, sobre el sitio:** una persona recorre el sitio con una cuenta y compara lo que ve con el
  resultado esperado.
- **CA, automáticas:** un comando corre la prueba y deja un mensaje final o un archivo de evidencia.

## Antes de empezar

### Entorno

Los casos CP sirven en cualquiera de los dos entornos, con los datos de demo cargados. Las direcciones
de abajo son las del entorno local; en el servidor cambia solo la dirección base.

| Pieza | Dirección | En este documento |
|---|---|---|
| Sitio | `http://localhost:8090` | `{SITIO}` |
| Ingreso (Keycloak) | `http://localhost:8180` | Se abre solo al ingresar |
| Gateway | `http://localhost:8086` | Solo en las pruebas automáticas |

Los casos CA-02 a CA-05 corren sobre el despliegue en Docker Swarm con dos réplicas.

### Datos de demo

Con la base vacía y el sistema levantado, el cargador crea seis meses de historia y lo que pasa
«hoy». Según su guía, tarda unos tres minutos.

En el entorno local, con Docker Compose:

```bash
docker compose down -v
docker compose up -d --build --wait
DEMO_PASSWORD='<clave de la demo>' docker compose -f docker-compose.yml -f docker-compose.seed.yml run --rm seeder
```

Sobre el despliegue en Docker Swarm, recién desplegado:

```bash
scripts/swarm/sembrar.sh
```

Lee la clave de la demo y la dirección pública del archivo `.env` con el que se desplegó. Este segundo
camino es nuevo y todavía no se corrió contra un despliegue real.

Lo que deja preparado para hoy:

- Un camión en ruta con una donación de Lucía. La primera parada, en el comedor, queda con el camión
  en la puerta, lista para confirmar.
- La segunda parada, en la escuela, queda como entrega fallida: «No había nadie en la sede para
  recibir».
- Una donación de Sofía con propuestas de asignación sin revisar.
- Una organización que pidió sumarse y espera la aprobación.
- Dos mensajes de contacto sin responder y un archivo de donantes ya importado.

Para volver a sacar un camión a la calle sin borrar nada:

```bash
DEMO_PASSWORD='<clave de la demo>' docker compose -f docker-compose.yml -f docker-compose.seed.yml run --rm seeder vivo
scripts/swarm/sembrar.sh vivo    # en Swarm
```

Se puede hasta dos veces después de la carga completa, una por camión libre.

### Cuentas

Todas las cuentas son sintéticas. Las de la demo comparten una clave, la variable `DEMO_PASSWORD`.
La de administración usa `AUTH_ADMIN_EMAIL` y `AUTH_ADMIN_PASSWORD` del archivo `.env`. Ninguna clave
se escribe en este documento ni se muestra en el video.

| Quién | Cuenta | Para qué caso |
|---|---|---|
| Lucía, donante con historia | `lucia.fernandez@demo.donatrack.test` | CP-03, CP-04, CP-05, CP-14 |
| Comedor, organización protagonista | `comedor.lospibes@demo.donatrack.test` | CP-11, CP-12 |
| Escuela, organización | `escuela12@demo.donatrack.test` | CP-13 |
| Hogar, organización pendiente | `hogar.esperanza@demo.donatrack.test` | CP-08 |
| Administración | La de `AUTH_ADMIN_EMAIL` | CP-06 a CP-10, CP-15 |

### Orden de grabación y qué gasta cada caso

Algunos casos cambian datos que no vuelven solos. Un ensayo los gasta: conviene ensayar con una carga
y grabar con otra.

| Caso | Qué gasta | Cómo se repone |
|---|---|---|
| CP-01, CP-03, CP-04, CP-13 | Nada: solo leen | — |
| CP-05 | Nada, pero **va antes que CP-12**: el enlace al camión solo aparece mientras la entrega está en camino | `seeder vivo` |
| CP-02, CP-06, CP-10, CP-11, CP-15 | Nada: crean datos nuevos y se pueden repetir | — |
| CP-09 | Los tres donantes del archivo | Otro archivo, con otros documentos y correos |
| CP-07 | Una propuesta pendiente (hay varias) | Correr la asignación de nuevo o carga completa |
| CP-08 | La única organización pendiente | Carga completa |
| CP-12 | El camión en la puerta | `seeder vivo`, hasta dos veces |
| CP-14 | Depende de CP-12: va después | — |
| CA-01 | Usa los mismos puertos que el entorno local y, al terminar, baja su entorno con sus datos | Correrla con el entorno local apagado, antes de cargar los datos de demo |

## Casos sobre el sitio

### CP-01 · Ver entregas, mapa y organizaciones sin ingresar

- **Qué se prueba:** que lo público muestra datos reales sin pedir cuenta.
- **Cuenta:** ninguna.

1. Abrir `{SITIO}`.
2. Ir a Entregas y cambiar el período entre «Último mes» y «Última semana».
3. Desde Entregas, abrir el Mapa.
4. Ir a Organizaciones.

**Resultado esperado:** la portada muestra las cifras hasta hoy y entregas confirmadas. Entregas lista las
entregas confirmadas del período elegido. El Mapa marca las entregas de los últimos 30 días.
Organizaciones lista las organizaciones con sus necesidades. En ningún paso se pide ingresar.

### CP-02 · Registrarse como donante

- **Qué se prueba:** el alta de una cuenta nueva, de punta a punta: ingreso, perfil y persona en el
  sistema.
- **Cuenta:** una nueva, con un correo sintético que no exista (por ejemplo
  `prueba.cp02@demo.donatrack.test`).

1. En la portada, elegir «Quiero donar».
2. En la pantalla de registro, cargar el correo y una clave.
3. Elegir «Persona donante» y completar el formulario del perfil con datos sintéticos.
4. Tocar «Guardar mi perfil».

**Resultado esperado:** al guardar, el sitio renueva la sesión solo, sin volver a pedir la clave, y
la persona llega al inicio de quien dona, con su nombre.

### CP-03 · Una cuenta de donante no entra al área de administración

- **Qué se prueba:** el control de acceso por rol.
- **Cuenta:** Lucía.

1. Ingresar como Lucía.
2. Escribir en la barra de direcciones `{SITIO}/admin-inicio`.

**Resultado esperado:** la página «Esta página no es para tu cuenta», con el texto «La cuenta con la
que entraste no puede ver esta página.». No se ve nada del área de administración.

### CP-04 · Ver el historial, las misiones y las insignias

- **Qué se prueba:** que quien dona ve sus donaciones (servicio de Donaciones) y su avance (servicio
  de Incentivos) en una misma cuenta.
- **Cuenta:** Lucía.

1. Ir a Donaciones y abrir el detalle de una donación entregada.
2. Ir a Misiones.

**Resultado esperado:** el historial muestra las donaciones de los últimos seis meses. Misiones
muestra la categoría «Sostenedor», las insignias ganadas y la misión de constancia con 5 de 6.

### CP-05 · Seguir una donación que está en camino

- **Qué se prueba:** que quien dona ve dónde está su donación mientras el camión está en ruta
  (servicios de Donaciones y de Logística).
- **Cuenta:** Lucía.
- **Parte de:** el camión de hoy en ruta. Va antes que CP-12.

1. Ir a Donaciones y abrir la donación de hoy, «Lo que juntamos en el edificio esta semana».
2. Tocar «Ver dónde está el camión».

**Resultado esperado:** se abre el seguimiento de esa donación, con el camión y el estado de la
entrega. **A confirmar:** qué muestra para la parte que iba a la escuela, que quedó como entrega
fallida.

### CP-06 · Registrar una donación

- **Qué se prueba:** el alta de una donación desde administración.
- **Cuenta:** Administración.

1. Ir a Donaciones y tocar «Registrar donación».
2. Elegir un donante y completar Descripción, Qué es, Cantidad, Depósito y Fecha de recepción. Para
   un alimento, completar también «Vence el».
3. Tocar «Registrar donación».

**Resultado esperado:** vuelve a Donaciones con el aviso «Registraste la donación: *descripción*,
1 bien. Quedó en el *depósito*.». La donación aparece en la lista. **A confirmar:** cuánto tarda en
verse clasificada, porque la clasificación corre aparte.

### CP-07 · Correr la asignación y aprobar una propuesta

- **Qué se prueba:** que el sistema propone a qué organización va cada donación y que aprobar la
  propuesta la deja asignada.
- **Cuenta:** Administración.
- **Parte de:** las propuestas sin revisar de la donación de Sofía.

1. Ir a Por decidir, pestaña Propuestas.
2. Tocar «Correr la asignación».
3. En una propuesta pendiente, tocar «Aprobar».

**Resultado esperado:** después de correr, el aviso «La asignación generó *N* propuestas nuevas.»
(con una sola, «La asignación generó 1 propuesta nueva.») o «La asignación no encontró donaciones para
ninguna necesidad nueva.». Después de aprobar, el aviso
«Aprobaste la propuesta para *organización*. Las donaciones quedaron asignadas y salen del depósito
cuando se arme la ruta.». Si otra propuesta pedía la misma donación, el aviso agrega que pasó a
Conflictos. La propuesta deja de estar entre las pendientes.

### CP-08 · Aprobar la solicitud de una organización

- **Qué se prueba:** que una organización no opera hasta que administración la aprueba.
- **Cuentas:** Hogar y Administración.
- **Parte de:** la solicitud pendiente del Hogar. Se puede hacer una sola vez por carga.

1. Ingresar como Hogar: tiene que mostrar «Recibimos la solicitud de tu organización». Cerrar sesión.
2. Ingresar como Administración e ir a Organizaciones.
3. En la solicitud del Hogar, tocar «Aprobar».
4. Cerrar sesión e ingresar otra vez como Hogar.

**Resultado esperado:** el aviso «Aprobaste a *nombre*. Ya puede publicar sus necesidades y recibir
donaciones.». Al volver a ingresar, el Hogar llega al inicio de la organización.

### CP-09 · Importar donantes desde un archivo con una fila mal cargada

- **Qué se prueba:** que la importación sigue de largo ante una fila inválida y la informa.
- **Cuenta:** Administración.
- **Hace falta:** un archivo CSV con este encabezado y tres filas sintéticas, una de ellas con un
  dato inválido (por ejemplo, la fecha de nacimiento mal escrita).

```csv
TIPO_PERSONA,NOMBRE,APELLIDO,FECHA_NACIMIENTO,TIPO_DOCUMENTO,DOCUMENTO,EMAIL,TELEFONO
HUMANA,Paula,Vera,1991-04-12,DNI,90310001,paula.vera@demo.donatrack.test,1155550501
HUMANA,Diego,Sosa,1988-09-30,DNI,90310002,diego.sosa@demo.donatrack.test,1155550502
HUMANA,Rocío,Luna,30/02/1990,DNI,90310003,rocio.luna@demo.donatrack.test,1155550503
```

1. Ir a Donantes y tocar «Importar CSV»: se abre «Importar donantes desde un archivo».
2. Elegir el archivo y tocar «Importar».
3. Esperar a que termine o volver más tarde desde la pestaña Importaciones.
4. Abrir el resultado.

**Resultado esperado:** al subirlo, el aviso «Recibimos el archivo. Podés seguir usando el sitio
mientras se importa.». Al terminar, «Terminó la importación de *archivo*.», con dos donantes creados
y una fila con error que se puede descargar. **A confirmar:** el motivo que informa para la fila
inválida, y qué pasa si se sube dos veces el mismo archivo.

### CP-10 · Agregar un camión

- **Qué se prueba:** el alta en la flota (servicio de Logística) desde el sitio.
- **Cuenta:** Administración.

1. Ir a Camiones y tocar «Agregar camión».
2. Completar los datos con una patente que no exista y confirmar.

**Resultado esperado:** el aviso «Agregaste el camión *patente*. Queda disponible para las próximas
rutas.». El camión aparece en la lista.

### CP-11 · Publicar una necesidad

- **Qué se prueba:** que lo que publica una organización se ve en lo público.
- **Cuenta:** Comedor.

1. Ir a Necesidades y tocar «Publicar otra necesidad».
2. Completar los tres pasos y tocar «Publicar necesidad».
3. Cerrar sesión y buscar al comedor en Organizaciones, en lo público.

**Resultado esperado:** el aviso «Publicamos tu necesidad. Ya la ven los donantes y el catálogo
público.». La necesidad aparece entre las del comedor en lo público.

### CP-12 · Confirmar la recepción con foto

- **Qué se prueba:** el cierre de una entrega: la organización confirma, Logística guarda la foto y
  Donaciones da la donación por entregada.
- **Cuenta:** Comedor.
- **Parte de:** el camión en la puerta del comedor. Se gasta al confirmar.
- **Hace falta:** una foto de cajas o bolsas, sin personas.

1. Ir a Entregas. La entrega está en «Para confirmar».
2. Tocar «Confirmar recepción».
3. Subir la foto, escribir un número de remito y tocar «Confirmar recepción».

**Resultado esperado:** la página «Recepción confirmada», con la línea «Le avisamos a *donante*, con
tus fotos y la fecha.». En Entregas, la entrega pasa a «Confirmadas».

### CP-13 · Ver una entrega que no se pudo hacer

- **Qué se prueba:** que la organización se entera de una entrega fallida y de qué sigue.
- **Cuenta:** Escuela.
- **Parte de:** la entrega fallida de hoy.

1. Ingresar como Escuela. El inicio muestra un aviso de la entrega con problema.
2. Abrir el aviso.

**Resultado esperado:** la página de la entrega con problema dice qué pasó, muestra «Qué sigue», donde «Sale de nuevo» dice
«Todavía sin fecha de nueva salida», y el recorrido paso a paso. **A confirmar:** si muestra el motivo cargado, «No había nadie
en la sede para recibir».

### CP-14 · La donante se entera de que su donación llegó

- **Qué se prueba:** la integración por eventos: la confirmación del comedor llega a Donaciones, y de
  ahí a Notificaciones y a Incentivos.
- **Cuenta:** Lucía.
- **Parte de:** CP-12 ya hecho.

1. Ingresar como Lucía y abrir la campanita.
2. Ir a Donaciones y abrir la donación de hoy.
3. Ir a Misiones.

**Resultado esperado:** hay una novedad sin leer sobre la donación recibida. La parte de la donación
que fue al comedor figura como entregada. **A confirmar:** el texto de la novedad y si la entrega
mueve alguna misión.

### CP-15 · Mandar un mensaje de contacto

- **Qué se prueba:** que un mensaje de alguien sin cuenta llega a la bandeja de administración
  (servicio de Notificaciones).
- **Cuentas:** ninguna y Administración.

1. Sin ingresar, ir a Contacto.
2. Elegir «Una entrega» en «Sobre qué es», escribir el mensaje y un correo sintético.
3. Tocar «Enviar mensaje».
4. Ingresar como Administración y abrir Novedades.

**Resultado esperado:** el aviso «Recibimos tu mensaje. Su número es *N*. Te respondemos por
correo.». **A confirmar:** que el mensaje aparece en las novedades de administración.

## Pruebas automáticas

Cada una se corre con un comando y termina con un mensaje. Los casos CA-02 a CA-05 necesitan el
despliegue en Docker Swarm con dos réplicas; CA-01 y CA-06, el entorno de Compose.

| Caso | Qué se prueba | Comando | Antes hace falta | Termina bien si dice |
|---|---|---|---|---|
| CA-01 | Humo, contratos, integración y recorrido completo de una donación entre los cuatro servicios | `./run-preprod-tests.sh` | Java 21, Maven, Docker y Python 3; levanta y baja su propio entorno | «Suite de validación pre-producción APROBADA.» |
| CA-02 | Que cada servicio rechaza un pedido sin token (401), acepta uno de administración (200) y rechaza uno sin permiso (403), y que el gateway pone los encabezados de seguridad | `scripts/swarm/humo-jwt.sh` | Sistema desplegado con la seguridad encendida, y el `.env` de ese despliegue con `PRUEBAS_CLIENT_SECRET` y `CLIENTE_LIVIANO_SECRET` | «La cadena JWT responde 401, 200 y 403 y el gateway pone sus encabezados de seguridad» |
| CA-03 | Que el límite de pedidos se respeta y se comparte entre las dos réplicas del gateway | `scripts/swarm/probar-rate-limit.sh` | Swarm con dos réplicas del gateway y la seguridad apagada (`DONATRACK_SEGURIDAD=false`): la prueba pide sin token y con la seguridad encendida falla | «Las tres demostraciones se cumplieron» |
| CA-04 | Que si una réplica se cae, Swarm la reemplaza y el servicio sigue respondiendo | `scripts/swarm/caos.sh incentivos-service matar` | Swarm con todas las réplicas en marcha | «Todo OK» |
| CA-05 | Que un pedido se puede seguir entre servicios por su identificador de traza | Ver abajo | Swarm con la observabilidad levantada | El mismo identificador aparece en el gateway y en Donaciones |
| CA-06 | Recuperar la contraseña: enlace de un solo uso, y una cuenta que no existe recibe la misma respuesta sin correo | `python scripts/e2e_correo_de_cuenta.py` | Entorno de Compose levantado, y el `.env` de la raíz con `KC_BOOTSTRAP_ADMIN_PASSWORD` y `RABBITMQ_PASS` | Una línea final con `PASS:` y la cantidad, y `FAIL: 0` |

CA-02, CA-03 y CA-04 dejan además un archivo de evidencia en `target/swarm/`.

### CA-05, paso a paso

1. Mandar un pedido con un identificador propio:

   ```bash
   T=$(openssl rand -hex 16)
   docker run --rm --network donatrack_preprod-network curlimages/curl -s -o /dev/null -D - \
     -H "X-Trace-Id: $T" http://api-gateway:8086/api/donaciones/contadores
   ```

2. La respuesta tiene que ser `200` y traer el mismo `X-Trace-Id`.
3. En Grafana, buscar los registros de ese pedido con esta consulta:

   ```logql
   {service_name=~".+"} | trace_id="<el identificador>"
   ```

**Resultado esperado:** aparecen líneas del gateway y de Donaciones con ese identificador, y la traza
muestra el tramo del gateway y el de Donaciones en un solo árbol.

## Lo que este documento no cubre

- **El bien que el sistema no reconoce.** Los datos de demo dejan uno esperando revisión, pero el
  sitio no tiene pantalla para resolverlo: no hay caso.
- **Pedir una corrección o rechazar una organización.** Los botones están en la pantalla; no se
  encontró en el sitio la acción que los guarda. No se incluyen hasta probarlos.
- **Ingresar con Google.** Necesita credenciales reales de Google.
- **La planificación de rutas.** Corre sola a la madrugada; los datos de demo arman la ruta de hoy
  por su cuenta.
- **El resto de las pruebas automáticas** (más de 1.500 en total, contando las unitarias). Corren en
  cada cambio; acá van solo las que tiene sentido mostrar.

## Planilla de ejecución

Se completa al correr cada caso. «Resultado» es Pasó, Falló o No se corrió.

| Caso | Resultado | Fecha | Quién | Entorno | Observaciones |
|---|---|---|---|---|---|
| CP-01 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-01`. |
| CP-02 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-03`. El perfil pide además tildar «Leí y acepto los términos y la política de privacidad». |
| CP-03 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-04`. |
| CP-04 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-05`. Categoría Sostenedor, 3 de 6 insignias y «Llevás 5 de 6». |
| CP-05 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-06`. Falló dos veces en la primera pasada: la pantalla decía «Todavía sin posición del camión» porque Logística responde 403 a `GET /api/entregas/{id}` con la sesión del donante y el cliente se quedaba sin el destino. Corregido: el seguimiento trae el punto del destino (contrato de Logística 1.14.0, campo aditivo). Regrabada con el arreglo: se ven el camión, el depósito y el destino. |
| CP-06 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-10`. Antes del arreglo de esta rama el alta terminaba en una página en blanco: el cliente no mandaba la dirección del depósito (ERR-VAL-210) ni el peso y el volumen por unidad (ERR-VAL-316). La donación se ve en la lista en el acto. |
| CP-07 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-11`. Cuando la corrida deja propuestas en conflicto no aparece «Ver cuáles son»: se aprueba con «Aprobar» en la fila. |
| CP-08 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Tomas `A-07`, `A-08` y `A-14`. |
| CP-09 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-12`. La página del resultado se titula «Importación terminada»: 3 filas leídas, 2 donantes nuevos y 1 fila con error. Motivo informado: «Hay un dato que no pudimos leer: el tipo de persona, el documento o la fecha.». No se probó subir dos veces el mismo archivo. |
| CP-10 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-13`. El formulario pide también la altura. |
| CP-11 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-16`. El formulario es de un solo paso y pide «Por qué hace falta», que es lo que se ve en lo público. |
| CP-12 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-15`. |
| CP-13 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-18`. La página dice «El camión no pudo llegar el 13 de diciembre» y «Todavía sin fecha de nueva salida»; el motivo cargado lo ve la donante en su inicio, no la organización. El seeder deja la entrega sin replanificar: replanificada vuelve a «asignada» en el acto y el aviso no llega a verse. |
| CP-14 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `A-19`. La parte del comedor figura como «Entrega confirmada». |
| CP-15 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Tomas `A-02` y `A-09`. Antes del arreglo de esta rama el envío sin sesión daba 403 (la cookie de sesión del token CSRF no llegaba a salir). El mensaje aparece en las novedades de administración como «Nuevo mensaje de contacto Nº *n*, sobre una entrega». |
| CA-01 | Pasó | 2026-12-13 | Nico | Compose local en la Mac | Toma `B-06`. `run-preprod-tests.sh` necesita `python` en el PATH y corre `mvn clean`, que borra `target/grabacion/`. |
| CA-02 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `B-01`. |
| CA-03 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac, seguridad apagada | Toma `B-02`. |
| CA-04 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Toma `B-03`. `caos.sh` necesita bash 4 o más. |
| CA-05 | Pasó | 2026-12-13 | Nico | Swarm local en la Mac | Tomas `B-04` y `B-04-grafana`. |
| CA-06 | Pasó | 2026-12-13 | Nico | Compose local en la Mac | Toma `B-07`. |
