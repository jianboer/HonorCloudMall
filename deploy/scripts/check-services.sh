#!/usr/bin/env bash
# 联调前快速检查 Nacos 是否已注册关键服务（支付依赖 inventory-service）
set -euo pipefail
NACOS="${NACOS_ADDR:-127.0.0.1:8848}"
REQUIRED=(inventory-service trade-service identity-service product-service gateway)
echo "Checking Nacos at $NACOS ..."
for svc in "${REQUIRED[@]}"; do
  count=$(curl -sf "http://${NACOS}/nacos/v1/ns/instance/list?serviceName=${svc}" | grep -o '"ip"' | wc -l | tr -d ' ')
  if [[ "${count:-0}" -eq 0 ]]; then
    echo "MISSING: $svc (no instance in Nacos)"
  else
    echo "OK: $svc instances=$count"
  fi
done
echo "Tip: pay order needs inventory-service UP; admin GET /api/admin/health with admin JWT for full probe."