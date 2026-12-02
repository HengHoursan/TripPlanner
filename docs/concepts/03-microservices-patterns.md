# Concept 03: The Three Core Infrastructure Microservices

A clear, focused guide explaining the concepts, runtime flows, and interactions of the **Three Core Infrastructure Services**—designed as an easy-to-understand reference for current and future microservices architectures.

---

## 🏛️ 1. The Core Infrastructure Trinity

In any modern microservices ecosystem, business logic should not worry about network addresses, configuration files, or edge security. These responsibilities belong exclusively to the **Core Three Infrastructure Services**:

```mermaid
flowchart TD
    subgraph The Core Infrastructure Trinity
        Config["⚙️ 1. Config Service (:8888)<br/><b>The Central Brain</b><br/><i>Stores & serves all configuration</i>"]
        Eureka["📖 2. Discovery Service (:8761)<br/><b>The Dynamic Phonebook</b><br/><i>Tracks healthy service addresses</i>"]
        Gateway["🛡️ 3. API Gateway (:8080)<br/><b>The Edge Gatekeeper</b><br/><i>Routes traffic & verifies tokens</i>"]
    end

    subgraph Any Downstream Microservice
        Service["Microservice Instance (e.g. :8081, :8082, ...)"]
    end

    %% Flow 1: Configuration at boot
    Service -. "1. Fetch YAML config on startup" .-> Config
    Gateway -. "1. Fetch routing config on startup" .-> Config

    %% Flow 2: Registration
    Service -- "2. Register name & IP + 30s heartbeat" --> Eureka
    Gateway -- "2. Register heartbeat" --> Eureka

    %% Flow 3: Gateway Routing
    Client["Client / Frontend App"] -->|"3. HTTP Request"| Gateway
    Gateway -->|"4. 'Where is service X?'"| Eureka
    Eureka -->|"5. 'Running at 10.0.0.5:8081'"| Gateway
    Gateway -->|"6. Forward request with Bearer token"| Service
```

---

## 🔍 2. Deep Dive: The Three Core Services

### ⚙️ Service 1: `trip-config-service` (Port 8888) — *The Central Brain*

| Property | Details |
| :--- | :--- |
| **Primary Role** | Centralized configuration management for all microservices |
| **Port** | `8888` |
| **Key Annotation** | `@EnableConfigServer` |
| **Input Source** | Native file location: `classpath:/shared-configs/` |

#### The Concept:
Instead of distributing database passwords, queue names, and URLs inside every individual jar, the **Config Server** holds the master copies. 
* When any service turns on, its very first HTTP call is to `http://localhost:8888` to fetch its settings before it even connects to a database or message broker.

#### How It Works:
1. **Zero Git Latency (Native Mode)**:
   * By setting `spring.profiles.active: native` and `spring.cloud.config.server.native.search-locations: classpath:/shared-configs`, the server reads directly from local files.
   * Eliminates internet connectivity requirements, SSH keys, or external GitHub rate limits.
2. **File Hierarchy**:
   * `application.yaml`: Shared by **every** service in the system (e.g., Actuator health check configs).
   * `<service-name>.yaml`: Dedicated overrides for that specific service (e.g., `trip-api.yaml`, `trip-gateway-service.yaml`).
3. **External Override Support**:
   * Accepts an external folder at runtime without rebuilding the JAR:
     ```powershell
     $env:SPRING_CLOUD_CONFIG_SERVER_NATIVE_SEARCH_LOCATIONS="file:///D:/custom-configs/"
     ```

---

### 📖 Service 2: `trip-discovery-service` (Port 8761) — *The Dynamic Phonebook*

| Property | Details |
| :--- | :--- |
| **Primary Role** | Dynamic service registry and health catalog (Netflix Eureka) |
| **Port** | `8761` |
| **Key Annotation** | `@EnableEurekaServer` |
| **Web Dashboard** | `http://localhost:8761` |

#### The Concept:
In containerized environments, servers scale up and down, crash, or receive new IP addresses. You should **never hardcode IP addresses** (like `http://192.168.1.50:8081`). 
* **Eureka** acts as a live telephone directory that keeps track of which services are online, what their current IP addresses are, and which ports they are listening on.

#### How It Works:
1. **Registration on Startup**:
   * When any service boots up, it contacts Eureka: *"Hello, I am `TRIP-API` and I am listening on `localhost:8081`."*
2. **Heartbeats & Eviction**:
   * Every service sends a ping every 30 seconds to say *"I am still healthy."*
   * If a service stops pinging, Eureka automatically marks it down and drops it from the routing table.
3. **Local Dev Optimization**:
   * Standard Eureka protects dead instances in memory ("Self-Preservation Mode"). For local development, we set `enable-self-preservation: false` and `eviction-interval-timer-in-ms: 5000` so restarted services update immediately without ghost instances.

---

### 🛡️ Service 3: `trip-gateway-service` (Port 8080) — *The Bouncer & Traffic Cop*

| Property | Details |
| :--- | :--- |
| **Primary Role** | Single public entry point, dynamic routing, and perimeter edge security |
| **Port** | `8080` |
| **Architecture** | Reactive non-blocking (Spring WebFlux + Netty) |
| **Security Mode** | OAuth2 Resource Server (Keycloak JWT validation) |

#### The Concept:
Clients (browsers, mobile apps, Postman) should **only ever talk to port 8080**. They never connect directly to internal microservices. The Gateway has two critical jobs:
1. **Traffic Cop (Routing)**: Directs the incoming URL to the right service using logical names (`lb://service-name`).
2. **Bouncer (Security)**: Inspects the JWT token at the front door before letting traffic enter your internal network.

#### How It Works:
1. **Dynamic Load-Balanced Routing (`lb://`)**:
   * When a request arrives at `/api/v1/trips/**`, the Gateway queries Eureka: *"Where is `trip-api` right now?"*
   * Eureka gives the active IP, and the Gateway forwards the request. If there are 3 instances, the Gateway load-balances across them automatically.
2. **Zero-Trust Token Verification**:
   * Verifies the cryptographic signature of the `Authorization: Bearer <JWT>` header using Keycloak's public keys (`jwk-set-uri`).
   * If the token is expired, forged, or missing: the Gateway rejects the request with **`401 Unauthorized`** immediately at the perimeter. Your internal services never waste CPU cycles on unauthorized traffic.
3. **Automatic Token Forwarding**:
   * As an OAuth2 Resource Server, the Gateway automatically relays the intact `Authorization` header to downstream microservices so they know the user's identity (`sub` UUID) and roles.

---

## 🔄 3. How the Three Services Coordinate (Step-by-Step Flow)

Here is how the three infrastructure services coordinate during system operation:

```mermaid
sequenceDiagram
    autonumber
    participant Config as 1. Config Service (:8888)
    participant Eureka as 2. Discovery Service (:8761)
    participant Gateway as 3. Gateway Service (:8080)
    participant Service as Downstream Service (:8081)
    actor Client as Web Browser / Client

    Note over Config, Service: Phase A: Startup & Boot Sequence
    Config->>Config: 1. Boots first with native YAML files
    Eureka->>Eureka: 2. Boots second; opens empty registry
    Gateway->>Config: 3. Gateway fetches route & security rules
    Service->>Config: 4. Service fetches DB & broker settings
    Service->>Eureka: 5. Service registers its name & port (:8081)
    Gateway->>Eureka: 6. Gateway registers its name & port (:8080)

    Note over Client, Service: Phase B: Runtime Request Processing
    Client->>Gateway: 7. GET /api/v1/trips (Header: Bearer <token>)
    Gateway->>Gateway: 8. Verify token signature at edge
    alt Invalid Token
        Gateway-->>Client: 9. 401 Unauthorized (Stopped at the edge)
    else Valid Token
        Gateway->>Eureka: 10. "Where is 'trip-api'?"
        Eureka-->>Gateway: 11. "Running at localhost:8081"
        Gateway->>Service: 12. Forward request with original Bearer header
        Service-->>Gateway: 13. 200 OK + Data
        Gateway-->>Client: 14. 200 OK + Data
    end
```

---

## 📌 4. Core Takeaways for Future Projects

| Service | Mental Model | Key Rule |
| :--- | :--- | :--- |
| **Config Service (:8888)** | **The Central Brain** | Always boot **first**. Use `native` file mode for fast local development; override with `$env:CONFIG_LOCATION` when deploying. |
| **Discovery Service (:8761)** | **The Dynamic Phonebook** | Always boot **second**. Never hardcode IP addresses; let services discover each other by application name. |
| **API Gateway (:8080)** | **The Bouncer & Traffic Cop** | Expose **only** this port publicly. Handle CORS and validate JWT tokens here so internal services stay lean and protected. |
