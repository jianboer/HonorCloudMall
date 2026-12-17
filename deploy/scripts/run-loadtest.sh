#!/usr/bin/env bash
# 远程/本机均可：对网关跑并发与鲁棒性套件。
#   GATEWAY_URL=http://HOST:8080 ./deploy/scripts/run-loadtest.sh
#   ./deploy/scripts/run-loadtest.sh --base http://HOST:8080 --suite concurrency,authz
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
if ! command -v python3 >/dev/null 2>&1; then
  echo "需要 Python 3.8+（python3）" >&2
  exit 2
fi
exec python3 "$ROOT/loadtest.py" "$@"
