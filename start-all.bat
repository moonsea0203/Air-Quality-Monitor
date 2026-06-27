@echo off
title Air Quality Monitor Launcher
cd /d "%~dp0"

echo.
echo ============================================================
echo    Air Quality Monitoring System v1.0
echo ============================================================
echo.
echo    Module      Port    Description
echo    --------    ----    ------------------------
echo    Server      9090    Spring Boot API
echo    Admin       8082    Admin Management
echo    Grid        3000    Grid Member (mobile)
echo    Public      8083    Public Supervisor (mobile)
echo    Screen      8084    Big-screen Visualization
echo.
echo ============================================================
echo.

echo [1/5] Starting Server (port 9090)...
start "AQM-Server-9090" cmd /k "cd /d "%cd%\server" && title AQM Server :9090 && mvn spring-boot:run"

echo        Waiting for backend to compile (~15-30s)...
timeout /t 8 /nobreak >nul

echo [2/5] Starting Admin (port 8082)...
start "AQM-Admin-8082" cmd /k "cd /d "%cd%\admin" && title AQM Admin :8082 && npm run dev"

echo [3/5] Starting Grid (port 3000)...
start "AQM-Grid-3000" cmd /k "cd /d "%cd%\grid" && title AQM Grid :3000 && npm run dev"

echo [4/5] Starting Public (port 8083)...
start "AQM-Public-8083" cmd /k "cd /d "%cd%\public" && title AQM Public :8083 && npm run dev"

echo [5/5] Starting Screen (port 8084)...
start "AQM-Screen-8084" cmd /k "cd /d "%cd%\screen" && title AQM Screen :8084 && npm run dev"

echo.
echo ============================================================
echo    All services launched!
echo.
echo    Admin:    http://localhost:8082
echo    Grid:     http://localhost:3000
echo    Public:   http://localhost:8083
echo    Screen:   http://localhost:8084
echo.
echo    Backend API: http://localhost:9090/api/
echo.
echo    Press any key to open all in browser...
echo ============================================================
pause >nul

timeout /t 5 /nobreak >nul
start http://localhost:8082
start http://localhost:3000
start http://localhost:8083
start http://localhost:8084

echo Done. Close this window or press any key.
pause >nul
