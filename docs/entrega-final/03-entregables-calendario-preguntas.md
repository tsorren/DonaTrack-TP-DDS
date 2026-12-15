# Entregables, calendario y preguntas pendientes

> **Estado:** `[PROPOSED]`: el inventario es lo observado en la rama `ENTREGA_7` el 2026-12-08; el
> calendario y las preguntas son propuestas. Desde el 2026-12-11 valen el
> [calendario de la reunión](#calendario-decidido-en-la-reunión-del-2026-12-11) y el despliegue en Azure.

## Estado de los cuatro enlaces

`[OBSERVED]` Lo que existe en el repositorio frente a lo que pide la consigna. `[PROPOSED]` Las columnas
«Falta» y «Estado» son la lectura del grupo.

### 1. Carpeta de Drive con la documentación

| Pide | Hay | Falta | Estado |
|---|---|---|---|
| Modelo de casos de uso | Dos diagramas nuevos, con cinco actores y 26 casos, y su tabla contra los requerimientos: [07-casos-de-uso.md](07-casos-de-uso.md). | Nada. | Listo (2026-12-12) |
| Modelo de objetos | Ocho láminas de clases ([índice](../arquitectura/diagramas/README.md)). | Nada: el 2026-12-11 se decidió entregarlas como están ([02](02-diagramas.md#lo-que-se-decidió-y-lo-que-se-hizo)). | Listo |
| Modelo de datos | Cinco láminas: tres relacionales, los documentos de Logística y las sesiones del cliente. | Nada: se entregan como están. | Listo |
| Secuencia, componentes y despliegue | Cuatro secuencias, componentes y despliegue. | El profesor permitió omitir la secuencia ([respuestas](#respuestas-del-profesor-en-el-foro)) y el grupo la deja afuera. Componentes y despliegue se entregan como están. | Listo |
| Documentación de API | Contratos OpenAPI de los cuatro servicios, esquema de GraphQL ([`docs/arquitectura/contratos/`](../arquitectura/contratos/)), [catálogo de endpoints](../generated/endpoints-catalog.md) y nueve flujos de Postman. | Nada: la guía está en [09-documentacion-de-la-api.md](09-documentacion-de-la-api.md) y el catálogo, regenerado, sale en PDF con la carpeta. | Listo (2026-12-12) |
| Justificaciones de diseño | Unos 180 registros de decisión ([`docs/adr/`](../adr/README.md)), el documento de arquitectura de la entrega 4 y las justificaciones de la entrega 1. | Nada: el resumen de las doce principales está en [08-decisiones-de-diseno.md](08-decisiones-de-diseno.md). | Listo (2026-12-12) |
| Bocetos de interfaz | Bocetos y mapa del sitio de la entrega 1, [mapa del sitio actual](../interfaz/mapa-del-sitio.md) y guía de pantallas. | Nada: el índice, con el rediseño y doce capturas del sitio, está en [10-bocetos-de-interfaz.md](10-bocetos-de-interfaz.md). | Listo (2026-12-12) |
| Casos de prueba | Pruebas automatizadas de integración, de punta a punta, de contrato y de carga ([portal](../testing/README.md)). | Ejecutar los casos de [04-casos-de-prueba.md](04-casos-de-prueba.md), que es el documento de pruebas preparadas que pidió el profesor ([respuestas](#respuestas-del-profesor-en-el-foro)), y completar su planilla. | Escrito, sin ejecutar |

La carpeta se arma con `node scripts/armar-carpeta-entrega.mjs <carpeta de salida>`: convierte a PDF los
documentos 04 y 07 a 11 y los dos catálogos generados, y copia los diagramas, los contratos y los PDF de la entrega 1. El índice que va
adentro es [11-indice-de-la-carpeta.md](11-indice-de-la-carpeta.md). Falta subirla a Drive.

### 2. Código

| Pide | Hay | Falta | Estado |
|---|---|---|---|
| Enlace a Git | El repositorio. | Definir qué rama se entrega: `ENTREGA_7` tiene más de 430 commits que `main` no tiene. El `Readme.md` de la raíz se puso al día el 2026-12-12 y ya no choca con el de `main` al fusionar. | Falta elegir la rama |
| Script de la base con datos de prueba | Migraciones por servicio (Donaciones 27, Logística 12, Notificaciones 6, Incentivos 5), script de esquemas y roles en `persistencia/init-db/` y un cargador de datos de demo en `demo/seeder/`. | Hecho el 2026-12-12: `scripts/base-de-datos/volcar.sh` y `probar-carga.sh`, y la estructura sin datos en [`persistencia/entrega/`](../../persistencia/entrega/README.md). El 2026-12-15 se volcaron los datos del sitio de Azure (`donatrack.sql` y `logistica.archive.gz`), limpios de datos personales. | Hecho |

### 3. Software desplegado

| Pide | Hay | Falta | Estado |
|---|---|---|---|
| Enlace al sitio | <https://donatrack-grupo5.northcentralus.cloudapp.azure.com>: una máquina de Azure (plan de estudiantes) con Docker Swarm, dos réplicas, HTTPS y los datos de demo, desplegada el 2026-12-13 y actualizada el 2026-12-14 con `c40e47d5b` ([05-despliegue-azure.md](05-despliegue-azure.md)). La máquina se apaga cuando no se usa: hay que pedir que la prendan. | Cargar la URI de redirección en Google Cloud para que termine el ingreso con Google ([05](05-despliegue-azure.md#ingreso-con-google)). Empezar de cero el día de la defensa, para que los datos de «hoy» sean de ese día. | Hecho |

### 4. Video

Nada grabado. Las opciones están en [01-opciones-video.md](01-opciones-video.md) y el guion, con la hoja de tomas,
en [06-guion-video.md](06-guion-video.md) (borrador del 2026-12-11: falta que cada integrante confirme su bloque).
Falta definir dónde se sube.

## Calendario hacia atrás

`[PROPOSED]` Apunta a enviar el lunes 14 a la mañana, con el martes 15 de margen. La última columna es
para el caso en que tres o cuatro personas lleven el armado y el resto solo grabe su voz.

| Día | Si los nueve ponen horas | Si lo lleva un núcleo |
|---|---|---|
| mar 8 | Votar las opciones. Mandar las preguntas al profesor. | Igual. |
| mié 9 | Cada uno escribe el guion de su bloque. Se rehacen las láminas que salen en el video. Se decide dónde corre la demo. | El núcleo escribe todos los guiones; cada uno corrige el suyo. |
| jue 10 | Se graba la pantalla sin audio: demo, código y documentos. Cada uno graba su voz. | El núcleo graba toda la pantalla; el resto graba solo la voz. |
| vie 11 | Primer montaje. Carpeta de Drive armada. Script de la base. | La carpeta de Drive la arma alguien de fuera del núcleo. |
| sáb 12 | El grupo mira el montaje y anota correcciones. Resto de las láminas, según lo que decida el grupo (pregunta 7). | Igual. |
| dom 13 | Versión final. Subir el video. Abrir los cuatro enlaces desde una cuenta que no sea del grupo. | Igual. |
| lun 14 | Enviar el correo a la mañana. | Igual. |
| mar 15 | Margen. Último día para enviar. | |
| mié 16, jue 17 | Defensa presencial, los nueve. | |

### Calendario decidido en la reunión del 2026-12-11

`[OBSERVED]` Lo decidió el grupo y reemplaza la tabla de arriba desde el viernes 11:

| Día | Qué | Quién |
|---|---|---|
| vie 11 y sáb 12 | Despliegue en Azure (plan de estudiantes), con Docker Swarm. Hecho el dom 13 y actualizado el lun 14 | Belén y Tade |
| Hasta el sáb 12 a la tarde | Revisión del sitio antes de grabar | Sin asignar |
| sáb 12 a la noche | Grabación de pantalla, sobre los [casos de prueba](04-casos-de-prueba.md) | Nico, en su PC |
| dom 13 | Voz y cámara de cada bloque, y montaje | Los nueve; el montaje, sin asignar |
| lun 14 | Enviar el correo con los cuatro enlaces | Sin asignar |

Sin resolver: quién del grupo rinde el recuperatorio y cómo se cruza con la defensa.

## Preguntas al profesor

1. ¿Qué duración espera para el video? ¿Hay un máximo? El grupo estima 30 minutos.
2. ¿Tienen que hablar los nueve en el video? ¿Hace falta que se nos vea en cámara?
3. Las 48 horas hábiles para la defensa, ¿se cuentan desde que se manda el correo?
4. Si el sitio no queda accesible todo el tiempo, ¿alcanza con la demo grabada sobre el despliegue y
   mostrarlo en la defensa?
5. ¿En qué formato prefiere la documentación en Drive: PDF, o también vale el enlace al repositorio?
6. El script de la base, ¿puede ser uno por servicio? Tres servicios usan PostgreSQL y uno MongoDB.
7. ¿Dónde prefiere que se suba el video: YouTube sin listar o Drive?
8. De la devolución de la entrega 7, ¿qué diagramas le resultaron más difíciles de leer?

### Respuestas del profesor en el foro

`[DOCUMENTED]` Foro de consultas del aula virtual, respuestas del 2026-12-09 a preguntas de este y de
otros grupos (las pasó Tade el 2026-12-11):

| Tema | Respuesta | Qué cambia |
|---|---|---|
| [Duración del video](https://aulasvirtuales.frba.utn.edu.ar/mod/forum/discuss.php?d=438687) | No hay máximo ni mínimo: «Lo que necesiten». | Responde la pregunta 1. Los 30 minutos son una elección del grupo. |
| [Diagrama de secuencia](https://aulasvirtuales.frba.utn.edu.ar/mod/forum/discuss.php?d=438511) | No se exigió en las entregas anteriores: «Pueden omitirlo». | Es optativo. El grupo lo deja afuera. |
| [Casos de prueba](https://aulasvirtuales.frba.utn.edu.ar/mod/forum/discuss.php?d=438641) | Hay que tener documentadas las pruebas: es la preparación de las pruebas que después se ejecutan y se muestran en el video. | Hace falta un documento de pruebas, y el video tiene que mostrarlas corriendo. |

`[DOCUMENTED]` Aviso del 2026-12-10: los resultados del segundo parcial salen el lunes 14 a la mañana y
el recuperatorio es el jueves 17 a las 9. `[INFERRED]` El jueves 17 es también el último día de
defensa: si alguien del grupo recupera, se pisan.

Las preguntas 2 a 8 siguen sin respuesta.

## Preguntas al grupo

1. ¿Cuántas horas puede poner cada uno entre el miércoles 9 y el domingo 13, y qué días?
2. ¿Quién tiene un micrófono decente o auriculares con micrófono?
3. ¿Quién puede dejar el producto corriendo para grabar la demo, y en qué máquina?
4. ¿Alguien editó video antes?
5. ¿Cada uno está de acuerdo con su fila del reparto?
6. ¿Qué días de la semana que viene puede cada uno ir a la defensa?
7. ¿Se rehacen todas las láminas (entre 55 y 60 con el criterio nuevo) o solo las que salen en el video,
   y las demás se entregan como están con la letra y los cruces revisados? El 2026-12-09 se
   hicieron las 16 del video ([02](02-diagramas.md#lo-que-se-decidió-y-lo-que-se-hizo)). Resuelto el
   2026-12-11: solo las del video; las demás se entregan como están y las secuencias quedan afuera.
