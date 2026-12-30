#!/usr/bin/env bash
set -euo pipefail
BASE="${1:-http://127.0.0.1:8080}"

for i in $(seq 1 30); do
  if curl -fsS "$BASE/health" > /tmp/health.json; then break; fi
  sleep 2
done
cat /tmp/health.json
grep -q '"status":"UP"' /tmp/health.json
grep -q '"components":{"db":{"status":"UP"' /tmp/health.json
curl -fsS -o /dev/null "$BASE/auth/login"
echo "[OK] health + login page pass"
