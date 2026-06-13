package com.geofence.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Aggregate response DTO returned by the location-check endpoint.
 *
 * <p>Contains the checked coordinates, a timestamp, and a list of
 * {@link LocationCheckResult} entries — one per registered geofence.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class LocationCheckResponse {

    private List<LocationCheckResult> results;
    private Double latitude;
    private Double longitude;
    private OffsetDateTime timestamp;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor for Jackson serialization.
     */
    public LocationCheckResponse() {
    }

    private LocationCheckResponse(Builder builder) {
        this.results = builder.results;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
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
     * Fluent builder for {@link LocationCheckResponse}.
     */
    public static final class Builder {
        private List<LocationCheckResult> results;
        private Double latitude;
        private Double longitude;
        private OffsetDateTime timestamp;

        private Builder() {
        }

        public Builder results(List<LocationCheckResult> results) {
            this.results = results;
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

        public Builder timestamp(OffsetDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        /**
         * Builds the {@link LocationCheckResponse} instance.
         *
         * @return the constructed response
         */
        public LocationCheckResponse build() {
            return new LocationCheckResponse(this);
        }
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

    public List<LocationCheckResult> getResults() {
        return results;
    }

    public void setResults(List<LocationCheckResult> results) {
        this.results = results;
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

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
