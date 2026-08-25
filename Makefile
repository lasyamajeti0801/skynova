# ==============================================================================
# Airline Reservation & Airport Management System (ARAMS) - Root Makefile
# ==============================================================================

.PHONY: all build test run clean help

all: build test

build:
	@echo "Building backend Maven artifact..."
	cd backend && mvn clean package -DskipTests
	@echo "Building frontend production assets..."
	cd frontend && npm run build

test:
	@echo "Executing backend unit & slice tests..."
	cd backend && mvn test -Dspring.profiles.active=test
	@echo "Testing frontend TypeScript build..."
	cd frontend && npm run build

run:
	@echo "Starting Spring Boot on port 8088 and Vite on port 5173..."
	@echo "Windows users run: run.bat"
	@echo "Unix users run: ./run.sh"

clean:
	@echo "Cleaning build artifacts..."
	cd backend && mvn clean
	cd frontend && rm -rf dist node_modules/.vite
