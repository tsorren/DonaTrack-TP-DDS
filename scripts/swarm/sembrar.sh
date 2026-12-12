#!/usr/bin/env bash
# Carga los datos de demo (demo/seeder, docs/testing/demo-seeder.md) sobre el stack de Swarm que ya corre.
# En Compose el seeder es un servicio del overlay docker-compose.seed.yml; en Swarm entra como un contenedor
# suelto a la red del stack, que es attachable, y encuentra a los servicios por su nombre.
# Uso: scripts/swarm/sembrar.sh [todo|vivo]
#   todo  seis meses de historia y lo de hoy; pide la base vacía (stack recién desplegado). Por defecto.
#   vivo  saca otro camión a la calle sin borrar nada (hasta dos veces después de `todo`).
#   ENV_FILE  .env con el que se desplegó el stack (por defecto, el de la raíz). Tiene que tener DEMO_PASSWORD.
#   STACK     nombre del stack (donatrack)
#   RED       red del stack (${STACK}_preprod-network)
#   SEEDER_FOTOS_URL_BASE  dirección con la que el navegador llega al gateway. Queda guardada en las fotos
#                          sembradas: no tiene valor por defecto. Si falta, se usa PUBLICA_URL_GATEWAY.
#   SEEDER_SEGUIMIENTO_URL_BASE  enlace «Seguí el recorrido» de los avisos sembrados. Si falta, sale de
#                          CLIENTE_LIVIANO_BASE_URL, como el de Logística; sin las dos, el seeder usa localhost:8090.
# Las claves pasan al contenedor por nombre de variable (-e NOMBRE): no quedan en los argumentos.
set -euo pipefail

raiz="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$raiz"
env_file="${ENV_FILE:-$raiz/.env}"
stack="${STACK:-donatrack}"
red="${RED:-${stack}_preprod-network}"
modo="${1:-todo}"

case "$modo" in
  todo|vivo) ;;
  *) echo "Uso: scripts/swarm/sembrar.sh [todo|vivo]" >&2; exit 1 ;;
esac
[ -f "$env_file" ] || { echo "Falta $env_file" >&2; exit 1; }

# Igual que desplegar.sh: docker run --env-file no saca las comillas ni interpola, compose sí.
set -a
# shellcheck disable=SC1090
. "$env_file"
set +a

export SEEDER_FOTOS_URL_BASE="${SEEDER_FOTOS_URL_BASE:-${PUBLICA_URL_GATEWAY:-}}"
sitio="${CLIENTE_LIVIANO_BASE_URL:-}"
seguimiento="${SEEDER_SEGUIMIENTO_URL_BASE:-${sitio:+${sitio%/}/seguimiento}}"
[ -z "$seguimiento" ] || export SEEDER_SEGUIMIENTO_URL_BASE="$seguimiento"
[ -n "${DEMO_PASSWORD:-}" ] || { echo "Falta DEMO_PASSWORD en $env_file (10 caracteres o más, sin @)" >&2; exit 1; }
[ -n "$SEEDER_FOTOS_URL_BASE" ] || {
  echo "Falta SEEDER_FOTOS_URL_BASE o PUBLICA_URL_GATEWAY: la dirección pública del gateway para las fotos" >&2
  exit 1
}
docker network inspect "$red" >/dev/null 2>&1 || {
  echo "No existe la red $red: desplegá primero con scripts/swarm/desplegar.sh" >&2
  exit 1
}

docker build -q -t donatrack/demo-seeder:local demo/seeder >/dev/null

# Las variables que lee demo/seeder/seeder/config.py.
variables=(DEMO_PASSWORD SEEDER_FOTOS_URL_BASE SEEDER_SEGUIMIENTO_URL_BASE AUTH_ADMIN_EMAIL AUTH_ADMIN_PASSWORD
  KC_BOOTSTRAP_ADMIN_USERNAME KC_BOOTSTRAP_ADMIN_PASSWORD POSTGRES_PASSWORD
  LOGISTICA_MONGO_USER LOGISTICA_MONGO_PASSWORD LOGISTICA_MINIO_PASSWORD)
paso=()
for v in "${variables[@]}"; do paso+=(-e "$v"); done

docker run --rm --network "$red" "${paso[@]}" donatrack/demo-seeder:local "$modo"
