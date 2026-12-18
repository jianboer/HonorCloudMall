#!/usr/bin/env bash
set -euo pipefail
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"

# 安全密钥：生产必须覆盖；本地开发可使用下列占位（勿提交真实生产密钥）
export HONOR_JWT_SECRET="${HONOR_JWT_SECRET:-honor-dev-only-jwt-secret-change-me-32b}"
export HONOR_INTERNAL_TOKEN="${HONOR_INTERNAL_TOKEN:-honor-dev-only-internal-token-change-me}"
# 可选：多实例时固定 Snowflake worker，避免同机哈希碰撞
# export SNOWFLAKE_WORKER_ID=1
# export SNOWFLAKE_DATACENTER_ID=1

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
