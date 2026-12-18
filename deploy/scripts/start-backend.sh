#!/usr/bin/env bash
set -euo pipefail
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"
export DB_PASSWORD="${DB_PASSWORD:-root}"
export RABBITMQ_PASSWORD="${RABBITMQ_PASSWORD:-guest}"
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
# Load secrets from project-root .env (gitignored, do not commit keys)
if [[ -f "$ROOT/.env" ]]; then
  set -a
  # shellcheck disable=SC1091
  source "$ROOT/.env"
  set +a
fi
cd "$ROOT/backend"
MODULES=(gateway identity-service product-service inventory-service promotion-service trade-service aftersale-service search-service)
for m in "${MODULES[@]}"; do
  echo "Starting $m ..."
  mvn -q -pl "$m" spring-boot:run &
  if [[ "$m" == "inventory-service" || "$m" == "trade-service" ]]; then
    sleep 12
  else
    sleep 8
  fi
done
echo "All backend modules starting in background."
