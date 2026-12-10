@echo off
title Airline Reservation and Airport Management System (ARAMS) Runner
echo ==============================================================================
echo Airline Reservation and Airport Management System (ARAMS)
echo ==============================================================================
echo.
echo Starting Backend (Spring Boot on port 8088)...
start "ARAMS Backend [Port 8088]" cmd /k "cd backend && mvn spring-boot:run"
echo Backend launch command dispatched.
echo.
echo Starting Frontend (Vite React on port 5173)...
start "ARAMS Frontend [Port 5173]" cmd /k "cd frontend && npm run dev"
echo Frontend launch command dispatched.
echo.
echo Both servers are starting up:
echo   - Backend API: http://localhost:8088/api
echo   - Frontend UI: http://localhost:5173
echo   - Swagger Docs: http://localhost:8088/swagger-ui/index.html
echo.
pause
