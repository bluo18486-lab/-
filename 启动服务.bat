@echo off
title 服务启动脚本
echo Starting services...
echo.

echo Starting Backend (Spring Boot)...
start "Backend" cmd /c "cd backend && mvn spring-boot:run"

timeout /t 8 /nobreak > nul

echo Starting Frontend (Vite)...
start "Frontend" cmd /c "cd frontend && npm run dev"

echo.
echo Services started!
echo Backend: http://localhost:8085/api
echo Frontend: http://localhost:5173/
echo.
echo Press any key to close this window (services will continue to run)...
pause > nul
