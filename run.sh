#!/usr/bin/env bash
# ==============================================================================
# Airline Reservation & Airport Management System (ARAMS) Runner
# ==============================================================================

set -e

echo "Starting Airline Reservation & Airport Management System..."
echo "Backend: Spring Boot on port 8088"
echo "Frontend: Vite React on port 5173"

(cd backend && ./mvnw spring-boot:run || mvn spring-boot:run) &
BACKEND_PID=$!

(cd frontend && npm run dev) &
FRONTEND_PID=$!

trap "kill $BACKEND_PID $FRONTEND_PID" EXIT
wait
