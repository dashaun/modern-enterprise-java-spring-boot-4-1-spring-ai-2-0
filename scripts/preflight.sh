#!/usr/bin/env bash
set -euo pipefail
java -version
docker version >/dev/null
./mvnw -q test
if ! command -v grpcurl >/dev/null 2>&1; then
  echo "Optional stage tool missing: install grpcurl for the gRPC demo."
fi
echo "Preflight passed: Java, Docker, and tests are ready."
