#!/usr/bin/env bash
set -euo pipefail
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT/backend"
MODULES=(gateway identity-service product-service inventory-service promotion-service trade-service aftersale-service search-service)
for m in "${MODULES[@]}"; do
  echo "Starting $m ..."
  mvn -q -pl "$m" -am spring-boot:run &
  if [[ "$m" == "inventory-service" || "$m" == "trade-service" ]]; then
    sleep 12
  else
    sleep 8
  fi
done
echo "All backend modules starting in background."