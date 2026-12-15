#!/usr/bin/env bash
# Carga el volcado en bases vacías y cuenta lo que quedó. Sirve para comprobar que el volcado se puede usar.
# Uso: scripts/base-de-datos/probar-carga.sh [carpeta del volcado]   (por defecto, persistencia/entrega)
# Levanta un PostgreSQL 16 y un MongoDB 7 descartables, sin puertos publicados, y los borra al terminar.
# Usa las imágenes que ya están en la máquina: no descarga nada.
set -euo pipefail

carpeta="${1:-persistencia/entrega}"
[ -f "$carpeta/donatrack.sql" ] || { echo "Falta $carpeta/donatrack.sql" >&2; exit 1; }

pg=""
mongo=""
limpiar() { [ -z "$pg$mongo" ] || docker rm -f $pg $mongo >/dev/null; }
trap limpiar EXIT

# Sin contraseña: el contenedor no publica puertos y vive lo que dura la prueba.
pg="$(docker run -d --pull never -e POSTGRES_HOST_AUTH_METHOD=trust postgres:16-alpine)"
# Por TCP solo contesta el servidor definitivo, no el temporal que usa el arranque.
for _ in $(seq 60); do
  docker exec "$pg" psql -U postgres -h 127.0.0.1 -qAtc 'select 1' >/dev/null 2>&1 && break
  sleep 1
done
docker exec -i "$pg" psql -U postgres -q -v ON_ERROR_STOP=1 < "$carpeta/donatrack.sql" >/dev/null

echo "PostgreSQL: filas por tabla"
for base in donaciones incentivos notificaciones; do
  docker exec -i "$pg" psql -U postgres -d "$base" -qAt <<'SQL' | sed 's/^/  /'
select format('select %L || '' '' || count(*) from %I.%I', schemaname || '.' || tablename, schemaname, tablename)
from pg_tables where schemaname not in ('pg_catalog', 'information_schema') order by 1 \gexec
SQL
done

if [ -s "$carpeta/logistica.archive.gz" ]; then
  mongo="$(docker run -d --pull never mongo:7.0)"
  for _ in $(seq 60); do
    docker exec "$mongo" mongosh --quiet --eval 'db.runCommand({ ping: 1 }).ok' >/dev/null 2>&1 && break
    sleep 1
  done
  docker exec -i "$mongo" mongorestore --quiet --archive --gzip < "$carpeta/logistica.archive.gz"
  echo "MongoDB: documentos por colección de logistica"
  docker exec "$mongo" mongosh --quiet logistica --eval \
    'db.getCollectionNames().sort().forEach((c) => print("  " + c + " " + db[c].countDocuments()))'
else
  echo "No hay $carpeta/logistica.archive.gz: se saltea MongoDB."
fi
