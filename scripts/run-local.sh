#!/usr/bin/env bash
# 本地开发：拉起依赖中间件并运行四个服务。
# 用法: ./scripts/run-local.sh [up|down]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

COMPOSE="docker compose -f deploy/docker-compose.yml"

case "${1:-up}" in
  up)
    echo ">> 启动中间件 (mongo / redis / rabbitmq)"
    $COMPOSE up -d mongo redis rabbitmq
    echo ">> 等待中间件就绪 ..."
    sleep 5
    echo ">> 依次启动服务（Ctrl-C 退出后执行 'down' 清理中间件）"
    for m in mall-ai-search mall-ai-recommend mall-ai-chat mall-ai-gateway; do
      echo "   - $m"
      mvn -q -pl "$m" -am spring-boot:run &
    done
    wait
    ;;
  down)
    $COMPOSE down
    ;;
  *)
    echo "用法: $0 [up|down]"
    exit 1
    ;;
esac
