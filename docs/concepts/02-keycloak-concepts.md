# Concept 02: Keycloak IAM Principles, Meaning & Security Flow

This document explains the concepts, protocols (OAuth2 & OIDC), and token mechanics used by Keycloak in our architecture.

---

## 1. Protocols: OAuth 2.0 vs OpenID Connect (OIDC)

* **OAuth 2.0 (Authorization)**: A framework that grants an application limited access to user resources via **Access Tokens** without exposing the user's password.
* **OpenID Connect / OIDC (Authentication)**: An identity layer on top of OAuth 2.0 that provides information about *who* the user is via signed **ID Tokens**.

---

## 2. Core Keycloak Primitives Explained

```mermaid
flowchart TD
    subgraph Master ["Master Realm (Keycloak Admin)"]
        AdminUser["Super Administrator"]
    end

    subgraph AppRealm ["Application Realm (tripplanner)"]
        Users["Users (travelers, staff)"]
        Roles["Roles (USER, ADMIN)"]
        Clients["Clients (Frontend, Backend)"]
    end

    AdminUser -.->|Manages| AppRealm
```

### 2.1 What is a Realm?
A **Realm** is a completely isolated security boundary (tenant).
* Users, credentials, roles, and clients in one realm cannot see or authenticate with another realm.
* **Master Realm**: Keycloak internal system administration.
* **tripplanner Realm**: Dedicated realm for our business domain.

### 2.2 Client Types
* **Public Client (`tripplanner-frontend`)**:
  * Executed in the browser or smartphone.
  * Cannot store secrets securely (anyone can inspect browser memory or network traffic).
  * Uses **Authorization Code Flow with PKCE (Proof Key for Code Exchange)** to prevent interception attacks.
* **Confidential Client (`tripplanner-backend`)**:
  * Runs on a protected server.
  * Holds a shared secret and can authenticate directly using **Client Credentials Flow** for background service tasks.
* **Bearer-Only Resource Server**:
  * An API service that never initiates user login; it only validates incoming JWT tokens sent in the `Authorization: Bearer <token>` header.

### 2.3 Roles & Composite Roles
* **Realm Roles**: Global permissions available across the entire realm (`USER`, `ADMIN`).
* **Composite Roles (Inheritance)**: A role composed of other roles. If `ADMIN` is a composite of `USER`, assigning `ADMIN` automatically grants all `USER` permissions.
* **Default Roles**: Roles automatically assigned to anyone who registers (e.g., `default-roles-tripplanner` assigns `USER`).

---

## 3. JWT Token Mechanics & Lifespans

```mermaid
sequenceDiagram
    autonumber
    participant React as React Client
    participant KC as Keycloak (:8180)
    participant API as Backend API (:8080)

    React->>KC: 1. Login with Credentials + PKCE
    KC-->>React: 2. Return Access Token (15 min) + Refresh Token (10 hr)
    React->>API: 3. Request with Bearer Access Token
    API->>API: 4. Validate Token Signature with Keycloak JWKS (Offline)
    API-->>React: 5. Protected Resource Response
    
    Note over React,KC: When Access Token expires (at 14m30s):
    React->>KC: 6. Exchange Refresh Token for New Access Token
    KC-->>React: 7. New Access Token + Rotated Refresh Token
```

### 3.1 Why Short-Lived Access Tokens?
* Because microservices validate tokens **statelessly** (without asking Keycloak on every request), a compromised token cannot be revoked immediately by the database.
* By keeping the Access Token short-lived (e.g., 15 minutes), the window of risk is minimized.

### 3.2 Refresh Token Rotation (`Revoke Refresh Token`)
* Every time a client uses a Refresh Token to get a new Access Token, Keycloak invalidates the old Refresh Token and issues a new one.
* If a stolen refresh token is replayed, Keycloak detects the conflict and immediately revokes the entire user session.

---

## 4. JWT Anatomy & Claims Explained

A JWT contains 3 Base64-encoded segments separated by dots: `Header.Payload.Signature`.

### Standard Claims Inside the Payload:
* **`iss` (Issuer)**: Who created and signed the token (`http://localhost:8180/realms/tripplanner`).
* **`sub` (Subject)**: Unique, permanent UUID for the user in Keycloak. Used as the foreign key in domain database tables.
* **`aud` (Audience)**: Identifies which services are allowed to accept this token.
* **`realm_access.roles`**: List of granted roles. Extracted by Spring Security into `GrantedAuthority` objects (`ROLE_USER`, `ROLE_ADMIN`).
* **`exp`**: Expiration timestamp. Spring Security rejects any token where `exp < current_time`.
