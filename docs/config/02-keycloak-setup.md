# Tool 02: In-Depth Keycloak IAM Configuration & Usage Guide

This guide provides a comprehensive, field-by-field manual for **Keycloak (v26)** as the Identity and Access Management (IAM) engine for the **TripPlanner** microservices ecosystem. It covers foundational concepts, realm and client settings, token lifespans, user/role management, JWT claim extraction, and automated realm provisioning.

---

## 1. Keycloak Architecture & Core Concepts

```mermaid
flowchart TD
    subgraph Keycloak Server ["Keycloak Server (:8180)"]
        MasterRealm["Master Realm (Admin only)"]
        AppRealm["Realm: tripplanner (Isolated Domain)"]
        
        subgraph AppRealm
            ClientPublic["Client: tripplanner-frontend (Public, PKCE)"]
            ClientConfidential["Client: tripplanner-backend (Confidential)"]
            Roles["Realm Roles: USER, ADMIN, TRIP_ORGANIZER"]
            Users["Users: traveler1, admin_user"]
            Scopes["Scopes & Mappers: audience, roles, profile"]
        end
    end

    ReactApp["React Frontend (:5173)"] -->|1. OIDC Authorization Code + PKCE| ClientPublic
    ClientPublic -->|2. Issues Access + Refresh JWT| ReactApp
    ReactApp -->|3. Bearer Token| Gateway["Spring Cloud Gateway (:8080)"]
    Gateway -->|4. TokenRelay| Microservices["trip-service (:8081)"]
    Microservices -->|5. Verify signature via JWKS certs| AppRealm
```

### 1.1 Realm
A **Realm** is an isolated space (tenant) within Keycloak managing its own users, credentials, roles, and clients.
* **`master` Realm**: Built-in realm exclusively for super-administrators managing Keycloak itself. **Never host your application users inside `master`**.
* **`tripplanner` Realm**: Our dedicated application realm containing all TripPlanner users, roles, and microservice clients.

### 1.2 Clients
A **Client** is an entity that can request Keycloak to authenticate a user.
* **Public Client (`tripplanner-frontend`)**: Runs in a browser or mobile device. Cannot securely store a client secret. Must use **Authorization Code Flow with PKCE (Proof Key for Code Exchange)**.
* **Confidential Client (`tripplanner-backend`)**: Runs on a secure server. Can hold a client secret and perform **Client Credentials Flow** (service-to-service communication without user interaction).
* **Bearer-Only / Resource Server**: Microservices that do not initiate login flows, but only accept and validate incoming Bearer JWT tokens.

### 1.3 Client Scopes & Protocol Mappers
* **Client Scope**: Defines what user information (claims) is attached to the JWT (e.g., `openid`, `email`, `profile`, `roles`).
* **Protocol Mapper**: Maps Keycloak data (user attributes, roles, static values) into specific JSON keys inside the Access Token or ID Token.

---

## 2. Step-by-Step Realm Configuration: `tripplanner`

### 2.1 Create the Realm
1. Log in to the Keycloak Admin Console at `http://localhost:8180` using credentials `admin` / `admin`.
2. In the top-left dropdown (currently displaying **master**), click **Create Realm**.
3. Set **Realm name**: `tripplanner`.
4. Click **Create**.

### 2.2 Realm General & Login Settings
Navigate to **Realm Settings**:

| Tab | Setting | Recommended Value | Explanation |
| :--- | :--- | :--- | :--- |
| **General** | Display name | `TripPlanner App` | Friendly title shown on login pages. |
| **Login** | User registration | `ON` | Allows travelers to sign up themselves from the login screen. |
| **Login** | Forgot password | `ON` | Enables self-service password reset links. |
| **Login** | Remember me | `ON` | Adds a "Remember Me" checkbox on the login page. |
| **Login** | Email as username | `ON` (or `OFF`) | If `ON`, travelers log in using their email address instead of a separate username. |
| **Login** | Verify email | `OFF` (for dev) | In production, turn `ON` once SMTP is configured. |

### 2.3 Token Lifespans & Session Settings
Navigate to **Realm Settings** → **Sessions**:

| Property | Default | Dev Recommended | Why? |
| :--- | :---: | :---: | :--- |
| **SSO Session Idle** | `30 mins` | `30 mins` | User is logged out if inactive for this duration. |
| **SSO Session Max** | `10 hours` | `10 hours` | Maximum time a user session can live before requiring re-login. |
| **Access Token Lifespan** | `5 mins` | `15 mins` | Short-lived JWT. Microservices trust this token without re-querying Keycloak until it expires. |
| **Client Session Idle / Max** | `0` | `0` (Inherit) | Follows SSO Session rules. |
| **Revoke Refresh Token** | `OFF` | `ON` | Enhances security by invalidating the old refresh token every time a new one is issued (Refresh Token Rotation). |

---

## 3. Client 1 Configuration: `tripplanner-frontend` (Public Client)

This client represents the **React + Vite + TypeScript** single-page web app.

### 3.1 General Settings
Navigate to **Clients** → **Create client**:
* **Client type**: `OpenID Connect`
* **Client ID**: `tripplanner-frontend`
* **Name**: `TripPlanner Web UI`
* Click **Next**.

### 3.2 Capability Config
* **Client authentication**: `OFF` *(Crucial: Public clients cannot keep secrets)*.
* **Authorization**: `OFF`.
* **Authentication flow**:
  * ✅ **Standard flow**: `ON` *(Enables Authorization Code Flow with PKCE)*.
  * ✅ **Direct access grants**: `ON` *(Allows command-line `curl` password testing during development)*.
  * ❌ **Implicit flow**: `OFF` *(Deprecated and insecure)*.
  * ❌ **Service accounts roles**: `OFF`.
* Click **Next**.

### 3.3 Login Settings (URL Redirection & CORS)
* **Root URL**: `http://localhost:5173`
* **Home URL**: `http://localhost:5173`
* **Valid redirect URIs**: `http://localhost:5173/*` *(Where Keycloak is permitted to redirect with the auth code)*.
* **Valid post logout redirect URIs**: `http://localhost:5173/*`
* **Web origins**: `http://localhost:5173` *(Crucial: Configures CORS headers on Keycloak's token endpoint)*.
* Click **Save**.

### 3.4 Enforce PKCE (Proof Key for Code Exchange)
1. Open the created `tripplanner-frontend` client.
2. Scroll down to **Advanced settings**.
3. Under **Proof Key for Code Exchange Code Challenge Method**, select **`S256`**.
4. Click **Save**.

---

## 4. Client 2 Configuration: `tripplanner-backend` (Confidential Client)

This client is used for service-to-service communication (e.g., automated batch jobs or system integrations).

### 4.1 General & Capability Settings
1. Navigate to **Clients** → **Create client**.
2. **Client ID**: `tripplanner-backend`.
3. **Client authentication**: `ON` *(Enables client secret)*.
4. **Authentication flow**:
  * ✅ **Service accounts roles**: `ON` *(Enables Client Credentials Flow `grant_type=client_credentials`)*.
  * ✅ **Standard flow**: `ON`.
5. Click **Save**.

### 4.2 Retrieve Client Secret
1. Open the `tripplanner-backend` client.
2. Navigate to the **Credentials** tab.
3. Copy the **Client Secret** (e.g., `s0m3-s3cr3t-v4lu3`). This is passed as `client_secret` when backend services communicate directly.

---

## 5. Client Scopes & Audience (Aud) Mapper

By default, Keycloak tokens may not include the backend's client ID in the `aud` (Audience) claim. Spring Security verifies `aud` to prevent token substitution attacks.

### How to Add the Audience Mapper:
1. Navigate to **Clients** → select `tripplanner-frontend`.
2. Go to the **Client scopes** tab.
3. Click on the dedicated scope: **`tripplanner-frontend-dedicated`**.
4. Click **Configure a new mapper** → Select **Audience**.
5. Set:
   * **Name**: `audience-mapper`
   * **Included Client Audience**: `tripplanner-backend`
   * **Add to access token**: `ON`
6. Click **Save**.

---

## 6. Roles & Role Hierarchy

Roles define authorization rules in domain services (e.g., `@PreAuthorize("hasRole('ADMIN')")`).

### 6.1 Create Realm Roles
Navigate to **Realm roles** → Click **Create role**:
1. **Role name**: `USER` — Description: *Standard registered traveler*.
2. **Role name**: `TRIP_ORGANIZER` — Description: *Can create collaborative trips and invite members*.
3. **Role name**: `ADMIN` — Description: *Superuser with full platform management*.

### 6.2 Composite Roles (Inheritance)
To make `ADMIN` automatically inherit all permissions of `USER`:
1. Open the **`ADMIN`** role.
2. Click **Action** (top right) → **Add associated roles** (or **Composite Roles**).
3. Select **`USER`** and **`TRIP_ORGANIZER`**.
4. Click **Assign**.
*(Now any user assigned `ADMIN` automatically possesses the `USER` role as well).*

### 6.3 Default Roles
Keycloak automatically assigns default roles to every newly registered user:
1. Navigate to **Realm settings** → **User registration**.
2. Under **Default roles**, verify **`default-roles-tripplanner`** is present.
3. Open **Realm roles** → **`default-roles-tripplanner`** → **Associated roles**.
4. Click **Assign role** → Select **`USER`**.
*(Every newly registered traveler now automatically receives the `USER` role without manual admin intervention).*

---

## 7. User Management & Credentials

### 7.1 Creating a User
1. Navigate to **Users** → Click **Add user**.
2. Fill in:
   * **Username**: `traveler1`
   * **Email**: `traveler1@example.com`
   * **First name**: `Alice`
   * **Last name**: `Smith`
   * **Email verified**: `ON` *(Set to ON for development to skip email confirmation)*.
3. Click **Create**.

### 7.2 Setting a Permanent Password
1. Inside user `traveler1`, navigate to the **Credentials** tab.
2. Click **Set password**.
3. **Password**: `password123`
4. **Password confirmation**: `password123`
5. **Temporary**: `OFF` *(If ON, user must change password upon first login)*.
6. Click **Save** → **Set password**.

### 7.3 Assigning Roles to the User
1. Navigate to the **Role mapping** tab inside user `traveler1`.
2. Click **Assign role**.
3. Select **`USER`** (or `ADMIN`).
4. Click **Assign**.

---

## 8. JWT Token Anatomy & Claims Breakdown

When Keycloak issues an Access Token, it is a signed JSON Web Token (JWT). Below is a real decoded token payload generated for `traveler1`:

```json
{
  "exp": 1730722800,
  "iat": 1730721900,
  "jti": "b3e5c9b1-5f21-4f18-9128-4e897914a872",
  "iss": "http://localhost:8180/realms/tripplanner",
  "aud": ["tripplanner-backend", "account"],
  "sub": "4df5a92a-8742-4911-b1e2-b912a7812f84",
  "typ": "Bearer",
  "azp": "tripplanner-frontend",
  "session_state": "6f2a1b9c-8d3e-4f1a-b7c5-2e8f1a4b7c9d",
  "acr": "1",
  "allowed-origins": ["http://localhost:5173"],
  "realm_access": {
    "roles": [
      "default-roles-tripplanner",
      "USER",
      "offline_access",
      "uma_authorization"
    ]
  },
  "resource_access": {
    "account": {
      "roles": ["manage-account", "view-profile"]
    }
  },
  "scope": "openid email profile",
  "sid": "6f2a1b9c-8d3e-4f1a-b7c5-2e8f1a4b7c9d",
  "email_verified": true,
  "name": "Alice Smith",
  "preferred_username": "traveler1",
  "given_name": "Alice",
  "family_name": "Smith",
  "email": "traveler1@example.com"
}
```

### Claim Definitions:
* **`iss` (Issuer)**: Must match `http://localhost:8180/realms/tripplanner`. Spring Security rejects any token whose issuer does not match.
* **`sub` (Subject)**: Keycloak's unique UUID for the user (`4df5a92a-...`). Used as the foreign key `user_id` in our database `trips` table.
* **`aud` (Audience)**: Identifies the target service.
* **`realm_access.roles`**: Contains user roles (`USER`, `ADMIN`). Our custom Spring converter extracts these roles into Spring Security authorities.
* **`preferred_username` & `email`**: Identity info readily available to controllers without querying the DB.
* **`exp`**: Expiration timestamp (UNIX epoch).

---

## 9. Automated Realm Provisioning (`realm-export.json`)

To avoid manually configuring realms, clients, and roles on every new development machine or container recreation, Keycloak supports automatic realm import at startup.

### 9.1 How to Export the Configured Realm
From the Keycloak Admin Console:
1. Navigate to **Realm settings** → **Action** (top right).
2. Click **Partial export**.
3. Toggle:
   * ✅ **Export groups and roles**
   * ✅ **Export clients**
4. Click **Export**.
5. Save the file as `infrastructure/keycloak/realm-export.json`.

### 9.2 Mount in `docker-compose.yml` for Zero-Touch Startup
Update `infrastructure/docker-compose.yml`:
```yaml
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
    volumes:
      - ./keycloak/realm-export.json:/opt/keycloak/data/import/realm-export.json:ro
    ports:
      - "8180:8080"
```
When Docker starts, Keycloak automatically provisions the `tripplanner` realm, clients, and default roles on first boot!

---

## 10. CLI Verification Cheatsheet

### 10.1 Request an Access Token via CLI (Direct Access Grants)
```powershell
$response = curl -s -X POST "http://localhost:8180/realms/tripplanner/protocol/openid-connect/token" `
  -H "Content-Type: application/x-www-form-urlencoded" `
  -d "client_id=tripplanner-frontend" `
  -d "username=traveler1" `
  -d "password=password123" `
  -d "grant_type=password" `
  -d "scope=openid"

$token = ($response | ConvertFrom-Json).access_token
Write-Host "Access Token: $token"
```

### 10.2 Inspect the JWKS Public Certs Endpoint
Spring Boot calls this endpoint at startup to download Keycloak's public keys for signature verification:
```powershell
curl http://localhost:8180/realms/tripplanner/protocol/openid-connect/certs
```

### 10.3 Test Access to Gateway & Microservices
```powershell
# 1. Unauthenticated Request -> Expect HTTP 401 Unauthorized
curl -i http://localhost:8080/api/v1/trips

# 2. Authenticated Request with Bearer Token -> Expect HTTP 200 OK
curl -i -H "Authorization: Bearer $token" http://localhost:8080/api/v1/trips
```
