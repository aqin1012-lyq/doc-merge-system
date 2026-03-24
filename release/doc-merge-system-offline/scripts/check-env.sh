#!/usr/bin/env bash
set -e

echo "[1/3] Java version"
java -version

echo "\n[2/3] Ollama version"
ollama --version

echo "\n[3/3] Ollama models"
ollama list
