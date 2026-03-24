@echo off
set BASE_DIR=%~dp0..
if not exist "%BASE_DIR%\data\uploads" mkdir "%BASE_DIR%\data\uploads"
if not exist "%BASE_DIR%\data\exports" mkdir "%BASE_DIR%\data\exports"
if not exist "%BASE_DIR%\data\db" mkdir "%BASE_DIR%\data\db"
if not exist "%BASE_DIR%\logs" mkdir "%BASE_DIR%\logs"
java -jar "%BASE_DIR%\target\doc-merge-system-1.0.0.jar" --spring.config.location="%BASE_DIR%\config\application-offline.yml"
