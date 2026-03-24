@echo off
echo [1/3] Java version
java -version

echo.
echo [2/3] Ollama version
ollama --version

echo.
echo [3/3] Ollama models
ollama list
