-- =====================================================================
-- V1__init_schema.sql
-- Initialises the geofencing schema with PostGIS spatial support.
-- Uses GEOGRAPHY(POINT, 4326) columns for meter-based distance calcs.
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS postgis;

-- ----- Geofences -----
CREATE TABLE geofences (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255)     NOT NULL,
    center_latitude DOUBLE PRECISION NOT NULL,
    center_longitude DOUBLE PRECISION NOT NULL,
    radius          DOUBLE PRECISION NOT NULL,
    center_point    GEOGRAPHY(POINT, 4326) NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ----- User Locations -----
CREATE TABLE user_locations (
    id              BIGSERIAL PRIMARY KEY,
    user_identifier VARCHAR(255)     NOT NULL DEFAULT 'default-user',
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    location_point  GEOGRAPHY(POINT, 4326) NOT NULL,
    recorded_at     TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ----- Geofence Events -----
CREATE TABLE geofence_events (
    id              BIGSERIAL PRIMARY KEY,
    geofence_id     BIGINT       NOT NULL REFERENCES geofences(id) ON DELETE CASCADE,
    user_identifier VARCHAR(255) NOT NULL DEFAULT 'default-user',
    event_type      VARCHAR(10)  NOT NULL CHECK (event_type IN ('ENTER', 'EXIT')),
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    distance        DOUBLE PRECISION NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ----- Spatial Indexes (GIST) -----
CREATE INDEX idx_geofences_center        ON geofences     USING GIST (center_point);
CREATE INDEX idx_user_locations_point     ON user_locations USING GIST (location_point);

-- ----- B-tree Indexes -----
CREATE INDEX idx_user_locations_user      ON user_locations  (user_identifier, recorded_at DESC);
CREATE INDEX idx_geofence_events_geofence ON geofence_events (geofence_id, created_at DESC);
CREATE INDEX idx_geofence_events_user     ON geofence_events (user_identifier, created_at DESC);
