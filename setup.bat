@echo off
title Air Quality Monitor Setup - Installing Dependencies
cd /d "%~dp0"

echo.
echo ============================================================
echo    Air Quality Monitoring System - Install Dependencies
echo ============================================================
echo.

echo [1/4] Installing Admin (port 8082)...
cd admin
call npm install
cd ..
echo [OK] Admin done.
echo.

echo [2/4] Installing Grid (port 3000)...
cd grid
call npm install
cd ..
echo [OK] Grid done.
echo.

echo [3/4] Installing Public (port 8083)...
cd public
call npm install
cd ..
echo [OK] Public done.
echo.

echo [4/4] Installing Screen (port 8084)...
cd screen
call npm install
cd ..
echo [OK] Screen done.
echo.

echo ============================================================
echo    All dependencies installed. Run start-all.bat to launch.
echo ============================================================
echo.
pause
