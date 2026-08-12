#!/usr/bin/env bash
set -euo pipefail

curl --fail --silent --show-error --max-time 120 \
  -H 'Content-Type: application/json' \
  -d '{"model":"llama3.2:3b","prompt":"Reply with READY","stream":false}' \
  http://localhost:11435/api/generate >/dev/null

echo "Ollama is warm and ready for the live demo."
