@echo off
set "SCRIPT_DIR=%~dp0"
set "JASMIN_JAR=%SCRIPT_DIR%tools\jasmin.jar"
java -cp "%SCRIPT_DIR%out" Main %*