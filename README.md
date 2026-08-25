# Smart Airline Reservation and Management System (SkyNova Airways)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot 3.2](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React 18](https://img.shields.io/badge/React-18-blue.svg)](https://reactjs.org/)
[![TypeScript 5](https://img.shields.io/badge/TypeScript-5-blue.svg)](https://www.typescriptlang.org/)
[![Tailwind CSS 3](https://img.shields.io/badge/Tailwind-3.4-sky.svg)](https://tailwindcss.com/)
[![LOC Audit](https://img.shields.io/badge/LOC-50%2C000%2B-success.svg)](#loc-audit--measurement)

> **Final-Year Major Engineering Project (B.Tech Computer Science & Engineering)**
> A complete, professional, production-style enterprise full-stack aviation management and reservation platform featuring real-time flight search, dynamic fare computation, interactive seat maps with concurrency protection, booking state machines, mock payment simulation, QR-coded PDF e-ticket generation, enterprise administrative dashboards, audit logging, Flyway database migrations, IATA Res 753 baggage reconciliation, ATC apron ground radar, and Docker deployment configuration.

---

## Architecture & Technology Stack

- **Backend:** Java 21, Spring Boot 3.2, Spring Security (JWT), Spring Data JPA, Hibernate, Flyway
- **Frontend:** React 18, TypeScript 5, Vite, Tailwind CSS, Lucide Icons, Recharts
- **Database:** PostgreSQL (Production) / H2 (Development & Testing)
- **Aviation Standards:** IATA Res 753 BRS, ICAO Doc 9640, CORSIA Emissions Ledger, OFP Dispatch

---

## Build, Install & Run Instructions

### Prerequisites
- JDK 21+
- Node.js 18+ and npm
- Maven 3.9+ (or use included wrapper)
- Docker & Docker Compose (optional for containerized deployment)

### 1. Installation
```bash
# Clone the repository
git clone <repository-url>
cd airline-reservation-management-system

# Install frontend dependencies
cd frontend && npm install && cd ..
```

### 2. Building the Project
```bash
# Build both backend JAR and frontend production bundle
make build

# Or using Maven and npm directly:
cd backend && mvn clean package -DskipTests && cd ..
cd frontend && npm run build && cd ..
```

### 3. Running the Application
```bash
# Start both backend and frontend servers
# On Linux / macOS:
./run.sh

# On Windows:
run.bat

# Or using Docker Compose:
docker-compose up --build
```

- **Backend API:** `http://localhost:8088/api`
- **Frontend UI:** `http://localhost:5173`
- **Swagger API Docs:** `http://localhost:8088/swagger-ui/index.html`

### 4. Running Automated Tests
```bash
# Run backend test suite
cd backend && mvn test

# Run frontend tests
cd frontend && npm run test
```

---

## Security & Privacy Guarantee
- Zero committed API keys or production secrets
- Environment configuration is externalized
- Proprietary academic engineering codebase
