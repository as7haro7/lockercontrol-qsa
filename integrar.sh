#!/usr/bin/env bash
# Copia el kit sin sobrescribir archivos del repositorio existente.
set -euo pipefail
src=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
dst=$(cd -- "${1:-.}" && pwd)
[[ "$src" != "$dst" ]] || { echo 'El kit ya está en este directorio.'; exit 0; }
copy_new() {
  local rel="$1" target="${2:-$1}"
  if [[ -e "$dst/$target" || -L "$dst/$target" ]]; then echo "CONSERVADO: $target (comparar con $src/$rel)"; return; fi
  mkdir -p -- "$(dirname -- "$dst/$target")"
  cp -- "$src/$rel" "$dst/$target"
  echo "COPIADO: $target"
}
if [[ -e "$dst/AGENTS.md" || -L "$dst/AGENTS.md" ]]; then copy_new AGENTS.md AGENTS.construccion.md; else copy_new AGENTS.md; fi
for f in requerimientos.md progress.md DECISIONES.md PLAN-DESARROLLO.md PRODUCT.md DESIGN.md PROMPT-INICIO.md SKILLS.md; do copy_new "$f"; done
while IFS= read -r -d '' f; do copy_new "${f#"$src/"}"; done < <(find "$src/.agents/skills" "$src/referencias-dev" "$src/scripts" -type f -print0)
echo 'Listo. Si se conservó AGENTS.md anterior, el prompt indica leer AGENTS.construccion.md; revisar conflictos antes de programar. No se cambió ReqView ni Git.'
