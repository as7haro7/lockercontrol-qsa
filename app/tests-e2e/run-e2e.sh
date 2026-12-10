#!/usr/bin/env bash
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")/.." && pwd)"
E2E_DIR="$(cd "$(dirname "$0")" && pwd)"
DB_DIR="$APP_DIR/target/e2e-db"
PORT="${E2E_PORT:-8089}"
JAR_PATH="$APP_DIR/target/lockercontrol-0.0.1-SNAPSHOT.jar"

rm -rf "$DB_DIR"
mkdir -p "$DB_DIR"

if [[ ! -f "$JAR_PATH" ]]; then
  (cd "$APP_DIR" && ./mvnw -q -DskipTests package)
fi

SERVER_PID=""
cleanup() {
  if [[ -n "$SERVER_PID" ]] && kill -0 "$SERVER_PID" 2>/dev/null; then
    kill "$SERVER_PID" || true
    wait "$SERVER_PID" || true
  fi
}
trap cleanup EXIT

wait_for_server() {
  for _ in $(seq 1 60); do
    if curl -s -o /dev/null -w "%{http_code}" "http://127.0.0.1:$PORT/login" | grep -q "200"; then
      return 0
    fi
    sleep 0.5
  done
  echo "ERROR: el servidor no respondio en el puerto $PORT"
  return 1
}

echo "[1/2] Arrancando instancia 1 para CP-CN-01..14..."
LOCKER_ADMIN_USER="encargado" \
LOCKER_ADMIN_PASSWORD="${LOCKER_ADMIN_PASSWORD:-ClaveE2ESintetica#2026}" \
java -jar "$JAR_PATH" \
  --server.port="$PORT" \
  --spring.datasource.url="jdbc:h2:file:$DB_DIR/lockercontrol;DB_CLOSE_ON_EXIT=TRUE" \
  > "$APP_DIR/target/e2e-server-1.log" 2>&1 &
SERVER_PID=$!
wait_for_server

REPORT_DIR="$(cd "$APP_DIR/.." && pwd)/evidence/fase-03/testing/reportes"
mkdir -p "$REPORT_DIR"

(cd "$E2E_DIR" && BASE_URL="http://127.0.0.1:$PORT" PLAYWRIGHT_JSON_OUTPUT="$REPORT_DIR/playwright-cp-cn-01-14.json" npx playwright test tests/lockercontrol.spec.mjs)

echo "[2/2] Reiniciando instancia 2 sobre el mismo archivo H2 para CP-CN-15..."
kill "$SERVER_PID"
wait "$SERVER_PID" || true
SERVER_PID=""

LOCKER_ADMIN_USER="encargado" \
LOCKER_ADMIN_PASSWORD="" \
java -jar "$JAR_PATH" \
  --server.port="$PORT" \
  --spring.datasource.url="jdbc:h2:file:$DB_DIR/lockercontrol;DB_CLOSE_ON_EXIT=TRUE" \
  > "$APP_DIR/target/e2e-server-2.log" 2>&1 &
SERVER_PID=$!
wait_for_server

(cd "$E2E_DIR" && BASE_URL="http://127.0.0.1:$PORT" PLAYWRIGHT_JSON_OUTPUT="$REPORT_DIR/playwright-cp-cn-15.json" npx playwright test tests/persistencia.spec.mjs)
