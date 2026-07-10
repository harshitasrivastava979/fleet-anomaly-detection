# Fleet Anomaly Detection

A Spring Boot batch service that aggregates vehicle telematics (CAN bus) data and detects anomalies using z-score analysis.

## Tech Stack
- Java 17, Spring Boot 3.5
- PostgreSQL
- JdbcTemplate
- Lombok

## What It Does
- Reads daily vehicle data from `canfms_maintenance_data`
- Computes per-vehicle metrics: PFC (power fuel consumption), fuel/km, engine hours, distance
- Calculates fleet-wide statistics (mean, std) for z-score thresholds
- Detects 9 types of anomalies and writes results to `anomaly_summary` table

## Anomaly Types Detected
| Type | Description |
|---|---|
| `eh_ghost` | Engine hours > 24h in a single day |
| `zero_eh_fuel` | Fuel consumed but engine hours = 0 |
| `zero_dist_running` | Engine ran but distance = 0 |
| `implausible_speed` | Distance/EH exceeds 120 km/h |
| `pfc_low` | PFC is z sigma below fleet mean |
| `high_eh` | Engine hours is z sigma above fleet mean |
| `fuel_per_km_high` | Fuel/km is z sigma above fleet mean |
| `fuel_per_km_low` | Fuel/km is z sigma below fleet mean |
| `high_fuel_total` | Total fuel is z sigma above mean or > 500L |

## Setup

1. Clone the repo
2. Create a PostgreSQL database and set up the required tables (see below)
3. Update `src/main/resources/application.properties`:
```properties
spring.datasource.jdbc-url=jdbc:postgresql://localhost:5432/<your_db_name>
spring.datasource.username=<your_username>
spring.datasource.password=<your_password>
target.date=2026-06-13
```
4. Run with `mvn spring-boot:run`

## Required Tables

**Source table:** `canfms_maintenance_data`
```sql
CREATE TABLE canfms_maintenance_data (
    techvhno       INT,
    calendarday    DATE,
    new_enginehours     DOUBLE PRECISION,
    new_fuelused        DOUBLE PRECISION,
    new_distancecovered DOUBLE PRECISION,
    timedurationsecs    DOUBLE PRECISION
);
```

**Output table:** `anomaly_summary`
```sql
CREATE TABLE anomaly_summary (
    detection_date  DATE,
    vehicle         INT,
    engine_hours    DOUBLE PRECISION,
    fuel_used_ml    DOUBLE PRECISION,
    distance_m      DOUBLE PRECISION,
    duration_hrs    DOUBLE PRECISION,
    pfc             DOUBLE PRECISION,
    fuel_per_km     DOUBLE PRECISION,
    dist_per_eh     DOUBLE PRECISION,
    segments        INT,
    anomaly_type    VARCHAR(50),
    anomaly_reason  TEXT,
    pfc_z           DOUBLE PRECISION,
    eh_z            DOUBLE PRECISION,
    fuel_per_km_z   DOUBLE PRECISION,
    fuel_total_z    DOUBLE PRECISION,
    CONSTRAINT anomaly_summary_pkey PRIMARY KEY (detection_date, vehicle, anomaly_type)
);
```
