# Tool 07: `trip-service` (Core Domain Microservice)

Contains the business logic, JPA persistence with PostgreSQL, and declarative Liquibase YAML changelog migrations.

---

## 1. Module Layout & Port
* **Port**: `8081`
* **Layout**:
```
trip-service/
├── pom.xml
└── src/main/
    ├── java/com/example/tripplanner/
    │   ├── TripPlannerApplication.java
    │   ├── controller/
    │   │   ├── HealthController.java
    │   │   └── TripController.java
    │   ├── dto/
    │   │   ├── TripRequest.java
    │   │   └── TripResponse.java
    │   ├── model/
    │   │   └── Trip.java
    │   ├── repository/
    │   │   └── TripRepository.java
    │   └── service/
    │       └── TripService.java
    └── resources/
        ├── application.yaml
        └── db/changelog/
            ├── db.changelog-master.yaml
            └── changes/
                └── 001-initial-schema.yaml
```

---

## 2. Dependencies (`trip-service/pom.xml`)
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

    <artifactId>trip-service</artifactId>
    <name>trip-service</name>

    <dependencies>
        <dependency>
            <groupId>com.example</groupId>
            <artifactId>service-parent-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-config</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.liquibase</groupId>
            <artifactId>liquibase-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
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

## 3. Liquibase YAML Changelog

### 3.1 Master Changelog (`db/changelog/db.changelog-master.yaml`)
```yaml
databaseChangeLog:
  - include:
      file: db/changelog/changes/001-initial-schema.yaml
```

### 3.2 Changeset (`db/changelog/changes/001-initial-schema.yaml`)
```yaml
databaseChangeLog:
  - changeSet:
      id: 001-create-trips-table
      author: tripplanner
      changes:
        - createTable:
            tableName: trips
            columns:
              - column:
                  name: id
                  type: UUID
                  constraints:
                    primaryKey: true
                    nullable: false
              - column:
                  name: title
                  type: VARCHAR(255)
                  constraints:
                    nullable: false
              - column:
                  name: destination
                  type: VARCHAR(255)
                  constraints:
                    nullable: false
              - column:
                  name: start_date
                  type: DATE
              - column:
                  name: end_date
                  type: DATE
              - column:
                  name: budget
                  type: DECIMAL(12,2)
              - column:
                  name: created_at
                  type: TIMESTAMP
                  defaultValueComputed: CURRENT_TIMESTAMP
```

---

## 4. Verification
```powershell
# Run trip-service
.\mvnw.cmd -pl trip-service spring-boot:run

# Verify direct health endpoint
curl http://localhost:8081/api/v1/health

# Verify via API Gateway
curl http://localhost:8080/api/v1/health
```
