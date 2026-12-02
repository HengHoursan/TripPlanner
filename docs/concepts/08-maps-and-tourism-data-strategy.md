# Concept 08: Google Maps Integration & Real Tourism Data Strategy

A comprehensive guide and blueprint for integrating **Google Maps Platform** and managing **Real Cambodia Tourism Data** within the TripPlanner microservices ecosystem.

---

## 🗺️ Part 1: Google Maps Architecture & Integration

Visual mapping transforms an itinerary from a plain text list into an intuitive, interactive journey.

```mermaid
flowchart LR
    subgraph Frontend (React / Mobile)
        UI1["📍 Day-by-Day Interactive Map<br/><i>(Color-coded pins: Morning, Afternoon, Evening)</i>"]
        UI2["🚕 Ride Duration & Distance<br/><i>(Tuk-tuk transit time between stops)</i>"]
        UI3["🛣️ Inter-City Transfer Routes<br/><i>(Highway route polylines e.g. PP ➔ SR)</i>"]
        UI4["📱 'Open in Google Maps'<br/><i>(Deep-link to native turn-by-turn GPS)</i>"]
    end

    subgraph TripPlanner Backend (trip-api-service)
        API["PostgreSQL Master Catalog<br/><i>Stores lat, lng, place_id</i>"]
    end

    subgraph Google Maps Platform
        G1["Maps JavaScript SDK / Mobile SDK"]
        G2["Places API (Place Details & Autocomplete)"]
        G3["Directions & Distance Matrix API"]
    end

    API -->|Sends lat/lng in JSON| UI1
    UI1 --> G1
    UI2 --> G3
    UI3 --> G1
    UI4 -->|Universal URL Scheme| NativeApp["Google Maps App"]
```

---

### 1.1 The 3 Google Maps APIs Used

| Google API | Purpose in TripPlanner | Example Usage |
| :--- | :--- | :--- |
| **Maps JavaScript SDK** | Renders the visual canvas and markers | Displays an interactive map of Siem Reap showing the 3 activities scheduled for Day 2. |
| **Places API (Autocomplete & Details)** | Location search & metadata enrichment | When a user searches for a custom boutique hotel or café, Google autocompletes the name and provides photos, ratings, and open hours. |
| **Directions & Distance Matrix** | Transit duration & routing polylines | Computes: *"18 mins by tuk-tuk (6.4 km) from hotel to Angkor Wat"*. |

---

### 1.2 💰 Cost-Optimization Secret: Coordinate Caching

Google Maps API charges per request after the monthly free tier ($200 credit). Calling Google's search API every time a traveler views an itinerary is unnecessary and expensive.

#### The Blueprint Pattern:
1. **Store coordinates in PostgreSQL once**: Save `latitude`, `longitude`, and `google_place_id` in `activity_templates` and `destination_cities`.
2. **Backend delivers coordinates in API responses**: When returning `TripResponse` or `ActivityResponse`, include `lat` and `lng`.
3. **Frontend renders using free static markers**: The client places markers directly on the map using existing coordinates—**costing $0 in search API fees!**

---

### 1.3 Pre-Mapped GPS Coordinates (Cambodia Hubs & Landmarks)

These coordinates can be directly seeded into the database:

#### Destination Hubs:
* **Phnom Penh (`pp`)**: `lat: 11.5564, lng: 104.9282` (Zoom: 13)
* **Siem Reap (`sr`)**: `lat: 13.3671, lng: 103.8448` (Zoom: 13)
* **Kampot (`kp`)**: `lat: 10.6104, lng: 104.1815` (Zoom: 14)

#### Key Attractions:
* **Royal Palace & Silver Pagoda**: `lat: 11.5638, lng: 104.9317`
* **National Museum of Cambodia**: `lat: 11.5658, lng: 104.9292`
* **Tuol Sleng Genocide Museum**: `lat: 11.5492, lng: 104.9176`
* **Sisowath Quay (Riverside Cruise)**: `lat: 11.5714, lng: 104.9301`
* **Angkor Wat**: `lat: 13.4125, lng: 103.8670`
* **Bayon Temple (Angkor Thom)**: `lat: 13.4414, lng: 103.8587`
* **Ta Prohm (Jungle Temple)**: `lat: 13.4348, lng: 103.8893`
* **Banteay Srei**: `lat: 13.5989, lng: 103.9630`
* **Bokor Hill Station**: `lat: 10.6272, lng: 104.0253`
* **Kampot Pepper Farm (La Plantation)**: `lat: 10.7077, lng: 104.3734`

---

### 1.4 Native Turn-by-Turn Deep Linking

To give travelers seamless on-the-ground navigation on their phone, the backend/frontend generates universal Google Maps navigation URLs:

```text
https://www.google.com/maps/dir/?api=1&origin=CURRENT_LOCATION&destination=13.4125,103.8670&travelmode=driving
```
When tapped on iOS or Android, this automatically launches the native Google Maps app with turn-by-turn directions.

---

## 🇰🇭 Part 2: Real Cambodia Tourism Data Strategy

Managing real-world travel data requires a structured pipeline separating permanent landmarks from seasonal rates.

```mermaid
flowchart TD
    subgraph Data Velocity Layers
        L1["Layer 1: Permanent Data<br/><i>Temples, landmarks, GPS coordinates, historical notes</i><br/><b>Frequency: Yearly / Never</b>"]
        L2["Layer 2: Seasonal Data<br/><i>Travel style daily rates, Angkor Pass prices, hotel multipliers</i><br/><b>Frequency: Every 3–6 months</b>"]
        L3["Layer 3: Live Real-Time Data<br/><i>Weather alerts, live van departures, USD/KHR exchange rates</i><br/><b>Frequency: Hourly / Real-time</b>"]
    end

    L1 --> Seed["Liquibase Seed Migrations"]
    L2 --> Admin["Admin CMS REST API"]
    L3 --> ExtAPI["External Partner APIs"]

    Seed --> DB[("PostgreSQL Master Catalog")]
    Admin --> DB
    ExtAPI --> Cache["Spring Boot In-Memory Cache"]
```

---

### 2.1 The 4 Data Management Channels

#### 1. Curated Seed Baseline (Initial Launch)
* Store high-quality, pre-researched Cambodia travel records into PostgreSQL using Liquibase changesets.
* Guarantees that the itinerary generation algorithm always has structured, complete data (`timeSlot`, `costType`, `durationHours`).

#### 2. Admin Back-Office Management (Operational Flexibility)
* Dedicated endpoints protected by Keycloak `@PreAuthorize("hasRole('ADMIN')")`:
  * `PUT /api/v1/admin/catalog/activities/{id}`: Update entrance fees, seasonal open hours, dress code warnings.
  * `POST /api/v1/admin/catalog/activities`: Add newly discovered cafes, boutique stays, or tours.
  * `PUT /api/v1/admin/catalog/travel-styles`: Adjust hotel & dining averages for inflation.
* **Benefit**: Zero code changes or container restarts when prices change.

#### 3. External API Integrations (Live Enhancements)
* **Transport Booking**: Partner with **BookMeBus API** or **12Go Asia** (Cambodia's primary bus/van aggregators) to provide direct van booking links for routes like `pp-sr` and `pp-kp`.
* **Currency Conversion**: Pull live exchange rates from the **National Bank of Cambodia (NBC)** API to show Dual Currency: `$10 USD ≈ 41,000 KHR`.
* **Weather & Monsoon Forecasts**: Connect **OpenWeatherMap API** to advise travelers: *"Rainy season afternoon shower expected: schedule outdoor temple visits in the morning"*.

#### 4. Community Crowdsourcing (Price Verification)
* Travelers can tap a feedback prompt after completing a trip:
  * *"Was the private tuk-tuk in Siem Reap still $12/day? [Yes / No, it was $...]"*
* When verified by multiple travelers, the admin receives a notification to update the baseline.

---

### 2.2 Cambodia Travel Nuances to Account For

1. **Dual Currency Economy**:
   * Cambodia uses both USD and Cambodian Riel (`KHR`).
   * **Rule**: Store all master rates in **USD**. Use a frontend utility to calculate and display the Riel equivalent:
     $$\text{Amount in KHR} = \text{Amount in USD} \times 4,100$$
2. **Seasonality Impact on Budgets**:
   * **High Season (Nov – Feb)**: Dry, cool weather. Hotel rates peak (+20% to +35%).
   * **Hot Season (Mar – May)**: Temperatures exceed 38°C. Schedule midday rest; focus on early mornings.
   * **Green / Monsoon Season (Jun – Oct)**: Afternoon showers. Beautiful lush countryside, fewer temple crowds, discounted hotel rooms (-25%).
3. **Local Rides (Tuk-Tuk Revolution)**:
   * Travelers no longer need to aggressively haggle on the street. Ride-hailing apps (**PassApp** and **Grab**) provide metered, fixed-price rickshaw and tuk-tuk rides across Phnom Penh, Siem Reap, and Kampot ($1.50 to $3.00 per inner-city ride).

---

## 🗄️ Part 3: Schema Enhancements for Maps & Real Data

To support Google Maps and live metadata, the following columns are added to the catalog and activity tables:

```sql
-- Enhancements for destination_cities
ALTER TABLE destination_cities 
  ADD COLUMN latitude NUMERIC(10, 7),
  ADD COLUMN longitude NUMERIC(10, 7),
  ADD COLUMN default_zoom_level INT DEFAULT 13;

-- Enhancements for activity_templates & trip_activities
ALTER TABLE activity_templates
  ADD COLUMN latitude NUMERIC(10, 7),
  ADD COLUMN longitude NUMERIC(10, 7),
  ADD COLUMN google_place_id VARCHAR(100),
  ADD COLUMN formatted_address VARCHAR(255),
  ADD COLUMN estimated_duration_minutes INT DEFAULT 120;
```
