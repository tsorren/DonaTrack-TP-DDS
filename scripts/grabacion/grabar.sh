#!/usr/bin/env bash
# Grabación del video de la entrega final en una PC con el stack local (docs/entrega-final/12-grabacion.md).
# Uso, desde cualquier carpeta del repo:
#   scripts/grabacion/grabar.sh desplegar [réplicas] [seguridad]   Swarm local para grabar (por defecto 2 y true)
#   scripts/grabacion/grabar.sh sembrar [todo|vivo]                  datos de demo con las fotos en localhost:8086
#   scripts/grabacion/grabar.sh bajar                                baja el stack y espera a que se vaya la red
#   scripts/grabacion/grabar.sh toma A-01 [A-02 ...]                 tomas del sitio y de Grafana
#   scripts/grabacion/grabar.sh terminal B-01 'texto final' -- cmd   corre cmd y graba su salida
#   scripts/grabacion/grabar.sh capturas [K-01 ...] | laminas        imágenes fijas
# Todo queda en target/grabacion/ (ignorado por git).
set -euo pipefail

raiz="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$raiz"
salida=target/grabacion
mkdir -p "$salida"

case "${1:-}" in
  desplegar)
    # El stack de siempre más docker-stack.grabacion.yml: publica el gateway y MinIO en localhost para que el
    # navegador vea las fotos. Solo para grabar en una PC; Azure no lo usa.
    export DONATRACK_REPLICAS="${2:-2}" DONATRACK_SEGURIDAD="${3:-true}"
    scripts/swarm/desplegar.sh --solo-generar   # interpola el .env y la seguridad en target/swarm/stack.json
    docker stack deploy --resolve-image never -c target/swarm/stack.json -c docker-stack.override.yml \
      -c scripts/grabacion/docker-stack.grabacion.yml donatrack
    exit 0 ;;
  sembrar)
    SEEDER_FOTOS_URL_BASE=http://localhost:8086 exec scripts/swarm/sembrar.sh "${2:-todo}" ;;
  bajar)
    docker stack rm donatrack || true
    while docker network inspect donatrack_preprod-network >/dev/null 2>&1; do sleep 2; done
    exit 0 ;;
esac

# La terminal corre los comandos con este mismo bash (en Windows, "bash" a secas puede ser el de WSL).
GRABACION_BASH="$BASH"
command -v cygpath >/dev/null && GRABACION_BASH="$(cygpath -w "$BASH")"
export GRABACION_BASH

# Playwright sale del perfil visual del cliente liviano: ninguna dependencia nueva.
cp_archivo="$salida/classpath.txt"
if [ ! -s "$cp_archivo" ]; then
  mvn -q -pl cliente-liviano -Pvisual dependency:build-classpath -Dmdep.outputFile="$raiz/$cp_archivo" >&2
fi
exec java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "$(cat "$cp_archivo")" scripts/grabacion/Grabacion.java "$@"
