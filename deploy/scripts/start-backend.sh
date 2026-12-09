#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT/backend"
MODULES=(gateway identity-service product-service inventory-service promotion-service trade-service aftersale-service search-service)
for m in "${MODULES[@]}"; do
  echo "Starting $m ..."
  mvn -q -pl "$m" -am spring-boot:run &
  sleep 8
done
echo "All backend modules starting in background."