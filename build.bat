@echo off
set "SCRIPT_DIR=%~dp0"
set "JASMIN_JAR=%SCRIPT_DIR%tools\jasmin.jar"

if "%~1"=="jasmin" (
    shift
    java -jar "%JASMIN_JAR%" %*
    exit /b
)

java -cp "%SCRIPT_DIR%out" Main %*