#!/usr/bin/env bash
set -euo pipefail

fail=0
check() { if "$@"; then echo "PASS: $*"; else echo "FAIL: $*"; fail=1; fi; }

check test -f backend/Dockerfile
check test -f frontend/Dockerfile
check test -f frontend/default.conf.template
check rg -q "baseURL: '/api/v1'" frontend/src/api/apiClient.ts
check rg -q "BACKEND_UPSTREAM" frontend/default.conf.template docker-compose.yml
check rg -q "MINIO_INTERNAL_ENDPOINT" backend/src/main/resources/application.yml docker-compose.yml
if rg -n "MINIO_PUBLIC_ENDPOINT|LOTTERY_MINIO_DOMAIN|EXPECTED_MINIO_PUBLIC_HOST" backend/src frontend/src scripts/e2e_demo.py deploy/nebula -g '!target'; then
  echo "FAIL: obsolete public MinIO deployment dependency remains"; fail=1
else
  echo "PASS: no public MinIO deployment dependency"
fi
check rg -q "health.probes.enabled" backend/src/main/resources/application.yml
check rg -q "server.shutdown: graceful" backend/src/main/resources/application.yml
check rg -q "BASE_URL" scripts/e2e_demo.py
check rg -q "voucher/content" scripts/e2e_demo.py
check rg -q "DEMO_MODE" backend/src/main/resources/application.yml backend/src/main/java/com/lottery/admin/bootstrap/DemoModeStartupValidator.java

if rg -n "localhost:8080|localhost:18080" backend/src frontend/src frontend/default.conf.template frontend/nginx.conf -g '!dist' -g '!node_modules'; then
  echo "FAIL: production source contains a localhost backend dependency"; fail=1
else
  echo "PASS: no localhost backend dependency in production source"
fi

exit "$fail"
