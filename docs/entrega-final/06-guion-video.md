# Guion del video

> **Reemplazado el 2026-12-14** por el guion de [`video/`](video/README.md), con el motor nuevo. Queda como registro.

> **Estado:** `[PROPOSED]`, escrito el 2026-12-11. Es un borrador para que el grupo lo corrija: nada está
> grabado. Cada integrante pasa su texto a sus palabras antes de grabar la voz; lo que no se cambia sin
> avisar son los hechos, que salen del código de `ENTREGA_7`.

Tiene dos partes, y se usan en días distintos:

- **[Hoja de tomas](#hoja-de-tomas):** qué se graba, en qué orden y qué tiene que quedar a la vista. Es
  para el sábado 12 a la noche.
- **[Bloques](#bloques-en-el-orden-del-video):** quién habla, qué se ve y qué se dice. Es para el domingo
  13, cuando cada uno graba su voz y su cámara.

## Con qué se armó

Ninguna de estas decisiones se vuelve a abrir acá. Si alguna cambia, cambia el guion. Los votos los
contó Tade en el grupo; el resultado no está en el repositorio.

| Tema | Qué se tomó | De dónde sale |
|---|---|---|
| Estructura | Mapa y zoom: el diagrama de componentes es el índice y se vuelve a él entre bloques | Voto del grupo del 2026-12-09 ([01](01-opciones-video.md#c-mapa-y-zoom)) |
| Qué se ve | Material real con marcas: el sitio, el código, los documentos y las láminas, sin diapositivas | Voto del grupo del 2026-12-09 |
| Voces | Hablan los nueve, con cámara durante todo su bloque, en un cuadrado en una esquina | Voto del grupo y pedido de Anush y Ber |
| Reparto | Equitativo: todos dicen más o menos lo mismo | Voto del grupo del 2026-12-09 ([01](01-opciones-video.md#5-reparto-de-los-bloques)) |
| Grabación | Primero la pantalla, sin audio; después la voz | Decidido antes de la votación |
| Montaje | Por código, con una hoja de marcas | Decisión de Tade; el grupo había votado el grabador con zoom automático |
| Duración | Sin tope | Respuesta del profesor en el foro ([03](03-entregables-calendario-preguntas.md#respuestas-del-profesor-en-el-foro)) |
| Diagramas | Las diez láminas hechas para el video; ninguna de secuencia | Decisión del 2026-12-11 ([02](02-diagramas.md#lo-que-se-decidió-y-lo-que-se-hizo)) |
| Demo | Los casos de [04-casos-de-prueba.md](04-casos-de-prueba.md), sobre el sitio desplegado | Respuesta del profesor y reunión del 2026-12-11 |

Tres cosas de la tabla de escenas de [01](01-opciones-video.md#c-mapa-y-zoom) ya no valen y acá están
cambiadas:

- Logística y «un pedido que cruza el mapa» se apoyaban en diagramas de secuencia. Ahora se apoyan en la
  demo, el código y una traza real.
- Las escenas no coincidían con el reparto equitativo. Acá hay un bloque por persona; Tade tiene dos
  cortos.
- No hay minutos. Nadie midió su ritmo, así que cada bloque se mide en palabras: entre 300 y 370 por
  persona, unas 3.000 en total.

## Hoja de tomas

> **Cambio del 2026-12-12 (decisión de Tade):** todo se graba en local, en la Mac de Nico, y lo graba su
> Claude Code solo, con los programas de [12-grabacion.md](12-grabacion.md). Azure no se usa para grabar. Las
> tomas del servidor pasan a un Swarm local; las capturas `K` son páginas generadas desde el código real, no
> el editor; el navegador de las tomas `A` no muestra la barra de direcciones.

### Qué hay que grabar y qué no

| Tipo | Prefijo | Cómo se obtiene | Quién |
|---|---|---|---|
| El sitio en uso | `A` | Video del navegador | El Claude Code de Nico, contra el Swarm local de su Mac |
| Terminal y tableros | `B` | La salida real, reproducida y grabada; Grafana, en video | El Claude Code de Nico, en el Swarm local; dos en Compose |
| Código | `K` | Página generada desde el archivo | `grabar.sh capturas`; Tade ya las sacó |
| Documentos | `D` | Captura fija | `grabar.sh capturas`; `D-06`, Nico con la planilla llena |
| Láminas | `L` | `grabar.sh laminas` las pasa a PNG; Tade ya las sacó | Nadie |

El código, los documentos y las láminas no se graban en video. El zoom y los recuadros se ponen en el
montaje sobre la imagen fija.

### Reglas para todas las tomas

1. 1920 × 1080. El navegador de las tomas `A` es solo la página: sin barra de direcciones, pestañas ni
   avisos del sistema.
2. Sin audio.
3. Un archivo por toma, con el nombre de la tabla: `a05.webm`, `k03.png`.
4. Dos segundos quietos antes del primer clic y después del último. El cursor se mueve despacio.
5. **Ninguna clave en pantalla.** La toma arranca con la sesión ya iniciada, salvo donde el ingreso es
   parte del caso. No se muestra el archivo `.env`, ni la consola de Keycloak, ni un token.
6. Código: mismo tema y mismo tamaño de letra en todas las capturas, solo el archivo. Las genera
   `grabar.sh capturas`.
7. Si un paso sale mal, se corta y se repite la toma entera. Si el caso gasta datos, mirar la columna
   «Se gasta» antes de repetir.

### Antes de grabar

- [ ] El Swarm local está desplegado y con los datos de demo recién cargados ([12](12-grabacion.md#el-orden)).
- [ ] Alguien corrió los quince casos una vez, como ensayo, y después se volvió a cargar todo. El ensayo
      resuelve los «A confirmar» de [04](04-casos-de-prueba.md).
- [ ] Las diez láminas están exportadas a imagen desde una sola PC. Los originales están en
      [`laminas/`](laminas/).
- [ ] El archivo de tres filas de CP-09 está guardado como `donantes-cp09.csv`.
- [ ] Hay una foto de cajas o bolsas, sin personas, para CP-12.
- [ ] Las claves de las cuentas de demo están en el `.env` de la Mac de Nico; nadie las escribe en el chat.
- [ ] Para la toma `B-03`, el despliegue tiene dos copias de cada servicio (`DONATRACK_REPLICAS=2`).
- [ ] Para la toma `B-02` se vuelve a desplegar el Swarm local con la seguridad apagada: ver la nota de la
      tanda B.

### Tanda A: el sitio

En orden de grabación, que no es el del video. El orden cuida tres cosas: se ingresa la menor cantidad de
veces, CP-05 va antes que CP-12 y CP-14 va después.

| Toma | Caso | Cuenta | Qué se hace | Tiene que quedar a la vista | Se gasta | Bloque |
|---|---|---|---|---|---|---|
| `A-01` | CP-01 | Ninguna | Portada; Entregas, cambiando el período; Mapa; Organizaciones | Las cifras de la portada, el mapa con marcas, ningún pedido de ingreso | No | 0, 1 y 9 |
| `A-02` | CP-15, primera parte | Ninguna | Contacto: elegir «Una entrega», escribir y enviar | El aviso con el número del mensaje | No | 7 |
| `A-03` | CP-02 | Una nueva | «Quiero donar», registro, perfil, «Guardar mi perfil» | El inicio de quien dona, con su nombre | No | 2 |
| `A-04` | CP-03 | Lucía | Ir a `/admin-inicio` (sin barra a la vista: el montaje puede rotular la dirección) | «Esta página no es para tu cuenta» | No | 2 |
| `A-05` | CP-04 | Lucía | Donaciones, detalle de una entregada; Misiones | La categoría, las insignias y la misión de constancia en 5 de 6 | No | 8 |
| `A-06` | CP-05 | Lucía | Donación de hoy, «Ver dónde está el camión» | El camión y el estado de la entrega | No, pero va antes de `A-15` | 5 |
| `A-07` | CP-08, paso 1 | Hogar | Ingresar | «Recibimos la solicitud de tu organización» | No | 2 |
| `A-08` | CP-08, pasos 2 y 3 | Administración | Organizaciones, «Aprobar» en la solicitud del Hogar | El aviso de aprobación | Sí: hay una sola solicitud por carga | 2 |
| `A-09` | CP-15, segunda parte | Administración | Novedades | El mensaje de `A-02` | No | 7 |
| `A-10` | CP-06 | Administración | Donaciones, «Registrar donación», completar y confirmar | El aviso y la donación en la lista | No | 3 |
| `A-11` | CP-07 | Administración | Por decidir, Propuestas, «Correr la asignación», «Aprobar» | Los dos avisos y la propuesta que deja de estar pendiente | Una propuesta; hay varias | 4 |
| `A-12` | CP-09 | Administración | Donantes, «Importar CSV», subir el archivo, abrir el resultado | Dos donantes creados y una fila con error | Los tres donantes del archivo | 3 |
| `A-13` | CP-10 | Administración | Camiones, «Agregar camión» | El aviso y el camión en la lista | No | 5 |
| `A-14` | CP-08, paso 4 | Hogar | Ingresar otra vez | El inicio de la organización | No | 2 |
| `A-15` | CP-12 | Comedor | Entregas, «Confirmar recepción», foto y remito | «Recepción confirmada» y la entrega en «Confirmadas» | Sí: el camión en la puerta. Se repone hasta dos veces con `sembrar.sh vivo` | 5 |
| `A-16` | CP-11 | Comedor | Necesidades, «Publicar otra necesidad», tres pasos; cerrar sesión; buscar al comedor en Organizaciones | El aviso y la necesidad en lo público | No | 1 |
| `A-17` | Sin caso | Ninguna | Portada y Entregas, después de `A-15` | La entrega recién confirmada con su foto. **A confirmar en el ensayo** | No | 5 |
| `A-18` | CP-13 | Escuela | Abrir el aviso de la entrega con problema | Qué pasó y «Qué sigue» | No | 5 |
| `A-19` | CP-14 | Lucía | Campanita; donación de hoy; Misiones | La novedad sin leer y la parte del comedor como entregada | No, pero va después de `A-15` | 7 |

En `A-03` la clave se escribe en un campo que la tapa: se puede grabar. En `A-07`, `A-08` y `A-14` el
ingreso es parte del caso; la toma arranca cuando la clave ya está escrita.

### Tanda B: terminal y tableros

| Toma | Caso | Dónde | Qué se corre | Tiene que quedar a la vista | Bloque |
|---|---|---|---|---|---|
| `B-01` | CA-02 | Swarm local | `scripts/swarm/humo-jwt.sh` | La línea final con 401, 200 y 403 | 2 |
| `B-02` | CA-03 | **Swarm local**, con dos copias del gateway y `DONATRACK_SEGURIDAD=false` | `scripts/swarm/probar-rate-limit.sh` | «Las tres demostraciones se cumplieron» | 2 |
| `B-03` | CA-04 | Swarm local, con dos copias | `scripts/swarm/caos.sh incentivos-service matar` | La copia que cae, la que la reemplaza y «Todo OK» | 8 |
| `B-04` | CA-05 | Swarm local; Grafana en `localhost:3000` | El pedido con `X-Trace-Id` y la consulta en Grafana | El mismo identificador en una línea del gateway y en una de Donaciones | 9 |
| `B-05` | Sin caso | Grafana | Tablero general, tablero de RabbitMQ y la lista de alertas | Los paneles con datos de las tomas `A` | 9 |
| `B-06` | CA-01 | PC local, con el entorno de Compose apagado | `./run-preprod-tests.sh` | «Suite de validación pre-producción APROBADA.» | 9 |
| `B-07` | CA-06 | PC local, con Compose levantado | `python scripts/e2e_correo_de_cuenta.py` | La línea final con `PASS:` y `FAIL: 0` | 9 |
| `B-08` | Sin caso | Swarm local; el gateway publicado en `localhost:8086` solo para grabar | La consulta pública `NecesidadesDeUnaCategoria` de [`donaciones-graphql.md`](../arquitectura/contratos/donaciones-graphql.md), con `curl` | La respuesta JSON | 1 |

- **`B-02` no se graba en el servidor.** La prueba pide sin token una ruta que no es pública: con la
  seguridad encendida recibe `401`, lo cuenta como error y no llega a «Las tres demostraciones se
  cumplieron» (`scripts/swarm/README.md:342`, `scripts/swarm/probar-rate-limit.sh:51-52`). El servidor
  público corre con la seguridad encendida y así tiene que quedar. Se graba en un Swarm local desplegado
  con `DONATRACK_REPLICAS=2 DONATRACK_SEGURIDAD=false`.
- **`B-01` pide la seguridad encendida y `B-02` apagada:** son dos despliegues del Swarm local, uno
  después del otro ([12](12-grabacion.md#el-orden)).
- **Tokens y secretos:** el programa de grabación los tapa en la salida (`[token oculto]`); igual, en el
  ensayo se lee la salida de `B-01` y `B-02` antes de dar la toma por buena.
- `B-04` y `B-05` se graban con la sesión de Grafana ya iniciada.
- `B-06` tarda varios minutos: se graba entera y se acelera en el montaje. Al terminar baja su entorno
  con los datos: si las tomas `A` se graban en local, `B-06` va antes de cargar los datos de demo o en
  otra PC. `B-07` va con el entorno local levantado, antes o después de las tomas `A`.
- `B-08` no es un caso de prueba. Si el grupo la quiere en la planilla, hay que sumarla a
  [04](04-casos-de-prueba.md).

### Tanda C: capturas fijas

Rutas desde la raíz del repositorio, en la rama `ENTREGA_7`. `…` abrevia `src/main/java/grupo5`.

| Captura | Archivo | Líneas | Bloque |
|---|---|---|---|
| `K-01` | `cliente-liviano/…/cliente/web/DonanteInicioController.java` | 36 a 46 | 1 |
| `K-02` | El árbol de `cliente-liviano/…/cliente/` con `puertos/`, `rest/` y `maqueta/` abiertas | — | 1 |
| `K-03` | `api-gateway/…/gateway/RutasGateway.java` | 93 a 121 | 1 |
| `K-04` | `api-gateway/src/main/resources/application.yml` | 77 a 89 | 1 |
| `K-05` | `donaciones-service/src/main/resources/graphql/donaciones.graphqls` | 21 a 45 | 1 |
| `K-06` | `donaciones-service/…/donaciones/seguridad/Acceso.java` (6 a 15) y `controllers/impl/DonacionesController.java` (105 a 108), en dos paneles | — | 2 |
| `K-07` | `api-gateway/…/gateway/LimiteDeSolicitudes.java` | 73 a 80 | 2 |
| `K-08` | `donaciones-service/…/donaciones/models/entities/donaciones/Donacion.java` | 114 a 133 | 3 |
| `K-09` | `donaciones-service/…/donaciones/models/entities/donacionesIndependientes/EnTraslado.java` | 9 a 31 | 3 |
| `K-10` | `donaciones-service/…/donaciones/models/algoritmos/AlgoritmoAsignacion.java` | 26 a 45 | 4 |
| `K-11` | `donaciones-service/…/donaciones/models/entities/propuestas/GestorPropuestasDeAsignacion.java` | 54 a 64 y 86 a 110, en dos paneles | 4 |
| `K-12` | `logistica-service/…/logistica/infrastructure/EntregaSolicitadaEventListener.java` | 42 a 55 | 5 |
| `K-13` | `logistica-service/…/logistica/models/entities/entregas/Entrega.java` | 271 a 280 | 5 |
| `K-14` | `donaciones-service/…/donaciones/infrastructure/outbox/LogisticaOutboxRelay.java` | 49 a 58 | 6 |
| `K-15` | `notificaciones-service/…/notificaciones/models/entities/notificaciones/Notificacion.java` | 125 a 144 | 7 |
| `K-16` | `notificaciones-service/…/notificaciones/infrastructure/NotificacionRouter.java` | 23 a 35 | 7 |
| `K-17` | `notificaciones-service/…/notificaciones/services/impl/NotificacionService.java` | 199 a 218 | 7 |
| `K-18` | `incentivos-service/…/incentivos/models/entities/misiones/Mision.java` | 77 a 98 | 8 |
| `K-19` | `incentivos-service/…/incentivos/models/entities/ranking/GestorDeRankings.java` | 19 a 33 | 8 |
| `K-20` | El árbol de la raíz del repositorio, con los módulos y sin ningún archivo `.env` a la vista | — | 9 |

| Captura | Documento | Qué parte | Bloque |
|---|---|---|---|
| `D-01` | `docs/adr/20261028-base-de-datos-por-servicio-en-el-mismo-motor-postgresql.md` | La tabla de alternativas | 0 |
| `D-02` | `docs/arquitectura/contratos/openapi-logistica.yaml`, y el [mapa del sitio](../interfaz/mapa-del-sitio.md) | Una operación del contrato; el mapa entero | 1 |
| `D-03` | Las dos láminas de [casos de uso](07-casos-de-uso.md): `laminas/casos-de-uso-1.png` y `laminas/casos-de-uso-2.png` | Enteras, una después de la otra | 3 |
| `D-04` | `docs/arquitectura/diagramas/donaciones/png/`, el diagrama completo de clases | Entero, sin zoom | 3 |
| `D-05` | `docs/adr/logistica-service/20260630-manejo-de-transiciones-y-ciclo-de-vida-de-entrega.md` | Las alternativas | 5 |
| `D-06` | La planilla de [04](04-casos-de-prueba.md#planilla-de-ejecución), ya completa | Entera | 9 |
| `D-07` | `docs/requerimientos/requerimientos-e6.md` | La tabla de requerimientos por actor (líneas 192 a 213) | 3 |

`D-03` son los casos de uso rehechos el 2026-12-12, con los cuatro tipos de usuario que nombra la voz.
Dejan libre el cuadrado de la cámara, como las demás láminas.

### Láminas

Las diez de [02](02-diagramas.md#lo-que-se-decidió-y-lo-que-se-hizo) están en [`laminas/`](laminas/). Cada
una mide 1920 × 1080 y tiene libre el cuadrado de arriba a la derecha, para la cámara.

| Lámina | Qué muestra | Imagen | Editable |
|---|---|---|---|
| `componentes-entrada` | El mapa: navegador, sitio, gateway, Redis, Keycloak y los cuatro servicios | [svg](laminas/componentes-entrada.svg) | [drawio](laminas/componentes-entrada.drawio) |
| `componentes-datos` | Qué servicio usa PostgreSQL, MongoDB, RabbitMQ y MinIO | [svg](laminas/componentes-datos.svg) | [drawio](laminas/componentes-datos.drawio) |
| `donacion` | Clases de la donación | [svg](laminas/donacion.svg) | [drawio](laminas/donacion.drawio) |
| `donaciones-paquetes` | Los paquetes del dominio de Donaciones | [svg](laminas/donaciones-paquetes.svg) | [drawio](laminas/donaciones-paquetes.drawio) |
| `donaciones-tablas` | Seis tablas de Donaciones | [svg](laminas/donaciones-tablas.svg) | [drawio](laminas/donaciones-tablas.drawio) |
| `logistica-documentos` | Las colecciones `entregas` y `rutas` de Logística | [svg](laminas/logistica-documentos.svg) | [drawio](laminas/logistica-documentos.drawio) |
| `notificaciones-medios` | Persona y sus medios de contacto | [svg](laminas/notificaciones-medios.svg) | [drawio](laminas/notificaciones-medios.drawio) |
| `incentivos-misiones` | La jerarquía de misiones y su fábrica | [svg](laminas/incentivos-misiones.svg) | [drawio](laminas/incentivos-misiones.drawio) |
| `incentivos-ranking` | El ranking mensual | [svg](laminas/incentivos-ranking.svg) | [drawio](laminas/incentivos-ranking.drawio) |
| `despliegue` | Los nodos del Swarm | [svg](laminas/despliegue.svg) | [drawio](laminas/despliegue.drawio) |

Los `.svg` usan la tipografía Inter y, si la PC no la tiene, Segoe UI: si una lámina se ve distinta en
dos máquinas, es por eso. Para el montaje conviene exportarlas a imagen desde una sola PC.

`despliegue` se dibujó antes de sumar el proxy HTTPS: no lo tiene. En el bloque 8 lo dice la voz.

## Bloques, en el orden del video

Cómo leer cada bloque:

- **Se ve** nombra la toma, la captura o la lámina. **Marca** dice qué se resalta. Los segundos y las
  zonas exactas se miden después de grabar.
- El texto entre comillas es lo que se dice. Está escrito para leer en voz alta: frases cortas. Cada uno
  lo cambia hasta que le suene propio.
- **De dónde sale** lista el archivo de cada afirmación. **Si preguntan** junta lo que el video no
  cuenta y en la defensa puede aparecer.

Entre bloque y bloque va una placa de dos segundos: `componentes-entrada` con la zona que sigue resaltada
y el rótulo con el nombre de quien habla.

| # | Quién | Tema | Abre con | Palabras |
|---|---|---|---|---:|
| 0 | Tade | El producto y el mapa | El sitio | 220 |
| 1 | Nico | El sitio, el gateway y GraphQL | Código | 331 |
| 2 | Miri | Ingreso, permisos y límite de pedidos | Una terminal | 369 |
| 3 | Sofi | Quién usa el sistema, y Donaciones | Un documento | 331 |
| 4 | Belén | Asignación | La demo | 320 |
| 5 | Martín | Logística | Una lámina de datos | 313 |
| 6 | Tade | El mensaje que cruza el mapa | El mapa | 151 |
| 7 | Anush | Notificaciones | La campanita | 314 |
| 8 | Ber | Incentivos y despliegue | Una lámina de clases | 328 |
| 9 | Aylén | Tableros, pruebas y cierre | Grafana | 338 |

`[PROPOSED]` El reparto sale de la columna «Equitativo» de [01](01-opciones-video.md#5-reparto-de-los-bloques).
Nadie lo confirmó todavía: cada uno revisa su bloque.

### 0. El producto y el mapa · Tade

**Se ve:** `A-01`, la portada, sin marcas.

> «DonaTrack sigue una donación desde que alguien la ofrece hasta que una organización la recibe. Esta es
> la portada: cualquiera, sin cuenta, puede ver qué se entregó y dónde.»

**Se ve:** `componentes-entrada`, entera. **Marca:** foco en el sitio, después en el gateway, después en
los cuatro servicios.

> «Este es el mapa del sistema y va a ser el índice del video. Adelante está el sitio. El sitio no habla
> con los servicios: le pide todo al gateway. Atrás hay cuatro servicios: Donaciones, Logística,
> Incentivos y Notificaciones. Al costado está Keycloak, que maneja las cuentas.»

**Se ve:** `componentes-datos`. **Marca:** recuadro en cada base, de a una.

> «Cada servicio guarda lo suyo y ninguno lee la base de otro. Donaciones, Incentivos y Notificaciones
> usan PostgreSQL, cada uno con su base. Logística usa MongoDB. Entre ellos se avisan con mensajes, por
> RabbitMQ.»

**Se ve:** `D-01`. **Marca:** recuadro en la fila elegida.

> «Las decisiones de este tamaño están escritas, con lo que se eligió y lo que se descartó. Esta es una:
> una base por servicio dentro del mismo motor. Descartamos una sola base con un esquema por servicio, y
> también un motor distinto para cada uno.»
>
> «Dos más, que se van a ver en todo el video. Los servicios se avisan por mensajes en lugar de
> consultarse todo el tiempo. Y las pantallas se arman en el servidor: no hay una aplicación aparte
> corriendo en el navegador.»
>
> «Los servicios y el sitio están escritos en Java 21 con Spring Boot, y todo corre en contenedores.»

**Se ve:** `componentes-entrada`. **Marca:** zoom al sitio y al gateway.

> «Empezamos por donde entra cualquier persona.»

- **De dónde sale:** `docs/adr/20261028-base-de-datos-por-servicio-en-el-mismo-motor-postgresql.md`
  (aceptada); `docs/adr/logistica-service/20260703-uso-de-rabbitmq-para-la-comunicacion-entre-logistica-y-los-demas-servicios.md`
  (aceptada, descartó el sondeo); `docs/adr/cliente-liviano/20261030-stack-del-cliente-liviano-thymeleaf-htmx-pico-tokens-y-mapas.md`
  (propuesta, descartó una aplicación en React o Vue).
- **Si preguntan:** de los registros de decisión, la mayoría está en estado «propuesta»: solo una persona
  del grupo los pasa a «aceptada». Versiones: Java 21, Spring Boot 4.0.10, PostgreSQL 16, MongoDB 7.0,
  RabbitMQ 3.13 y Keycloak 26 (`pom.xml`, `docker-compose.yml`, `persistencia/Dockerfile`,
  `auth-service/Dockerfile`).

### 1. El sitio, el gateway y GraphQL · Nico

**Se ve:** `K-01`. **Marca:** recuadro en el `return` de la redirección y en la línea que carga los
datos.

> «Esta es una pantalla del sitio vista desde el código. Es un controlador de Spring. Recibe el pedido,
> se fija quién está en la sesión, busca los datos y devuelve una plantilla. El HTML sale armado del
> servidor, con Thymeleaf. Para cambiar un pedazo de la página sin recargarla usamos HTMX.»

**Se ve:** `K-02`. **Marca:** recuadro en `puertos`, después en `maqueta` y en `rest`.

> «El controlador no sabe de dónde vienen los datos. Se los pide a un puerto, que es una interfaz. Cada
> puerto tiene dos implementaciones: una de ejemplo, con datos fijos, y otra que llama a la API. Eso nos
> dejó armar y revisar las pantallas antes de que existiera el servicio de atrás.»

**Se ve:** `A-01`, de Entregas en adelante. **Marca:** rótulo con la dirección, puesto en el montaje (la toma no muestra la barra).

> «Esto es lo público: las entregas, el mapa y las organizaciones. Se ve sin ingresar.»

**Se ve:** `A-16`.

> «Y esta es una organización publicando lo que necesita. Son tres pasos. Cuando termina y cierra la
> sesión, la necesidad ya está en lo público.»

**Se ve:** `K-03`. **Marca:** recuadros numerados: 1 en `limite.para`, 2 en `propagarTraceId`, 3 en
`log.info`.

> «Todo lo que el sitio pide pasa por el gateway. El gateway tiene una tabla fija de rutas: lo que no
> está en la tabla responde 404. Con cada pedido hace tres cosas, que están en este método. Antes de
> pasarlo, lo cuenta contra el límite de pedidos y le pone el identificador de traza. Cuando el servicio
> contesta, deja una línea en el registro.»

**Se ve:** `K-04`. **Marca:** recuadro en la línea de las fotos.

> «Esta es la lista de lo que se puede pedir sin token. Son ocho entradas; todo lo demás pide sesión. La
> más nueva es la de la foto: la foto de una entrega se ve sin cuenta solo si la entrega ya se confirmó.»

**Se ve:** `K-05`, y después `B-08`.

> «La entrega anterior pedía sumar gRPC o GraphQL. Elegimos GraphQL, solo para leer, en Donaciones. Las
> necesidades y las organizaciones son consultas públicas; la de donaciones pide rol. Cada consulta
> tiene un tope de cincuenta resultados por página.»

**Se ve:** `D-02`.

> «La API de cada servicio está descripta en un contrato, y hay una prueba que falla si el código y el
> contrato dejan de coincidir. En la carpeta están también el mapa del sitio y los bocetos de las
> pantallas.»

- **De dónde sale:** `cliente-liviano/README.md:17-21`; `cliente-liviano/AGENTS.md` («Stack y
  pertenencia»); `api-gateway/…/RutasGateway.java:93-121`; `api-gateway/src/main/resources/application.yml:77-89`;
  `donaciones-service/src/main/resources/graphql/donaciones.graphqls:21-45`;
  `docs/requerimientos/requerimientos-e7.md:26`; `OpenApiContractDriftTest` en los cuatro servicios.
- **Si preguntan:** la decisión de GraphQL está en
  `docs/adr/donaciones-service/20261117-graphql-de-solo-lectura-en-donaciones.md` (propuesta); gRPC se
  descartó para esa entrega.

### 2. Ingreso, permisos y límite de pedidos · Miri

**Se ve:** `B-01`. **Marca:** recuadro en cada número, de a uno.

> «La seguridad se resume en tres números: 401, 200 y 403. Sin token, el servicio rechaza el pedido. Con
> un token de administración, lo acepta. Con un token que no tiene permiso, lo rechaza con otro código.
> Esta prueba lo comprueba contra cada servicio.»

**Se ve:** `A-03`.

> «Las cuentas las maneja Keycloak. Cuando alguien se registra, Keycloak crea la cuenta. Después el sitio
> le pide el perfil, crea a la persona en Donaciones y une las dos cosas. Si algo falla en el medio,
> borra a la persona para no dejar un registro a medias.»
>
> «La cuenta nueva nace con el rol de donante. Los roles de organización y de administración no se los
> puede poner nadie por su cuenta.»

**Se ve:** `componentes-entrada`. **Marca:** foco en el navegador, el sitio y Keycloak.

> «El navegador nunca tiene el token. Lleva solo un identificador de sesión. El token queda del lado del
> servidor, en una base del sitio. Por eso la sesión sigue viva si el sitio se reinicia o si hay dos
> copias corriendo. El token dura quince minutos.»

**Se ve:** `A-04`. **Marca:** rótulo con `/admin-inicio`, puesto en el montaje (la toma no muestra la barra).

> «Acá Lucía, que es donante, escribe a mano la dirección del área de administración. No entra.»

**Se ve:** `K-06`. **Marca:** subrayado en cada una de las tres condiciones.

> «El permiso se revisa dos veces. El gateway valida el token y lo deja pasar tal cual. El servicio lo
> vuelve a validar y mira tres cosas: el rol, el permiso puntual y si el dato es de esa persona. En esta
> línea, para ver una donación hay que ser donante, tener el permiso de ver donaciones y que la donación
> sea propia. Administración pasa siempre.»

**Se ve:** `A-07`, `A-08` y `A-14`, seguidas.

> «Con las organizaciones hay un paso más. El Hogar ya tiene cuenta, pero hasta que administración no lo
> aprueba solo ve este cartel. Administración aprueba, y recién ahí el Hogar llega a su inicio.»

**Se ve:** `B-02`, y `K-07` al nombrar los números.

> «Lo último es el límite de pedidos. Con cuenta, el cupo es por cuenta: 300 lecturas y 60 escrituras
> por minuto. Sin cuenta, es por dirección IP: 120 y 30.»
>
> «El contador está en Redis, así que las dos copias del gateway llevan la misma cuenta. Eso es lo que
> muestra esta prueba. Quien se pasa recibe un 429, con el tiempo que tiene que esperar.»
>
> «Si Redis no responde, el gateway deja pasar y avisa. Lo decidimos así para que el contador no pueda
> dejar al sitio sin servicio.»

- **De dónde sale:** `cliente-liviano/…/cuentas/PerfilService.java:27-37`;
  `auth-service/realm/donatrack-realm.json:10,16,54-57`; `cliente-liviano/…/sesion/SesionesJdbcConfig.java:22-35`
  y `docker-compose.preprod.yml:314`; `donaciones-service/…/seguridad/Acceso.java:6-15`;
  `donaciones-service/…/controllers/impl/DonacionesController.java:106`;
  `api-gateway/…/LimiteDeSolicitudes.java:73-80`;
  `docs/adr/20261115-rate-limiting-en-el-api-gateway-por-cuenta-o-por-ip.md:71-79`.
- **Si preguntan:** Keycloak le ganó por poco a un servidor de autorización propio hecho con Spring
  (`docs/adr/auth-service/20261104-proveedor-de-identidad-keycloak.md`, propuesta). La matriz de permisos
  (`docs/arquitectura/seguridad/matriz-permisos.md`) dice de sí misma que es un borrador. Ingresar con
  Google no se muestra: pide credenciales reales.

### 3. Quién usa el sistema, y Donaciones · Sofi

**Se ve:** `D-03` (primero visitante y donante, después organización y administración), y después
`D-07`. **Marca:** foco en cada actor al nombrarlo.

> «El sistema tiene cuatro tipos de usuario. El visitante, sin cuenta, ve las entregas y el mapa. La
> persona donante sigue sus donaciones y recibe avisos. La organización publica lo que necesita y
> confirma lo que recibe, con foto. Y administración carga las donaciones, decide a quién va cada una e
> importa donantes desde un archivo.»

**Se ve:** `A-10`.

> «Todo empieza acá: administración registra una donación. La pantalla responde enseguida, pero el
> trabajo sigue por atrás.»

**Se ve:** `donacion`, y después `K-08`. **Marca:** en la lámina, foco en `Donacion`; en el código,
recuadro en el `if` y en `registrarEvento`.

> «La donación pasa por tres estados: cargada, normalizada y segmentada. Normalizar es llevar lo que
> alguien escribió, por ejemplo "fideos", a una categoría del catálogo. Si ninguna se parece lo
> suficiente, el bien queda para que lo revise una persona.»
>
> «En el código, cada paso es un método de la donación. Si se lo llama en el estado equivocado, da
> error. Y cada paso deja anotado un evento.»

**Se ve:** `donaciones-paquetes`, y después `K-09`.

> «Segmentar es partir esa carga en donaciones independientes, que son las que después se asignan y
> viajan. La carga original no se toca: queda como historia.»
>
> «La donación independiente tiene una vida más larga: en depósito, asignada, lista para entregar, en
> traslado, en la puerta, entregada, fallida o vencida. Acá usamos el patrón State. Cada estado es una
> clase y solo escribe lo que se puede hacer desde ahí. Desde "en traslado" se puede llegar a la puerta,
> confirmar la entrega o registrar que falló. Lo que una clase no escribe, es inválido.»

**Se ve:** `donaciones-tablas`.

> «Las clases del modelo no tienen nada de base de datos. Hay otras clases, las que se guardan, y un
> traductor entre las dos. Así el modelo se prueba sin levantar una base. Las tablas se crean con
> migraciones numeradas.»

**Se ve:** `A-12`. **Marca:** recuadro en la fila con error.

> «Un caso de borde que nos importaba: importar donantes. Este archivo tiene tres filas y una está mal.
> La importación no se corta. Crea los dos donantes que están bien y deja la fila con error para
> descargar.»

**Se ve:** `D-04`.

> «En la carpeta está el diagrama completo del servicio, con todas sus clases. En el video mostramos
> este recorte.»

- **De dónde sale:** `docs/requerimientos/requerimientos-e6.md:192-213`;
  `donaciones-service/…/models/entities/donaciones/Donacion.java:114-133` y `EstadoDonacion.java:3-7`;
  `…/models/normalizacion/NormalizadorSemanticoBien.java:31-45`;
  `…/models/entities/donacionesIndependientes/TipoEstadoDonacion.java` y `EstadoDonacionIndependiente.java:6-44`;
  `…/infrastructure/persistencia/entities/donaciones/DonacionEntity.java:22-23` y
  `…/infrastructure/persistencia/mapper/DonacionesPersistenciaMapper.java:22`;
  `…/services/impl/ImportadorService.java:212-256`.
- **Si preguntan:** las migraciones de Donaciones van de la V1 a la V27. El bien que el sistema no
  reconoce queda esperando revisión, pero el sitio todavía no tiene pantalla para resolverlo
  ([04](04-casos-de-prueba.md#lo-que-este-documento-no-cubre)). El motivo exacto que muestra la fila con
  error se confirma en el ensayo.

### 4. Asignación · Belén

**Se ve:** `A-11`, hasta el primer aviso.

> «Administración no decide a mano a quién va cada donación. Aprieta este botón y el sistema propone.»

**Se ve:** `K-10`. **Marca:** recuadros numerados: 1 en `ordenarNecesidades`, 2 en `filtrarDonaciones`,
3 en `crearPropuestaDesde`.

> «Por atrás corren dos algoritmos. Uno ordena las donaciones según cuántas palabras tienen en común con
> lo que pidió la organización. El otro atiende primero a las organizaciones que menos recibieron en el
> último trimestre.»
>
> «Los dos comparten el mismo esqueleto, que es este método. Recorre las necesidades en orden, busca
> donaciones candidatas y arma la propuesta. Lo que cambia entre uno y otro es cómo ordena y cómo filtra.
> Es el patrón Template Method.»

**Se ve:** `K-10`. **Marca:** recuadro en las dos líneas de `stock`.

> «Hay un detalle acá: el stock. Mientras arma propuestas, el algoritmo va anotando lo que ya prometió,
> sin tocar las donaciones. Así no ofrece dos veces la misma caja en una corrida. La otra opción era
> modificar la donación y después deshacer; la descartamos.»

**Se ve:** `K-11`. **Marca:** recuadro en `consolidar`, y después en el `if` del segundo panel.

> «Un gestor corre los dos algoritmos y junta los resultados. Si los dos proponen algo para la misma
> necesidad, se queda con esas propuestas y les anota que coincidieron los dos; las demás no pasan. Si
> no coinciden en ninguna, quedan todas.»
>
> «Un algoritmo nuevo sería una clase más, con su forma de ordenar y de filtrar: el esqueleto y el
> stock ya están. Hoy el gestor corre dos, así que para sumar un tercero habría que tocarlo también.»

**Se ve:** `A-11`, desde «Aprobar». **Marca:** recuadro en el aviso.

> «El sistema propone, pero no decide. Las propuestas quedan pendientes hasta que alguien de
> administración las mira. Una propuesta termina aprobada o descartada. Al aprobar, las donaciones quedan asignadas a esa organización. Si otra
> propuesta pedía la misma donación, pasa a Conflictos.»

**Se ve:** `componentes-datos`. **Marca:** foco en Donaciones, su base y RabbitMQ.

> «Aprobar tiene que hacer dos cosas: guardar la decisión y pedirle la entrega a Logística. Si la segunda
> fuera una llamada directa y Logística estuviera caída, quedaría una donación asignada que nadie va a
> buscar. Por eso el pedido se guarda en una tabla, en la misma operación que la decisión. De ahí sale
> como mensaje. Cómo sale lo cuenta Tade más adelante.»

- **De dónde sale:** `donaciones-service/…/models/algoritmos/AlgoritmoAsignacion.java:26-45`,
  `AlgoritmoCompatibilidadSemantica.java:25-44` y `AlgoritmoPrioridadSubAtendidos.java:14-25`;
  `…/models/entities/propuestas/GestorPropuestasDeAsignacion.java:54-64`, `EstadoPropuesta.java:3-7`;
  `…/services/impl/LogisticaBroker.java:79`;
  `docs/adr/donaciones-service/20260615-manejo-de-donaciones-por-algoritmo.md`.
- **Si preguntan:** las decisiones están en `20260615-template-method-algoritmo-asignacion.md` y
  `20260615-strategy-gestor-algoritmos.md`. El gestor recibe la lista de algoritmos y hoy corre los dos
  primeros: con un tercero habría que tocar también el gestor
  (`GestorPropuestasDeAsignacion.java:54-58,86-110`). Cada algoritmo arma hasta diez propuestas por
  corrida.

### 5. Logística · Martín

**Se ve:** `logistica-documentos`. **Marca:** foco en `entregas`, después en `rutas`.

> «Logística es el único servicio que no usa una base relacional. Una entrega se guarda como un documento
> de MongoDB, con su historial de estados y sus fotos adentro. Una ruta, con sus paradas adentro. Lo que
> se lee junto, se guarda junto. La versión relacional que hicimos antes sigue en el código, apagada.»

**Se ve:** `K-12`. **Marca:** recuadro en `existsByIdDonacion`.

> «El pedido de entrega llega por una cola. Lo primero que hace Logística es fijarse si ya tiene una
> entrega para esa donación. Si la tiene, ignora el mensaje. Un mensaje repetido no crea dos entregas.»

**Se ve:** `A-13`.

> «Para repartir hacen falta camiones. Acá administración agrega uno.»
>
> «Todas las madrugadas, a las dos, un proceso junta las entregas pendientes y se las manda en lotes a
> un planificador. El planificador las reparte entre los camiones según el peso y el volumen, y contesta
> más tarde con una llamada de vuelta. Hoy ese planificador es simulado, y el orden de las paradas es
> simple, no geográfico.»

**Se ve:** `K-13`, y después `D-05`. **Marca:** recuadro en el `if`.

> «La entrega tiene siete estados. Acá no usamos State. Lo evaluamos y preferimos métodos en la propia
> entrega, cada uno con su control. Este solo deja llegar a la puerta a una entrega que está en traslado.
> Donaciones lo resolvió con State y Logística no; cada decisión tiene su registro.»

**Se ve:** `A-06`.

> «Para quien dona, esto se ve así: Lucía abre su donación de hoy y ve dónde está el camión.»

**Se ve:** `A-15`, y después `A-17`. **Marca:** recuadro en la foto.

> «Y para la organización: el camión está en la puerta del comedor. Confirma, sube una foto y el número
> de remito. La foto la guarda Logística en un almacén de archivos privado. Desde que la entrega está
> confirmada, esa foto es pública.»

**Se ve:** `A-18`.

> «No todas llegan. En la escuela no había nadie. La organización lo ve en su inicio, con lo que pasó y
> lo que sigue.»
>
> «En los dos casos Logística publica un aviso: entrega exitosa o entrega fallida. Quién lo escucha es
> lo que viene ahora.»

- **De dónde sale:** `logistica-service/…/infrastructure/persistencia/mongo/documents/EntregaDocument.java:21,58,69`
  y `RutaDocument.java:21,44`; `docs/adr/logistica-service/20261025-persistencia-documental-de-logistica-en-mongodb.md`
  (propuesta); `…/infrastructure/EntregaSolicitadaEventListener.java:42-55`;
  `…/schedulers/PlanificadorDeEntregas.java:21`; `…/models/entities/entregas/EstadoEntrega.java:3-13` y
  `Entrega.java:271-280`; `docs/adr/logistica-service/20260630-manejo-de-transiciones-y-ciclo-de-vida-de-entrega.md`
  (aceptada); `…/infrastructure/LogisticaEventPublisher.java:141-151`;
  `docs/specs/active/SPEC-12-fotos-de-recepcion-publicas-al-confirmar.md`.
- **Si preguntan:** el planificador simulado está en
  `…/infrastructure/clients/ProveedorExternoPlanificacionSimulado.java`; el reparto por peso y volumen,
  en `…/models/entities/planificacion/AsignadorDeEntregasPorDimension.java` (lo llama
  `PlanificadorDeRutas.java:48`); los lotes se cortan por cantidad (`GeneradorLotesSimple.java`) y el
  orden de las paradas está en `AlgoritmoOrdenadorSimple.java`. La planificación de la madrugada no se muestra: los datos de demo
  arman la ruta de hoy por su cuenta. Qué muestra el seguimiento para la parte que fue a la escuela se
  confirma en el ensayo.

### 6. El mensaje que cruza el mapa · Tade

**Se ve:** `componentes-datos`. **Marca:** recuadro 1 en Donaciones, 2 en RabbitMQ, 3 en Logística.

> «Volvamos un paso. Cuando administración aprobó la propuesta, Donaciones no le habló a Logística.
> Guardó el pedido en una tabla.»

**Se ve:** `K-14`. **Marca:** recuadro en `@Scheduled` y en `@SchedulerLock`.

> «Este proceso revisa esa tabla cada pocos segundos y manda lo pendiente a RabbitMQ. Si falla,
> reintenta, hasta cinco veces. Con dos copias de Donaciones corriendo, un candado hace que solo una lo
> ejecute a la vez. Es el patrón outbox. Lo usamos para los pedidos a Logística y para los avisos que
> salen de Incentivos.»

**Se ve:** `componentes-datos`. **Marca:** el camino de vuelta, con recuadros 1 a 4: Logística,
Donaciones, Notificaciones e Incentivos.

> «Cuando el comedor confirmó, el camino fue al revés. Logística avisó "entrega exitosa". Donaciones lo
> escuchó, dio la donación por entregada y publicó "donación recibida". Ese aviso lo escuchan dos
> servicios que no se conocen entre sí: Notificaciones e Incentivos.»
>
> «Los mensajes tienen su contrato escrito, igual que la API. Y cada pedido lleva un identificador que
> pasa de un servicio al otro, también dentro de los mensajes. Con eso después se lo puede seguir.»

- **De dónde sale:** `donaciones-service/…/infrastructure/outbox/LogisticaOutboxRelay.java:49-58`;
  `donaciones-service/src/main/resources/db/migration/V12__logistica_outbox_idempotencia.sql:25-35`;
  `incentivos-service/…/infrastructure/outbox/OutboxIncentivosRelay.java:35,59`;
  `docs/arquitectura/eventos-amqp.md:80-103`; `docs/arquitectura/contratos/schemas/`;
  `docs/arquitectura/logging-trazabilidad.md:59-66,93`.
- **Si preguntan:** el proceso corre cada diez segundos por defecto (`LogisticaOutboxRelay.java:53`) y
  cada uno en el despliegue (`docker-compose.preprod.yml:138`). No todo sale por outbox. Los avisos de la carga (donación segmentada) se mandan
  después de confirmar la operación, sin tabla: si el servicio se cae justo ahí, ese aviso se pierde.
  Está anotado en `donaciones-service/…/infrastructure/events/DonacionesEventPublisher.java:90-94`.
  Logística tampoco tiene outbox. La decisión general está en
  `docs/adr/20260901-patron-transactional-outbox-para-consistencia-eventual.md` (propuesta).

### 7. Notificaciones · Anush

**Se ve:** `A-19`, la campanita. **Marca:** recuadro en la novedad.

> «Esto es lo que ve Lucía un rato después de que el comedor confirmó: una novedad en la campanita.
> Nadie del comedor le escribió. El aviso lo armó Notificaciones cuando le llegó el mensaje.»

**Se ve:** `notificaciones-medios`. **Marca:** foco en `MedioDeContacto` y sus dos subclases.

> «Notificaciones avisa cuando una donación llega o vence, cuando alguien cumple una misión o sube de
> categoría, y cuando termina una importación. Para eso tiene su propia copia de las personas, con sus
> medios de contacto: correos y teléfonos. Uno está marcado como preferido.»
>
> «La copia se mantiene sola: cada vez que una persona cambia en Donaciones, llega un mensaje y
> Notificaciones la actualiza. No le pregunta nada a Donaciones para mandar un aviso.»

**Se ve:** `K-15`. **Marca:** recuadro en el `for` y en el `return`.

> «Para avisar, prueba los medios en orden, empezando por el preferido. Con el primero que funciona,
> termina. Si ninguno funciona, la notificación queda como fallida.»

**Se ve:** `K-16`.

> «La notificación no pregunta qué tipo de medio tiene adelante. Le dice "mandá esto" y el medio llega
> a esta clase, que elige el canal. Si es un correo, va por correo. Si es un teléfono, va por WhatsApp o
> por SMS, según su tipo.»
>
> «Los envíos de verdad hoy están simulados. Hay un adaptador por canal, y falta conectar un
> proveedor.»

**Se ve:** `K-17`. **Marca:** recuadro en la consulta.

> «RabbitMQ puede entregar el mismo mensaje dos veces. Para no avisar dos veces, antes de procesar
> anotamos el identificador del mensaje en una tabla. Si ya estaba, lo ignoramos. Esta consulta hace las
> dos cosas en un solo paso.»
>
> «Si un mensaje falla, no se pierde: va a una cola aparte, y hay una alerta que avisa cuando esa cola
> tiene algo.»

**Se ve:** `A-02`, y después `A-09`.

> «Notificaciones también recibe los mensajes de contacto. Cualquiera, sin cuenta, puede escribir. Para
> que nadie abuse hay un tope: cinco mensajes por hora por correo y veinte por día por dirección IP. El
> mensaje le llega a administración.»
>
> «Además de Donaciones y de Incentivos, escucha a Keycloak, que le pide mandar los correos para
> recuperar una cuenta.»

- **De dónde sale:** `notificaciones-service/…/models/entities/notificaciones/Notificacion.java:125-161`;
  `…/infrastructure/NotificacionRouter.java:10-36`; `…/infrastructure/adapters/` (los tres `*Simulado`);
  `…/services/impl/NotificacionService.java:199-218`; `…/config/RabbitMQConfig.java:36-37,48-55`;
  `observabilidad/grafana/provisioning/alerting/donatrack-alertas.yaml:10`;
  `…/services/impl/ContactoService.java:44-45`; `…/infrastructure/amqp/` (los tres `*EventListener`);
  `…/models/entities/personas/Correo.java:14-15` y `Telefono.java:17-18`.
- **Si preguntan:** la copia de personas llega por `persona.sincronizada`
  (`…/infrastructure/amqp/DonacionEventListener.java:110-118`) y los tipos de aviso están en
  `…/models/entities/notificaciones/eventos/`. En esa carpeta hay un cuarto oyente, `NotificacionRabbitListener`, de una cola
  anterior (`cola.eventos.notificaciones`): sigue en el código. Un mensaje que llega sin identificador
  se procesa sin revisar si está repetido
  (`NotificacionService.java:203-206`). Los textos de los avisos están escritos en cada tipo de evento;
  no hay motor de plantillas. El texto exacto de la novedad y si el mensaje de contacto aparece en
  Novedades se confirman en el ensayo.

### 8. Incentivos y despliegue · Ber

**Se ve:** `incentivos-misiones`. **Marca:** foco en `Mision`, después en las cuatro subclases.

> «El mismo aviso le llega a Incentivos. Incentivos lleva las misiones de cada donante. Hay cuatro tipos
> de misión, y todos heredan de una clase que tiene la parte común.»

**Se ve:** `K-18`. **Marca:** recuadro en `calcularNuevoProgreso`.

> «La parte común es este método. Si la misión ya está cumplida, no hace nada. Si no, calcula el
> progreso y, si llegó al objetivo, la completa y entrega la insignia. Lo único que escribe cada tipo de
> misión es cómo se calcula su progreso.»
>
> «Hay tres categorías de donante: Colaborador, Sostenedor y Transformador. Cada una tiene dos misiones,
> y las seis las crea una fábrica. Cuando alguien completa las de su categoría, sube a la siguiente.»

**Se ve:** `A-05`, la parte de Misiones.

> «Así lo ve Lucía: es Sostenedora, tiene sus insignias y va en cinco de seis en la misión de
> constancia, que pide donar seis meses seguidos.»
>
> «Cuando alguien gana una insignia, Incentivos le avisa además a un flujo de n8n pensado para
> publicarla en redes. Hoy ese flujo está en modo de prueba.»

**Se ve:** `incentivos-ranking`, y después `K-19`.

> «El último día de cada mes se calcula el ranking. Entran los donantes que completaron alguna misión
> ese mes. Se ordenan por misiones completadas y, si empatan, por cantidad de donaciones.»

**Se ve:** `despliegue`. **Marca:** foco en el nodo, después en las copias de un servicio.

> «Incentivos es también el servicio que usamos para probar el despliegue. Todo corre en contenedores,
> sobre Docker Swarm, en un solo servidor. Cuántas copias hay de cada servicio se elige al desplegar:
> acá, el sitio, el gateway y los cuatro servicios tienen dos cada uno.»

**Se ve:** `B-03`. **Marca:** recuadro en la copia que cae y en «Todo OK».

> «Acá matamos una copia de Incentivos mientras le seguimos mandando pedidos. Swarm se da cuenta y
> levanta otra. Mientras tanto atiende la copia que quedó.»
>
> «El plan original era Kubernetes. Lo revisamos y lo cambiamos por Swarm: para un solo servidor era
> más de lo que necesitábamos.»

**Se ve:** `despliegue`, entera. El párrafo del servidor en la nube se sacó el 2026-12-12: la demo se
graba en local ([12](12-grabacion.md)). Vuelve solo si el despliegue público anda antes del montaje
([05](05-despliegue-azure.md)).

- **De dónde sale:** `incentivos-service/…/models/entities/misiones/Mision.java:77-98` y sus cuatro
  subclases; `…/misiones/factory/MisionFactory.java:17-60`; `…/infrastructure/IncentivosEventosListener.java:70-98`;
  `…/infrastructure/schedulers/RankingMensualJob.java:29`; `…/models/entities/ranking/GestorDeRankings.java:19-33`;
  `docker-stack.override.yml:16`; `scripts/swarm/README.md:68,385-393`;
  `docs/adr/20261118-despliegue-en-docker-swarm-de-un-nodo-con-replicas.md` y
  `docs/adr/20261211-proxy-https-y-volumenes-en-el-despliegue-publico-de-swarm.md` (propuestas).
- **Si preguntan:** las categorías están en `…/models/entities/donante/CategoriaDonante.java` y el
  ascenso en `DonanteIncentivos.java:138-142`; lo de n8n, en `n8n/README.md:3`. Que la misión de
  constancia sea la de seis meses seguidos (`MisionRacha`, `MisionFactory.java:43`) se confirma en el
  ensayo, mirando el texto de la misión en pantalla. El ranking se calcula en
  memoria. Hay un registro de decisión que proponía hacerlo
  con SQL (`docs/adr/incentivos-service/20260901-computo-escalable-de-ranking-mensual-con-funciones-de-ventana-sql.md`)
  y no se implementó. La frase «para un solo servidor era más de lo que necesitábamos» resume la
  decisión: quien la diga, que lea antes el registro. En la corrida guardada del 2026-11-24, al matar una
  copia fallaron 0 de 18 pedidos; lo que se dice en el video es lo que muestre la toma.

### 9. Tableros, pruebas y cierre · Aylén

**Se ve:** `B-05`, el tablero general.

> «Con el sistema corriendo, esto es lo que miramos. Cada servicio manda sus métricas, sus registros y
> sus trazas a un mismo lugar, y Grafana los muestra. Hay un tablero general, uno por servicio y dos de
> RabbitMQ.»

**Se ve:** `B-04`. **Marca:** recuadro en el identificador, en las dos líneas.

> «Esta es la prueba que más usamos. Mandamos un pedido con un identificador nuestro. Después buscamos
> ese identificador y aparecen juntas las líneas del gateway y las de Donaciones. Cuando algo falla, así
> sabemos en qué servicio fue.»

**Se ve:** `B-05`, la lista de alertas.

> «Hay alertas para cuatro cosas: mensajes que no se pudieron procesar, pedidos rechazados por el
> límite, el contador del límite caído y servicios que se reinician solos.»

**Se ve:** `B-06`, acelerada, y el final de `B-07`.

> «Las pruebas. Esta corrida levanta el sistema completo en contenedores y sigue una donación por los
> cuatro servicios, de punta a punta. Esta otra prueba recuperar una contraseña: que el enlace sirva
> una sola vez y que una cuenta que no existe reciba la misma respuesta, para no revelar quién está
> registrado.»
>
> «En total hay más de cuatro mil pruebas automáticas. Las más chicas prueban una clase. Otras prueban
> que nadie se saltee las capas. Otras, que la API coincida con su contrato. Corren solas en cada
> cambio, antes de integrarlo. En ese mismo paso se revisan el formato y la calidad del código.»

**Se ve:** `D-06`.

> «Para esta entrega escribimos además quince casos sobre el sitio y seis automáticos. Son los que
> fueron apareciendo en el video. Esta es la planilla, con el resultado de cada uno.»

**Se ve:** `K-20`.

> «El repositorio tiene un módulo por servicio, uno para el sitio, uno para el gateway, una biblioteca
> común y uno de pruebas de integración. Por dentro, todos los servicios se ordenan igual:
> controladores, servicios, modelo e infraestructura.»

**Se ve:** `componentes-entrada`, entera, y después la portada de `A-01`.

> «Qué quedó afuera. Los envíos de correo y de WhatsApp están simulados. El orden de las paradas de una
> ruta no es geográfico. Y un bien que el sistema no reconoce queda esperando revisión, pero todavía no
> hay pantalla para resolverlo.»
>
> «En el correo de la entrega están los cuatro enlaces: la carpeta con la documentación, el
> repositorio, el sitio y este video.»

- **De dónde sale:** `docker-compose.preprod.yml:561-585`; `observabilidad/grafana/dashboards/` (nueve
  tableros); `observabilidad/grafana/provisioning/alerting/donatrack-alertas.yaml:10,66,116,171`;
  `ArchitectureFitnessTest` y `OpenApiContractDriftTest` en los cuatro
  servicios; `.github/workflows/main.yml`; `pom.xml:12-21`;
  `docs/arquitectura/principios-diseno-arquitectura.md:69`.
- **Si preguntan:** «más de cuatro mil» sale de contar las anotaciones `@Test` del código el 2026-12-11:
  4.117. El portal de pruebas todavía dice «más de 1.500», con un recuento del 2026-10-14. El script de la base que pide la consigna está en `persistencia/entrega/`:
  la estructura de PostgreSQL y el volcado con datos que deja `scripts/base-de-datos/volcar.sh`. La
  estructura sale de las migraciones de cada servicio (`*/src/main/resources/db/migration/`) y los datos, del
  cargador de `demo/seeder/`. Las tomas de Grafana se graban sobre el despliegue: el entorno local de Compose no
  trae los tableros.

## Cobertura

### La consigna

| Parte del video que pide la consigna | Dónde está |
|---|---|
| Requerimientos, diseño, decisiones y stack, mostrando documentación | Requerimientos en el bloque 3 (`D-03` y `D-07`); decisiones y stack en el 0 (`D-01`); láminas en los bloques 0, 3, 5, 7 y 8; otro registro de decisión en el 5 (`D-05`); contrato de la API y mapa del sitio en el 1 (`D-02`) |
| Demo del producto desplegado | Tomas `A` en los bloques 0 a 5, 7, 8 y 9 |
| Recorrida por el código: arquitectura, integración, persistencia y organización | Arquitectura en 1 y 2; integración en 4, 6 y 7; persistencia en 3 y 5; organización en 9 |

### Los casos de prueba

Los quince casos del sitio y los seis automáticos tienen toma.

| Caso | Toma | Bloque | Caso | Toma | Bloque |
|---|---|---|---|---|---|
| CP-01 | `A-01` | 0, 1 y 9 | CP-12 | `A-15` | 5 |
| CP-02 | `A-03` | 2 | CP-13 | `A-18` | 5 |
| CP-03 | `A-04` | 2 | CP-14 | `A-19` | 7 |
| CP-04 | `A-05` | 8 | CP-15 | `A-02`, `A-09` | 7 |
| CP-05 | `A-06` | 5 | CA-01 | `B-06` | 9 |
| CP-06 | `A-10` | 3 | CA-02 | `B-01` | 2 |
| CP-07 | `A-11` | 4 | CA-03 | `B-02` | 2 |
| CP-08 | `A-07`, `A-08`, `A-14` | 2 | CA-04 | `B-03` | 8 |
| CP-09 | `A-12` | 3 | CA-05 | `B-04` | 9 |
| CP-10 | `A-13` | 5 | CA-06 | `B-07` | 9 |
| CP-11 | `A-16` | 1 | | | |

Tres tomas no tienen caso: `A-17`, `B-05` y `B-08`.

## Lo que falta decidir

1. **Cada uno confirma su bloque.** El reparto es una propuesta.
2. **Dónde va la cámara sobre el sitio.** Las láminas dejan libre arriba a la derecha. En el sitio, esa
   esquina tiene el menú y la campanita: en las tomas `A` la cámara tendría que ir abajo.
3. ~~Desde qué PC se exportan las láminas a imagen.~~ Resuelto el 2026-12-12: salieron todas de la PC de
   Tade con `grabar.sh laminas`.
4. ~~Quién graba las tomas `B`.~~ Resuelto el 2026-12-12: todas las graba el Claude Code de Nico en el
   Swarm local ([12](12-grabacion.md)).
5. ~~Quién saca las capturas `K` y `D`.~~ Resuelto el 2026-12-12: las genera `grabar.sh capturas`.
6. **Quién monta.** El calendario lo tiene sin asignar.
