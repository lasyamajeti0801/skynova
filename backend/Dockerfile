# ==============================================================================
# Multi-Stage Production Dockerfile for ARAMS Spring Boot Backend
# ==============================================================================

# --- Stage 1: Build & Package ---
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace

# Cache maven dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build runnable fat jar (skipping tests for container packaging)
COPY src ./src
RUN mvn clean package -DskipTests -B

# Extract layered jar for efficient Docker layer caching
WORKDIR /workspace/target
RUN java -Djarmode=layertools -jar *.jar extract

# --- Stage 2: Minimal Distroless / Alpine Runtime ---
FROM eclipse-temurin:21-jre-alpine AS runner
WORKDIR /app

# Install curl for container orchestration health checks
RUN apk add --no-cache curl tzdata \
    && cp /usr/share/zoneinfo/UTC /etc/localtime \
    && echo "UTC" > /etc/timezone

# Security hardening: Run as non-privileged unprivileged service user
RUN addgroup -S arams && adduser -S arams -G arams
USER arams:arams

# Copy extracted layers from builder stage
COPY --from=builder /workspace/target/dependencies/ ./
COPY --from=builder /workspace/target/spring-boot-loader/ ./
COPY --from=builder /workspace/target/snapshot-dependencies/ ./
COPY --from=builder /workspace/target/application/ ./

# Expose Spring Boot HTTP container port
EXPOSE 8080

# Environment defaults
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom"

# Container Healthcheck
HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Launch Spring Boot via JarLauncher
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher"]
