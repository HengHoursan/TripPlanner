# Master Documentation Index: TripPlanner Architecture

This documentation is cleanly separated into two distinct folders:
1. **[`docs/concepts/`](file:///D:/IdeaProjects/TripPlanner/docs/concepts)**: Architecture, meaning, terminology, protocols, and conceptual background.
2. **[`docs/config/`](file:///D:/IdeaProjects/TripPlanner/docs/config)**: Pure, copy-ready configuration files, YAML specifications, POMs, and execution steps.

---

## 🧠 Part 1: Concepts, Meaning & Usage (`docs/concepts/`)

Read these files to understand the architectural theory, "why" decisions were made, and how microservices interact:

| Document | Topic | Description |
| :--- | :--- | :--- |
| **[01-docker-concepts.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/01-docker-concepts.md)** | **Docker Principles** | Containers vs VMs, Named Volumes, Internal Bridge Networks, Multi-Stage build mechanics. |
| **[02-keycloak-concepts.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/02-keycloak-concepts.md)** | **Keycloak IAM Principles** | OAuth 2.0 vs OIDC, Public vs Confidential clients, PKCE flow, Composite Roles, Token lifespans, JWT claims anatomy. |
| **[03-microservices-patterns.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/03-microservices-patterns.md)** | **Spring Cloud Patterns** | Dynamic Service Registry (Eureka), Centralized Config Server, Edge API Gateway routing, and Token Relay. |
| **[04-domain-and-erd.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/04-domain-and-erd.md)** | **Domain ERD & Models** | Conceptual Entity Relationship Diagram, business constraints, cascade lifecycles for Trips, Itineraries, and Activities. |
| **[05-rabbitmq-and-event-driven.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/05-rabbitmq-and-event-driven.md)** | **Event-Driven & RabbitMQ** | Synchronous REST vs Asynchronous events, Topic Exchanges, Queues, Dead Letter Queues (DLQ). |
| **[06-resilience-and-observability.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/06-resilience-and-observability.md)** | **Observability & Fault Tolerance** | Resilience4j Circuit Breakers, Distributed Tracing (Micrometer + Zipkin), Spring Cloud Bus config broadcast. |
| **[07-nginx-edge-proxy.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/07-nginx-edge-proxy.md)** | **Nginx Edge Ingress** | Two-tier gateway architecture, perimeter SSL termination, port consolidation, and proxy header forwarding. |
| **[08-maps-and-tourism-data-strategy.md](file:///D:/IdeaProjects/TripPlanner/docs/concepts/08-maps-and-tourism-data-strategy.md)** | **Google Maps & Tourism Data** | Google Maps Platform APIs (JS SDK, Places, Directions), GPS caching pattern, Cambodia real tourism pipeline & dual currency. |

---

## ⚙️ Part 2: Step-by-Step Tool Configurations (`docs/config/`)

Open these files to view the exact code, YAML files, POM definitions, and startup commands:

| Order | Document | Service / Tool | Port | Primary Files Configured |
| :---: | :--- | :--- | :---: | :--- |
| **01** | **[01-docker-and-infrastructure.md](file:///D:/IdeaProjects/TripPlanner/docs/config/01-docker-and-infrastructure.md)** | **Docker & Postgres** | `5432` | `docker-compose.yml`, pure Liquibase migrations |
| **02** | **[02-keycloak-setup.md](file:///D:/IdeaProjects/TripPlanner/docs/config/02-keycloak-setup.md)** | **Keycloak IAM** | `8180` | `tripplanner` realm, client configs, PKCE, `realm-export.json` |
| **03** | **[03-service-parent-starter.md](file:///D:/IdeaProjects/TripPlanner/docs/config/03-service-parent-starter.md)** | **Common Starter** | Lib | `pom.xml`, `ApiResponse.java`, `GlobalExceptionHandler.java` |
| **04** | **[04-config-service.md](file:///D:/IdeaProjects/TripPlanner/docs/config/04-config-service.md)** | **Config Server** | `8888` | `pom.xml`, `@EnableConfigServer`, `application.yaml`, shared configs |
| **05** | **[05-discovery-service.md](file:///D:/IdeaProjects/TripPlanner/docs/config/05-discovery-service.md)** | **Eureka Registry** | `8761` | `pom.xml`, `@EnableEurekaServer`, `application.yaml` |
| **06** | **[06-gateway-service.md](file:///D:/IdeaProjects/TripPlanner/docs/config/06-gateway-service.md)** | **API Gateway** | `8080` | `pom.xml`, `@EnableDiscoveryClient`, `application.yaml`, routes, CORS |
| **07** | **[07-trip-service.md](file:///D:/IdeaProjects/TripPlanner/docs/config/07-trip-service.md)** | **Domain Service** | `8081` | `pom.xml`, Liquibase YAML changelog, JPA entities, controllers |
| **08** | **[08-rabbitmq-and-messaging.md](file:///D:/IdeaProjects/TripPlanner/docs/config/08-rabbitmq-and-messaging.md)** | **RabbitMQ Messaging** | `5672`<br>`15672` | `RabbitMQConfig.java`, `TripEventPublisher`, `TripEventConsumer` |
| **09** | **[09-nginx-configuration.md](file:///D:/IdeaProjects/TripPlanner/docs/config/09-nginx-configuration.md)** | **Nginx Edge Ingress** | `80` | `infrastructure/nginx/nginx.conf`, Docker container definition |

---

## 🗂️ Project Directory Layout

```
TripPlanner/
├── docs/                                  # Documentation
│   ├── 00-index.md                        # Master Index (this file)
│   ├── concepts/                          # Meaning, usage & theories
│   │   ├── 01-docker-concepts.md
│   │   ├── 02-keycloak-concepts.md
│   │   ├── 03-microservices-patterns.md
│   │   ├── 04-domain-and-erd.md
│   │   ├── 05-rabbitmq-and-event-driven.md
│   │   ├── 06-resilience-and-observability.md
│   │   └── 07-nginx-edge-proxy.md
│   └── config/                            # Pure configuration specifications
│       ├── 01-docker-and-infrastructure.md
│       ├── 02-keycloak-setup.md
│       ├── 03-service-parent-starter.md
│       ├── 04-config-service.md
│       ├── 05-discovery-service.md
│       ├── 06-gateway-service.md
│       ├── 07-trip-service.md
│       ├── 08-rabbitmq-and-messaging.md
│       └── 09-nginx-configuration.md
│
├── service-parent-starter/                    # Core Services & Infrastructure Container
│   ├── docker-compose.yml                     # Full dev stack (Postgres, Keycloak, RabbitMQ)
│   ├── .env / .env.example                    # Environment settings
│   ├── common/                                # Shared modules parent
│   │   ├── common-share/                      # Shared DTOs, Event contracts, Enums
│   │   └── common-lib/                        # Shared exceptions, security & web utilities
│   ├── config-service/                        # Spring Cloud Config Server (:8888)
│   ├── discovery-service/                     # Netflix Eureka Server (:8761)
│   ├── gateway-service/                       # Spring Cloud Gateway (:8080)
│   └── trip-service/                          # Domain Microservice with Liquibase (:8081)
└── pom.xml                                    # Storage wrapper aggregator POM
```
