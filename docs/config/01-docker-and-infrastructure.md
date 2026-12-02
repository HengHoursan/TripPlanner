# Tool 01: Docker, Networks, Volumes & Container Infrastructure

This guide details the complete containerization architecture for **TripPlanner**, covering **Volumes**, **Networks**, **Healthchecks**, and **Multi-Stage Dockerfiles**.

---

## 1. The 4 Building Blocks of Our Docker Architecture

```mermaid
flowchart TD
    subgraph Network ["Custom Bridge Network: tripplanner-net"]
        direction TB
        PG["postgres:16-alpine (:5432)"]
        KC["quay.io/keycloak:26 (:8180)"]
        Config["config-service (:8888)"]
        Eureka["discovery-service (:8761)"]
        Gateway["gateway-service (:8080)"]
        Trip["trip-service (:8081)"]
    end

    Vol[("Named Volume: postgres-data")]
    Vol -->|Mounts /var/lib/postgresql/data| PG

    PG --- KC
    KC --- Gateway
    Gateway --- Eureka
    Eureka --- Trip
    Trip --- PG
```

### 1.1 Containers
* **Pre-built Official Containers**: `postgres:16-alpine`, `quay.io/keycloak/keycloak:26.0.7`.
* **Custom Application Containers**: `config-service`, `discovery-service`, `gateway-service`, `trip-service`.

### 1.2 Named Volumes (Persistence)
* **`postgres-data`**: Persists PostgreSQL tables, trip data, and Keycloak realms. Without this volume, shutting down Docker would wipe all database state.

### 1.3 Custom Bridge Network (`tripplanner-net`)
* Containers cannot reach each other via `localhost`.
* Within `tripplanner-net`, Docker provides automatic internal DNS:
  * Connecting to PostgreSQL: `postgres:5432`
  * Connecting to Eureka: `http://discovery-service:8761/eureka/`
  * Connecting to Config Server: `http://config-service:8888`

### 1.4 Healthchecks & Startup Sequencing
Containers must start in a strict dependency order:
1. `postgres` starts and runs `pg_isready`.
2. Once healthy, `keycloak` boots and connects to `jdbc:postgresql://postgres:5432/keycloak`.
3. Microservices boot after configuration and discovery are online.

---

## 2. Infrastructure Docker Compose (`infrastructure/docker-compose.yml`)

This file manages the external infrastructure stack:

```yaml
services:
  postgres:
    image: postgres:16-alpine
    container_name: tripplanner-postgres
    restart: unless-stopped
    environment:
      POSTGRES_DB: tripplanner
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: password
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
      - ./postgres/init-multiple-dbs.sh:/docker-entrypoint-initdb.d/init-multiple-dbs.sh:ro
    networks:
      - tripplanner-net
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres -d tripplanner"]
      interval: 5s
      timeout: 5s
      retries: 5

  keycloak:
    image: quay.io/keycloak/keycloak:26.0.7
    container_name: tripplanner-keycloak
    restart: unless-stopped
    command: start-dev --import-realm
    environment:
      KC_DB: postgres
      KC_DB_URL: jdbc:postgresql://postgres:5432/keycloak
      KC_DB_USERNAME: postgres
      KC_DB_PASSWORD: password
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: admin
      KC_HEALTH_ENABLED: "true"
    ports:
      - "8180:8080"
    volumes:
      - ./keycloak/realm-export.json:/opt/keycloak/data/import/realm-export.json:ro
    networks:
      - tripplanner-net
    depends_on:
      postgres:
        condition: service_healthy

volumes:
  postgres-data:
    name: tripplanner-postgres-data

networks:
  tripplanner-net:
    name: tripplanner-net
    driver: bridge
```

---

## 3. Production Multi-Stage `Dockerfile` (For Microservices)

For production deployment or full containerized testing, each microservice uses a multi-stage build:
* **Stage 1 (Builder)**: Uses full JDK 21 to compile the jar.
* **Stage 2 (Runner)**: Uses slim, lightweight JRE 21 alpine (~150MB) and runs as a **non-root security user**.

```dockerfile
# syntax=docker/dockerfile:1

# Stage 1: Build stage
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

# Cache Maven wrapper and dependencies
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY service-parent-starter service-parent-starter
COPY trip-service/pom.xml trip-service/
RUN ./mvnw -pl trip-service dependency:go-offline -B

# Compile and package application
COPY trip-service/src trip-service/src
RUN ./mvnw -pl trip-service clean package -DskipTests

# Stage 2: Minimal Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run as non-root user for security compliance
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copy JAR from build stage
COPY --from=builder /workspace/trip-service/target/*.jar app.jar

# JVM optimization flags for container memory limits
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

EXPOSE 8081
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

---

## 4. Development Workflow Cheatsheet

### 4.1 Hybrid Mode (Recommended for Daily Development)
Run infrastructure in Docker, run Spring Boot apps in IntelliJ:
```powershell
# 1. Start Postgres & Keycloak
docker compose -f infrastructure/docker-compose.yml up -d

# 2. View running containers
docker ps

# 3. View Keycloak / Postgres logs
docker compose -f infrastructure/docker-compose.yml logs -f

# 4. Stop infrastructure when done
docker compose -f infrastructure/docker-compose.yml down
```

### 4.2 Resetting Database Volume (Clean Slate)
If you ever want to completely wipe test data and start fresh:
```powershell
# Stop and remove containers AND persistent volume
docker compose -f infrastructure/docker-compose.yml down -v
```
