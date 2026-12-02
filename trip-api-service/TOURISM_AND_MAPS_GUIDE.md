# Google Maps Integration & Cambodia Tourism Data Guide

This guide details how **Google Maps Platform** is integrated into `trip-api-service` and how real-world **Cambodia Tourism Data** is ingested, managed, and served.

---

## 🗺️ 1. Google Maps Integration Architecture

### The 3 Core APIs:
1. **Maps JavaScript SDK**: Renders the map canvas on the web/mobile frontend with custom pins for Morning, Afternoon, and Evening activities.
2. **Places API (Autocomplete & Details)**: Allows travelers to search and add custom spots (cafés, hotels) with photos and ratings.
3. **Directions & Distance Matrix API**: Computes transit drive times (e.g., *"18 mins by tuk-tuk from hotel to Angkor Wat"*).

### Cost-Optimization Secret (Save on Google API Fees):
* Do **NOT** call Google Search APIs dynamically every time an itinerary is loaded.
* **Store `latitude`, `longitude`, and `google_place_id` in PostgreSQL.**
* The backend delivers coordinates in the JSON response; the frontend places markers on the map using free static rendering.

---

## 📍 2. Pre-Mapped GPS Coordinates (Cambodia)

### Hub Cities:
* **Phnom Penh (`pp`)**: `11.5564, 104.9282`
* **Siem Reap (`sr`)**: `13.3671, 103.8448`
* **Kampot (`kp`)**: `10.6104, 104.1815`

### Attractions & Landmarks:
* **Royal Palace & Silver Pagoda**: `11.5638, 104.9317`
* **National Museum of Cambodia**: `11.5658, 104.9292`
* **Tuol Sleng Genocide Museum**: `11.5492, 104.9176`
* **Sisowath Quay (Riverside Cruise)**: `11.5714, 104.9301`
* **Angkor Wat**: `13.4125, 103.8670`
* **Bayon Temple (Angkor Thom)**: `13.4414, 103.8587`
* **Ta Prohm (Jungle Temple)**: `13.4348, 103.8893`
* **Banteay Srei**: `13.5989, 103.9630`
* **Bokor Hill Station**: `10.6272, 104.0253`
* **Kampot Pepper Farm (La Plantation)**: `10.7077, 104.3734`

### Mobile Turn-by-Turn Deep Linking:
Generate this URL to open turn-by-turn navigation directly in the native Google Maps app:
```text
https://www.google.com/maps/dir/?api=1&origin=CURRENT_LOCATION&destination={lat},{lng}&travelmode=driving
```

---

## 🇰🇭 3. Real Cambodia Tourism Data Pipeline

### The 3 Data Velocity Layers:
1. **Layer 1: Permanent Baseline**: Temples, monuments, GPS coordinates, historical notes (Seeded via Liquibase).
2. **Layer 2: Seasonal Pricing**: Hotel room averages, Angkor Pass updates, seasonal multipliers (Managed via Admin REST APIs).
3. **Layer 3: Live Real-Time**: Weather alerts, USD/KHR exchange rates, van booking departures (Cached via external APIs).

### Local Nuances:
* **Dual Currency**: Base all rates in **USD ($)**. Display local Riel equivalent on frontend: `$1 USD ≈ 4,100 KHR`.
* **Seasonality**:
  * *High Season (Nov–Feb)*: Dry and cool (+20% hotel rates).
  * *Hot Season (Mar–May)*: Peak heat (>38°C); prioritize early morning activities.
  * *Green Season (Jun–Oct)*: Afternoon showers, green landscapes, discounted hotels (-25%).
* **Local Rides**: PassApp and Grab have modernized tuk-tuk transport across Phnom Penh and Siem Reap ($1.50 – $3.00 per ride).

---

## 🗄️ 4. Database Schema Support

```sql
-- Spatial coordinates on cities
ALTER TABLE destination_cities 
  ADD COLUMN latitude NUMERIC(10, 7),
  ADD COLUMN longitude NUMERIC(10, 7),
  ADD COLUMN default_zoom_level INT DEFAULT 13;

-- Spatial coordinates on activities
ALTER TABLE activity_templates
  ADD COLUMN latitude NUMERIC(10, 7),
  ADD COLUMN longitude NUMERIC(10, 7),
  ADD COLUMN google_place_id VARCHAR(100),
  ADD COLUMN formatted_address VARCHAR(255),
  ADD COLUMN estimated_duration_minutes INT DEFAULT 120;
```
