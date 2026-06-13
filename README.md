# Geofencing PoC

A full-stack **Geofencing Proof of Concept** application that enables users to create virtual geographic boundaries (geofences), check device locations against those boundaries, and track enter/exit events in real-time on an interactive map.

---

## Architecture Overview

```mermaid
graph LR
    subgraph Browser
        A["React + TypeScript\n+ Leaflet/OSM\n:3000"]
    end

    subgraph Docker Host
        A -- "REST API (JSON)" --> B["Quarkus + Java\n:8080"]
        B -- "JDBC + PostGIS" --> C[("PostgreSQL\n+ PostGIS\n:5432")]
    end

    style A fill:#61dafb,stroke:#333,color:#000
    style B fill:#4695eb,stroke:#333,color:#fff
    style C fill:#336791,stroke:#333,color:#fff
```

### Use Case Diagram

```mermaid
flowchart LR
    User([User])

    subgraph Geofencing System
        UC1(Create Geofence)
        UC2(View Geofences)
        UC3(Delete Geofence)
        UC4(Check Location)
        UC5(View Events)
        UC6(Run Simulation)
        UC7(Manual Coordinate Input)
        UC8(Route-Based Simulation)
        
        UC9(Calculate Distance)
        UC10(Detect State Transition)
        UC11(Generate ENTER/EXIT Event)
        UC12(Display on Map)
    end

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
    User --> UC5
    User --> UC6

    UC4 -. "<<include>>" .-> UC9
    UC4 -. "<<include>>" .-> UC10
    UC10 -. "<<include>>" .-> UC11

    UC1 -. "<<include>>" .-> UC12
    UC2 -. "<<include>>" .-> UC12

    UC7 -. "<<extend>>" .-> UC4
    UC8 -. "<<extend>>" .-> UC6
```

### Custom React Hooks (Frontend Architecture)

To enforce the Single Responsibility Principle and decouple UI components from business logic, the React frontend leverages Custom Hooks:
- **`useGeofences.ts`**: Abstracts the API layer for fetching and storing geofence definitions.
- **`useLocationCheck.ts`**: Acts as a bridge to format raw coordinates, make the POST request to the Quarkus backend, and manage the `INSIDE`/`OUTSIDE`/`ENTER` response states.
- **`useSimulation.ts`**: Drives the location simulator by managing `setInterval` loops, route iteration, and triggering the location check hook cleanly without leaking memory or state.

---

## Technology Stack

| Layer        | Technology                     | Purpose                                 |
|--------------|--------------------------------|-----------------------------------------|
| **Frontend** | React 18 + TypeScript          | Single-page application UI              |
| **Maps**     | Leaflet + OpenStreetMap        | Interactive map rendering               |
| **Backend**  | Quarkus 3 + Java 21           | REST API, business logic                |
| **Database** | PostgreSQL 17 + PostGIS 3.5    | Spatial data storage & queries          |
| **Migrations** | Flyway                      | Database schema version control         |
| **Build**    | Maven (backend), Vite (frontend) | Build tooling                        |
| **Deployment** | Docker Compose               | Container orchestration                |

---

## Features

- **Create Geofences** — Define circular geofences with center coordinates and radius on an interactive map
- **Interactive Map** — Visualize geofences and user positions using Leaflet + OpenStreetMap
- **Location Checking** — Check if a user's coordinates are inside or outside defined geofences
- **Event Detection** — Automatic ENTER/EXIT event generation on geofence boundary crossings
- **Location Simulation** — Simulate device movement along predefined or custom routes
- **Event Timeline** — View chronological history of all geofence events
- **Geofence Management** — Full CRUD operations for geofence definitions

---

## Prerequisites

| Tool             | Version   | Purpose                    |
|------------------|-----------|----------------------------|
| Docker           | 20+       | Container runtime          |
| Docker Compose   | 2.0+      | Multi-container orchestration |
| Java             | 21        | Backend development        |
| Maven            | 3.9+      | Backend build (wrapper included) |
| Node.js          | 20+       | Frontend development       |
| npm              | 10+       | Frontend package management |

---

## Quick Start

The fastest way to run the entire stack is with Docker Compose:

```bash
# Clone the repository
git clone <repository-url>
cd geofence

# Build and start all services
docker-compose up --build
```

Once all containers are healthy:

| Service    | URL                                  |
|------------|--------------------------------------|
| Frontend   | http://localhost:3000                 |
| Backend API | http://localhost:8080/api            |
| Swagger UI | http://localhost:8080/q/swagger-ui    |
| Database   | localhost:5432                        |

To stop and clean up:

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (reset database)
docker-compose down -v
```

---

## Development Setup

For local development with hot-reload, run each service individually:

### 1. Start PostgreSQL with PostGIS

```bash
docker run --name geofence-db \
  -e POSTGRES_DB=geofence_db \
  -e POSTGRES_USER=geofence \
  -e POSTGRES_PASSWORD=geofence123 \
  -p 5432:5432 \
  -d postgis/postgis:17-3.5
```

### 2. Start Backend (Quarkus Dev Mode)

```bash
cd geofence-backend
./mvnw quarkus:dev
```

> The backend starts on `http://localhost:8080` with live reload enabled.  
> Flyway migrations run automatically on startup.

### 3. Start Frontend (Vite Dev Server)

```bash
cd geofence-frontend
npm install
npm run dev
```

> The frontend starts on `http://localhost:5173` with hot module replacement.

---

## API Overview

All API endpoints are prefixed with `/api`.

| Method   | Endpoint                        | Description                              |
|----------|---------------------------------|------------------------------------------|
| `POST`   | `/api/geofences`                | Create a new geofence                    |
| `GET`    | `/api/geofences`                | List all geofences                       |
| `GET`    | `/api/geofences/{id}`           | Get a specific geofence by ID            |
| `DELETE` | `/api/geofences/{id}`           | Delete a geofence                        |
| `POST`   | `/api/geofences/check`          | Check a location against all geofences   |
| `GET`    | `/api/geofences/events`         | Get all geofence events                  |
| `GET`    | `/api/geofences/{id}/events`    | Get events for a specific geofence       |

### Example: Create a Geofence

```bash
curl -X POST http://localhost:8080/api/geofences \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Office Zone",
    "centerLatitude": 12.9716,
    "centerLongitude": 77.5946,
    "radius": 500.0
  }'
```

### Example: Check Location

```bash
curl -X POST http://localhost:8080/api/geofences/check \
  -H "Content-Type: application/json" \
  -d '{
    "userIdentifier": "user-001",
    "latitude": 12.9720,
    "longitude": 77.5950
  }'
```

> For full API documentation with request/response schemas, see [docs/api-documentation.md](docs/api-documentation.md).

---

## Project Structure

```
geofence/
├── docker-compose.yml                  # Container orchestration
├── README.md                           # This file
│
├── docs/
│   ├── architecture.md                 # Detailed architecture documentation
│   ├── api-documentation.md            # Full API reference
│   └── uml/
│       ├── use-case.puml               # Use case diagram
│       ├── class-diagram.puml          # Class diagram
│       ├── sequence-diagram.puml       # Sequence diagram (location check)
│       ├── component-diagram.puml      # Component diagram
│       └── deployment-diagram.puml     # Deployment diagram
│
├── geofence-backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/geofence/
│       ├── controller/                 # REST endpoints
│       │   └── GeofenceController.java
│       ├── service/                    # Business logic interfaces
│       │   ├── GeofenceService.java
│       │   ├── LocationService.java
│       │   └── EventService.java
│       ├── service/impl/              # Service implementations
│       │   ├── GeofenceServiceImpl.java
│       │   ├── LocationServiceImpl.java
│       │   └── EventServiceImpl.java
│       ├── entity/                     # JPA entities
│       │   ├── BaseEntity.java
│       │   ├── Geofence.java
│       │   ├── UserLocation.java
│       │   ├── GeofenceEvent.java
│       │   ├── EventType.java
│       │   └── GeofenceStatus.java
│       ├── dto/                        # Data Transfer Objects
│       │   ├── GeofenceRequest.java
│       │   ├── GeofenceResponse.java
│       │   ├── LocationCheckRequest.java
│       │   ├── LocationCheckResponse.java
│       │   ├── LocationCheckResult.java
│       │   ├── GeofenceEventResponse.java
│       │   └── ErrorResponse.java
│       ├── repository/                 # Data access layer
│       │   ├── GeofenceRepository.java
│       │   ├── UserLocationRepository.java
│       │   └── GeofenceEventRepository.java
│       ├── mapper/                     # Entity ↔ DTO mappers
│       │   ├── GeofenceMapper.java
│       │   └── EventMapper.java
│       ├── strategy/                   # Distance calculation strategies
│       │   ├── DistanceCalculationStrategy.java
│       │   ├── PostGISDistanceStrategy.java
│       │   └── HaversineDistanceStrategy.java
│       ├── factory/                    # Object creation
│       │   └── GeofenceEventFactory.java
│       ├── observer/                   # Event notification
│       │   ├── GeofenceEventObserver.java
│       │   ├── GeofenceEventPublisher.java
│       │   └── LoggingEventObserver.java
│       └── exception/                  # Error handling
│           ├── GeofenceNotFoundException.java
│           ├── InvalidCoordinatesException.java
│           └── GlobalExceptionHandler.java
│
├── geofence-frontend/
│   ├── Dockerfile
│   ├── package.json
│   ├── tsconfig.json
│   ├── vite.config.ts
│   └── src/
│       ├── components/                 # React components
│       │   ├── MapView/                # Leaflet map integration
│       │   ├── GeofenceManager/        # Geofence CRUD management
│       │   ├── Header/                 # Application header
│       │   ├── StatusPanel/            # Status display panel
│       │   ├── LocationSimulator/      # Location simulation controls
│       │   └── EventTimeline/          # Event history display
│       ├── hooks/                      # Custom React hooks
│       ├── utils/                      # Utility functions
│       ├── services/                   # API client services
│       ├── types/                      # TypeScript type definitions
│       └── App.tsx                     # Root application component
│
└── geofence-backend/src/main/resources/
    └── db/migration/                   # Flyway SQL migrations
        └── V1__init_schema.sql
```

---

## Design Patterns

### Strategy Pattern — Distance Calculation

Interchangeable algorithms for calculating the distance between a point and a geofence center. Switch between **PostGIS-native** (ST_Distance) and **Haversine** (pure Java) strategies without modifying consuming code.

### Factory Pattern — Event Creation

`GeofenceEventFactory` centralizes the creation of `GeofenceEvent` objects, ensuring consistent initialization of timestamps, event types, and associated metadata. Decouples event construction from business logic.

### Builder Pattern — DTO Construction

Response DTOs (`GeofenceResponse`, `LocationCheckResponse`) use the Builder pattern for readable, immutable object construction — especially valuable when assembling complex responses with many optional fields.

### Observer Pattern — Event Notifications

`GeofenceEventPublisher` notifies registered `GeofenceEventObserver` implementations whenever a geofence boundary crossing is detected. Currently includes `LoggingEventObserver`; easily extensible for webhooks, push notifications, or analytics.

---

## OOP & SOLID Principles

This project follows object-oriented best practices and the SOLID principles throughout:

| Principle | Application |
|-----------|-------------|
| **Single Responsibility** | Each class has one reason to change (e.g., `GeofenceController` only handles HTTP, `LocationServiceImpl` only handles business logic) |
| **Open/Closed** | New distance strategies can be added without modifying existing code |
| **Liskov Substitution** | All strategy implementations are interchangeable via the `DistanceCalculationStrategy` interface |
| **Interface Segregation** | Separate service interfaces (`GeofenceService`, `LocationService`, `EventService`) instead of one monolithic interface |
| **Dependency Inversion** | Controllers depend on service interfaces, not concrete implementations; injected via CDI |

> For detailed explanations with code examples, see [docs/architecture.md](docs/architecture.md).

---

## Database Schema

The database uses **PostgreSQL 17** with the **PostGIS 3.5** extension for geospatial operations.

### Tables

| Table             | Purpose                                             |
|-------------------|-----------------------------------------------------|
| `geofences`       | Geofence definitions with spatial geometry column   |
| `user_locations`  | Latest known position per user identifier           |
| `geofence_events` | Chronological log of ENTER/EXIT events              |

### Key PostGIS Features

- **`GEOGRAPHY(POINT, 4326)`** column type for storing geographic points
- **GiST spatial indexes** for efficient spatial queries
- **`ST_DWithin()`** for proximity-based geofence containment checks
- **`ST_Distance()`** for precise distance calculation in meters
- **SRID 4326** (WGS 84) for GPS-compatible coordinates

---

## Testing

### Backend Tests

```bash
cd geofence-backend
./mvnw test
```

### Frontend Tests

```bash
cd geofence-frontend
npm test
```

### Manual API Testing

Use the provided curl examples above or import the API documentation into Postman/Insomnia.

---

## License

This project is licensed under the **MIT License**.

```
MIT License

Copyright (c) 2026 Geofencing PoC

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
