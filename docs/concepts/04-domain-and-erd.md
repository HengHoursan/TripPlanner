# Concept 04: Business Domain Model & Entity Relationships

This document outlines the business domain entities, ERD relationships, master catalog pricing models, and budget calculation rules for the **TripPlanner** platform.

---

## 1. Domain Concept Overview

The TripPlanner data model is split into two complementary groups:
1. **Master Travel Catalog**: Pre-curated Cambodia destinations (`pp`, `sr`, `kp`), travel style baselines (`budget`, `mid`, `lux`), inter-city transit routes, activities, and regional passes.
2. **User Trip Instances**: Personalized itineraries created by or generated for authenticated travelers (`ROLE_USER`), keyed to the Keycloak `sub` UUID for strict multi-tenant isolation.

---

## 2. Complete Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    %% Master Catalog (Templates & Pricing)
    DESTINATION_CITY ||--o{ CITY_TRANSFER : "origin / destination"
    DESTINATION_CITY ||--o{ ACTIVITY_TEMPLATE : "offers"
    DESTINATION_CITY ||--o{ PASS_RULE : "applies to"

    %% User Journey Entities
    TRAVEL_STYLE ||--o{ TRIP : "selected style"
    TRIP ||--o{ ITINERARY_DAY : "contains"
    DESTINATION_CITY ||--o{ ITINERARY_DAY : "location for day"
    ITINERARY_DAY ||--o{ TRIP_ACTIVITY : "schedules (morning, afternoon, evening)"
    ACTIVITY_TEMPLATE ||--o{ TRIP_ACTIVITY : "instantiated from"
    TRIP ||--o{ EXPENSE : "tracks (estimated vs actual)"
    TRIP ||--o{ FILE_METADATA : "attachments"

    TRAVEL_STYLE {
        string id PK "budget, mid, lux"
        string name "Budget, Comfort, Premium"
        decimal room_per_night
        decimal food_per_person_per_day
        decimal local_rides_per_day
        string description
    }

    DESTINATION_CITY {
        string id PK "pp, sr, kp"
        string name "Phnom Penh, Siem Reap, Kampot"
        string description
    }

    CITY_TRANSFER {
        uuid id PK
        string from_city_id FK
        string to_city_id FK
        decimal duration_hours "6.0, 3.5, 9.0"
        decimal cost_per_person "$12, $8, $20"
    }

    ACTIVITY_TEMPLATE {
        uuid id PK
        string city_id FK
        string title
        string time_slot "MORNING, AFTERNOON, EVENING"
        string cost_type "FIXED, FREE, ANGKOR_PASS"
        decimal cost
        string notes
    }

    PASS_RULE {
        string id PK "angkor_1_day, angkor_3_day"
        string city_id FK "sr"
        int min_days "1 or 3"
        decimal cost_per_person "$37 or $62"
    }

    TRIP {
        uuid id PK
        string user_id "Keycloak sub UUID"
        string title
        string travel_style_id FK
        date start_date
        date end_date
        int traveler_count
        decimal estimated_total_budget
        timestamp created_at
    }

    ITINERARY_DAY {
        uuid id PK
        uuid trip_id FK
        string city_id FK
        int day_number "1, 2, 3..."
        date day_date
        boolean is_transfer_day
    }

    TRIP_ACTIVITY {
        uuid id PK
        uuid itinerary_day_id FK
        uuid template_id FK "nullable"
        string title
        string time_slot "MORNING, AFTERNOON, EVENING"
        time start_time
        time end_time
        decimal cost
        string notes
        boolean is_completed
    }

    EXPENSE {
        uuid id PK
        uuid trip_id FK
        string category "ACCOMMODATION, FOOD, RIDES, TRANSFERS, PASS, ACTIVITY"
        string description
        decimal estimated_amount
        decimal actual_amount "nullable until spent"
        date expense_date
    }

    FILE_METADATA {
        uuid id PK
        uuid trip_id FK
        string user_id
        string original_file_name
        string stored_file_name "MinIO S3 key"
        string content_type
        bigint file_size
        string category "TICKET, RECEIPT, PHOTO"
    }
```

---

## 3. Detailed Documentation Reference

For the full specification including budget formulas, time-slot allocation rules, and entity field data types, see:
📁 **[`trip-api-service/DOMAIN_SPECIFICATION.md`](file:///D:/IdeaProjects/TripPlanner/trip-api-service/DOMAIN_SPECIFICATION.md)**
