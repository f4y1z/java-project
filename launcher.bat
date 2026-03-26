@echo off
TITLE Gym Management System Launcher
set "PROJECT_ROOT=%~dp0JAVA PROJECT\GYM MANAGEMENT SYSTEM"
set "SRC_DIR=%PROJECT_ROOT%\src"
set "OUT_DIR=%PROJECT_ROOT%\out\build-check"
set "JAR_PATH=%~dp0JAVA PROJECT\lib\mysql-connector-j-9.6.0.jar"

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

echo [1/3] Locating JDK...
set "JAVAC_CMD=javac"
set "JAVA_CMD=java"
where javac >nul 2>nul
if %errorlevel% neq 0 (
    if exist "%ProgramFiles%\JetBrains\IntelliJ IDEA 2025.3.4\jbr\bin\javac.exe" (
        set "JAVAC_CMD=%ProgramFiles%\JetBrains\IntelliJ IDEA 2025.3.4\jbr\bin\javac.exe"
        set "JAVA_CMD=%ProgramFiles%\JetBrains\IntelliJ IDEA 2025.3.4\jbr\bin\java.exe"
    ) else (
        echo Error: javac not found in PATH. Please install a JDK or open in your IDE.
        pause
        exit /b 1
    )
)

echo [2/3] Compiling project files...
if exist "%PROJECT_ROOT%\sources.txt" del "%PROJECT_ROOT%\sources.txt"

REM FIX: Replace backslashes with forward slashes so javac's @argfile
REM      doesn't eat them as escape characters (e.g. \G becoming G).
setlocal enabledelayedexpansion
for /R "%SRC_DIR%" %%F in (*.java) do (
    set "FPATH=%%F"
    set "FPATH=!FPATH:\=/!"
    echo "!FPATH!" >> "%PROJECT_ROOT%\sources.txt"
)
endlocal

"%JAVAC_CMD%" -cp "%JAR_PATH%" -d "%OUT_DIR%" @"%PROJECT_ROOT%\sources.txt"

if %errorlevel% neq 0 (
    echo Error: Compilation failed!
    pause
    exit /b %errorlevel%
)

echo [3/3] Compilation successful. Launching the Gym Management System...
"%JAVA_CMD%" -cp "%OUT_DIR%;%JAR_PATH%" Main
pause