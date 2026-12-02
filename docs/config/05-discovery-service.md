# Tool 05: `discovery-service` (Netflix Eureka Server)

Provides dynamic service registry and heartbeat health checks, eliminating hardcoded service URLs.

---

## 1. Module Layout & Port
* **Port**: `8761`
* **Layout**:
```
discovery-service/
├── pom.xml
└── src/main/
    ├── java/com/example/discoveryservice/DiscoveryServiceApplication.java
    └── resources/
        └── application.yaml
```

---

## 2. Dependencies (`discovery-service/pom.xml`)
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

    <artifactId>discovery-service</artifactId>
    <name>discovery-service</name>

    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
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

## 3. Application Class (`DiscoveryServiceApplication.java`)
```java
package com.example.discoveryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
```

---

## 4. Configuration (`discovery-service/src/main/resources/application.yaml`)
```yaml
server:
  port: 8761

spring:
  application:
    name: discovery-service

eureka:
  instance:
    hostname: localhost
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
```

---

## 5. Verification
```powershell
# Run service
.\mvnw.cmd -pl discovery-service spring-boot:run

# Open Eureka Dashboard in browser:
# http://localhost:8761
```
