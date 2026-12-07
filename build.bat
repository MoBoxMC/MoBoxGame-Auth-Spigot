@echo off
setlocal
cd /d "%~dp0"
set "LOCAL_REPO=%~dp0..\.m2repo"
if exist "%LOCAL_REPO%" (
    set "LOCAL_REPO=%LOCAL_REPO:\=/%"
    call mvnw.cmd -B "-Dmaven.repo.local=%LOCAL_REPO%" clean verify
) else (
    call mvnw.cmd -B clean verify
)
if errorlevel 1 (
    echo Build failed.
    exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\verify-jar.ps1"
if errorlevel 1 (
    echo JAR content check failed.
    exit /b 1
)
echo Build completed.
