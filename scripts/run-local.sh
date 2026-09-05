#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

mvn -q -DskipTests package

start() {
  local module="$1"
  (cd "$module" && java -jar "target/${module}-1.0.0-SNAPSHOT.jar") &
  echo "started $module pid $!"
}

start discovery-server
sleep 4
start api-gateway
start user-service
start expense-service
start budget-service
start notification-service
start analytics-service

echo "Backend services launching on 8761, 8080-8085"
echo "Start the UI with:  cd frontend && npm install && npm run dev"
wait
