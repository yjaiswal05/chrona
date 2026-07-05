#!/usr/bin/env bash
set -euo pipefail

endpoint="${COGNEE_ENDPOINT:?Set COGNEE_ENDPOINT}"
key="${COGNEE_API_KEY:?Set COGNEE_API_KEY}"
dataset="${1:-chrona-demo-$(date +%Y%m%d%H%M%S)}"
demo_dir="$(cd "$(dirname "$0")/.." && pwd)/demo-data"

echo "Creating dataset $dataset..."
create=$(curl -sS -X POST "$endpoint/api/v1/datasets" -H "X-Api-Key: $key" -H "Content-Type: application/json" -d "{\"name\":\"$dataset\"}")
datasetId=$(echo "$create" | sed -n 's/.*"id"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p')
echo "Dataset ID: $datasetId"

if [ ! -d "$demo_dir" ]; then
  echo "demo-data not found at $demo_dir"; exit 1
fi

for f in "$demo_dir"/*; do
  if [ -f "$f" ]; then
    echo "Uploading $f..."
    curl -sS -X POST "$endpoint/api/v1/remember" -H "X-Api-Key: $key" -F "data=@$f" -F "datasetName=$dataset" -F "run_in_background=false"
    echo
    sleep 0.2
  fi
done

echo "Triggering cognify..."
curl -sS -X POST "$endpoint/api/v1/cognify" -H "X-Api-Key: $key" -H "Content-Type: application/json" -d "{\"datasets\":[\"$datasetId\"],\"run_in_background\":false}"
echo "Done."
