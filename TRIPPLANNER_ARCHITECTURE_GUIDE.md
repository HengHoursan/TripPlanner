# ✈️ TripPlanner Microservices Architecture: The Complete Guide
### *A clear, visual handbook for learning, running, and scaling the TripPlanner Cambodia travel platform*

---

## 💡 Quick Start: The "Travel Agency & Concierge" Analogy

If you want to understand the entire **TripPlanner** codebase in 30 seconds, imagine a **Smart Travel Agency**:

```mermaid
flowchart TD
    Traveler["🧳 Traveler (Frontend / Browser / Mobile)"]

    subgraph FrontDesk["🚪 Front Desk & Passport Control"]
        Concierge["🛎️ Edge Concierge (trip-gateway-service :8080)<br/>Checks your JWT pass, handles CORS, routes your request"]
        PassportOffice["🪪 Passport & ID Office (Keycloak 26 :8180)<br/>Verifies login, issues signed JWT Badge with USER / ADMIN role"]
    end

    subgraph AgencyBackbone["📋 Agency Operations"]
        Directory["📖 Live Staff Directory (trip-discovery-service :8761)<br/>Eureka Registry tracking active services & ports"]
        Rulebook["⚙️ Central Master Binder (trip-config-service :8888)<br/>Native YAML configs served from shared-configs/ (Zero Git)"]
    end

    subgraph Specialists["💼 Domain Specialist Desks"]
        TripDesk["🗺️ Trip & Budget Specialist (trip-api-service :8081)<br/>Trips, Itineraries, Expenses, Cambodia Catalog, Liquibase"]
        LuggageVault["📦 Document & Media Clerk (trip-file-service :8082)<br/>Manages trip tickets, receipts & cover photos"]
    end

    subgraph StorageAndEvents["🗄️ Storage & Messaging"]
        Postgres[("🐘 PostgreSQL 16 (:5433)<br/>Trips, Catalog & Keycloak Schemas")]
        MinIO[("🪣 MinIO S3 (:9000 / :9001)<br/>S3 Object Storage (tripplanner-files)")]
        RabbitMQ["🐇 RabbitMQ 3 (:5672 / :15672)<br/>Async Event Bus (trip.events.exchange)"]
    end

    Traveler -->|1. Request on :8080| Concierge
    Concierge <-->|2. Verify JWT via JWK certs| PassportOffice
    Concierge <-->|3. Where is trip-api?| Directory
    Concierge -->|4. Forward /api/v1/trips/**| TripDesk
    Concierge -->|4. Forward /api/v1/files/**| LuggageVault

    TripDesk -.->|Load config on boot| Rulebook
    LuggageVault -.->|Load config on boot| Rulebook
    Concierge -.->|Load routes on boot| Rulebook

    TripDesk -->|SQL + Liquibase| Postgres
    LuggageVault -->|Metadata| Postgres
    LuggageVault -->|Store files| MinIO
    TripDesk -.->|Publish TripCreatedEvent| RabbitMQ
    RabbitMQ -.->|Async events| LuggageVault
```

---

## 🆚 How TripPlanner Differs from RMS (Workplace Comparison)

TripPlanner shares the clean Spring Cloud philosophy of RMS while modernizing versions, simplifying local configuration, and adding event-driven + S3 capabilities tailored for Cambodia travel:

| Architectural Area | RMS (Workplace Reference) | TripPlanner (This Project) | Why TripPlanner Chose This |
| :--- | :--- | :--- | :--- |
| **Runtime & Stack** | Java 17, Spring Boot `3.3.2`, Cloud `2023.0.3` | **Java 21**, **Spring Boot `3.4.2`**, **Cloud `2024.0.0`** | Latest Java LTS + Spring Boot 3.4 & Cloud 2024 features. |
| **Config Server** | `rms-server-config` (`:8895`) from GitLab | **`trip-config-service` (`:8888`)** using **`native` classpath files** | Zero external Git/SSH dependency; instant boot with optional disk override (`file://`). |
| **Service Discovery** | `rms-service-discovery` (`:8761`) | **`trip-discovery-service` (`:8761`)** | Self-preservation disabled + 5s eviction so local restarts update cleanly. |
| **API Gateway** | `rms-gateway` (`:8183`) | **`trip-gateway-service` (`:8080`)** | Reactive WebFlux gateway with lazy `jwk-set-uri` validation & public `GET /api/v1/catalog/**`. |
| **Security & Auth** | Keycloak `25.0.2` (`:8070`) | **Keycloak `26.0.7` (`:8180`)** with **`realm-export.json`** | Auto-imports test realm & users into Postgres `keycloak` schema; zero DB `roles` table needed. |
| **Service-to-Service** | Synchronous OpenFeign + Quartz | **RabbitMQ 3 (`:5672`)** async events + Spring `RestClient` | Decouples `trip-api` from `trip-file-service` so services stay resilient under failure. |
| **File Storage** | `rms-file-manager` (`:8184`, elFinder) | **`trip-file-service` (`:8082`) + MinIO S3 (`:9000`)** | Industry-standard S3 API with pre-signed URLs & metadata tracking. |
| **Database & Schema** | PostgreSQL 15 + Elasticsearch 7 | **PostgreSQL 16 (`:5433`)** + **Liquibase YAML** (`validate`) | Strict version-controlled schema migrations; Hibernate validates without modifying DDL. |
| **Shared Libraries** | `rms-parent-starter` | **`trip-parent-starter`** (BOM) + **`common-service`** (`common-share-service` + `common-lib-service`) | Cleanly separates pure models/DTOs (`BaseEntity`, `ApiResponse`) from Spring DI auto-config. |

---

## 📑 Table of Contents
1. [Project Structure & Shared DNA (`trip-parent-starter` & `common-service`)](#1-project-structure--shared-dna)
2. [Centralized Configuration (`trip-config-service`)](#2-centralized-configuration-trip-config-service)
3. [Dynamic Service Discovery (`trip-discovery-service`)](#3-dynamic-service-discovery-trip-discovery-service)
4. [Edge API Gateway (`trip-gateway-service`)](#4-edge-api-gateway-trip-gateway-service)
5. [Security, Keycloak 26 & Multi-Tenant Isolation](#5-security-keycloak-26--multi-tenant-isolation)
6. [Core Business Domain (`trip-api-service`) & Cambodia Travel Catalog](#6-core-business-domain-trip-api-service)
7. [Object Storage (`trip-file-service` & MinIO S3)](#7-object-storage-trip-file-service--minio-s3)
8. [Asynchronous Event Bus (RabbitMQ)](#8-asynchronous-event-bus-rabbitmq)
9. [Database & Liquibase Migrations (PostgreSQL 16)](#9-database--liquibase-migrations-postgresql-16)
10. [Tools & Libraries Dictionary](#10-tools--libraries-dictionary)
11. [Exact Order of Running Services](#11-exact-order-of-running-services)

---

## 1. Project Structure & Shared DNA

### 📌 Clean Module Hierarchy
Instead of nesting code libraries inside the parent BOM, every module sits cleanly at the root under the aggregator [`pom.xml`](file:///D:/IdeaProjects/TripPlanner/pom.xml):

```text
TripPlanner/
├── trip-parent-starter/        # Parent POM: Spring Boot/Cloud BOMs, versions, compiler & plugin setup
├── common-service/             # Shared Java Libraries (Parent: trip-parent-starter)
│   ├── common-share-service/   # Pure POJOs: BaseEntity, ApiResponse, PageResponse, UserSummaryDTO, Events
│   └── common-lib-service/     # Auto-Config DI: Keycloak JWT converter, SecurityUtils, GlobalExceptionHandler, RabbitMQ/MinIO beans
├── trip-config-service/        # (:8888) Centralized YAML configurations
├── trip-discovery-service/     # (:8761) Netflix Eureka registry
├── trip-gateway-service/       # (:8080) Spring Cloud Gateway + Edge JWT validation
├── trip-api-service/           # (:8081) Trips, Itineraries, Expenses & Cambodia Catalog
└── trip-file-service/          # (:8082) MinIO S3 file attachments & metadata
```

### 🧠 Why Split `common-share-service` vs `common-lib-service`?
* **[`common-share-service`](file:///D:/IdeaProjects/TripPlanner/common-service/common-share-service)**: Lightweight shared models and contracts (`BaseEntity`, `ApiResponse`, `PageResponse`, `TripCreatedEvent`). Has **zero heavy Spring Web/Security runtime coupling**.
* **[`common-lib-service`](file:///D:/IdeaProjects/TripPlanner/common-service/common-lib-service)**: Spring Boot auto-configured starter providing `ResourceServerSecurityConfig`, `KeycloakJwtAuthenticationConverter`, `SecurityUtils`, `GlobalExceptionHandler`, `CommonRabbitMQConfig`, and `CommonMinioConfig`.

---

## 2. Centralized Configuration (`trip-config-service`)

### 📌 In Simple Words
**A single central binder holding all service settings so you don't repeat database URLs or credentials across microservices.**

### ⚙️ How TripPlanner Configures It
* **Port**: `8888`
* **Mode**: **`native` file system** (Git completely removed for fast, offline-friendly development)
* **Location**: [`trip-config-service/src/main/resources/shared-configs/`](file:///D:/IdeaProjects/TripPlanner/trip-config-service/src/main/resources/shared-configs)
  * `application.yaml`: Shared Actuator settings across all services
  * `trip-api.yaml`: PostgreSQL (`:5433`), Keycloak (`:8180`), RabbitMQ (`:5672`)
  * `trip-file-service.yaml`: PostgreSQL (`:5433`), Keycloak (`:8180`), MinIO S3 (`:9000`)
  * `trip-gateway-service.yaml`: Dynamic routes (`lb://trip-api`, `lb://trip-file-service`) and edge JWT certs

> **External Override Tip:** When running a packaged JAR, override configs without rebuilding:
> ```powershell
> java -jar trip-config-service.jar --spring.cloud.config.server.native.search-locations=file:./shared-configs/
> ```

---

## 3. Dynamic Service Discovery (`trip-discovery-service`)

### 📌 In Simple Words
**A live, self-updating phonebook so services find each other by name (`lb://trip-api`) instead of fragile IP addresses.**

### ⚙️ How It Works in TripPlanner
* **Port**: `8761`
* **Dashboard**: `http://localhost:8761`
* **Dev Optimization**: `enable-self-preservation: false` and `eviction-interval-timer-in-ms: 5000` in [`trip-discovery-service/application.yaml`](file:///D:/IdeaProjects/TripPlanner/trip-discovery-service/src/main/resources/application.yaml) so restarted services disappear and re-register cleanly within 5 seconds.

---

## 4. Edge API Gateway (`trip-gateway-service`)

### 📌 In Simple Words
**The single public front door (`:8080`) that validates tokens, enforces CORS, and distributes traffic to internal services.**

### ⚙️ Key Routing & Security Rules
Configured in [`GatewaySecurityConfig.java`](file:///D:/IdeaProjects/TripPlanner/trip-gateway-service/src/main/java/com/example/gatewayservice/config/GatewaySecurityConfig.java) and [`application.yaml`](file:///D:/IdeaProjects/TripPlanner/trip-gateway-service/src/main/resources/application.yaml):

| Incoming Path | Destination | Access Policy |
| :--- | :--- | :--- |
| `/realms/**`, `/resources/**` | `http://localhost:8180` (Keycloak) | **Public** (Login & token requests) |
| `GET /api/v1/catalog/**` | `lb://trip-api` | **Public** (Browse Cambodia travel styles & provinces) |
| `/api/v1/trips/**` | `lb://trip-api` | **JWT Required** (`401` if unauthenticated) |
| `/api/v1/files/**` | `lb://trip-file-service` | **JWT Required** (`401` if unauthenticated) |
| `/actuator/**`, `/swagger-ui/**` | Gateway / Services | **Public** (Health & OpenAPI docs) |

* **Resilient Startup**: Uses `jwk-set-uri` instead of blocking `issuer-uri` discovery at boot, so the Gateway starts cleanly even if Keycloak is still warming up.
* **Default Token Forwarding**: Automatically passes `Authorization: Bearer <JWT>` downstream without needing OAuth2 client login filters.

---

## 5. Security, Keycloak 26 & Multi-Tenant Isolation

### 📌 No `users` or `roles` Tables in Business DB!
Keycloak 26 (`:8180`) auto-imports [`realm-export.json`](file:///D:/IdeaProjects/TripPlanner/realm-export.json) into its isolated `keycloak` schema in PostgreSQL.

```mermaid
sequenceDiagram
    autonumber
    actor User as 🧳 Traveler (traveler1)
    participant GW as 🛎️ trip-gateway-service (:8080)
    participant KC as 🪪 Keycloak 26 (:8180)
    participant API as 🗺️ trip-api-service (:8081)
    participant DB as 🐘 PostgreSQL (:5433)

    User->>GW: POST /realms/tripplanner/protocol/openid-connect/token
    GW->>KC: Passthrough login
    KC-->>User: Signed JWT (sub: UUID, realm_access.roles: ["USER"])

    User->>GW: GET /api/v1/trips (Authorization: Bearer <JWT>)
    GW->>GW: Verify JWT signature via JWK certs
    GW->>API: Forward request + Bearer token
    API->>API: KeycloakJwtAuthenticationConverter -> ROLE_USER
    API->>API: SecurityUtils.getRequiredUserId() -> sub UUID
    API->>DB: SELECT * FROM trips WHERE user_id = :sub
    DB-->>API: Isolated traveler records only
    API-->>User: HTTP 200 OK (ApiResponse JSON)
```

### 🔑 Pre-Seeded Accounts (`realm-export.json`)
* **`traveler1`** / `password123` ➔ `ROLE_USER`
* **`traveler2`** / `password123` ➔ `ROLE_USER` *(used to verify Alice cannot read Bob's trips)*
* **`admin_user`** / `admin123` ➔ `ROLE_ADMIN`, `ROLE_USER` *(can inspect all trips & manage catalog entries)*

---

## 6. Core Business Domain (`trip-api-service`)

* **Port**: `8081` (Maven artifact `trip-api`)
* **Entities & Base Inheritance**:
  * All domain entities extend [`BaseEntity`](file:///D:/IdeaProjects/TripPlanner/common-service/common-share-service/src/main/java/com/example/common/model/BaseEntity.java) (`UUID id`, `createdAt`, `updatedAt`).
  * **User Trip Tables**: `Trip`, `ItineraryDay`, `Activity`, `Expense`.
  * **Cambodia Master Catalog**:
    * [`TravelStyle`](file:///D:/IdeaProjects/TripPlanner/trip-api-service/src/main/java/com/example/tripplanner/model/TravelStyle.java): `budget` (`$14/$9/$6`), `mid` (`$38/$20/$12`), `lux` (`$95/$42/$30`)
    * [`DestinationProvince`](file:///D:/IdeaProjects/TripPlanner/trip-api-service/src/main/java/com/example/tripplanner/model/DestinationProvince.java): `pp` (Phnom Penh), `sr` (Siem Reap), `kp` (Kampot) with cached GPS `latitude`, `longitude`, and `defaultZoomLevel` for Google Maps rendering
    * *Planned Catalog*: `PassRule` (Angkor 1-day `$37` vs 3-day `$62`), `CityTransfer` (`pp-sr`, `pp-kp`, `sr-kp`), `ActivityTemplate`, and algorithmic Budget/Itinerary Generator (see [`DOMAIN_SPECIFICATION.md`](file:///D:/IdeaProjects/TripPlanner/trip-api-service/DOMAIN_SPECIFICATION.md) & [`TOURISM_AND_MAPS_GUIDE.md`](file:///D:/IdeaProjects/TripPlanner/trip-api-service/TOURISM_AND_MAPS_GUIDE.md))

---

## 7. Object Storage (`trip-file-service` & MinIO S3)

* **Port**: `8082`
* **Object Storage**: MinIO S3 (`coollabsio/minio`, API `:9000`, Web Console `:9001`, default bucket `tripplanner-files`).
* **How It Works**:
  * Binary files (boarding passes, receipts, trip photos) are stored in MinIO S3 instead of bloating PostgreSQL.
  * [`MinioConfig`](file:///D:/IdeaProjects/TripPlanner/trip-file-service/src/main/java/com/example/fileservice/config/MinioConfig.java) ensures the `tripplanner-files` bucket exists on startup using the auto-configured `MinioClient` injected from `common-lib-service`.

---

## 8. Asynchronous Event Bus (RabbitMQ)

* **Broker Ports**: AMQP `5672` | Management UI `15672` (`guest` / `guest`)
* **Pattern**: Event-Driven Choreography
  * Instead of synchronous tight coupling (where deleting a trip breaks if the file server is restarting), `trip-api-service` publishes events to `trip.events.exchange` (see [`RabbitMQConfig.java`](file:///D:/IdeaProjects/TripPlanner/trip-api-service/src/main/java/com/example/tripplanner/config/RabbitMQConfig.java) and [`TripEventPublisher.java`](file:///D:/IdeaProjects/TripPlanner/trip-api-service/src/main/java/com/example/tripplanner/event/TripEventPublisher.java)).
  * Consumers process notifications and clean up orphaned S3 attachments asynchronously with automatic retry (`3` attempts, exponential backoff).

---

## 9. Database & Liquibase Migrations (PostgreSQL 16)

* **Port**: Host **`5433`** ➔ Container `5432` *(remapped to avoid collision with native Windows PostgreSQL 17 on `5432`)*
* **Schema Management**:
  * **Liquibase** owns all DDL (`change-log: classpath:db/changelog/db.changelog-master.yaml`).
  * **Hibernate** runs with `ddl-auto: validate`—ensuring Java entities and SQL tables never drift out of sync.
  * **Keycloak** runs isolated in the `keycloak` PostgreSQL schema while business tables reside in `public`.

---

## 10. Tools & Libraries Dictionary

| Library / Tool | Version / Port | Role in TripPlanner |
| :--- | :--- | :--- |
| **Java LTS** | `21` | Core language runtime |
| **Spring Boot** | `3.4.2` | Microservice framework & auto-configuration |
| **Spring Cloud** | `2024.0.0` | Config Server, Netflix Eureka, Spring Cloud Gateway |
| **Keycloak** | `26.0.7` (`:8180`) | OAuth2 / OIDC Identity Provider & JWT issuer |
| **PostgreSQL** | `16-alpine` (`:5433`) | Primary relational database |
| **Liquibase** | `4.29.x` (Boot BOM) | Declarative YAML database migrations |
| **RabbitMQ** | `3-management` (`:5672` / `:15672`) | Asynchronous AMQP event broker |
| **MinIO S3** | `RELEASE.2025-10-15` (`:9000` / `:9001`) | S3-compatible object storage for media & tickets |
| **SpringDoc OpenAPI** | `2.8.5` | Interactive Swagger UI API documentation (`/swagger-ui.html`) |
| **Lombok** | `1.18.36` | Boilerplate reduction (`@Getter`, `@Setter`, `@SuperBuilder`) |

---

## 11. Exact Order of Running Services

Start infrastructure first, then boot services in dependency order:

```text
Step 1: Docker Infrastructure         -> docker compose up -d (Postgres :5433, Keycloak :8180, RabbitMQ :5672, MinIO :9000)
   ⬇️
Step 2: trip-config-service           -> Port :8888 (Native YAML binder ready first)
   ⬇️
Step 3: trip-discovery-service        -> Port :8761 (Eureka registry opens)
   ⬇️
Step 4: trip-gateway-service          -> Port :8080 (Public edge router + JWK verification)
   ⬇️
Step 5: trip-api-service              -> Port :8081 (Liquibase migrates tables + domain APIs ready)
        trip-file-service             -> Port :8082 (Verifies MinIO bucket + file APIs ready)
```

### 🧠 Quick Memory Cheat Sheet
* **`trip-config-service` (`:8888`)** = *"What are my database & broker settings?"*
* **`trip-discovery-service` (`:8761`)** = *"Where is `trip-api` running right now?"*
* **`trip-gateway-service` (`:8080`)** = *"Is this JWT token valid, and which service should handle this URL?"*
* **`common-share-service`** = *"What shared models & envelopes (`BaseEntity`, `ApiResponse`) do all services speak?"*
* **`common-lib-service`** = *"How do services auto-configure Keycloak RBAC, RabbitMQ, MinIO, and error responses?"*
* **`trip-api-service` (`:8081`)** = *"Plan trips, itineraries, budgets, and Cambodia catalog data."*
* **`trip-file-service` (`:8082`)** = *"Store & stream trip photos, receipts, and boarding passes in MinIO."*
