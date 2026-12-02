# Concept 01: Docker Architecture, Meaning & Usage

This document explains the core principles, terminologies, and architecture behind Docker containerization for this project.

---

## 1. What is a Container vs a Virtual Machine?
* **Virtual Machine (VM)**: Packages an entire Guest Operating System (GBs in size), hypervisor, and virtualized hardware. High memory and CPU overhead.
* **Docker Container**: Packages only the application and its runtime dependencies. Shares the host OS kernel directly via Linux namespaces and cgroups. Starts in seconds, uses negligible CPU overhead, and has a minimal memory footprint.

---

## 2. The 4 Key Docker Primitives

### 2.1 Image
A read-only blueprint containing the OS libraries, runtime (e.g., Eclipse Temurin JRE 21), and application JAR file.
* Built using a `Dockerfile`.
* Versioned via tags (e.g., `postgres:16-alpine`, `quay.io/keycloak/keycloak:26.0.7`).

### 2.2 Container
A live, running instance of an image. Containers are **ephemeral** by default: when a container is deleted, any data written to its internal filesystem is permanently destroyed.

### 2.3 Volume (Persistence)
To prevent data loss when containers restart or upgrade, Docker provides **Volumes**:
* **Named Volumes (e.g., `postgres-data`)**: Managed by Docker in host storage (`/var/lib/docker/volumes/...`). Persists database tables, user records, and Keycloak configurations permanently across restarts.
* **Bind Mounts (e.g., `./postgres/init-multiple-dbs.sh:/docker-entrypoint-initdb.d/...`)**: Links an exact file or directory on your Windows filesystem directly into the container.

### 2.4 Bridge Network (`tripplanner-net`)
Containers have their own isolated network namespaces.
* **Why not `localhost`?**: Inside a container, `localhost` points strictly to that container itself.
* **Internal DNS**: When multiple containers attach to a custom bridge network, Docker automatically resolves service names to internal IP addresses (e.g., `postgres:5432`, `discovery-service:8761`).

---

## 3. Multi-Stage Dockerfile Meaning

Traditional Dockerfiles package the JDK and Maven build tools into the final production image, resulting in bloated image sizes (~800MB) and security vulnerabilities.

A **Multi-Stage Build** splits the process into two stages:
1. **Build Stage (`eclipse-temurin:21-jdk-alpine`)**: Copies source code, compiles Java files, and packages the JAR.
2. **Runtime Stage (`eclipse-temurin:21-jre-alpine`)**: Discards Maven, JDK compilers, and source code. Copies *only* the compiled `.jar` into a clean, minimal JRE runtime (~150MB).
3. **Security (Non-Root User)**: Runs the application as an unprivileged user (`appuser`) instead of `root`, neutralizing container escape exploits.

---

## 4. Development Workflows Explained

### 4.1 Hybrid Mode (Developer Velocity)
* **What runs in Docker**: Heavy infrastructure services (PostgreSQL and Keycloak).
* **What runs in IDE (IntelliJ)**: Spring Boot microservices.
* **Why**: Instant compilation, live step-by-step debugger breakpoints, and zero wait time rebuilding Docker images during active development.

### 4.2 Full Containerized Mode
* **What runs in Docker**: Everything (Database, Keycloak, and all microservices).
* **Why**: For CI/CD automated pipelines, team demos, or staging deployment to guarantee "it works on my machine" matches production.
