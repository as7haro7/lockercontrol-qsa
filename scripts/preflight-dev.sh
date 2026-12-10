#!/usr/bin/env bash
set -u
failed=0
for c in git java node npm agy; do
  if command -v "$c" >/dev/null 2>&1; then printf 'OK %s: %s\n' "$c" "$(command -v "$c")"; else printf 'FALTA %s\n' "$c"; failed=1; fi
done
if command -v java >/dev/null 2>&1; then
  java -version 2>&1
  version=$(java -version 2>&1 | head -n1)
  if [[ "$version" != *'"21.'* && "$version" != *'"21"'* ]]; then echo 'Revisar: se requiere Java 21'; failed=1; fi
fi
for c in mvn reqview drawio dot; do command -v "$c" >/dev/null 2>&1 && echo "OK opcional $c" || echo "INFO: $c no encontrado (no instalar automáticamente)"; done
if [[ -f app/mvnw ]]; then echo 'Wrapper encontrado en app/'; elif [[ -f mvnw ]]; then echo 'Wrapper encontrado en raíz'; else echo 'INFO: wrapper pendiente de scaffold'; fi
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then git status --short; else echo 'INFO: fuera de repositorio Git'; fi
exit "$failed"
