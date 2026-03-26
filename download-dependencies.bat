@echo off
set "DEST_DIR=%~dp0JAVA PROJECT\lib"
if not exist "%DEST_DIR%" mkdir "%DEST_DIR%"

set "DEST_FILE=%DEST_DIR%\mysql-connector-j-9.6.0.jar"
echo Checking for MySQL Connector/J dependency...

if exist "%DEST_FILE%" (
    echo Dependency mysql-connector-j-9.6.0.jar already exists at %DEST_DIR%.
) else (
    echo Downloading MySQL Connector/J...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.1.0/mysql-connector-j-9.1.0.jar' -OutFile '%DEST_FILE%'"
    if %errorlevel% equ 0 (
        echo Download successful.
    ) else (
        echo Download failed. Please download manually and place inside "%DEST_DIR%".
    )
)
pause
