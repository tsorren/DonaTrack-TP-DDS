# Diagramas de la entrega final: diagnóstico y opciones

> **Estado:** el diagnóstico, la muestra y la comparación de herramientas quedan como se votaron el
> 2026-12-08 (`[PROPOSED]`). El 2026-12-09 se eligió cómo dibujar y se hicieron las 16 láminas del
> video: ver [Lo que se decidió y lo que se hizo](#lo-que-se-decidió-y-lo-que-se-hizo). El
> 2026-12-11 se cerró el alcance: las láminas nuevas son solo para el video, la carpeta lleva los
> diagramas completos como están y las secuencias quedan afuera.
> La lámina de muestra (antes y después) está dibujada en <https://claude.ai/artifact/Nz1eef5fdYi1W44YRJcFhg>.

## Diagnóstico

`[OBSERVED]` Hoy hay 20 láminas en [`docs/arquitectura/diagramas/`](../arquitectura/diagramas/README.md):
ocho de clases, cinco de datos, cuatro de secuencia, dos de componentes y una de despliegue. Los conteos
de la tabla salen de contar las declaraciones en la fuente de cada lámina, en la rama `ENTREGA_7`; los
mensajes de las otras tres secuencias son un conteo aproximado. `[PROPOSED]` La columna «Qué hacer»
aplica el criterio de más abajo: es una estimación, no un plan cerrado.

| Lámina | Elementos | Qué hacer |
|---|---:|---|
| Clases de Donaciones | 104 en 14 paquetes | Un mapa de paquetes y unas nueve láminas de detalle |
| Clases del cliente liviano | 68 | Una de capas y unas seis de detalle |
| Clases de Logística | 51 | Un mapa y unas cinco de detalle |
| Clases de la biblioteca común | 47 | Cuatro láminas |
| Entidad-relación de Donaciones | 35 tablas | Tres láminas por tema |
| Clases de Notificaciones | 32 | Tres láminas |
| Clases de Incentivos | 31 | Tres láminas |
| Clases del gateway | 20 | Dos láminas |
| Secuencia de la aprobación a la entrega | 52 mensajes, 13 participantes | Cuatro secuencias encadenadas |
| Las otras tres secuencias | Entre 25 y 40 mensajes | Dos o tres secuencias encadenadas cada una |
| Las otras 8 | 13 o menos en clases y datos; 32 en componentes y 27 en despliegue | Revisar letra y cruces; no se parten |

`[INFERRED]` Aplicar el criterio a las 20 láminas da entre 55 y 60. Rehacerlas todas no entra en una
semana. El grupo decide si se rehacen solo las que salen en el video y las demás se entregan como
están, con la letra y los cruces revisados (ver
[preguntas al grupo](03-entregables-calendario-preguntas.md#preguntas-al-grupo)).

El problema principal es la cantidad de cosas por lámina. La de clases de Donaciones mide 6941 × 4325
píxeles. `[INFERRED]` Llevada a un cuadro de video de 1920 × 1080, la letra queda de unos dos píxeles de alto.

Esto se cruza con las tres críticas de la entrega 7:

- **Todo se ve igual:** todas las láminas usan el mismo marco, el mismo título grande y el mismo relleno
  rosa, verde y celeste.
- **Demasiado denso:** un servicio entero por lámina.
- **Tono de IA:** notas que hablan del proceso y no del diseño. Ejemplo de la secuencia actual:
  «inferido del código, no verificado en ejecución».

## Criterio para rehacerlas

1. Cada lámina responde una pregunta. Si responde dos, son dos láminas.
2. Alrededor de 12 clases o tablas propias por lámina y de 10 mensajes por secuencia (con la letra a
   16 píxeles no entran más). Una secuencia larga se parte por sus secciones, y una sección larga, en
   más de una lámina con el mismo nombre: cada lámina lleva el nombre de la sección en el marco `sd` y
   conserva la numeración de la fuente, así se ve dónde sigue y qué se salteó. `[PROPOSED]` Hasta el
   2026-12-09 este punto decía 15 mensajes y encadenar con marcos de referencia (`ref`).
3. Proporción de pantalla (16:9), para que entren enteras en el video sin achicarse.
4. El color dice qué tipo de elemento es, con la paleta que el equipo ya usa en Lucid: rosa, clase
   concreta o componente propio; verde, abstracta o interfaz; celeste, enumerado (y subdocumento, `[PROPOSED]`);
   amarillo, servicio de dominio (y el navegador en componentes y despliegue); gris, lo que es de otro paquete o de infraestructura. La meta
   es que ningún dato dependa solo del color y vaya también en el estereotipo o en el nombre
   calificado; hoy no se cumple con el servicio de dominio (ver «Queda abierto»). Hasta el
   2026-12-09 este punto decía «el color marca una sola cosa por lámina y el resto va en blanco y
   negro»; cambió al elegirse la variante «Paleta del equipo».
5. Solo notación UML en clases, paquetes, componentes, secuencias y despliegue. Las clases de otros
   paquetes entran con nombre calificado (`PERSONAS::Direccion`) y las referencias por identificador,
   como dependencia. `[PROPOSED]` Las láminas de datos son DER y usan la notación del DER (pata de
   gallo), como la fuente.
6. Las notas las escribe quien presenta la lámina, con sus palabras, y dicen algo del diseño.
7. Arriba a la derecha queda libre un cuadrado de 284 píxeles para la cámara de quien presenta.

## Lámina de muestra

`[PROPOSED]` La lámina de clases de Donaciones pasa a ser un mapa y varias láminas de detalle. La muestra
dibuja las dos primeras con el contenido real de la lámina actual.

- **Lámina 1, el mapa.** Diagrama de paquetes con tres grupos anidados y las dependencias entre grupos.
  Responde qué partes tiene el dominio y quién depende de quién.
  - Personas: `PERSONAS`, `DONANTES`, `BENEFICIARIOS`.
  - Donación: `DONACIONES`, `ITEMS_NORMALIZADOS`, `SEGMENTACION`, `DONACIONES_INDEPENDIENTES`.
  - Asignación: `NECESIDADES`, `PROPUESTAS`, `ALGORITMOS_ASIGNACION`.
  - Sueltos: `LOGISTICA`, `CATEGORIAS`, `ACTIVIDAD`.
  - El paquete 14 de la lámina actual es el externo de la biblioteca común.
  - El agrupado es una propuesta: no existe en el código y lo decide quien rehaga la lámina. Deja a la
    vista una dependencia en los dos sentidos entre Donación y Asignación.
- **Lámina 2, un agregado.** Clases del paquete `DONACIONES`: once clases propias, tres de otros
  paquetes en gris y la raíz del agregado con borde grueso. Responde qué guarda una donación.

Láminas de detalle que seguirían para Donaciones: personas y donantes; normalización y segmentación;
donación independiente y sus estados; necesidades; propuestas y algoritmos de asignación. Los temas
que pasen de 12 clases se vuelven a partir; por eso la tabla estima unas nueve.

## Herramientas

`[OBSERVED]` Datos leídos en la documentación de cada herramienta el 2026-12-08. `[PROPOSED]` La
valoración a favor y en contra es del grupo. Ninguna opción está
probada todavía sobre la lámina de muestra.

| Opción | Idea | A favor | En contra |
|---|---|---|---|
| 1. PlantUML, recompuesto | La herramienta de hoy, con las láminas partidas y un tema nuevo sin rellenos de color. | De las comparadas, es la única que documenta los cinco tipos, con [puertos en componentes](https://plantuml.com/component-diagram) y [nodos y artefactos en despliegue](https://plantuml.com/deployment-diagram). Las 20 fuentes ya existen. | El acomodo sigue siendo automático. Si solo cambia el tema, se va a seguir viendo parecido. |
| 2. D2 y PlantUML | [D2](https://d2lang.com/tour/uml-classes/) para clases, [tablas](https://d2lang.com/tour/sql-tables/) y [secuencias](https://d2lang.com/tour/sequence-diagrams/); PlantUML queda para componentes y despliegue. | Otro motor de acomodo y otra tipografía. Clases, tablas con claves y secuencias son tipos propios. | Hay que reescribir unas 17 fuentes en otro lenguaje en una semana. Hay que comprobar que sus clases respeten la notación UML (estereotipos, rombos de composición). No se encontró que D2 dibuje puertos ni nodos de despliegue: quedan dos herramientas y dos estilos. |
| 3. Generado y retocado a mano | Se generan todas y, en las seis u ocho que salen en el video, una persona acomoda las cajas a mano en un editor de dibujo. | Se decide cada posición en las láminas que más se miran. Se nota que alguien las compuso. | El retoque se pierde si cambia la fuente. Lleva horas por lámina. No se confirmó que el editor importe bien lo generado. |

Descartadas por no ser UML: Structurizr y C4-PlantUML (modelo C4). Mermaid no documenta componentes
con puertos ni despliegue. Excalidraw sirve para croquis, no para UML formal.

`[PROPOSED]` Paso siguiente: dibujar la misma lámina de muestra con PlantUML y con D2 (la opción 3 parte de lo que genere cualquiera de las dos) y comparar el
resultado real antes de rehacer el resto. Instalar D2 necesita el visto bueno del grupo.

`[OBSERVED]` Ese paso no se hizo: el 2026-12-09 se eligió dibujar por coordenadas con un generador
propio (sección siguiente).

## Lo que se decidió y lo que se hizo

`[OBSERVED]` Decisiones de Tade del 2026-12-09, con los votos del grupo a la vista:

- Por ahora se rehacen solo las láminas que entran en el video. Qué pasa con las demás no está decidido.
- Variante «Paleta del equipo»: los colores que el equipo ya usa en Lucid, con relleno claro y borde
  del mismo tono.
- Las láminas se dibujan por coordenadas, sin acomodo automático. Las hace un generador propio en
  Node, sin dependencias, que no usa PlantUML ni D2: ninguna de las tres opciones de la tabla de
  arriba. De cada archivo de datos salen un SVG y, salvo en las secuencias, un `.drawio` editable.
- Cada lámina deja libre el cuadrado de la cámara.

`[OBSERVED]` Decisiones de Tade del 2026-12-10 y del 2026-12-11, que cierran lo que el primer punto
dejaba abierto:

- **El video muestra solo lo importante.** Las láminas nuevas son para el video y no se hacen más
  para la carpeta.
- **La carpeta de la entrega lleva todos los diagramas de clases y todos los de entidad-relación como
  están hoy:** un diagrama completo por servicio, los de
  [`docs/arquitectura/diagramas/`](../arquitectura/diagramas/README.md) (ocho de clases y cinco de
  datos, ya exportados a PNG y SVG). Se evaluó partirlos por paquete con el generador (unas 42
  láminas más) y se descartó.
- **Las secuencias quedan fuera de la entrega.** Según Tade, el profesor las sacó de los
  requerimientos; el correo todavía no está en el repositorio. Las seis láminas de secuencia ya
  hechas se guardan y no se usan. Para el video quedan diez: cuatro de clases, el mapa de paquetes,
  dos de componentes, dos de datos y la de despliegue.

`[PROPOSED]` Lo que sigue lo eligió quien armó las láminas y falta que Tade o el grupo lo confirmen:

- **Las láminas de datos son DER con pata de gallo, no UML.** La regla del equipo es «solo notación
  UML»; un DER no tiene notación UML propia y la fuente ya usa pata de gallo. La alternativa es
  dibujarlas como clases con estereotipo «table»: son dos láminas para rehacer.
- **Celeste para los subdocumentos** de MongoDB, además del estereotipo «subdocumento».
- **Tope de 10 mensajes por secuencia** y partir por sección, en lugar de los 15 mensajes y los marcos
  `ref` del criterio votado.
- **Qué secuencias entran:** de la aprobación a la entrega (cuatro láminas) y el ingreso (dos).

`[VERIFIED]` Hay 16 láminas de 1920 × 1080. `node generar.mjs --capturar` las genera sin avisos:
revisa márgenes, el cuadrado de la cámara, líneas que cruzan cajas y el ancho de cada texto, medido en
el navegador. `node cotejar.mjs` compara cada una con su fuente PlantUML y las 16 coinciden. Lo que
una lámina deja afuera a propósito sale listado; es la última columna.

| Lámina | Fuente | Qué muestra | Qué deja afuera |
|---|---|---|---|
| `donacion` | `donaciones/clases-donaciones.puml` | Clases del paquete `DONACIONES`: 15 clases, 14 relaciones | La agregación de `AgregadoConEventos` a `EventoDeDominio` y tres clases vecinas (`ItemDonacionNormalizado`, `BienNormalizado`, `DonacionIndependiente`). Agrega el rótulo «por id» a una dependencia |
| `donaciones-paquetes` | la misma | Los 13 paquetes del dominio y sus 20 dependencias | El paquete externo de la biblioteca común |
| `donaciones-tablas` | `donaciones/der-donaciones.puml` | 6 de las tablas: la donación, sus ítems, la normalización y la donación independiente | Las 12 tablas vecinas (donante, depósito, necesidad y otras) |
| `incentivos-misiones` | `incentivos/clases-incentivos.puml` | La jerarquía de misiones y su fábrica: 9 clases | Los cuatro `reconstituir(...)`, con la marca `...`; la dependencia de `DonanteIncentivos` a `EventoDonacion` y la clase `MisionEstado` |
| `incentivos-ranking` | la misma | El ranking mensual: 4 clases | `IRankingRepository` |
| `notificaciones-medios` | `notificaciones/clases-notificaciones.puml` | Persona y sus medios de contacto: 6 clases | Cinco clases vecinas |
| `componentes-entrada` | `sistema/componentes.puml` | Navegador, cliente liviano, gateway, Redis, Keycloak y los cuatro servicios | Bases, broker, archivos, observabilidad, N8N, la red social, el proveedor externo, el planificador y los adaptadores de envío |
| `componentes-datos` | la misma | Qué servicio usa PostgreSQL, MongoDB, RabbitMQ y MinIO | Entre las dos cubren 39 de las 50 conexiones; faltan observabilidad, N8N, la red social, el proveedor externo y el planificador |
| `sec-entrega-1-aprobacion` | `secuencias/sec-donacion-entrega.puml` | Mensajes 1 a 10: la aprobación de la propuesta | |
| `sec-entrega-2-relay` | la misma | Mensajes 11 a 18: el relay del outbox | |
| `sec-entrega-3-logistica` | la misma | Mensajes 19 a 22: Logística recibe el comando | |
| `sec-entrega-4-recepcion` | la misma | Mensajes 43 a 52: entrega recibida o no recibida | Los mensajes 23 a 42 (planificación, ruta asignada, en traslado y en puerta) no están en ninguna lámina |
| `sec-ingreso-1` | `secuencias/sec-login-autorizacion.puml` | Mensajes 1 a 10: del pedido sin sesión al código de Keycloak | |
| `sec-ingreso-2` | la misma | Mensajes 11 a 18: del código a la sesión | La nota sobre dónde viven la sesión y el token. Los mensajes 19 a 40 (el pedido autenticado) no están en ninguna lámina |
| `logistica-documentos` | `logistica/der-logistica.puml` | Las colecciones `entregas` y `rutas` con sus cinco subdocumentos | Siete filas de `entregas`, con la marca `...`, y las otras cinco colecciones |
| `despliegue` | `sistema/despliegue.puml` | Los nodos del Swarm y 16 de las 22 rutas | Seis rutas: cliente liviano a Keycloak (OIDC), el JWKS de los servicios y las del borde hacia sus bases, el broker y la observabilidad |

`[OBSERVED]` Las diez láminas del video están en [`laminas/`](laminas/) desde el 2026-12-12, cada una
con su `.svg` y su `.drawio`. El generador, los datos y las seis de secuencia siguen fuera del
repositorio, en la carpeta de trabajo `.claude/entrega-final/laminas/`.

Queda abierto:

- **El tercer recorrido del video no tiene lámina.** El bloque «un pedido que cruza el mapa» habla de
  eventos, outbox y la traza de un pedido. Hay dos fuentes candidatas y ninguna se dibujó:
  `sec-incentivos-notificaciones.puml` (28 mensajes; el mensaje 47 de `sec-entrega-4-recepcion` dice
  «sigue en la lámina de Incentivos y Notificaciones») y la sección del pedido autenticado de
  `sec-login-autorizacion.puml` (22 mensajes). Cada una lleva dos o tres láminas más.
- **`sec-consulta-graphql.puml`** (35 mensajes) tampoco tiene lámina.
- **Los estereotipos de los participantes** de las secuencias («Servicio de Donaciones», «base de
  datos», «message broker») no salen de la fuente y el cotejo no los revisa. PostgreSQL lleva «base
  de datos» en las láminas de la entrega y no en las del ingreso.
- **Lo que el cotejo no mira.** Compara nombres, miembros, relaciones con su sentido, multiplicidades
  con su extremo, rótulos (en componentes, un rótulo distinto del de la fuente solo se avisa), y en
  las secuencias el número, origen, destino, tipo, texto, fragmento y
  sección de cada mensaje. No mira la posición de las cajas ni los colores. El nombre de un componente
  se compara por sus palabras, sin orden, porque la lámina pasa el rol al estereotipo. Las notas de
  las secuencias se emparejan por texto, no por lugar.
- **Los `.drawio`** están bien formados como XML, pero nadie los abrió en draw.io.
- **`MisionFactory`** sale rosa porque en la fuente es una clase concreta; en Lucid el equipo pinta las
  fábricas de amarillo.
- **Servicio de dominio y Template Method** no tienen estereotipo en la fuente: hoy los distingue el
  color y, en el caso del servicio, nada más.
- En las secuencias, la caja de servicio de la fuente pasó a ser el estereotipo de cada participante.
