#!/usr/bin/env bash
set -e
BASE_DIR=$(cd "$(dirname "$0")/.." && pwd)
mkdir -p "$BASE_DIR/data/uploads" "$BASE_DIR/data/exports" "$BASE_DIR/data/db" "$BASE_DIR/logs"
java -jar "$BASE_DIR/target/doc-merge-system-1.0.0.jar" --spring.config.location="$BASE_DIR/config/application-offline.yml"
