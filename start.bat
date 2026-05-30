@echo off
chcp 65001 >nul 2>&1
title WebMe v2

echo.
echo  ==========================================
echo         WebMe v2 - One Click Start
echo  ==========================================
echo.

cd /d "%~dp0"

echo [1/4] Checking Docker...
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker not running.
    pause
    exit /b 1
)
echo      Docker OK

echo [2/4] Starting MySQL + Redis...
cd infra
docker-compose up -d
if %errorlevel% neq 0 (
    echo [ERROR] docker-compose failed
    pause
    exit /b 1
)
echo      Waiting 10s for MySQL...
timeout /t 10 /nobreak >nul
echo      Infrastructure ready

echo [3/4] Starting backend...
cd /d "%~dp0server"
start "WebMe-Backend" cmd /k "mvnw.cmd spring-boot:run"
echo      Backend starting on :8080

echo [4/4] Starting frontend...
cd /d "%~dp0web"
start "WebMe-Frontend" cmd /k "npm run dev"
echo      Frontend starting on :5173

echo.
echo  ==========================================
echo   Frontend:  http://localhost:5173
echo   Backend:   http://localhost:8080
echo   MySQL:     localhost:3307
echo   Redis:     localhost:6379
echo  ==========================================
echo.
echo  Press any key to STOP all services...
pause >nul

echo Stopping...
taskkill /FI "WINDOWTITLE eq WebMe-Backend*" /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq WebMe-Frontend*" /F >nul 2>&1
cd /d "%~dp0infra"
docker-compose down
echo Done.
timeout /t 2 /nobreak >nul
