# Tool 04: `config-service` (Spring Cloud Config Server)

Centralizes environment configurations for all domain services and gateways so changes can be made without rebuilding jars.

---

## 1. Module Layout & Port
* **Port**: `8888`
* **Layout**:
```
config-service/
├── pom.xml
└── src/main/
    ├── java/com/example/configservice/ConfigServiceApplication.java
    └── resources/
        ├── application.yaml
        └── shared-configs/
            ├── gateway-service.yaml
            └── trip-service.yaml
```

---

## 2. Dependencies (`config-service/pom.xml`)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.example</groupId>
        <artifactId>TripPlanner</artifactId>
        <version>0.0.1-SNAPSHOT</version>
    </parent>

    <artifactId>config-service</artifactId>
    <name>config-service</name>

    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-config-server</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 3. Application Class (`ConfigServiceApplication.java`)
```java
package com.example.configservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}
```

---

## 4. Configuration (`config-service/src/main/resources/application.yaml`)
```yaml
server:
  port: 8888

spring:
  application:
    name: config-service
  profiles:
    active: native
  cloud:
    config:
      server:
        native:
          search-locations: classpath:/shared-configs

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

---

## 5. Verification
```powershell
# Run service
.\mvnw.cmd -pl config-service spring-boot:run

# Verify configuration endpoint
curl http://localhost:8888/trip-service/default
```
