@echo off
title ThoughtSphere - Java Backend & Console
color 0A
cls
echo =======================================================
echo         THOUGHTSPHERE - JAVA BACKEND RUNNER
echo =======================================================
echo.
echo 1. Start Java Web Server (Port 8080 for React Website)
echo 2. Run Java Console Menu Application (Terminal App)
echo.
set /p choice="Choose an option (1 or 2): "

if not exist "bin" mkdir bin

echo [*] Compiling Java files...
javac -d bin src\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b
)

if "%choice%"=="1" (
    echo [OK] Starting Java Web Server on http://localhost:8080 ...
    java -cp "bin;lib\*;." ThoughtSphereServer
) else (
    echo [OK] Launching Console Application...
    java -cp "bin;lib\*;." ThoughtSphereApp
)

pause
