# Tool 09: Nginx Edge Ingress Configuration

This guide provides the concrete configuration file (`nginx.conf`) and Docker Compose container definition for running **Nginx** as the outer edge reverse proxy.

---

## 1. Directory Structure

```
infrastructure/
├── docker-compose.yml
├── nginx/
│   └── nginx.conf
└── postgres/
    └── init-multiple-dbs.sh
```

---

## 2. Docker Compose Service Definition

Add the Nginx container to `infrastructure/docker-compose.yml`:

```yaml
  nginx:
    image: nginx:alpine
    container_name: tripplanner-nginx
    restart: unless-stopped
    ports:
      - "80:80"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf:ro
    networks:
      - tripplanner-net
    depends_on:
      - keycloak
```

---

## 3. Nginx Configuration (`infrastructure/nginx/nginx.conf`)

```nginx
events {
    worker_connections 1024;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;
    sendfile on;
    keepalive_timeout 65;

    # Upstream backend targets inside the Docker bridge network
    upstream gateway_upstream {
        server gateway-service:8080;
    }

    upstream keycloak_upstream {
        server keycloak:8080;
    }

    upstream eureka_upstream {
        server discovery-service:8761;
    }

    server {
        listen 80;
        server_name localhost;

        # 1. Keycloak Authentication & IAM
        location /auth/ {
            proxy_pass http://keycloak_upstream/;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            proxy_buffer_size 128k;
            proxy_buffers 4 256k;
            proxy_busy_buffers_size 256k;
        }

        # 2. Spring Cloud Gateway API Bridge
        location /api/ {
            proxy_pass http://gateway_upstream;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
        }

        # 3. Netflix Eureka Service Registry Dashboard
        location /eureka/ {
            proxy_pass http://eureka_upstream;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }

        # 4. Root / Health Status
        location / {
            return 200 '{"status":"UP","service":"TripPlanner Edge Ingress (Nginx)"}\n';
            add_header Content-Type application/json;
        }
    }
}
```

---

## 4. Verification via Port 80

Once the containers are started via `docker compose -f infrastructure/docker-compose.yml up -d`:

```powershell
# 1. Check Nginx Root Health on Port 80
curl http://localhost/

# 2. Access Keycloak via Nginx
curl http://localhost/auth/realms/tripplanner/.well-known/openid-configuration

# 3. Access Spring Cloud Gateway API via Nginx
curl http://localhost/api/v1/health

# 4. Access Eureka Registry via Nginx
curl http://localhost/eureka/
```
