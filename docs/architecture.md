# 🏗 Architecture Documentation — Geofencing PoC

---

## Table of Contents

1. [High-Level Architecture](#1-high-level-architecture)
2. [OOP Principles](#2-oop-principles)
3. [SOLID Principles](#3-solid-principles)
4. [Design Patterns](#4-design-patterns)
5. [Database Design](#5-database-design)
6. [Geofence Detection Algorithm](#6-geofence-detection-algorithm)
7. [Clean Architecture Layers](#7-clean-architecture-layers)

---

## 1. High-Level Architecture

### System Architecture Diagram

```mermaid
graph TB
    subgraph "Client Layer"
        Browser["🌐 Web Browser"]
    end

    subgraph "Frontend Container (port 3000)"
        Nginx["nginx"]
        ReactApp["React + TypeScript SPA"]
        Leaflet["Leaflet + OpenStreetMap"]
        Simulator["Location Simulator"]
        Timeline["Event Timeline"]
    end

    subgraph "Backend Container (port 8080)"
        Controller["GeofenceController\n(JAX-RS)"]
        Services["Service Layer\n(Business Logic)"]
        Strategy["Distance Strategy\n(Strategy Pattern)"]
        Factory["Event Factory\n(Factory Pattern)"]
        Observer["Event Publisher\n(Observer Pattern)"]
        Repos["Repository Layer\n(Data Access)"]
        Flyway["Flyway\n(Migrations)"]
    end

    subgraph "Database Container (port 5432)"
        PG["PostgreSQL 17"]
        PostGIS["PostGIS 3.5"]
    end

    Browser --> Nginx
    Nginx --> ReactApp
    ReactApp --> Leaflet
    ReactApp --> Simulator
    ReactApp --> Timeline
    ReactApp -- "REST API\n(HTTP/JSON)" --> Controller
    Controller --> Services
    Services --> Strategy
    Services --> Factory
    Services --> Observer
    Services --> Repos
    Repos -- "JDBC" --> PG
    Flyway -- "SQL Migrations" --> PG
    PG --> PostGIS
```

### Component Responsibilities

| Component                | Responsibility                                                    |
|--------------------------|-------------------------------------------------------------------|
| **React Frontend**       | User interface, map visualization, location simulation            |
| **Leaflet + OSM**        | Interactive map rendering, geofence circle overlays               |
| **Location Simulator**   | Simulates device movement along routes for testing                |
| **Event Timeline**       | Displays chronological list of ENTER/EXIT events                  |
| **GeofenceController**   | HTTP request handling, input validation, response formatting      |
| **GeofenceService**      | CRUD operations for geofence management                           |
| **LocationService**      | Location checking, state transition detection, event generation   |
| **EventService**         | Event retrieval and filtering                                     |
| **DistanceStrategy**     | Pluggable distance calculation (PostGIS or Haversine)             |
| **EventFactory**         | Consistent creation of GeofenceEvent objects                      |
| **EventPublisher**       | Notification of registered observers on geofence events           |
| **Repositories**         | Data persistence and retrieval via Hibernate + Panache            |
| **Flyway**               | Versioned database schema migrations                              |
| **PostgreSQL + PostGIS** | Persistent storage with spatial query capabilities                |

### Data Flow

1. **User interacts** with the React frontend (clicks map, fills forms, runs simulation)
2. **Frontend sends** HTTP requests to the Quarkus REST API
3. **Controller** validates input, delegates to the appropriate service
4. **Service layer** executes business logic (distance calculation, state detection)
5. **Repository layer** persists/retrieves data via Hibernate with PostGIS
6. **Response flows back** through controller → frontend → map/UI update

---

## 2. OOP Principles

### 2.1 Encapsulation

**Definition:** Bundling data and the methods that operate on that data within a single unit (class), restricting direct access to internal state.

**Applied in:** `Geofence`, `UserLocation`, `GeofenceEvent` entities

```java
@Entity
@Table(name = "geofences")
public class Geofence {
    // Private state — not directly accessible
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "center_latitude", nullable = false)
    private Double centerLatitude;

    @Column(name = "center_longitude", nullable = false)
    private Double centerLongitude;

    @Column(name = "radius", nullable = false)
    private Double radius;

    // Controlled access via getters/setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
```

**Why it matters:** Entity fields are kept private with controlled access through getters/setters. The PostGIS `center_point` geography column is populated via native SQL in the repository layer (not via JPA lifecycle callbacks), keeping spatial concerns out of the entity itself.

---

### 2.2 Abstraction

**Definition:** Hiding complex implementation details and exposing only the essential features through interfaces.

**Applied in:** `GeofenceService`, `LocationService`, `EventService` interfaces

```java
public interface LocationService {
    /**
     * Checks a user's location against all geofences.
     * Consumers don't need to know about distance strategies,
     * state transition logic, or event publishing.
     */
    LocationCheckResponse checkLocation(LocationCheckRequest request);
}
```

**Why it matters:** The controller calls `locationService.checkLocation(request)` without knowledge of how distance is calculated, how state transitions are detected, or how events are published. The complex algorithm is abstracted behind a simple interface.

---

### 2.3 Inheritance

**Definition:** Creating new classes that inherit properties and behavior from existing classes, establishing an "is-a" relationship.

**Applied in:** Exception hierarchy, repository classes

```java
// Base runtime exception
public class GeofenceNotFoundException extends RuntimeException {
    private final Long geofenceId;

    public GeofenceNotFoundException(Long id) {
        super("Geofence not found with id: " + id);
        this.geofenceId = id;
    }

    public Long getGeofenceId() { return geofenceId; }
}

// Another domain exception inheriting from RuntimeException
public class InvalidCoordinatesException extends RuntimeException {
    private final Double latitude;
    private final Double longitude;

    public InvalidCoordinatesException(Double latitude, Double longitude) {
        super(String.format(
            "Invalid coordinates: latitude=%s, longitude=%s", latitude, longitude));
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
```

**Why it matters:** Domain-specific exceptions inherit common behavior from `RuntimeException` while adding contextual data. The `GlobalExceptionHandler` can handle them polymorphically.

---

### 2.4 Polymorphism

**Definition:** The ability of different classes to be treated through the same interface, with each providing its own implementation.

**Applied in:** `DistanceCalculationStrategy` implementations

```java
// Interface
public interface DistanceCalculationStrategy {
    Double calculateDistance(Double lat1, Double lng1, Double lat2, Double lng2);
}

// PostGIS implementation — uses database spatial functions
@ApplicationScoped
public class PostGISDistanceStrategy implements DistanceCalculationStrategy {
    @Override
    public Double calculateDistance(Double lat1, Double lng1, Double lat2, Double lng2) {
        // Uses ST_Distance with geography cast for meter-accurate results
        return entityManager.createNativeQuery(
            "SELECT ST_Distance(ST_MakePoint(:lng1,:lat1)::geography, " +
            "ST_MakePoint(:lng2,:lat2)::geography)")
            .setParameter("lng1", lng1)
            // ... returns distance in meters
    }
}

// Haversine implementation — pure Java math
public class HaversineDistanceStrategy implements DistanceCalculationStrategy {
    private static final double EARTH_RADIUS_METERS = 6_371_000;

    @Override
    public Double calculateDistance(Double lat1, Double lng1, Double lat2, Double lng2) {
        // Haversine formula for great-circle distance
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLng/2) * Math.sin(dLng/2);
        return EARTH_RADIUS_METERS * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }
}
```

**Why it matters:** `LocationServiceImpl` works with the `DistanceCalculationStrategy` interface. The concrete implementation (PostGIS or Haversine) can be swapped at injection time without changing a single line in the service.

---

## 3. SOLID Principles

### 3.1 Single Responsibility Principle (SRP)

> *A class should have only one reason to change.*

| Class                     | Single Responsibility                                  |
|---------------------------|--------------------------------------------------------|
| `GeofenceController`      | HTTP request/response handling only                    |
| `GeofenceServiceImpl`     | Geofence CRUD business logic only                      |
| `LocationServiceImpl`     | Location checking and state transition detection only  |
| `EventServiceImpl`        | Event query and filtering only                         |
| `GeofenceMapper`          | Entity ↔ DTO transformation only                      |
| `GeofenceEventFactory`    | Event object creation only                             |
| `GeofenceEventPublisher`  | Event notification dispatch only                       |
| `GlobalExceptionHandler`  | Exception → HTTP error response mapping only           |

**Architectural benefit:** When the event creation logic needs to change, only `GeofenceEventFactory` is modified. When the API response format changes, only `GeofenceMapper` is modified. Changes are isolated and low-risk.

---

### 3.2 Open/Closed Principle (OCP)

> *Software entities should be open for extension, but closed for modification.*

**Concrete example:** Adding a new distance calculation algorithm.

```
Current strategies:
  ✅ PostGISDistanceStrategy  — uses database spatial functions
  ✅ HaversineDistanceStrategy — pure Java implementation

To add Vincenty's formula (higher accuracy on ellipsoid):
  ✅ Create VincentyDistanceStrategy implements DistanceCalculationStrategy
  ❌ No modification to LocationServiceImpl
  ❌ No modification to existing strategies
```

**Architectural benefit:** The system can be extended with new behaviors (distance algorithms, event observers, etc.) without modifying existing, tested code.

---

### 3.3 Liskov Substitution Principle (LSP)

> *Objects of a superclass should be replaceable with objects of its subclasses without affecting correctness.*

**Concrete example:** All `DistanceCalculationStrategy` implementations are interchangeable.

```java
// LocationServiceImpl works correctly with ANY strategy implementation
@Inject
DistanceCalculationStrategy distanceStrategy;

// This method works identically whether distanceStrategy is:
// - PostGISDistanceStrategy (database-backed)
// - HaversineDistanceStrategy (pure math)
// - Any future implementation
Double distance = distanceStrategy.calculateDistance(
    userLat, userLng, geofence.getLatitude(), geofence.getLongitude());
```

Both implementations:
- Accept the same parameters (two coordinate pairs)
- Return the same type (distance in meters as `Double`)
- Satisfy the same contract (non-negative distance value)

**Architectural benefit:** Runtime strategy selection is safe and predictable.

---

### 3.4 Interface Segregation Principle (ISP)

> *Clients should not be forced to depend on interfaces they do not use.*

**Concrete example:** Three focused service interfaces instead of one monolithic interface.

```java
// ❌ Bad: Monolithic interface forces all consumers to depend on everything
public interface GeofenceSystemService {
    Geofence createGeofence(GeofenceRequest request);
    List<Geofence> getAllGeofences();
    void deleteGeofence(Long id);
    LocationCheckResponse checkLocation(LocationCheckRequest request);
    List<GeofenceEvent> getAllEvents(Integer limit);
    List<GeofenceEvent> getEventsByGeofenceId(Long id);
}

// ✅ Good: Segregated interfaces — each consumer depends only on what it needs
public interface GeofenceService {
    Geofence createGeofence(GeofenceRequest request);
    List<Geofence> getAllGeofences();
    Geofence getGeofenceById(Long id);
    void deleteGeofence(Long id);
}

public interface LocationService {
    LocationCheckResponse checkLocation(LocationCheckRequest request);
}

public interface EventService {
    List<GeofenceEvent> getAllEvents(Integer limit, String userIdentifier);
    List<GeofenceEvent> getEventsByGeofenceId(Long id);
}
```

**Architectural benefit:** Components that only need event querying don't carry a dependency on geofence CRUD or location checking. Changes to one interface don't affect unrelated consumers.

---

### 3.5 Dependency Inversion Principle (DIP)

> *High-level modules should not depend on low-level modules. Both should depend on abstractions.*

**Concrete example:** Controller → Service interface → Implementation → Repository

```java
@Path("/api/geofences")
public class GeofenceController {
    // Controller depends on ABSTRACTIONS (interfaces), not concrete classes
    @Inject GeofenceService geofenceService;     // Interface, not GeofenceServiceImpl
    @Inject LocationService locationService;     // Interface, not LocationServiceImpl
    @Inject EventService eventService;           // Interface, not EventServiceImpl
}

@ApplicationScoped
public class LocationServiceImpl implements LocationService {
    // Service depends on ABSTRACTIONS
    @Inject DistanceCalculationStrategy distanceStrategy;  // Interface
    @Inject GeofenceEventObserver observer;                // Interface (via publisher)
}
```

```mermaid
graph TB
    subgraph "High-Level (Business Rules)"
        Controller["GeofenceController"]
        ServiceIntf["GeofenceService\n<<interface>>"]
        LocationIntf["LocationService\n<<interface>>"]
        StrategyIntf["DistanceCalculationStrategy\n<<interface>>"]
    end

    subgraph "Low-Level (Implementation Details)"
        ServiceImpl["GeofenceServiceImpl"]
        LocationImpl["LocationServiceImpl"]
        PostGIS["PostGISDistanceStrategy"]
        Haversine["HaversineDistanceStrategy"]
        Repository["GeofenceRepository"]
    end

    Controller --> ServiceIntf
    Controller --> LocationIntf
    ServiceImpl -.->|implements| ServiceIntf
    LocationImpl -.->|implements| LocationIntf
    LocationImpl --> StrategyIntf
    PostGIS -.->|implements| StrategyIntf
    Haversine -.->|implements| StrategyIntf
    ServiceImpl --> Repository
```

**Architectural benefit:** The application can be tested with mock implementations, strategies can be swapped via CDI configuration, and the architecture remains flexible and decoupled.

---

## 4. Design Patterns

### 4.1 Strategy Pattern — Distance Calculation

**Problem:** The system needs to calculate distances between geographic coordinates, but different algorithms offer different trade-offs (accuracy vs. performance vs. database dependency).

**Implementation:**

```mermaid
classDiagram
    class DistanceCalculationStrategy {
        <<interface>>
        +calculateDistance(lat1, lng1, lat2, lng2) Double
    }

    class PostGISDistanceStrategy {
        -entityManager : EntityManager
        +calculateDistance(lat1, lng1, lat2, lng2) Double
    }

    class HaversineDistanceStrategy {
        -EARTH_RADIUS_METERS : double
        +calculateDistance(lat1, lng1, lat2, lng2) Double
        -haversine(angle) double
    }

    class LocationServiceImpl {
        -distanceStrategy : DistanceCalculationStrategy
        +checkLocation(request) LocationCheckResponse
    }

    DistanceCalculationStrategy <|.. PostGISDistanceStrategy : implements
    DistanceCalculationStrategy <|.. HaversineDistanceStrategy : implements
    LocationServiceImpl --> DistanceCalculationStrategy : uses
```

**Why chosen:** Geographic distance calculation is a well-defined algorithm with multiple valid approaches. The Strategy pattern allows the team to:
- Start with Haversine (simple, no DB dependency) for unit tests
- Use PostGIS ST_Distance in production (leverages database spatial engine)
- Add Vincenty's formula later for higher accuracy on ellipsoidal models

**Extensibility:** Adding a new strategy requires only creating a new class that implements `DistanceCalculationStrategy` — zero changes to existing code.

---

### 4.2 Factory Pattern — Event Creation

**Problem:** `GeofenceEvent` objects require consistent initialization with timestamps, correct event types, associated geofence references, and coordinate data. Scattering this logic across services leads to duplication and inconsistency.

**Implementation:**

```mermaid
classDiagram
    class GeofenceEventFactory {
        +createEnterEvent(geofence, userIdentifier, lat, lng, distance) GeofenceEvent
        +createExitEvent(geofence, userIdentifier, lat, lng, distance) GeofenceEvent
        -createEvent(geofence, userIdentifier, eventType, lat, lng, distance) GeofenceEvent
    }

    class GeofenceEvent {
        -id : Long
        -geofence : Geofence
        -userIdentifier : String
        -eventType : EventType
        -latitude : Double
        -longitude : Double
        -distanceFromCenter : Double
        -timestamp : LocalDateTime
    }

    class EventType {
        <<enum>>
        ENTER
        EXIT
    }

    GeofenceEventFactory ..> GeofenceEvent : creates
    GeofenceEventFactory ..> EventType : uses
    GeofenceEvent --> EventType
```

**Why chosen:** Event creation involves multiple fields that must be set consistently. The Factory pattern:
- Centralizes creation logic in one place
- Ensures timestamps are always set correctly
- Provides semantic methods (`createEnterEvent`, `createExitEvent`) instead of raw constructors
- Makes it easy to add new event types in the future

---

### 4.3 Builder Pattern — DTO Construction

**Problem:** Response DTOs like `LocationCheckResponse` have many fields, some optional. Telescoping constructors become unreadable; setters allow partially constructed objects.

**Implementation:**

```mermaid
classDiagram
    class LocationCheckResponse {
        -userIdentifier : String
        -latitude : Double
        -longitude : Double
        -timestamp : LocalDateTime
        -results : List~LocationCheckResult~
        -triggeredEvents : List~GeofenceEventResponse~
        +builder()$ Builder
    }

    class Builder {
        -userIdentifier : String
        -latitude : Double
        -longitude : Double
        -timestamp : LocalDateTime
        -results : List~LocationCheckResult~
        -triggeredEvents : List~GeofenceEventResponse~
        +userIdentifier(String) Builder
        +latitude(Double) Builder
        +longitude(Double) Builder
        +timestamp(LocalDateTime) Builder
        +results(List) Builder
        +triggeredEvents(List) Builder
        +build() LocationCheckResponse
    }

    LocationCheckResponse +-- Builder
    LocationCheckResponse <.. Builder : creates
```

```java
// Clean, readable construction
LocationCheckResponse response = LocationCheckResponse.builder()
    .userIdentifier(request.getUserIdentifier())
    .latitude(request.getLatitude())
    .longitude(request.getLongitude())
    .timestamp(LocalDateTime.now())
    .results(checkResults)
    .triggeredEvents(eventResponses)
    .build();
```

**Why chosen:** The Builder pattern produces immutable, fully-initialized DTOs with a fluent API. It's especially valuable for response objects that aggregate data from multiple sources.

---

### 4.4 Observer Pattern — Event Notifications

**Problem:** When a geofence boundary crossing is detected, multiple independent actions may need to occur (logging, push notifications, analytics, webhooks). Hard-coding these in the service creates tight coupling.

**Implementation:**

```mermaid
classDiagram
    class GeofenceEventObserver {
        <<interface>>
        +onGeofenceEvent(event : GeofenceEvent) void
    }

    class GeofenceEventPublisher {
        -observers : List~GeofenceEventObserver~
        +register(observer : GeofenceEventObserver) void
        +unregister(observer : GeofenceEventObserver) void
        +publish(event : GeofenceEvent) void
    }

    class LoggingEventObserver {
        -logger : Logger
        +onGeofenceEvent(event : GeofenceEvent) void
    }

    class LocationServiceImpl {
        -eventPublisher : GeofenceEventPublisher
        +checkLocation(request) LocationCheckResponse
    }

    GeofenceEventObserver <|.. LoggingEventObserver : implements
    GeofenceEventPublisher --> GeofenceEventObserver : notifies *
    LocationServiceImpl --> GeofenceEventPublisher : uses
```

**Why chosen:** The Observer pattern decouples event production from event consumption:
- `LocationServiceImpl` publishes events without knowing who consumes them
- `LoggingEventObserver` logs events without knowing who produces them
- New observers (e.g., `WebhookEventObserver`, `AnalyticsEventObserver`) can be added by simply implementing the interface and registering with the publisher

---

## 5. Database Design

### Entity-Relationship Diagram

```mermaid
erDiagram
    GEOFENCES {
        bigint id PK "Auto-generated"
        varchar name "NOT NULL, Geofence display name"
        double_precision center_latitude "NOT NULL, Center latitude"
        double_precision center_longitude "NOT NULL, Center longitude"
        double_precision radius "NOT NULL, Radius in meters"
        geography_point center_point "PostGIS Point(lng, lat), SRID 4326"
        timestamp created_at "NOT NULL, Auto-set"
        timestamp updated_at "Nullable, Auto-set on update"
    }

    USER_LOCATIONS {
        bigint id PK "Auto-generated"
        varchar user_identifier "NOT NULL, Device/user ID"
        double_precision latitude "NOT NULL, Current latitude"
        double_precision longitude "NOT NULL, Current longitude"
        geography_point location_point "PostGIS Point(lng, lat), SRID 4326"
        timestamp recorded_at "NOT NULL, When location was recorded"
    }

    GEOFENCE_EVENTS {
        bigint id PK "Auto-generated"
        bigint geofence_id FK "References geofences(id)"
        varchar user_identifier "NOT NULL, Device/user ID"
        varchar event_type "NOT NULL, ENTER or EXIT"
        double_precision latitude "NOT NULL, Event latitude"
        double_precision longitude "NOT NULL, Event longitude"
        double_precision distance "Distance in meters at event time"
        timestamp created_at "NOT NULL, When event was triggered"
    }

    GEOFENCES ||--o{ GEOFENCE_EVENTS : "triggers"
    USER_LOCATIONS }o--o{ GEOFENCES : "checked against"
```

### Table Descriptions

#### `geofences`

Stores geofence definitions. Each geofence is a circle defined by a center point and radius.

| Column            | Type                     | Nullable | Description                                       |
|-------------------|--------------------------|----------|---------------------------------------------------|
| `id`              | `BIGSERIAL`              | NO       | Primary key, auto-incremented                     |
| `name`            | `VARCHAR(255)`           | NO       | Human-readable geofence name                      |
| `center_latitude` | `DOUBLE PRECISION`       | NO       | Center latitude (-90 to 90)                       |
| `center_longitude`| `DOUBLE PRECISION`       | NO       | Center longitude (-180 to 180)                    |
| `radius`          | `DOUBLE PRECISION`       | NO       | Geofence radius in meters                         |
| `center_point`    | `GEOGRAPHY(POINT, 4326)` | YES      | PostGIS spatial point for efficient spatial queries |
| `created_at`      | `TIMESTAMP`              | NO       | Creation timestamp                                |
| `updated_at`      | `TIMESTAMP`              | YES      | Last update timestamp                             |

#### `user_locations`

Stores the latest known location for each user/device.

| Column              | Type                     | Nullable | Description                                       |
|---------------------|--------------------------|----------|---------------------------------------------------|
| `id`                | `BIGSERIAL`              | NO       | Primary key, auto-incremented                     |
| `user_identifier`   | `VARCHAR(255)`           | NO       | Unique user/device identifier                     |
| `latitude`          | `DOUBLE PRECISION`       | NO       | Last known latitude                               |
| `longitude`         | `DOUBLE PRECISION`       | NO       | Last known longitude                              |
| `location_point`    | `GEOGRAPHY(POINT, 4326)` | YES      | PostGIS spatial point                             |
| `recorded_at`       | `TIMESTAMP`              | NO       | When this location was recorded                   |

#### `geofence_events`

Immutable log of all geofence boundary crossing events.

| Column                | Type                     | Nullable | Description                                       |
|-----------------------|--------------------------|----------|---------------------------------------------------|
| `id`                  | `BIGSERIAL`              | NO       | Primary key, auto-incremented                     |
| `geofence_id`         | `BIGINT`                 | NO       | FK → `geofences.id`                               |
| `user_identifier`     | `VARCHAR(255)`           | NO       | User/device that triggered the event              |
| `event_type`          | `VARCHAR(10)`            | NO       | `ENTER` or `EXIT`                                 |
| `latitude`            | `DOUBLE PRECISION`       | NO       | User latitude at event time                       |
| `longitude`           | `DOUBLE PRECISION`       | NO       | User longitude at event time                      |
| `distance`            | `DOUBLE PRECISION`       | YES      | Distance from geofence center in meters           |
| `created_at`          | `TIMESTAMP`              | NO       | When the event was triggered                      |

### PostGIS Spatial Types

#### GEOGRAPHY(POINT, 4326)

- **`GEOGRAPHY`** — PostGIS spatial data type for storing geographic objects on the WGS-84 ellipsoid. Unlike `GEOMETRY`, the `GEOGRAPHY` type provides metre-accurate distance and area calculations natively without needing to cast.
- **`POINT`** — Constrains the column to store only point geometries (not lines, polygons, etc.)
- **`4326`** — SRID (Spatial Reference Identifier) for **WGS 84**, the coordinate system used by GPS

```sql
-- Creating a spatial point from longitude and latitude
SELECT ST_SetSRID(ST_MakePoint(77.5946, 12.9716), 4326)::geography;
-- Note: ST_MakePoint takes (longitude, latitude) — X, Y order
```

### Indexing Strategy

#### GiST (Generalized Search Tree) Indexes

GiST indexes are specialized for spatial data, enabling efficient range queries, nearest-neighbor searches, and containment checks.

```sql
-- Spatial index on geofence center points
CREATE INDEX idx_geofences_center
ON geofences USING GIST (center_point);

-- Spatial index on user location points
CREATE INDEX idx_user_locations_point
ON user_locations USING GIST (location_point);

-- Composite B-tree indexes for frequent lookups
CREATE INDEX idx_user_locations_user
ON user_locations (user_identifier, recorded_at DESC);

CREATE INDEX idx_geofence_events_user
ON geofence_events (user_identifier, created_at DESC);

CREATE INDEX idx_geofence_events_geofence
ON geofence_events (geofence_id, created_at DESC);
```

### Example PostGIS Queries

#### Check if a point is within a geofence radius

```sql
-- ST_DWithin checks if two geographies are within a specified distance
-- GEOGRAPHY type natively calculates distance in meters
SELECT g.id, g.name,
       ST_Distance(
           g.center_point,
           ST_SetSRID(ST_MakePoint(77.5950, 12.9720), 4326)::geography
       ) AS distance_meters
FROM geofences g
WHERE ST_DWithin(
    g.center_point,
    ST_SetSRID(ST_MakePoint(77.5950, 12.9720), 4326)::geography,
    g.radius
);
```

**Explanation:**
- `center_point` is already a `GEOGRAPHY` column, so distance is natively in meters
- `ST_DWithin` returns `TRUE` if the distance between two points is ≤ the threshold
- This leverages the GiST index for efficient filtering

#### Calculate distance between two points

```sql
-- Returns distance in meters between two geographic points
SELECT ST_Distance(
    ST_SetSRID(ST_MakePoint(77.5946, 12.9716), 4326)::geography,
    ST_SetSRID(ST_MakePoint(77.5950, 12.9720), 4326)::geography
) AS distance_meters;
-- Result: ~55.8 meters
```

#### Find all geofences near a point

```sql
-- Find geofences within 5km, ordered by distance
SELECT g.id, g.name, g.radius,
       ST_Distance(
           g.center_point,
           ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography
       ) AS distance_meters
FROM geofences g
WHERE ST_DWithin(
    g.center_point,
    ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
    5000  -- 5000 meters = 5km
)
ORDER BY distance_meters ASC;
```

---

## 6. Geofence Detection Algorithm

### State Transition Diagram

```mermaid
stateDiagram-v2
    [*] --> OUTSIDE : Initial state\n(no previous location)

    OUTSIDE --> INSIDE : distance ≤ radius\n**ENTER event generated**
    INSIDE --> OUTSIDE : distance > radius\n**EXIT event generated**
    OUTSIDE --> OUTSIDE : distance > radius\n(no event)
    INSIDE --> INSIDE : distance ≤ radius\n(no event)

    note right of INSIDE
        User is within the
        geofence boundary
    end note

    note left of OUTSIDE
        User is beyond the
        geofence boundary
    end note
```

### Algorithm Steps

```
FUNCTION checkLocation(userIdentifier, latitude, longitude):

    1. RETRIEVE all geofences from database
    2. INITIALIZE results = empty list

    4. FOR EACH geofence IN geofences:
        a. CALCULATE distance = strategy.calculateDistance(
               latitude, longitude,
               geofence.centerLatitude, geofence.centerLongitude)

        b. DETERMINE currentStatus:
           IF distance ≤ geofence.radius THEN INSIDE
           ELSE OUTSIDE

        c. ADD to results: {geofenceId, name, currentStatus, distance, radius}

    5. FOR EACH result IN results:
        a. FIND latest geofence_events record for this userIdentifier + geofenceId
           (IF last event was ENTER → previousStatus = INSIDE)
           (IF last event was EXIT → previousStatus = OUTSIDE)
           (IF no event exists → previousStatus = OUTSIDE)

        b. IF previousStatus = OUTSIDE AND currentStatus = INSIDE:
              CREATE enterEvent via GeofenceEventFactory
              PERSIST enterEvent
              PUBLISH enterEvent via GeofenceEventPublisher
              ADD enterEvent to triggeredEvents

        c. IF previousStatus = INSIDE AND currentStatus = OUTSIDE:
              CREATE exitEvent via GeofenceEventFactory
              PERSIST exitEvent
              PUBLISH exitEvent via GeofenceEventPublisher
              ADD exitEvent to triggeredEvents

        d. IF previousStatus = currentStatus:
              (No state change — no event generated)

    6. PERSIST new user location record
    7. RETURN LocationCheckResponse with results
```

### How Previous State is Determined

The system uses **event-based state detection** by querying the `geofence_events` table. For each user + geofence combination, the system looks up the most recent `geofence_events` record:

- If the latest event has `event_type = 'ENTER'` → the user was **INSIDE** the geofence
- If the latest event has `event_type = 'EXIT'` → the user was **OUTSIDE** the geofence
- If no event exists for this user + geofence pair → the user is assumed to be **OUTSIDE** (default)

This approach avoids maintaining a separate status map and derives the current state directly from the immutable event log. The composite index on `(user_identifier, created_at DESC)` ensures this lookup is efficient.

### Edge Cases and Boundary Handling

| Scenario                          | Handling                                                    |
|-----------------------------------|-------------------------------------------------------------|
| **First check (no history)**      | All geofences default to `OUTSIDE`; entering any geofence generates an `ENTER` event |
| **Geofence deleted**              | Previous status entries for deleted geofences are ignored    |
| **New geofence added**            | No previous status exists → defaults to `OUTSIDE`           |
| **Exact boundary (distance = radius)** | Treated as `INSIDE` (≤ comparison)                     |
| **Rapid oscillation at boundary** | Each state change generates an event; no debouncing in PoC  |
| **Multiple geofences overlap**    | User can be `INSIDE` multiple geofences simultaneously      |
| **Very large radius**             | PostGIS handles geographic calculations correctly at any scale |
| **Antipodal points**              | Haversine formula handles correctly; PostGIS geography type handles correctly |

---

## 7. Clean Architecture Layers

### Layer Diagram

```mermaid
graph TB
    subgraph "Presentation Layer"
        Controller["GeofenceController\n(JAX-RS Resource)"]
        ExHandler["GlobalExceptionHandler\n(ExceptionMapper)"]
        DTOs["Request/Response DTOs"]
    end

    subgraph "Business Logic Layer"
        ServiceInterfaces["Service Interfaces\n(GeofenceService, LocationService, EventService)"]
        ServiceImpls["Service Implementations\n(GeofenceServiceImpl, LocationServiceImpl, EventServiceImpl)"]
        Patterns["Design Pattern Components\n(Strategy, Factory, Observer)"]
    end

    subgraph "Data Access Layer"
        Repos["Repositories\n(GeofenceRepository, UserLocationRepository, GeofenceEventRepository)"]
        Entities["JPA Entities\n(Geofence, UserLocation, GeofenceEvent)"]
        Mappers["Mappers\n(GeofenceMapper, EventMapper)"]
    end

    subgraph "Infrastructure Layer"
        DB[("PostgreSQL + PostGIS")]
        Flyway["Flyway Migrations"]
    end

    Controller --> ServiceInterfaces
    ServiceInterfaces <|.. ServiceImpls
    ServiceImpls --> Patterns
    ServiceImpls --> Repos
    Repos --> Entities
    Controller --> Mappers
    Repos --> DB
    Flyway --> DB

    style Controller fill:#AED6F1
    style ServiceInterfaces fill:#A9DFBF
    style Repos fill:#FFE0B2
    style DB fill:#336791,color:#fff
```

### Dependency Direction

Dependencies flow **inward** — outer layers depend on inner layers, never the reverse:

```
Controller → Service Interface ← Service Implementation → Repository → Database
```

- **Controllers** depend on **service interfaces** (not implementations)
- **Service implementations** depend on **repository abstractions**
- **Repositories** depend on **JPA/Hibernate** (infrastructure)
- **No layer** depends on the **controller** layer

### Interface Segregation at the Layer Boundary

Each layer boundary is defined by focused interfaces:

| Boundary                   | Interface(s)                                              |
|----------------------------|-----------------------------------------------------------|
| Controller → Service       | `GeofenceService`, `LocationService`, `EventService`      |
| Service → Distance Calc    | `DistanceCalculationStrategy`                             |
| Service → Event Notification | `GeofenceEventObserver`                                 |
| Service → Data Access      | `GeofenceRepository`, `UserLocationRepository`, `GeofenceEventRepository` |

This ensures each layer can be tested in isolation with mock implementations of its dependencies.
