#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:18080}"
NO_PROXY='*' no_proxy='*' HTTP_PROXY= HTTPS_PROXY= ALL_PROXY= \
  curl --fail-with-body --silent --show-error "${BASE_URL}/actuator/health" >/dev/null
NO_PROXY='*' no_proxy='*' HTTP_PROXY= HTTPS_PROXY= ALL_PROXY= \
  curl --fail-with-body --silent --show-error "${BASE_URL}/api/v1/system/health" >/dev/null

echo "lottery_admin health: PASS (${BASE_URL})"
