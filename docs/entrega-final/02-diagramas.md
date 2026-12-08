# Diagramas de la entrega final: diagnóstico y opciones

> **Estado:** `[PROPOSED]`: criterio y opciones para votar; ninguna lámina se rehízo todavía.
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
2. Alrededor de 12 clases o tablas propias por lámina y de 15 mensajes por secuencia. Las secuencias largas se
   encadenan con marcos de referencia (`ref`).
3. Proporción de pantalla (16:9), para que entren enteras en el video sin achicarse.
4. El color marca una sola cosa por lámina (la raíz del agregado, los participantes de un patrón). El
   resto va en blanco y negro.
5. Solo notación UML. Las clases de otros paquetes entran con nombre calificado
   (`PERSONAS::Direccion`) y las referencias por identificador, como dependencia.
6. Las notas las escribe quien presenta la lámina, con sus palabras, y dicen algo del diseño.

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
