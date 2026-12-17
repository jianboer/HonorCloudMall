#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose up -d
echo "Waiting for MySQL..."
sleep 15
echo "Infra started: MySQL(3306) Redis(6379) RabbitMQ(5672/15672) Nacos(8848)"