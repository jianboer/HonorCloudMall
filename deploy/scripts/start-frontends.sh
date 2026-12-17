#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
for app in buyer-web:5173 admin-web:5174 merchant-web:5175; do
  name="${app%%:*}"
  port="${app##*:}"
  (cd "$ROOT/frontend/$name" && npm install && npm run dev -- --host 0.0.0.0 --port "$port") &
done
echo "Frontends starting: buyer :5173, admin :5174, merchant :5175 (gateway should be :8080)"
wait