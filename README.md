# TripPlanner Platform

TripPlanner is an enterprise microservices platform built with **Java 21**, **Spring Boot 3.4.2**, **Spring Cloud 2024.0.0**, **PostgreSQL 16**, **Keycloak 26 IAM**, **MinIO S3**, and **RabbitMQ 3**.

---

## 📁 Repository Structure

```text
TripPlanner/
├── pom.xml                                    # Master Aggregator POM
├── docker-compose.yml                         # Full Docker stack (Postgres, Keycloak, MinIO, RabbitMQ)
├── .env / .env.example                        # Active environment variables
├── mvnw / mvnw.cmd / .mvn/                    # Single build wrapper
├── docs/                                      # Master architectural documentation & ERDs
│
├── trip-parent-starter/                       # ⭐ Parent BOM, Spring Boot/Cloud versions & plugins
├── common-service/                            # 🧩 Shared Java libraries across microservices
│   ├── common-share-service/                  # BaseEntity, DTOs, ApiResponse, Event contracts
│   └── common-lib-service/                    # SecurityUtils, Keycloak JWT converter, GlobalExceptionHandler, DI configs
│
├── trip-discovery-service/                    # 🧭 Netflix Eureka Server (:8761)
├── trip-config-service/                       # ⚙️ Spring Cloud Config Server (:8888)
├── trip-gateway-service/                      # 🚪 Spring Cloud API Gateway (:8080)
│
├── trip-api-service/                          # 🚀 Domain Trips API (:8081) - Liquibase, Hybrid RBAC
└── trip-file-service/                         # 📁 MinIO S3 File Uploads & Media (:8082)
```

---

## 🚀 Getting Started

All builds, Docker orchestration, and commands are executed directly from the root:

```bash
# 1. Start Core Backend Engines (PostgreSQL, Keycloak, RabbitMQ, MinIO)
docker compose up -d

# Optional: Start Core Engines + Developer Tools (pgAdmin UI)
docker compose -f docker-compose.yml -f docker-compose.tools.yml up -d

# 2. Build all microservices
./mvnw clean compile
```

---

## 🧩 Microservices & Modules

| Module | Port | Purpose |
| :--- | :---: | :--- |
| **`trip-gateway-service`** | `8080` | Public Perimeter Edge Router (CORS, TokenRelay to `trip-api` & `trip-file-service`) |
| **`trip-api`** | `8081` | Core Domain Trips API (Hybrid RBAC, Resource Ownership, Liquibase, JPA) |
| **`trip-file-service`** | `8082` | MinIO S3 Object Storage API (Uploads, Pre-signed URLs, File Metadata) |
| **`trip-discovery-service`** | `8761` | Netflix Eureka Service Registry & Health Dashboard |
| **`trip-config-service`** | `8888` | Spring Cloud Centralized Configuration Server |
| **`trip-parent-starter`** | Lib | Reusable parent POM, BOMs, Security, and shared DTOs |

---

## 🛠️ Infrastructure Services

| Service | Port | Management URL |
| :--- | :---: | :--- |
| **Keycloak IAM** | `8180` | `http://localhost:8180` (admin / admin) |
| **MinIO S3 Console** | `9001` | `http://localhost:9001` (minioadmin / minioadmin) |
| **RabbitMQ Management** | `15672` | `http://localhost:15672` (guest / guest) |
| **pgAdmin 4** | `5050` | `http://localhost:5050` (admin@tripplanner.com / admin) |
