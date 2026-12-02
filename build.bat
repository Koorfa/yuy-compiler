@echo off
set "SCRIPT_DIR=%~dp0"
set "JASMIN_JAR=%SCRIPT_DIR%tools\jasmin.jar"

if "%~1"=="jasmin" (
    shift
    java -jar "%JASMIN_JAR%" %*
    exit /b
)

javac -d "%SCRIPT_DIR%src" -sourcepath "%SCRIPT_DIR%src" "%SCRIPT_DIR%src\Main.java"

if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)

java -cp "%SCRIPT_DIR%src" Main %*