package com.geofence.dto;

import com.geofence.entity.GeofenceStatus;
import java.time.OffsetDateTime;

/**
 * DTO representing the result of checking a user's location against
 * a single geofence.
 *
 * <p>Includes the computed {@link #distance} in metres, the resulting
 * {@link GeofenceStatus}, and a convenience {@link #isInside} flag.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class LocationCheckResult {

    private Long geofenceId;
    private String geofenceName;
    private GeofenceStatus status;
    private Double distance;
    private Boolean isInside;
    private OffsetDateTime timestamp;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor for Jackson serialization.
     */
    public LocationCheckResult() {
    }

    private LocationCheckResult(Builder builder) {
        this.geofenceId = builder.geofenceId;
        this.geofenceName = builder.geofenceName;
        this.status = builder.status;
        this.distance = builder.distance;
        this.isInside = builder.isInside;
        this.timestamp = builder.timestamp;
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
     * Fluent builder for {@link LocationCheckResult}.
     */
    public static final class Builder {
        private Long geofenceId;
        private String geofenceName;
        private GeofenceStatus status;
        private Double distance;
        private Boolean isInside;
        private OffsetDateTime timestamp;

        private Builder() {
        }

        public Builder geofenceId(Long geofenceId) {
            this.geofenceId = geofenceId;
            return this;
        }

        public Builder geofenceName(String geofenceName) {
            this.geofenceName = geofenceName;
            return this;
        }

        public Builder status(GeofenceStatus status) {
            this.status = status;
            return this;
        }

        public Builder distance(Double distance) {
            this.distance = distance;
            return this;
        }

        public Builder isInside(Boolean isInside) {
            this.isInside = isInside;
            return this;
        }

        public Builder timestamp(OffsetDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        /**
         * Builds the {@link LocationCheckResult} instance.
         *
         * @return the constructed result
         */
        public LocationCheckResult build() {
            return new LocationCheckResult(this);
        }
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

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

    public GeofenceStatus getStatus() {
        return status;
    }

    public void setStatus(GeofenceStatus status) {
        this.status = status;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Boolean getIsInside() {
        return isInside;
    }

    public void setIsInside(Boolean isInside) {
        this.isInside = isInside;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
