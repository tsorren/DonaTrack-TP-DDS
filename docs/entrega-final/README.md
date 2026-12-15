# Entrega final: opciones para votar

> **Estado:** `[PROPOSED]`: opciones para que el grupo vote. Resuelto hasta ahora: cómo se dibujan los
> diagramas (2026-12-09, [02](02-diagramas.md#lo-que-se-decidió-y-lo-que-se-hizo)), y el calendario y el
> despliegue en Azure (2026-12-11, [03](03-entregables-calendario-preguntas.md#calendario-decidido-en-la-reunión-del-2026-12-11)).
> **Fecha:** 2026-12-08 · **Ventana de entrega:** lunes 07/12 a martes 15/12 de 2026.

Material de planificación de la entrega final del TP. Reúne lo que pide la consigna, las opciones para
grabar el video y rehacer los diagramas, el estado de cada entregable y un calendario hacia atrás.

Las maquetas de baja fidelidad (guion visual de cada opción, recursos animados y la lámina UML de
muestra) están en una página aparte: <https://claude.ai/artifact/Nz1eef5fdYi1W44YRJcFhg>. La página se
abre con el enlace.

## Contenido

| Documento | Qué tiene |
|---|---|
| [01-opciones-video.md](01-opciones-video.md) | Estructura del video (tres opciones con tiempos por escena), qué se ve en pantalla, recursos y transiciones, voces, reparto y edición. |
| [02-diagramas.md](02-diagramas.md) | Diagnóstico de las 20 láminas, criterio para rehacerlas, plan de partición, herramientas comparadas y las 16 láminas hechas para el video. |
| [03-entregables-calendario-preguntas.md](03-entregables-calendario-preguntas.md) | Estado de los cuatro enlaces, calendario hacia atrás, preguntas para el profesor y para el grupo, y las respuestas del profesor en el foro. |
| [04-casos-de-prueba.md](04-casos-de-prueba.md) | Las pruebas preparadas para ejecutar y mostrar en el video: 15 casos sobre el sitio y 6 automáticas, con el orden de grabación y la planilla de ejecución, todavía vacía. |
| [05-despliegue-azure.md](05-despliegue-azure.md) | Pasos para desplegar el sistema en una máquina de Azure con Docker Swarm: proxy HTTPS, volúmenes, datos de demo e ingreso con Google. Corridos el 2026-12-13 y el 2026-12-14: el sitio está en <https://donatrack-grupo5.northcentralus.cloudapp.azure.com>. |
| [laminas/](laminas/) | Las diez láminas del video, en `.svg` y en `.drawio` editable, y los dos diagramas de casos de uso, en `.svg` y `.png`. La lista de las del video está en el [guion](06-guion-video.md#láminas). |
| [06-guion-video.md](06-guion-video.md) | El guion: la hoja de tomas para grabar la pantalla y los diez bloques con quién habla, qué se ve y qué se dice. Borrador, sin grabar y con el reparto sin confirmar. |
| [07-casos-de-uso.md](07-casos-de-uso.md) | El modelo de casos de uso al día: cinco actores, dos diagramas y la tabla de cada caso con su requerimiento, su pantalla y su prueba. |
| [08-decisiones-de-diseno.md](08-decisiones-de-diseno.md) | Las doce decisiones de diseño principales: qué se eligió, qué se descartó, por qué, qué cuesta y si está en el código. |
| [09-documentacion-de-la-api.md](09-documentacion-de-la-api.md) | Dónde está cada parte de la documentación de la API (REST, GraphQL, mensajes y permisos) y cómo leerla. |
| [10-bocetos-de-interfaz.md](10-bocetos-de-interfaz.md) | Los bocetos de la entrega 1, la guía de estilo y doce capturas del sitio construido. |
| [11-indice-de-la-carpeta.md](11-indice-de-la-carpeta.md) | El índice que va dentro de la carpeta de Drive. La carpeta se arma con `node scripts/armar-carpeta-entrega.mjs <salida>`. |
| [video/](video/README.md) | El video final (2026-12-14): guion por tramos con el reparto por área de trabajo, guía de estilo de los textos, escenas, páginas y cómo se graba y se monta con el motor de `scripts/video/`. Reemplaza a 06 y 12. |
| [13-entrega-final.html](13-entrega-final.html) | El documento que se le manda al profesor: los cuatro enlaces de la consigna (Drive, código y base, sitio en Azure y video), las cuentas del sitio, un recorrido sugerido y cómo está desplegado, en cuatro hojas A4. El PDF se arma con `node scripts/armar-documento-entrega.mjs <salida.pdf>`, que completa las claves con variables de entorno: el PDF con claves no se sube. |
| [12-grabacion.md](12-grabacion.md) | Cómo graba la pantalla el Claude Code de Nico, solo y en local: los programas de `scripts/grabacion/`, el orden de las tomas, qué hacer si una falla y el prompt para pegar. |

## Qué pide la consigna

`[DOCUMENTED]` Consigna de la entrega final, enviada por el profesor (no está en `docs/entregas/`).

1. **Documentación**, en una única carpeta de Google Drive: modelo de casos de uso, modelo de objetos,
   modelo de datos, diagramas de secuencia, componentes y despliegue, documentación de API,
   justificaciones de diseño, bocetos de interfaz, casos de prueba y otros documentos del proyecto.
2. **Código:** enlace a Git con todo el proyecto y un script de la base de datos con la estructura y
   algunos datos de prueba.
3. **Software desplegado:** enlace al sitio; si no queda accesible, se ve en la defensa.
4. **Video** con tres partes:
   - repaso de los requerimientos, el diseño y sus decisiones (mostrando parte de la documentación) y
     resumen del stack;
   - demo del producto desplegado, solo de las partes clave o hechas de forma distinta;
   - recorrida por el código, con foco en arquitectura, integración de componentes, relación con la
     persistencia y organización del código.

Los cuatro enlaces se envían en un correo y todo tiene que tener permisos para el profesor y los ayudantes.

## Fechas

`[DOCUMENTED]` Respuestas del profesor sobre la dinámica de cierre.

- La entrega se envía entre el lunes 07/12 y el martes 15/12.
- La defensa es presencial, corta y con el 100 % del grupo. Se agenda a partir de 48 horas hábiles
  después del envío y hasta el jueves 17/12.
- Entregar después del 15/12 o defender después del 17/12 hace perder la promoción y pasa la defensa a
  febrero.

`[INFERRED]` Lectura del grupo de las 48 horas hábiles: enviando el viernes 11 quedan el martes 15, el
miércoles 16 y el jueves 17 para la defensa; enviando el lunes 14, el miércoles 16 y el jueves 17;
enviando el martes 15, solo el jueves 17. Está entre las preguntas al profesor.

## Devolución de la entrega 7 que condiciona todo

`[DOCUMENTED]` Dicho por el profesor en la defensa de la entrega 7, según el grupo: los diagramas se
veían mal, se notaba que estaban hechos con IA y eran casi imposibles de entender a simple vista; las
diapositivas se parecían entre sí y también se notaban hechas con IA. El grupo lo resume en tres
problemas: todo se ve igual, es demasiado denso y los textos tienen tono de IA.

## Las seis decisiones

| # | Decisión | Opciones | Dónde |
|---|---|---|---|
| 1 | Estructura del video | A. Recorrido de una donación · B. Tres actos · C. Mapa y zoom | [01](01-opciones-video.md#1-estructura-del-video) |
| 2 | Qué se ve en pantalla | 1. Material real con marcas · 2. Láminas con la marca del producto · 3. Pizarra que se arma | [01](01-opciones-video.md#2-qué-se-ve-en-pantalla) |
| 3 | Voces y cámara | 1. Solo voz con rótulo · 2. Voz y cámara en burbuja · 3. Cámara solo al abrir y al cerrar | [01](01-opciones-video.md#4-voces-y-cámara) |
| 4 | Reparto de los bloques | 1. Por aporte · 2. Equitativo | [01](01-opciones-video.md#5-reparto-de-los-bloques) |
| 5 | Herramienta de diagramas | 1. PlantUML recompuesto · 2. D2 y PlantUML · 3. Generado y retocado a mano | [02](02-diagramas.md#herramientas) |
| 6 | Quién edita y con qué | 1. Por código · 2. Editor a mano · 3. Grabador con zoom automático | [01](01-opciones-video.md#6-quién-edita-y-con-qué) |

Ya decidido por el grupo antes de esta ronda: la pantalla se graba primero, sin audio, y la voz se graba
después; los diagramas se siguen generando desde texto y en notación UML.
