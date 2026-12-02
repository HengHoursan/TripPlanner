# Concept 07: Nginx Edge Ingress & Two-Tier Gateway Architecture

This document explains the concepts, benefits, and mechanics of using **Nginx** as an outer reverse proxy and ingress bridge.

---

## 1. What is a Two-Tier Gateway Architecture?

In an enterprise microservices architecture, routing is divided into two distinct responsibilities:
1. **Tier 1 — Perimeter Edge Proxy (Nginx on Port 80 / 443)**: Handles external network traffic, SSL certificate termination, static asset delivery, and unified domain path routing.
2. **Tier 2 — Application Service Bridge (Spring Cloud Gateway on Port 8080)**: Handles internal application concerns like dynamic service discovery via Eureka (`lb://`), Keycloak token relay, and fine-grained business routing filters.

```mermaid
flowchart LR
    Browser["Browser / Client"] -->|Port 80 / 443| Nginx["Tier 1: Nginx\n(Edge Reverse Proxy)"]
    Nginx -->|/auth/*| KC["Keycloak (:8180)"]
    Nginx -->|/api/*| SCG["Tier 2: Spring Cloud Gateway (:8080)\n(Dynamic Bridge Tool)"]
    SCG -->|lb://trip-service| Micro["trip-service (:8081)"]
```

---

## 2. Key Benefits of Using Nginx at the Perimeter

### 2.1 Single Public Port (No Port Exposure)
Without Nginx, you would have to open multiple ports to the internet:
* Port `8080` for Gateway
* Port `8180` for Keycloak
* Port `8761` for Eureka
* Port `15672` for RabbitMQ Management

With Nginx, **only port 80 (or 443) is open**. All internal ports remain private inside the Docker bridge network.

### 2.2 SSL / TLS Termination
Configuring SSL keystores inside Java Spring Boot applications (`.p12` / `.jks` files) is tedious and hard to automate with Let's Encrypt.
* Nginx handles SSL decryption at the perimeter.
* Traffic between Nginx and the microservices travels securely over the isolated Docker internal network using plain HTTP.

### 2.3 Critical Proxy Headers (`X-Forwarded-*`)
When Nginx proxies traffic to Spring Cloud Gateway and Keycloak, it must append standard forwarding headers:
* **`Host`**: Preserves the original hostname requested by the client.
* **`X-Real-IP`**: Transmits the real client IP address to the backend.
* **`X-Forwarded-For`**: Maintains a chain of proxy hops.
* **`X-Forwarded-Proto`**: Informs Keycloak whether the original client request was `http` or `https` (essential for Keycloak redirect URI validation).
