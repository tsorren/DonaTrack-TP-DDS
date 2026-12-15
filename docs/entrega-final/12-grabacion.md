# Grabación de la pantalla con Claude Code

> **Reemplazado el 2026-12-14** por el motor de [`video/`](video/README.md), que graba contra Azure. Queda como registro.

> **Estado:** `[PROPOSED]`, 2026-12-12. Los programas están probados en la PC de Tade solo en lo que no pide el
> sistema levantado: capturas fijas, láminas, la grabación de terminal y las tomas `A-01` y `A-02` contra
> el sitio con datos de ejemplo `[VERIFIED]`. Las tomas del sitio no se
> pudieron correr contra datos reales: el stack no terminó de arrancar en esa PC (PostgreSQL se colgó al
> apagarse después de su carga inicial). El primer ensayo en la Mac de Nico es la prueba real.

Qué se graba lo dice la [hoja de tomas del guion](06-guion-video.md#hoja-de-tomas). Este documento dice cómo lo
graba el Claude Code de Nico, solo, en su Mac, con todo el sistema en local. Azure no se usa para grabar.

## Las piezas

| Archivo | Qué hace |
|---|---|
| [`scripts/grabacion/grabar.sh`](../../scripts/grabacion/grabar.sh) | La única entrada. Despliega, siembra, baja el stack y lanza el programa de grabación |
| [`scripts/grabacion/Grabacion.java`](../../scripts/grabacion/Grabacion.java) | Graba las tomas con Playwright, que ya está en el perfil `visual` del cliente liviano: ninguna dependencia nueva |
| [`scripts/grabacion/docker-stack.grabacion.yml`](../../scripts/grabacion/docker-stack.grabacion.yml) | Publica el gateway (8086) y MinIO (9000) en `localhost` para que el navegador vea las fotos. Solo para grabar; Azure no lo usa |
| [`scripts/grabacion/consulta-necesidades.json`](../../scripts/grabacion/consulta-necesidades.json) | La consulta GraphQL de `B-08`, sin categoría: las categorías sembradas tienen identificadores al azar, así que lista todas las necesidades extraordinarias |

Cómo graba cada tipo de toma (decidido por Tade el 2026-12-12):

- **Sitio y Grafana:** un navegador oculto a 1920 × 1080 graba su propio video. No se ve la barra de
  direcciones. El cursor es un dibujo que sigue al mouse de Playwright y se mueve despacio. Las cuentas
  entran fuera de cámara, salvo en `A-07` y `A-14`, donde el ingreso es parte del caso.
- **Terminal:** el comando corre de verdad y se guarda su salida con los tiempos. Después se reproduce en
  una página con aspecto de terminal, grabada igual que el sitio. Las pausas largas se acortan a 2 s
  (`MAX_PAUSA_MS`). Los tokens y los valores secretos del `.env` salen como `[token oculto]` u `[oculto]`.
- **Código y documentos:** páginas generadas desde los archivos reales, a 3840 × 2160 para que el zoom del
  montaje no pierda nitidez. Los rangos de línea son los de la tanda C. `D-02` son dos imágenes: la
  operación `/api/entregas/{id}/estado` del contrato y el mapa del sitio entero. `D-07` muestra solo las
  columnas ID, Actor y Requerimiento.

Todo queda en `target/grabacion/`, que git ignora:

| Carpeta | Contenido |
|---|---|
| `video/` | Una toma por archivo: `a01.webm`, `b04.webm`, `b04grafana.webm` (WebM, 1920 × 1080) |
| `capturas/`, `laminas/` | Las capturas `K` y `D`, y las láminas, en PNG |
| `terminal/` | La salida de cada toma de terminal, con sus tiempos |
| `resultados.tsv` | Un renglón por toma: toma, caso, Pasó o Falló, fecha y detalle |
| `errores/` | La captura de la pantalla en el momento en que falló una toma |

Cada toma controla que se vea lo que pide la columna «Tiene que quedar a la vista». Si no aparece, la toma
falla.

## Antes de empezar

En la Mac, con Docker Desktop, Java 21 y Maven:

1. El repositorio en `ENTREGA_7`, al día.
2. El `.env` de la raíz. `[OBSERVED]` Está versionado, con valores locales, pero no tiene `DEMO_PASSWORD`, y
   sin ella `sembrar.sh` corta. Agregarla en la Mac (10 caracteres o más, sin `@`) y no commitear ese cambio.
   Las claves de las cuentas salen de ahí (`DEMO_PASSWORD`, `AUTH_ADMIN_*`, `GRAFANA_ADMIN_*`). Nadie las
   escribe en el chat.
3. Docker Desktop con 10 GB de memoria o más. `[INFERRED]` Con dos copias, los seis módulos propios
   duplican su memoria; nadie lo midió en una Mac.
4. Una vez: `docker swarm init`, `mvn clean package -DskipTests`,
   `docker compose -f docker-compose.preprod.yml build` y
   `docker compose -f docker-compose.preprod.yml pull --ignore-buildable`.
5. En `target/grabacion/`:
   - `donantes-cp09.csv`, con el contenido de [CP-09](04-casos-de-prueba.md#cp-09--importar-donantes-desde-un-archivo-con-una-fila-mal-cargada);
   - `foto-cp12.jpg`, una foto de cajas o bolsas, sin personas. La saca Nico: Claude no la inventa.

## El orden

Los datos de «hoy» dependen del día: ensayo y grabación van el mismo día, o se vuelve a sembrar.

| Paso | Comandos | Por qué va acá |
|---|---|---|
| 1. Levantar | `scripts/grabacion/grabar.sh desplegar 2 true`, esperar a que `docker service ls` muestre todo listo, y `scripts/grabacion/grabar.sh sembrar` | Dos copias, para `B-03` |
| 2. Ensayo | `scripts/grabacion/grabar.sh toma A-01`, y así hasta `A-19`, en el orden de la hoja | Resuelve los «A confirmar» de [04](04-casos-de-prueba.md) y corrige el programa si un texto o un botón no coincide |
| 3. Base nueva | `grabar.sh bajar`, `grabar.sh desplegar 2 true`, `grabar.sh sembrar` | El ensayo gastó la solicitud del Hogar (`A-08`) y el camión en la puerta (`A-15`) |
| 4. Tanda A | `A-01` a `A-19`, en el orden de la hoja | `A-06` antes que `A-15`; `A-19` después |
| 5. Tanda B en Swarm | `B-08`, `B-04` y `B-04-grafana`, `B-05`, `B-01` y `B-03`, con los comandos de abajo | `B-05` necesita los datos de la tanda A; `B-03` mata una copia de Incentivos: va última |
| 6. Seguridad apagada | `grabar.sh desplegar 2 false`, esperar, y `B-02` | La prueba del límite pide sin token ([guion](06-guion-video.md#tanda-b-terminal-y-tableros)) |
| 7. Compose | `grabar.sh bajar`; `B-06`; después `docker compose up -d --build --wait`, `B-07` y `docker compose down` | `B-06` levanta y baja su propio entorno en los mismos puertos |
| 8. Planilla | Llenar la [planilla de 04](04-casos-de-prueba.md#planilla-de-ejecución) con `resultados.tsv` y sacar `grabar.sh capturas D-06` | `D-06` es la planilla completa |

> **Cuidado con el paso 7.** `[OBSERVED]` 2026-12-13, en la Mac de Nico: `run-preprod-tests.sh` corre
> `mvn clean package` en la raíz y borra `target/`, con `target/grabacion/` adentro. Antes de `B-06` hay
> que copiar `target/grabacion/` afuera del repositorio, o grabar `B-06` y `B-07` primero y el resto
> después. Además, en macOS hacen falta bash 4 o más (`caos.sh` y `probar-rate-limit.sh` usan
> `declare -A` y `mapfile`; `humo-jwt.sh` y `probar-rate-limit.sh` no tienen permiso de ejecución: se
> corren con `bash`) y un `python` en el PATH (`run-preprod-tests.sh` no llama a `python3`).

Comandos de la tanda B, desde la raíz del repo (`g` es `scripts/grabacion/grabar.sh`):

```bash
g=scripts/grabacion/grabar.sh
CASO=sin-caso $g terminal B-08 'total' -- 'curl -s -X POST http://localhost:8086/api/donaciones/graphql -H "Content-Type: application/json" -d @scripts/grabacion/consulta-necesidades.json | python3 -m json.tool'
T=$(openssl rand -hex 16)
CASO=CA-05 $g terminal B-04 '200' -- "curl -s -o /dev/null -D - -H 'X-Trace-Id: $T' http://localhost:8086/api/donaciones/contadores"
TRAZA=$T $g toma B-04-grafana
$g toma B-05
CASO=CA-02 $g terminal B-01 'La cadena JWT responde 401, 200 y 403' -- scripts/swarm/humo-jwt.sh
CASO=CA-04 $g terminal B-03 'Todo OK' -- scripts/swarm/caos.sh incentivos-service matar
# paso 6, con la seguridad apagada
CASO=CA-03 $g terminal B-02 'Las tres demostraciones se cumplieron' -- scripts/swarm/probar-rate-limit.sh
# paso 7
CASO=CA-01 MAX_PAUSA_MS=1000 $g terminal B-06 'Suite de validación pre-producción APROBADA' -- ./run-preprod-tests.sh
CASO=CA-06 $g terminal B-07 'FAIL: 0' -- python3 scripts/e2e_correo_de_cuenta.py
```

Las imágenes fijas (`grabar.sh capturas` y `grabar.sh laminas`) no necesitan el stack (`D-02b` sí necesita internet: baja mermaid de jsDelivr): Tade ya las sacó el
2026-12-12. Solo falta `D-06`, en el paso 8.

## Si una toma falla

1. Mirar el detalle en `resultados.tsv` y la captura en `errores/`.
2. Si la toma gastó datos, reponerlos antes de repetir:
   - `A-15`: `grabar.sh sembrar vivo`, hasta dos veces;
   - `A-08`: no se repone sin una base nueva (paso 3);
   - `A-12`: otro archivo, con otros documentos y correos.
3. Repetirla una vez.
4. Si vuelve a fallar, parar y preguntarle a Nico. No seguir con la tanda.

En el ensayo se puede corregir `Grabacion.java` cuando un selector o un texto del sitio no coincide: la
etiqueta de un campo, el nombre de un botón, un paso de más. También cómo se busca lo que la toma
controla (el texto exacto, un selector), pero no qué controla («Tiene que quedar a la vista»): si el sitio
muestra otra cosa, la toma falla y se anota.

Lo que el programa no puede controlar solo se mira en el video antes de dar la toma por buena:

| Toma | Qué se mira |
|---|---|
| `A-01` | Que las cifras de la portada tengan números |
| `A-06` | Que la marca del mapa sea el camión y el estado sea el de la entrega de hoy |
| `A-05` | Las insignias ganadas |
| `A-11` | Que la propuesta aprobada deja de estar pendiente |
| `A-12` | Que sean dos los donantes creados |
| `A-17` | La entrega recién confirmada en `A-15`, con su foto |
| `A-19` | La novedad sin leer, antes de abrirla |
| `B-03` | La copia que cae y la que la reemplaza |
| `B-04` | Que el identificador de la terminal es el mismo que muestra Grafana |
| `B-05` | Que los paneles tienen datos de la tanda A |

## El prompt para Nico

Para pegar en Claude Code, con el repositorio abierto:

```text
Vas a grabar la pantalla del video de la entrega final de DonaTrack, solo y en esta Mac.
Leé docs/entrega-final/12-grabacion.md y la hoja de tomas de docs/entrega-final/06-guion-video.md, y seguí «El orden» paso a paso.
Reglas:
- Nunca muestres en el chat el .env, una clave ni un token, ni los escribas en un archivo que se suba.
- Antes del paso 1, si al .env le falta DEMO_PASSWORD, agregala con un valor al azar de 16 caracteres sin @, sin mostrarla y sin commitear el .env.
- Antes del paso 1, fijate que estén target/grabacion/donantes-cp09.csv y target/grabacion/foto-cp12.jpg; si falta la foto, pedímela.
- Si una toma falla, seguí «Si una toma falla»: repetila una vez y, si vuelve a fallar, pará y preguntame.
- En el ensayo podés corregir selectores o pasos de scripts/grabacion/Grabacion.java; nunca lo que la toma controla.
- Al terminar cada paso, decime en una línea qué tomas pasaron y cuáles fallaron.
Al final: llená la planilla de docs/entrega-final/04-casos-de-prueba.md con target/grabacion/resultados.tsv (Quién: Nico; Entorno: Swarm local en la Mac), sacá la captura D-06, abrí una rama E7_planilla_casos con la planilla y los arreglos del programa, y un PR contra ENTREGA_7. Los videos no van al repositorio: los subo yo a Drive desde target/grabacion/.
```

## Lo que queda afuera

- Subir el material a la carpeta de Drive del grupo: lo hace Nico a mano. Claude no tiene acceso a Drive.
- Voces, cámaras y montaje.
- Convertir los `.webm` a otro formato: el montaje por código los lee como están.
