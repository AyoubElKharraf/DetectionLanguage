@echo off
cd /d "%~dp0backend"
start "Backend" cmd /k mvn spring-boot:run

cd /d "%~dp0frontend"
start "Frontend" cmd /k npm.cmd run dev -- --host 0.0.0.0

echo Backend et Frontend lancés.
echo Ouvrez http://localhost:5173
pause
