package com.geofence.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for checking a user's location against all registered geofences.
 *
 * <p>The {@code userIdentifier} field is optional and defaults to
 * {@code "default-user"} when not provided by the client.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class LocationCheckRequest {

    /** Latitude of the position to check, in decimal degrees (WGS-84). */
    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    private Double latitude;

    /** Longitude of the position to check, in decimal degrees (WGS-84). */
    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    private Double longitude;

    /**
     * Optional user identifier.  When {@code null} or blank, the service
     * layer defaults this to {@code "default-user"}.
     */
    private String userIdentifier;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor for Jackson deserialization.
     */
    public LocationCheckRequest() {
    }

    private LocationCheckRequest(Builder builder) {
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.userIdentifier = builder.userIdentifier;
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
     * Fluent builder for {@link LocationCheckRequest}.
     */
    public static final class Builder {
        private Double latitude;
        private Double longitude;
        private String userIdentifier;

        private Builder() {
        }

        public Builder latitude(Double latitude) {
            this.latitude = latitude;
            return this;
        }

        public Builder longitude(Double longitude) {
            this.longitude = longitude;
            return this;
        }

        public Builder userIdentifier(String userIdentifier) {
            this.userIdentifier = userIdentifier;
            return this;
        }

        /**
         * Builds the {@link LocationCheckRequest} instance.
         *
         * @return the constructed request
         */
        public LocationCheckRequest build() {
            return new LocationCheckRequest(this);
        }
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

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

    /**
     * Returns the user identifier, which may be {@code null}.
     *
     * @return the user identifier or {@code null}
     */
    public String getUserIdentifier() {
        return userIdentifier;
    }

    public void setUserIdentifier(String userIdentifier) {
        this.userIdentifier = userIdentifier;
    }

    @Override
    public String toString() {
        return "LocationCheckRequest{lat=" + latitude
                + ", lon=" + longitude
                + ", user='" + userIdentifier + "'}";
    }
}
