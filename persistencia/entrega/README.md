# Base de datos para la entrega final

La consigna pide un script de la base con la estructura y datos de prueba. DonaTrack usa dos motores, así que
son dos archivos: uno de PostgreSQL y uno de MongoDB.

| Archivo | Qué tiene | Estado |
|---|---|---|
| `estructura.sql` | Las bases `donaciones`, `incentivos` y `notificaciones`, sin datos: 53 tablas, sus índices y restricciones | Hecho el 2026-12-12, aplicando las migraciones de cada servicio sobre un PostgreSQL 16 vacío |
| `donatrack.sql` | Las mismas tres bases, con estructura y datos | Hecho el 2026-12-15: volcado del sitio de Azure con `volcar.sh` y limpiado (ver [Qué se limpió](#qué-se-limpió)) |
| `logistica.archive.gz` | La base `logistica` de MongoDB, con datos | Hecho el 2026-12-15, en el mismo volcado. No necesitó limpieza |

## Cómo se carga

Con Docker, sin instalar nada:

```bash
scripts/base-de-datos/probar-carga.sh persistencia/entrega
```

Levanta un PostgreSQL 16 y un MongoDB 7 descartables, carga `donatrack.sql` y, si está, `logistica.archive.gz`,
cuenta las filas de cada tabla y los documentos de cada colección, y borra los contenedores al terminar. Mientras
falte el volcado, sale con «Falta …/donatrack.sql». Para probar solo la estructura, copiar `estructura.sql` como
`donatrack.sql` en otra carpeta y pasarle esa carpeta. Usa las imágenes `postgres:16-alpine` y
`mongo:7.0` que ya estén en la máquina.

A mano, en un servidor propio:

```bash
psql -U postgres -f donatrack.sql
mongorestore --archive=logistica.archive.gz --gzip
```

[VERIFIED] 2026-12-12: `estructura.sql`, copiado como `donatrack.sql`, carga sin errores con `probar-carga.sh` en
`postgres:16-alpine` (16.16) y deja las 53 tablas vacías.
La carga a mano no se probó. Dos cosas pueden fallar fuera de ese contenedor:

- El archivo trae las líneas `\restrict` y `\unrestrict`, que agregan las versiones recientes de `pg_dump` (este
  se hizo con la 16.16). [INFERRED] Un `psql` más viejo no las conoce: sin `ON_ERROR_STOP`, avisa un error en
  cada una y sigue.
- Las bases se crean con `LOCALE = 'en_US.utf8'`. [INFERRED] Un PostgreSQL instalado en Windows nombra sus
  locales de otra forma y el `CREATE DATABASE` puede fallar.

[VERIFIED] 2026-12-15: `donatrack.sql` y `logistica.archive.gz` cargan sin errores con `probar-carga.sh` (salida 0).
Quedan, entre otras, 93 personas, 379 ítems de donación y 1479 notificaciones en PostgreSQL, y 215 entregas y
175 rutas en MongoDB.

## Qué se limpió

El volcado del 2026-12-15 se revisó antes de subirlo, porque el repositorio es público. Se cambiaron 69 líneas de
`donatrack.sql`, todas con reemplazos de texto que no tocan identificadores ni relaciones:

- **Una cuenta real.** Una integrante del grupo se registró en el sitio con su correo personal. Su correo pasó a
  `ines.romero@demo.donatrack.test` (2 líneas) y su nombre a «Inés Romero» (3 líneas).
- **Claves en los avisos de bienvenida.** Los 64 avisos `DONANTE_REGISTRADO` de `notificaciones.notificacion`
  guardan «Usuario: … / Password: …» en texto plano. La clave quedó como `********`.

Lo demás ya era sintético: correos `@demo.donatrack.test` y sus subdominios, `admin@donatrack.com` (constante de
`AdminConstantes.java`), IP del rango de documentación 192.0.2.0/24 y mensajes de contacto inventados. El archivo
de MongoDB no tiene correos ni IP.

## Qué no trae

- **Las cuentas.** Usuarios, contraseñas y roles viven en Keycloak, que no se vuelca. Con solo estos archivos no
  se puede iniciar sesión: las cuentas de demo las crea `demo/seeder/`.
- **La sesión del sitio** (base `cliente`): son datos de corta vida que crea la librería al arrancar.
- **Las fotos y los padrones CSV,** que están en MinIO.
- **La base `logistica` de PostgreSQL.** Existe para un perfil de Logística que los entornos no usan: Logística
  corre con MongoDB.

## Cómo se vuelca

```bash
scripts/base-de-datos/volcar.sh persistencia/entrega
```

Se corre en la máquina donde corre el sistema, con Compose o con Swarm. Busca los contenedores por nombre
(`donatrack-postgres-local`, `donatrack-postgres` o `donatrack_postgres.1…`, y lo mismo con `mongodb`). En
Swarm, `docker ps` solo ve los contenedores del nodo donde se corre: hay que correrlo en el nodo que tiene las
tareas de `postgres` y `mongodb`. Las credenciales no son argumentos del script ni quedan en un archivo: cada herramienta
las lee del entorno de su contenedor. `mongodump` las recibe como argumento dentro del contenedor (igual que el
chequeo de salud de `mongodb`), así que mientras corre se ven en la lista de procesos del servidor.

**Cuándo volcar:** justo después de cargar los datos de demo (`scripts/swarm/sembrar.sh`) y antes de grabar o de
abrir el sitio a otras personas. Lo que se carga después queda en el volcado, y el repositorio es público:

- Un registro hecho en el video (CP-02) o un mensaje de contacto (CP-15) deja el correo que se tipeó.
- La tabla `notificaciones.mensaje_contacto` guarda la IP de quien escribió.
- El script avisa cuántos correos de `donatrack.sql` no son `@demo.donatrack.test`, pero no revisa IP ni el
  archivo de MongoDB, que va comprimido.

Antes de subir los dos archivos, revisar que no haya datos de personas reales.
