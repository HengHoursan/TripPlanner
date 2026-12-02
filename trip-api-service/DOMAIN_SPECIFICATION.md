# TripPlanner Domain Entities & System Behavior Specification

This specification document outlines the business domain models, master catalog templates, entity relationships, budget calculation formulas, and smart scheduling rules for the **TripPlanner** platform.

---

## 🎯 1. System Purpose & Goal

**TripPlanner** is an **Intelligent Itinerary Generator & Algorithmic Budget Estimator** tailored for Cambodia travel (Phnom Penh, Siem Reap, Kampot).

Rather than requiring travelers to manually calculate hotel costs, tuk-tuk expenses, and inter-city van transfers, the system:
1. Accepts traveler preferences: **Destinations**, **Dates**, **Party Size**, and **Travel Style** (`budget`, `mid`, `lux`).
2. Computes an accurate, line-item financial budget projection.
3. Generates a balanced day-by-day itinerary scheduled across three distinct slots: **Morning**, **Afternoon**, and **Evening**.

---

## 🗺️ 2. Complete Entity Relationship Diagram (ERD)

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

## 🏛️ 3. Master Catalog Entities (`trip-api-service`)

These entities hold the curated travel data for Cambodia. They are publicly queryable by visitors and manageable by platform administrators (`ROLE_ADMIN`).

### 3.1 `TravelStyle`
Defines standard travel tiers and daily baseline expense rates:
* **`id`** (`VARCHAR(20)`, PK): `'budget'`, `'mid'`, `'lux'`
* **`name`** (`VARCHAR(50)`): Display title (`"Budget"`, `"Comfort"`, `"Premium"`)
* **`roomPerNight`** (`NUMERIC(10,2)`): Cost per night per room (`$14.00`, `$38.00`, `$95.00`)
* **`foodPerPersonPerDay`** (`NUMERIC(10,2)`): Daily food allowance (`$9.00`, `$20.00`, `$42.00`)
* **`localRidesPerDay`** (`NUMERIC(10,2)`): Daily local transport allowance (`$6.00`, `$12.00`, `$30.00`)
* **`description`** (`TEXT`): Overview (e.g., *"3-star hotel, local restaurants, private tuk-tuk"*)

### 3.2 `DestinationCity`
Supported destination hubs:
* **`id`** (`VARCHAR(10)`, PK): `'pp'`, `'sr'`, `'kp'`
* **`name`** (`VARCHAR(100)`): `"Phnom Penh"`, `"Siem Reap"`, `"Kampot"`
* **`description`** (`TEXT`): Overview summary of the destination

### 3.3 `CityTransfer`
Inter-city travel legs connecting city pairs (bidirectional):
* **`id`** (`UUID`, PK)
* **`fromCityId`** (`VARCHAR(10)`, FK): Origin city key
* **`toCityId`** (`VARCHAR(10)`, FK): Destination city key
* **`durationHours`** (`NUMERIC(4,1)`): Travel duration (e.g., `6.0` hours for PP ➔ SR)
* **`costPerPerson`** (`NUMERIC(10,2)`): Ticket price per person (e.g., `$12.00`)

### 3.4 `ActivityTemplate`
Curated catalog of activities available in each destination:
* **`id`** (`UUID`, PK)
* **`cityId`** (`VARCHAR(10)`, FK): Destination identifier
* **`title`** (`VARCHAR(255)`): e.g., `"Angkor Wat sunrise"`, `"Royal Palace and Silver Pagoda"`
* **`timeSlot`** (`ENUM`): `MORNING`, `AFTERNOON`, `EVENING`
* **`costType`** (`ENUM`): `FIXED` (numeric price), `FREE` ($0), `ANGKOR_PASS` (covered by pass)
* **`cost`** (`NUMERIC(10,2)`): Ticket cost per person
* **`notes`** (`TEXT`): Traveler notes (dress code, duration, timing)

### 3.5 `PassRule`
Rules for regional passes:
* **`id`** (`VARCHAR(50)`, PK): `'angkor_1_day'`, `'angkor_3_day'`
* **`cityId`** (`VARCHAR(10)`, FK): `'sr'`
* **`minDays`** (`INT`): Minimum days in city required to trigger this pass (`1` or `3`)
* **`costPerPerson`** (`NUMERIC(10,2)`): `$37.00` (1-day) or `$62.00` (3-day)

---

## 🎒 4. User Trip Entities (`trip-api-service`)

These entities represent customized, saved itineraries belonging to authenticated users (`ROLE_USER`). Every record is strictly tenant-isolated via Keycloak `user_id`.

### 4.1 `Trip`
The umbrella vacation journey:
* **`id`** (`UUID`, PK)
* **`userId`** (`VARCHAR(36)`, Indexed): Keycloak unique user identifier (`sub`)
* **`title`** (`VARCHAR(255)`): Custom trip title
* **`travelStyleId`** (`VARCHAR(20)`, FK): Selected travel style (`budget`, `mid`, `lux`)
* **`startDate`** / **`endDate`** (`DATE`): Trip date span
* **`travelerCount`** (`INT`): Number of travelers in the party (default: `1`)
* **`estimatedTotalBudget`** (`NUMERIC(12,2)`): System-calculated total projection
* **`createdAt`** (`TIMESTAMP WITH TIME ZONE`): Creation timestamp

### 4.2 `ItineraryDay`
A single calendar day within a trip:
* **`id`** (`UUID`, PK)
* **`tripId`** (`UUID`, FK): Parent trip reference (Cascades on delete)
* **`cityId`** (`VARCHAR(10)`, FK): Active city for the day
* **`dayNumber`** (`INT`): Sequential day sequence (`1, 2, 3...`)
* **`dayDate`** (`DATE`): Calendar date
* **`isTransferDay`** (`BOOLEAN`): True if traveling between cities

### 4.3 `TripActivity`
Scheduled events on a specific day:
* **`id`** (`UUID`, PK)
* **`itineraryDayId`** (`UUID`, FK): Parent day reference (Cascades on delete)
* **`templateId`** (`UUID`, FK, Nullable): Optional reference to catalog template
* **`title`** (`VARCHAR(255)`): Activity title
* **`timeSlot`** (`ENUM`): `MORNING`, `AFTERNOON`, `EVENING`
* **`cost`** (`NUMERIC(10,2)`): Final calculated cost
* **`notes`** (`TEXT`): User or template notes
* **`isCompleted`** (`BOOLEAN`): Checkbox state for active travelers

### 4.4 `Expense`
Financial ledger line-items:
* **`id`** (`UUID`, PK)
* **`tripId`** (`UUID`, FK): Parent trip reference (Cascades on delete)
* **`category`** (`VARCHAR(50)`): `ACCOMMODATION`, `FOOD`, `LOCAL_TRANSPORT`, `TRANSFERS`, `PASS`, `ACTIVITY`
* **`description`** (`VARCHAR(255)`): e.g., *"Hotel in Siem Reap (3 nights)"*
* **`estimatedAmount`** (`NUMERIC(10,2)`): System projected cost
* **`actualAmount`** (`NUMERIC(10,2)`, Nullable): Actual expenditure logged by user
* **`expenseDate`** (`DATE`): Date of expenditure

---

## 📦 5. File Storage Entity (`trip-file-service`)

### 5.1 `FileMetadata`
Tracks attachments stored in MinIO S3 object storage:
* **`id`** (`UUID`, PK)
* **`tripId`** (`UUID`, Indexed): Associated trip
* **`userId`** (`VARCHAR(36)`): Keycloak user identifier
* **`originalFileName`** (`VARCHAR(255)`): e.g., `"angkor-tickets.pdf"`
* **`storedFileName`** (`VARCHAR(255)`): Unique S3 object key
* **`contentType`** (`VARCHAR(100)`): MIME type (e.g., `application/pdf`, `image/jpeg`)
* **`fileSize`** (`BIGINT`): File size in bytes
* **`category`** (`VARCHAR(50)`): `TICKET`, `RECEIPT`, `PHOTO`
* **`uploadedAt`** (`TIMESTAMP WITH TIME ZONE`): Upload timestamp

---

## 🧮 6. Budget Calculation Formulas

$$\text{Total Budget} = \text{Rooms} + \text{Food} + \text{Local Rides} + \text{Transfers} + \text{Passes} + \text{Activities}$$

1. **Accommodation**:
   $$\text{Nights} \times \text{TravelStyle.roomPerNight}$$
   *(Assumes 1 room per 2 travelers; scales if odd party size).*
2. **Food**:
   $$\text{Days} \times \text{Travelers} \times \text{TravelStyle.foodPerPersonPerDay}$$
3. **Local Rides**:
   $$\text{Days} \times \text{Travelers} \times \text{TravelStyle.localRidesPerDay}$$
4. **Inter-City Transfers**:
   $$\sum \text{CityTransfer.costPerPerson} \times \text{Travelers}$$
5. **Angkor Pass**:
   * If $\text{Days in SR} \ge 3$ ➔ $\$62.00 \times \text{Travelers}$
   * If $\text{Days in SR} < 3$ ➔ $\$37.00 \times \text{Travelers}$
6. **Activities**:
   $$\sum \text{Activity.cost} \times \text{Travelers} \quad (\text{activities with } \text{costType} = \text{ANGKOR\_PASS} \text{ count as } \$0)$$

---

## ⏱️ 7. Smart Scheduling Algorithm Rules

1. **Slot Capacity**: Maximum **1 activity per slot** (`MORNING`, `AFTERNOON`, `EVENING`) per day to avoid burnout.
2. **Transfer-Day Blocking**:
   * If inter-city travel $\ge 5$ hours (e.g. PP ➔ SR, SR ➔ KP), block both **Morning** and **Afternoon** for transit.
   * Only schedule a relaxing **Evening** activity (e.g. sunset boat or night market).
3. **Pass Association**:
   * Activities with `costType: ANGKOR_PASS` require the Angkor Pass line item in expenses and do not double-bill ticket prices.
