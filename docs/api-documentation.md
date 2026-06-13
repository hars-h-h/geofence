# 📡 API Documentation — Geofencing PoC

> **Base URL:** `http://localhost:8080`  
> **Content-Type:** `application/json`  
> **Authentication:** None (Proof of Concept)

---

## Table of Contents

1. [Create Geofence](#1-create-geofence)
2. [List All Geofences](#2-list-all-geofences)
3. [Get Geofence by ID](#3-get-geofence-by-id)
4. [Delete Geofence](#4-delete-geofence)
5. [Check User Location](#5-check-user-location)
6. [Get All Events](#6-get-all-events)
7. [Get Events by Geofence](#7-get-events-by-geofence)
8. [Error Responses](#error-responses)
9. [Data Models](#data-models)

---

## 1. Create Geofence

Creates a new circular geofence with the specified center coordinates and radius.

| Property      | Value                    |
|---------------|--------------------------|
| **Method**    | `POST`                   |
| **Path**      | `/api/geofences`         |
| **Auth**      | None                     |

### Request Body — `GeofenceRequest`

| Field              | Type     | Required | Constraints                        | Description                          |
|--------------------|----------|----------|------------------------------------|--------------------------------------|
| `name`             | `string` | ✅       | 1–255 characters                   | Human-readable name for the geofence |
| `centerLatitude`   | `number` | ✅       | -90.0 to 90.0                      | Latitude of the geofence center      |
| `centerLongitude`  | `number` | ✅       | -180.0 to 180.0                    | Longitude of the geofence center     |
| `radius`           | `number` | ✅       | > 0                                | Radius of the geofence in meters     |

### Example Request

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

### Response — `GeofenceResponse`

**Status: `201 Created`**

```json
{
  "id": 1,
  "name": "Office Zone",
  "centerLatitude": 12.9716,
  "centerLongitude": 77.5946,
  "radius": 500.0,
  "createdAt": "2026-06-12T14:30:00"
}
```

### Status Codes

| Code  | Description                                     |
|-------|-------------------------------------------------|
| `201` | Geofence created successfully                   |
| `400` | Invalid request body (validation errors)        |
| `500` | Internal server error                           |

### Error Response Example

**Status: `400 Bad Request`**

```json
{
  "status": 400,
  "message": "Invalid coordinates: latitude must be between -90 and 90, longitude must be between -180 and 180",
  "timestamp": "2026-06-12T14:30:00",
  "details": null
}
```

---

## 2. List All Geofences

Retrieves all geofences currently stored in the system.

| Property      | Value                    |
|---------------|--------------------------|
| **Method**    | `GET`                    |
| **Path**      | `/api/geofences`         |
| **Auth**      | None                     |

### Example Request

```bash
curl -X GET http://localhost:8080/api/geofences
```

### Response — `List<GeofenceResponse>`

**Status: `200 OK`**

```json
[
  {
    "id": 1,
    "name": "Office Zone",
    "centerLatitude": 12.9716,
    "centerLongitude": 77.5946,
    "radius": 500.0,
    "createdAt": "2026-06-12T14:30:00"
  },
  {
    "id": 2,
    "name": "Home Area",
    "centerLatitude": 12.9352,
    "centerLongitude": 77.6245,
    "radius": 200.0,
    "createdAt": "2026-06-12T14:35:00"
  }
]
```

### Status Codes

| Code  | Description                     |
|-------|---------------------------------|
| `200` | Geofences retrieved successfully |
| `500` | Internal server error           |

---

## 3. Get Geofence by ID

Retrieves a single geofence by its unique identifier.

| Property      | Value                       |
|---------------|-----------------------------|
| **Method**    | `GET`                       |
| **Path**      | `/api/geofences/{id}`       |
| **Auth**      | None                        |

### Path Parameters

| Parameter | Type   | Required | Description                |
|-----------|--------|----------|----------------------------|
| `id`      | `long` | ✅       | Unique geofence identifier |

### Example Request

```bash
curl -X GET http://localhost:8080/api/geofences/1
```

### Response — `GeofenceResponse`

**Status: `200 OK`**

```json
{
  "id": 1,
  "name": "Office Zone",
  "centerLatitude": 12.9716,
  "centerLongitude": 77.5946,
  "radius": 500.0,
  "createdAt": "2026-06-12T14:30:00"
}
```

### Status Codes

| Code  | Description                          |
|-------|--------------------------------------|
| `200` | Geofence retrieved successfully      |
| `404` | Geofence not found                   |
| `500` | Internal server error                |

### Error Response Example

**Status: `404 Not Found`**

```json
{
  "status": 404,
  "message": "Geofence not found with id: 999",
  "timestamp": "2026-06-12T14:30:00",
  "details": null
}
```

---

## 4. Delete Geofence

Deletes a geofence by its unique identifier. Associated events are retained for historical reference.

| Property      | Value                       |
|---------------|-----------------------------|
| **Method**    | `DELETE`                    |
| **Path**      | `/api/geofences/{id}`       |
| **Auth**      | None                        |

### Path Parameters

| Parameter | Type   | Required | Description                |
|-----------|--------|----------|----------------------------|
| `id`      | `long` | ✅       | Unique geofence identifier |

### Example Request

```bash
curl -X DELETE http://localhost:8080/api/geofences/1
```

### Response

**Status: `204 No Content`**

_No response body._

### Status Codes

| Code  | Description                          |
|-------|--------------------------------------|
| `204` | Geofence deleted successfully        |
| `404` | Geofence not found                   |
| `500` | Internal server error                |

---

## 5. Check User Location

Checks a user's current coordinates against **all** defined geofences. Determines whether the user is INSIDE or OUTSIDE each geofence, detects state transitions (ENTER/EXIT), and generates corresponding events.

This is the **core endpoint** of the geofencing system.

| Property      | Value                       |
|---------------|-----------------------------|
| **Method**    | `POST`                      |
| **Path**      | `/api/geofences/check`      |
| **Auth**      | None                        |

### Request Body — `LocationCheckRequest`

| Field            | Type     | Required | Constraints              | Description                                        |
|------------------|----------|----------|--------------------------|----------------------------------------------------|
| `userIdentifier` | `string` | ❌       | 1–255 characters         | Optional, defaults to 'default-user'               |
| `latitude`       | `number` | ✅       | -90.0 to 90.0            | Current latitude of the user                       |
| `longitude`      | `number` | ✅       | -180.0 to 180.0          | Current longitude of the user                      |

### Example Request

```bash
curl -X POST http://localhost:8080/api/geofences/check \
  -H "Content-Type: application/json" \
  -d '{
    "userIdentifier": "user-001",
    "latitude": 12.9720,
    "longitude": 77.5950
  }'
```

### Response — `LocationCheckResponse`

**Status: `200 OK`**

```json
{
  "latitude": 12.9720,
  "longitude": 77.5950,
  "timestamp": "2026-06-12T14:32:00+00:00",
  "results": [
    {
      "geofenceId": 1,
      "geofenceName": "Office Zone",
      "status": "ENTER",
      "distance": 120.45,
      "isInside": true,
      "timestamp": "2026-06-12T14:32:00+00:00"
    },
    {
      "geofenceId": 2,
      "geofenceName": "Home Area",
      "status": "OUTSIDE",
      "distance": 4520.80,
      "isInside": false,
      "timestamp": "2026-06-12T14:32:00+00:00"
    }
  ]
}
```

### Response Fields

#### `LocationCheckResponse`

| Field             | Type                          | Description                                      |
|-------------------|-------------------------------|--------------------------------------------------|
| `latitude`        | `number`                      | The checked latitude                             |
| `longitude`       | `number`                      | The checked longitude                            |
| `timestamp`       | `string` (ISO 8601)           | Server timestamp of the check                    |
| `results`         | `LocationCheckResult[]`       | Status for each geofence                         |

#### `LocationCheckResult`

| Field              | Type      | Description                                        |
|--------------------|-----------|----------------------------------------------------|
| `geofenceId`       | `long`    | ID of the geofence                                 |
| `geofenceName`     | `string`  | Name of the geofence                               |
| `status`           | `string`  | `INSIDE`, `OUTSIDE`, `ENTER`, or `EXIT`            |
| `distance`         | `number`  | Distance from geofence center in meters            |
| `isInside`         | `boolean` | Whether the user is inside the geofence            |
| `timestamp`        | `string` (ISO 8601) | Timestamp of the check                  |

### Status Codes

| Code  | Description                                          |
|-------|------------------------------------------------------|
| `200` | Location checked successfully                        |
| `400` | Invalid request body (invalid coordinates, etc.)     |
| `500` | Internal server error                                |

### Algorithm

1. Retrieve all defined geofences
2. For each geofence, calculate distance from user to geofence center
3. Determine current status: `INSIDE` (distance ≤ radius) or `OUTSIDE` (distance > radius)
4. Retrieve user's previous location and status map
5. Compare previous status with current status for each geofence
6. Generate `ENTER` event if transition is `OUTSIDE → INSIDE`
7. Generate `EXIT` event if transition is `INSIDE → OUTSIDE`
8. Persist events and updated user location
9. Return comprehensive response

---

## 6. Get All Events

Retrieves geofence events with optional result limit.

| Property      | Value                       |
|---------------|-----------------------------|
| **Method**    | `GET`                       |
| **Path**      | `/api/geofences/events`     |
| **Auth**      | None                        |

### Query Parameters

| Parameter        | Type     | Required | Default | Description                              |
|------------------|----------|----------|---------|------------------------------------------|
| `limit`          | `int`    | ❌       | `50`    | Maximum number of events to return       |

### Example Requests

```bash
# Get latest 50 events
curl -X GET http://localhost:8080/api/geofences/events

# Get latest 10 events
curl -X GET "http://localhost:8080/api/geofences/events?limit=10"
```

### Response — `List<GeofenceEventResponse>`

**Status: `200 OK`**

```json
[
  {
    "id": 3,
    "geofenceId": 1,
    "geofenceName": "Office Zone",
    "userIdentifier": "user-001",
    "eventType": "EXIT",
    "latitude": 12.9780,
    "longitude": 77.5990,
    "distance": 820.30,
    "createdAt": "2026-06-12T14:45:00"
  },
  {
    "id": 2,
    "geofenceId": 2,
    "geofenceName": "Home Area",
    "userIdentifier": "user-001",
    "eventType": "ENTER",
    "latitude": 12.9355,
    "longitude": 77.6248,
    "distance": 45.20,
    "createdAt": "2026-06-12T14:40:00"
  },
  {
    "id": 1,
    "geofenceId": 1,
    "geofenceName": "Office Zone",
    "userIdentifier": "user-001",
    "eventType": "ENTER",
    "latitude": 12.9720,
    "longitude": 77.5950,
    "distance": 120.45,
    "createdAt": "2026-06-12T14:32:00"
  }
]
```

### Status Codes

| Code  | Description                         |
|-------|-------------------------------------|
| `200` | Events retrieved successfully       |
| `500` | Internal server error               |

---

## 7. Get Events by Geofence

Retrieves all events associated with a specific geofence, ordered by timestamp descending.

| Property      | Value                            |
|---------------|----------------------------------|
| **Method**    | `GET`                            |
| **Path**      | `/api/geofences/{id}/events`     |
| **Auth**      | None                             |

### Path Parameters

| Parameter | Type   | Required | Description                |
|-----------|--------|----------|----------------------------|
| `id`      | `long` | ✅       | Unique geofence identifier |

### Example Request

```bash
curl -X GET http://localhost:8080/api/geofences/1/events
```

### Response — `List<GeofenceEventResponse>`

**Status: `200 OK`**

```json
[
  {
    "id": 3,
    "geofenceId": 1,
    "geofenceName": "Office Zone",
    "userIdentifier": "user-001",
    "eventType": "EXIT",
    "latitude": 12.9780,
    "longitude": 77.5990,
    "distance": 820.30,
    "createdAt": "2026-06-12T14:45:00"
  },
  {
    "id": 1,
    "geofenceId": 1,
    "geofenceName": "Office Zone",
    "userIdentifier": "user-001",
    "eventType": "ENTER",
    "latitude": 12.9720,
    "longitude": 77.5950,
    "distance": 120.45,
    "createdAt": "2026-06-12T14:32:00"
  }
]
```

### Status Codes

| Code  | Description                         |
|-------|-------------------------------------|
| `200` | Events retrieved successfully       |
| `404` | Geofence not found                  |
| `500` | Internal server error               |

---

## Error Responses

All error responses follow a consistent structure using the `ErrorResponse` DTO.

### Error Response Format — `ErrorResponse`

| Field       | Type                | Description                              |
|-------------|---------------------|------------------------------------------|
| `status`    | `int`               | HTTP status code                         |
| `message`   | `string`            | Human-readable error description         |
| `timestamp` | `string` (ISO 8601) | Server timestamp when the error occurred |
| `details`   | `List<String>`      | Validation error details (nullable)      |

### Common Error Scenarios

#### 404 — Geofence Not Found

```json
{
  "status": 404,
  "message": "Geofence not found with id: 999",
  "timestamp": "2026-06-12T14:30:00",
  "details": null
}
```

#### 400 — Invalid Coordinates

```json
{
  "status": 400,
  "message": "Invalid coordinates: latitude=91.0, longitude=77.5946. Latitude must be between -90 and 90, longitude must be between -180 and 180.",
  "timestamp": "2026-06-12T14:30:00",
  "details": null
}
```

#### 400 — Validation Error

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-06-12T14:30:00",
  "details": ["name must not be blank", "radius must be greater than 0"]
}
```

#### 500 — Internal Server Error

```json
{
  "status": 500,
  "message": "An unexpected error occurred. Please try again later.",
  "timestamp": "2026-06-12T14:30:00",
  "details": null
}
```

---

## Data Models

### GeofenceRequest

```json
{
  "name": "string (required, 1-255 chars)",
  "centerLatitude": "number (required, -90 to 90)",
  "centerLongitude": "number (required, -180 to 180)",
  "radius": "number (required, > 0)"
}
```

### GeofenceResponse

```json
{
  "id": "long",
  "name": "string",
  "centerLatitude": "number",
  "centerLongitude": "number",
  "radius": "number",
  "createdAt": "ISO 8601 datetime"
}
```

### LocationCheckRequest

```json
{
  "userIdentifier": "string (optional, defaults to 'default-user')",
  "latitude": "number (required, -90 to 90)",
  "longitude": "number (required, -180 to 180)"
}
```

### LocationCheckResponse

```json
{
  "latitude": "number",
  "longitude": "number",
  "timestamp": "ISO 8601 datetime",
  "results": ["LocationCheckResult[]"]
}
```

### LocationCheckResult

```json
{
  "geofenceId": "long",
  "geofenceName": "string",
  "status": "INSIDE | OUTSIDE | ENTER | EXIT",
  "distance": "number (meters)",
  "isInside": "boolean",
  "timestamp": "ISO 8601 datetime"
}
```

### GeofenceEventResponse

```json
{
  "id": "long",
  "geofenceId": "long",
  "geofenceName": "string",
  "userIdentifier": "string",
  "eventType": "ENTER | EXIT",
  "latitude": "number",
  "longitude": "number",
  "distance": "number (meters)",
  "createdAt": "ISO 8601 datetime"
}
```

### ErrorResponse

```json
{
  "status": "int (HTTP status code)",
  "message": "string",
  "timestamp": "ISO 8601 datetime",
  "details": "List<String> (nullable, for validation errors)"
}
```

---

## HTTP Status Code Summary

| Code  | Meaning                | Used By                                        |
|-------|------------------------|------------------------------------------------|
| `200` | OK                     | GET endpoints, POST /check                     |
| `201` | Created                | POST /api/geofences                            |
| `204` | No Content             | DELETE /api/geofences/{id}                     |
| `400` | Bad Request            | Validation errors, invalid coordinates         |
| `404` | Not Found              | Geofence not found by ID                       |
| `500` | Internal Server Error  | Unexpected server failures                     |
