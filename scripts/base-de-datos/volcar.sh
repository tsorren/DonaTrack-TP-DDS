#!/usr/bin/env bash
# Vuelca la estructura y los datos de un DonaTrack que ya corre (Compose o Swarm).
# Uso: scripts/base-de-datos/volcar.sh [carpeta de salida]      (por defecto, persistencia/entrega)
# Deja donatrack.sql (PostgreSQL: donaciones, incentivos y notificaciones) y logistica.archive.gz (MongoDB).
# No vuelca Keycloak (cuentas y contraseñas), la sesión del sitio, roles ni contraseñas.
# Las credenciales no pasan por este script: cada herramienta las lee del entorno de su contenedor.
set -euo pipefail

salida="${1:-persistencia/entrega}"
contenedor() { docker ps -q -f "name=donatrack[-_]$1" | head -1; }
pg="$(contenedor postgres)"
mongo="$(contenedor mongodb)"
if [ -z "$pg" ] || [ -z "$mongo" ]; then
  echo "No encuentro los contenedores de postgres y de mongodb de DonaTrack. ¿Está levantado el sistema?" >&2
  exit 1
fi
mkdir -p "$salida"

{
  echo "-- DonaTrack: estructura y datos de prueba. Generado por scripts/base-de-datos/volcar.sh el $(date +%F)."
  echo "-- Se carga en un PostgreSQL 16 vacío: psql -U postgres -f donatrack.sql"
  for base in donaciones incentivos notificaciones; do
    docker exec -e BASE="$base" "$pg" sh -c 'pg_dump -U "$POSTGRES_USER" --create --no-owner --no-privileges "$BASE"'
  done
} > "$salida/donatrack.sql"

docker exec "$mongo" sh -c 'mongodump --quiet -u "$MONGO_INITDB_ROOT_USERNAME" -p "$MONGO_INITDB_ROOT_PASSWORD" \
  --authenticationDatabase admin --db logistica --archive --gzip' > "$salida/logistica.archive.gz"

echo "Volcado en $salida:"
ls -l "$salida/donatrack.sql" "$salida/logistica.archive.gz" | awk '{print "  " $5 " bytes  " $NF}'

# Los datos de demo usan @demo.donatrack.test. Cualquier otro correo puede ser de una persona real
# (por ejemplo, el del administrador inicial): se avisa cuántos hay, sin mostrarlos.
ajenos="$(grep -oE '[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)+' "$salida/donatrack.sql" | grep -vc '@demo\.donatrack\.test$' || true)"
if [ "$ajenos" -gt 0 ]; then
  echo "Aviso: hay $ajenos correos que no son @demo.donatrack.test. Revisarlos antes de subir el archivo al repositorio." >&2
fi
