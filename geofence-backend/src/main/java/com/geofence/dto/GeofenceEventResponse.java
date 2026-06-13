package com.geofence.dto;

import com.geofence.entity.EventType;
import java.time.OffsetDateTime;

/**
 * Response DTO representing a geofence boundary-crossing event
 * returned to API consumers.
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class GeofenceEventResponse {

    private Long id;
    private Long geofenceId;
    private String geofenceName;
    private String userIdentifier;
    private EventType eventType;
    private Double latitude;
    private Double longitude;
    private Double distance;
    private OffsetDateTime createdAt;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor for Jackson serialization.
     */
    public GeofenceEventResponse() {
    }

    private GeofenceEventResponse(Builder builder) {
        this.id = builder.id;
        this.geofenceId = builder.geofenceId;
        this.geofenceName = builder.geofenceName;
        this.userIdentifier = builder.userIdentifier;
        this.eventType = builder.eventType;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.distance = builder.distance;
        this.createdAt = builder.createdAt;
    }

    // ------------------------------------------------------------------ //
    // Builder
    // ------------------------------------------------------------------ //

    /**
     * Returns a new {@link Builder} instance.
     *
     * @return a fresh builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link GeofenceEventResponse}.
     */
    public static final class Builder {
        private Long id;
        private Long geofenceId;
        private String geofenceName;
        private String userIdentifier;
        private EventType eventType;
        private Double latitude;
        private Double longitude;
        private Double distance;
        private OffsetDateTime createdAt;

        private Builder() {
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder geofenceId(Long geofenceId) {
            this.geofenceId = geofenceId;
            return this;
        }

        public Builder geofenceName(String geofenceName) {
            this.geofenceName = geofenceName;
            return this;
        }

        public Builder userIdentifier(String userIdentifier) {
            this.userIdentifier = userIdentifier;
            return this;
        }

        public Builder eventType(EventType eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder latitude(Double latitude) {
            this.latitude = latitude;
            return this;
        }

        public Builder longitude(Double longitude) {
            this.longitude = longitude;
            return this;
        }

        public Builder distance(Double distance) {
            this.distance = distance;
            return this;
        }

        public Builder createdAt(OffsetDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        /**
         * Builds the {@link GeofenceEventResponse} instance.
         *
         * @return the constructed response
         */
        public GeofenceEventResponse build() {
            return new GeofenceEventResponse(this);
        }
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGeofenceId() {
        return geofenceId;
    }

    public void setGeofenceId(Long geofenceId) {
        this.geofenceId = geofenceId;
    }

    public String getGeofenceName() {
        return geofenceName;
    }

    public void setGeofenceName(String geofenceName) {
        this.geofenceName = geofenceName;
    }

    public String getUserIdentifier() {
        return userIdentifier;
    }

    public void setUserIdentifier(String userIdentifier) {
        this.userIdentifier = userIdentifier;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
