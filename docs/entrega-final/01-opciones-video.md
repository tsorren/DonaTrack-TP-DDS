# Opciones para el video de la entrega final

> **Estado:** `[PROPOSED]`: opciones para votar. Los tiempos son una propuesta: la duración la define
> el profesor (ver [preguntas](03-entregables-calendario-preguntas.md#preguntas-al-profesor)).
> Las maquetas de cada opción están en <https://claude.ai/artifact/Nz1eef5fdYi1W44YRJcFhg>.

## 1. Estructura del video

Las tres opciones cubren las tres partes de la consigna (diseño y documentos, demo, código) y cambian el
orden. Cada tabla trae los tiempos por escena para un video de 30, 20 y 15 minutos.

### A. Recorrido de una donación

El video sigue una sola donación desde que se carga hasta que llega a la entidad. En cada parada se ven
juntos el requisito, el diseño y su decisión, la pantalla y el código de ese tramo.

| Escena | Qué se muestra | 30 | 20 | 15 |
|---|---|---:|---:|---:|
| Apertura | Qué es DonaTrack, quiénes somos y el recorrido | 0:45 | 0:30 | 0:30 |
| Requerimientos, decisiones y stack | Casos de uso por actor, las decisiones de arquitectura con sus alternativas y una placa con las tecnologías | 2:15 | 1:30 | 1:00 |
| Parada 1 · Cargar la donación | Caso de uso de carga; agregado Donación; pantalla del donante; controlador, servicio, repositorio y su tabla | 4:00 | 3:00 | 2:00 |
| Parada 2 · Normalizar y segmentar | Regla de normalización; ítems normalizados y segmentadores; la donación ya partida en administración | 3:00 | 2:00 | 1:30 |
| Parada 3 · Proponer la asignación | Necesidades de las entidades; algoritmos de asignación; aprobar una propuesta en pantalla | 4:30 | 3:00 | 2:30 |
| Parada 4 · Entregar | Secuencia de la aprobación a la entrega; proveedores de logística, outbox y RabbitMQ; ruta y recepción; documentos en MongoDB | 5:30 | 3:30 | 2:30 |
| Parada 5 · Avisar y premiar | Hechos que consumen Incentivos y Notificaciones; misiones y canales; el aviso al donante | 4:00 | 2:30 | 2:00 |
| Lo que sostiene el recorrido | Ingreso con SSO, gateway y límite de pedidos; despliegue; tablero y traza de la misma donación | 4:30 | 3:00 | 2:15 |
| Cierre | Organización del repositorio, pruebas, qué quedó afuera y los cuatro enlaces | 1:30 | 1:00 | 0:45 |
| **Total** | | **30:00** | **20:00** | **15:00** |

- **A favor:** la integración entre servicios queda a la vista, que es donde la consigna pide poner el
  foco al recorrer el código. Cada concepto aparece una sola vez, con su diagrama, su pantalla y su
  código en el mismo minuto. Cada parada tiene dueños claros.
- **En contra:** las tres partes de la consigna quedan mezcladas; hace falta una marca fija en pantalla
  que diga qué parte se está viendo y un índice con tiempos. Quien narra una parada tiene que preparar
  diagrama, demo y código. Lo que no está en el camino de la donación entra aparte o queda afuera.
  Las decisiones de arquitectura comparten escena con requerimientos y stack: tienen menos tiempo que en B.

### B. Tres actos

El video copia el orden de la consigna: primero todo el diseño, después toda la demo y al final todo el
código.

| Escena | Qué se muestra | 30 | 20 | 15 |
|---|---|---:|---:|---:|
| Apertura | Qué es DonaTrack y quiénes somos | 0:45 | 0:30 | 0:30 |
| Acto 1 · Requerimientos y casos de uso | Actores y casos de uso principales | 2:00 | 1:30 | 1:00 |
| Acto 1 · Componentes y decisiones | Diagrama de componentes y decisiones de arquitectura con sus alternativas | 2:30 | 1:45 | 1:15 |
| Acto 1 · Modelo de objetos | Dos agregados elegidos | 2:15 | 1:30 | 1:05 |
| Acto 1 · Modelo de datos | Una base por servicio: relacional en tres y documental en Logística | 1:30 | 1:00 | 0:45 |
| Acto 1 · Despliegue | Diagrama de despliegue | 1:00 | 0:35 | 0:25 |
| Acto 1 · Stack | Tecnologías y para qué se usa cada una | 1:00 | 0:40 | 0:30 |
| Acto 2 · El donante carga y sigue su donación | Pantallas del donante | 2:15 | 1:30 | 1:10 |
| Acto 2 · Administración aprueba una propuesta | Asignaciones y propuesta aprobada | 2:15 | 1:30 | 1:10 |
| Acto 2 · Entrega y recepción | Seguimiento y confirmación de la entidad | 2:00 | 1:20 | 1:00 |
| Acto 2 · Incentivos y avisos | Misiones y notificaciones | 1:15 | 0:50 | 0:35 |
| Acto 2 · Tablero y alerta | Observabilidad en vivo | 1:15 | 0:50 | 0:35 |
| Acto 3 · Organización y capas | Módulos del repositorio y capas de un servicio | 1:45 | 1:10 | 0:50 |
| Acto 3 · Integración entre servicios | Eventos, outbox, proveedores de logística | 2:45 | 1:50 | 1:25 |
| Acto 3 · Persistencia | Mapeo relacional, migraciones y documentos | 2:15 | 1:30 | 1:10 |
| Acto 3 · Seguridad y gateway | Tokens, rutas y límite de pedidos | 1:15 | 0:50 | 0:35 |
| Acto 3 · Pruebas | Pruebas de integración y de punta a punta | 1:00 | 0:40 | 0:30 |
| Cierre | Qué quedó afuera y los cuatro enlaces | 1:00 | 0:30 | 0:30 |
| **Total** | | **30:00** | **20:00** | **15:00** |

- **A favor:** calza uno a uno con la consigna. Se produce en tres frentes en paralelo y la demo se graba
  de una sola vez. Es el más fácil de recortar.
- **En contra:** el primer acto son unos diez minutos seguidos de documentos, que es donde más riesgo hay de
  repetir la crítica de la entrega 7. El mismo tema se ve tres veces, separado por varios minutos. Con
  nueve voces en tres actos, a varios les toca hablar de algo que no hicieron.

### C. Mapa y zoom

El diagrama de componentes es la pantalla de inicio. El video entra por zoom a cada servicio, lo recorre y vuelve al
mapa. Cada capítulo abre con un material distinto.

> Es la opción elegida. La tabla de abajo es la de la votación: el [guion](06-guion-video.md) la reemplaza, con un
> bloque por persona, sin diagramas de secuencia y medido en palabras.

| Escena | Qué se muestra | 30 | 20 | 15 |
|---|---|---:|---:|---:|
| Apertura sobre el mapa | Producto, requerimientos por actor, decisiones de arquitectura con sus alternativas y stack, señalados sobre el diagrama de componentes | 2:30 | 1:45 | 1:15 |
| Zoom a Donaciones | Manda el modelo de objetos: agregados, estados de la donación y cómo se guardan | 5:00 | 3:15 | 2:30 |
| Zoom a Logística | Manda la secuencia: de la aprobación a la entrega, con documentos en MongoDB | 4:30 | 3:00 | 2:15 |
| Zoom a Incentivos | Manda la demo: misiones y ranking | 3:00 | 2:00 | 1:30 |
| Zoom a Notificaciones | Manda el código: canales y adaptadores | 3:00 | 2:00 | 1:30 |
| Zoom a la entrada | Cliente liviano, gateway y autenticación: ingreso, pantallas y controladores | 4:30 | 3:00 | 2:15 |
| Un pedido que cruza el mapa | Integración: eventos, outbox y la traza de un pedido de punta a punta | 3:30 | 2:15 | 1:45 |
| Debajo del mapa | Despliegue y observabilidad | 3:00 | 2:00 | 1:30 |
| Cierre | Organización del repositorio, qué quedó afuera y los cuatro enlaces | 1:00 | 0:45 | 0:30 |
| **Total** | | **30:00** | **20:00** | **15:00** |

- **A favor:** cada integrante habla del servicio que más conoce. El mapa orienta todo el tiempo y el
  zoom tiene un motivo. Sirve de índice: los capítulos se pueden marcar con tiempos.
- **En contra:** lo que cruza servicios se parte, por eso lleva un capítulo propio de integración. Cinco
  capítulos de servicio con la misma forma cansan: cada uno tiene que abrir con otro material. La demo queda
  repartida entre capítulos. Las decisiones de arquitectura van dentro de la apertura: tienen menos
  tiempo que en B.

## 2. Qué se ve en pantalla

| Opción | Idea | A favor | En contra |
|---|---|---|---|
| 1. Material real con marcas | No hay diapositivas. Se graba el documento de Drive, el diagrama y el editor de código tal como son; encima van solo las marcas (zoom, recuadro, foco). Las placas quedan para abrir cada bloque. | Es lo que pide la consigna. No hay nada que pueda verse armado con plantilla. Es el que menos horas de diseño lleva. | Los documentos y diagramas tienen que estar prolijos antes de grabar. Un documento con mucho texto se lee mal en pantalla. Menos control del ritmo. |
| 2. Láminas con la marca del producto | Entre la demo y el código van láminas con el verde y el crema del cliente liviano. Cada tipo de contenido tiene su propia composición. | El video y el producto se ven como una sola cosa. Se decide todo lo que aparece. Resume mejor una decisión. | Es el formato que el profesor criticó. Lleva horas de diseño por lámina. Aleja la documentación real. |
| 3. Pizarra que se arma | Cada diagrama aparece de a una pieza, al ritmo de la voz; lo que falta se ve en gris. El código entra al lado de la pieza que implementa. | Responde a la crítica de que un diagrama no se entiende de un vistazo. Obliga a explicarlo en orden. | Es el más caro de editar. Pide diagramas exportados en capas. Rinde para cinco o seis diagramas. |

Se pueden combinar: una base para todo el video y la pizarra solo para los diagramas más cargados.

## 3. Recursos y transiciones

Valen para cualquier opción. Cada recurso tiene un solo uso.

| Recurso | Para qué |
|---|---|
| Zoom | Pasar de la vista general al detalle y volver. |
| Foco | Oscurecer todo menos la zona de la que se habla, cuando hay que mantener el contexto. |
| Recuadro numerado | Marcar un elemento que la voz nombra por su número. |
| Armado por pasos | Mostrar un diagrama de a una pieza. |
| Pantalla partida | Poner la pieza del diagrama al lado de su código, unidos por una línea. |
| Minimapa y rótulo | Decir en qué servicio se está y quién habla. |

Reglas propuestas:

1. Una sola marca en pantalla por vez, siempre en el mismo color.
2. El zoom dura lo que dura la frase y vuelve a la vista general antes de cambiar de tema.
3. Nada de texto en pantalla que la voz no nombre.
4. Si un diagrama no se lee a pantalla completa en una notebook, se parte en dos antes de grabar.
5. Rótulo con nombre y tema cada vez que cambia quien habla.

| Transición | Cuándo |
|---|---|
| Corte directo | Dentro de un mismo tema. |
| Zoom de entrada o salida | Al pasar de la vista general al detalle y al volver. |
| Placa de dos segundos | Al cambiar de bloque o de persona. |
| Aceleración | Esperas: un despliegue, una carga de datos. |
| Fundido | Solo al abrir y al cerrar el video. |
| Barridos, giros, rebotes | No se usan. |

## 4. Voces y cámara

En las tres hablan los nueve.

| Opción | Idea | A favor | En contra |
|---|---|---|---|
| 1. Solo voz, con rótulo | Nadie aparece en cámara. Al cambiar quien habla, entra un rótulo con su nombre y el tema. | Alcanza con un micrófono. Cortes limpios. | No se ve a nadie. |
| 2. Voz y cámara en burbuja | Al empezar su bloque, cada integrante aparece unos diez segundos en una burbuja. | Se ve a cada integrante cuando habla. La burbuja dura poco. | Nueve cámaras y luces distintas. Más tomas repetidas. |
| 3. Cámara solo al abrir y al cerrar | Un mosaico con los nueve en la apertura y el cierre; en el medio, solo voz con rótulo. | Se ve a los nueve una vez. El contenido queda a pantalla completa. | Hay que coordinar nueve clips con el mismo encuadre. |

## 5. Reparto de los bloques

`[OBSERVED]` La columna «lo que más hizo» sale de los commits por módulo de la rama `ENTREGA_7` y del
mapa de aportes de la entrega 7. `[PROPOSED]` Los temas y los minutos son un punto de partida: cada
integrante corrige su fila.

| Integrante | Lo que más hizo | Por aporte | min | Equitativo | min |
|---|---|---|---:|---|---:|
| Tade | Cliente liviano, Donaciones, biblioteca común, integración | Arquitectura general, integración entre servicios y cliente liviano | 4:45 | Arquitectura, decisiones e integración | 3:20 |
| Nico | Donaciones, cliente liviano, gateway, GraphQL, diagramas | Modelo de objetos y de datos, GraphQL y gateway | 4:00 | Cliente liviano, gateway y GraphQL | 3:20 |
| Sofi | Donaciones, biblioteca común, Notificaciones | Donaciones: carga, estados y normalización | 3:45 | Requerimientos y Donaciones | 3:20 |
| Martín | Logística, métricas y trazas | Logística: entregas, rutas y documentos; traza de punta a punta | 3:30 | Logística: entrega, rutas y documentos | 3:20 |
| Belén | Logística, Donaciones, réplicas y reinicio automático | Asignación y proveedores de logística; réplicas | 3:15 | Asignación: algoritmos y propuestas | 3:20 |
| Ber | Incentivos, autenticación, despliegue | Incentivos y despliegue | 3:15 | Incentivos y despliegue | 3:20 |
| Miri | Incentivos, límite de pedidos, tokens | Seguridad: ingreso, tokens y límite de pedidos | 2:45 | Ingreso, tokens y límite de pedidos | 3:20 |
| Anush | Notificaciones, encabezados de seguridad | Notificaciones: canales y plantillas | 2:30 | Notificaciones e integración por eventos | 3:20 |
| Aylén | Logística, tableros y alertas | Observabilidad: tableros y alertas | 2:15 | Observabilidad, pruebas y cierre | 3:20 |
| **Total** | | | **30:00** | | **30:00** |

| Opción | A favor | En contra |
|---|---|---|
| 1. Por aporte | Nadie explica algo que no conoce. Responde mejor las preguntas de la defensa. | Los tiempos quedan desparejos. Depende de que el historial refleje bien quién hizo qué. |
| 2. Equitativo | Todos participan lo mismo, a la vista. Es más simple de ensayar y de recortar. | A algunos les toca estudiar un tema ajeno. Los temas chicos se estiran y los grandes se aprietan. |

`[INFERRED]` Para el guion: a unas 140 palabras por minuto, 3:20 son unas 470 palabras. No hay fuente
para ese ritmo; conviene que cada uno se cronometre leyendo un minuto.

## 6. Quién edita y con qué

`[OBSERVED]` Precios y límites según la página de cada herramienta al 2026-12-08. `[PROPOSED]` La
valoración a favor y en contra es del grupo.

| Opción | Idea | A favor | En contra |
|---|---|---|---|
| 1. Por código | Una hoja de marcas dice, escena por escena, qué archivo va, de qué segundo a cuál, dónde se hace zoom y qué recuadro entra. El video se arma con ffmpeg a partir de esa hoja. | Si alguien regraba su voz, se vuelve a generar. Zooms y rótulos salen iguales. No depende de que alguien sepa editar. | No hay vista previa en vivo. Las zonas de zoom se miden en píxeles. |
| 2. Editor a mano | Una o dos personas montan todo en un editor. [DaVinci Resolve](https://www.blackmagicdesign.com/products/davinciresolve) es gratis hasta 3840 × 2160. | Se ajusta mirando y escuchando. | Si edita una sola persona, todo depende de su tiempo. Si nadie editó antes, hay que aprender esta semana. |
| 3. Grabador con zoom automático | La demo se graba con una extensión del navegador que hace zoom donde se hace clic. [Cursorful](https://cursorful.com/) es gratis, sin marca de agua y para uso no comercial. Después se pegan los tramos. | La demo sale con zoom sin editar. Cada uno puede grabar su tramo. | Como extensión, no sigue lo que pasa fuera del navegador. El zoom va adonde se hizo clic. |

Otras herramientas vistas:

- [Screen Studio](https://www.screen.studio/) es solo para macOS.
- [Remotion](https://www.remotion.dev/license) es gratis para individuos y organizaciones de hasta tres
  personas; para instituciones educativas pide permiso escrito, así que no queda claro para un grupo de
  nueve estudiantes.
- [FocuSee](https://focusee.ai/) corre en Windows; su versión gratis limita la exportación.
- [Whisper](https://github.com/openai/whisper) genera subtítulos en la propia máquina.

Las opciones se pueden mezclar: grabador automático para la demo y código para todo lo demás.
