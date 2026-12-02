#!/usr/bin/env bash
# Renderiza los .puml de esta carpeta a PNG y SVG (requiere plantuml y graphviz).
#   ./render.sh                  -> todos
#   ./render.sh donaciones/x.puml -> uno
set -euo pipefail
cd "$(dirname "$0")"
export PATH="/opt/homebrew/bin:$PATH"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=${TMPDIR:-/tmp} -Djava.awt.headless=true"
export PLANTUML_LIMIT_SIZE=16384

if [ "$#" -gt 0 ]; then
  archivos=("$@")
else
  archivos=()
  while IFS= read -r f; do archivos+=("$f"); done < <(find . -name '*.puml' -not -path './common/*' | sort)
fi

for f in "${archivos[@]}"; do
  echo "render $f"
  plantuml -tpng -o png "$f" 2>&1 | grep -v 'Picked up' || true
  plantuml -tsvg -o svg "$f" 2>&1 | grep -v 'Picked up' || true
done
