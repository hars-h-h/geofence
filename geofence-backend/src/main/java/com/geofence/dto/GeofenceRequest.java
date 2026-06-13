package com.geofence.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request DTO for creating or updating a circular geofence.
 *
 * <p>All fields are validated using Jakarta Bean Validation constraints.
 * The {@code radius} is expected in <strong>metres</strong>.</p>
 *
 * <p>Instances are created using the static {@link #builder()} method
 * which returns a fluent {@link Builder}.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class GeofenceRequest {

    /** Human-readable name for the geofence. */
    @NotBlank(message = "Geofence name must not be blank")
    private String name;

    /** Centre latitude in decimal degrees (WGS-84). */
    @NotNull(message = "Center latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    private Double centerLatitude;

    /** Centre longitude in decimal degrees (WGS-84). */
    @NotNull(message = "Center longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    private Double centerLongitude;

    /** Radius of the geofence in metres. */
    @NotNull(message = "Radius is required")
    @Positive(message = "Radius must be positive")
    private Double radius;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor for Jackson deserialization.
     */
    public GeofenceRequest() {
    }

    private GeofenceRequest(Builder builder) {
        this.name = builder.name;
        this.centerLatitude = builder.centerLatitude;
        this.centerLongitude = builder.centerLongitude;
        this.radius = builder.radius;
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
     * Fluent builder for {@link GeofenceRequest}.
     */
    public static final class Builder {
        private String name;
        private Double centerLatitude;
        private Double centerLongitude;
        private Double radius;

        private Builder() {
        }

        /**
         * Sets the geofence name.
         *
         * @param name the name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the centre latitude.
         *
         * @param centerLatitude latitude in decimal degrees
         * @return this builder
         */
        public Builder centerLatitude(Double centerLatitude) {
            this.centerLatitude = centerLatitude;
            return this;
        }

        /**
         * Sets the centre longitude.
         *
         * @param centerLongitude longitude in decimal degrees
         * @return this builder
         */
        public Builder centerLongitude(Double centerLongitude) {
            this.centerLongitude = centerLongitude;
            return this;
        }

        /**
         * Sets the radius in metres.
         *
         * @param radius the radius
         * @return this builder
         */
        public Builder radius(Double radius) {
            this.radius = radius;
            return this;
        }

        /**
         * Builds the {@link GeofenceRequest} instance.
         *
         * @return the constructed request
         */
        public GeofenceRequest build() {
            return new GeofenceRequest(this);
        }
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getCenterLatitude() {
        return centerLatitude;
    }

    public void setCenterLatitude(Double centerLatitude) {
        this.centerLatitude = centerLatitude;
    }

    public Double getCenterLongitude() {
        return centerLongitude;
    }

    public void setCenterLongitude(Double centerLongitude) {
        this.centerLongitude = centerLongitude;
    }

    public Double getRadius() {
        return radius;
    }

    public void setRadius(Double radius) {
        this.radius = radius;
    }

    @Override
    public String toString() {
        return "GeofenceRequest{name='" + name + '\''
                + ", center=(" + centerLatitude + ", " + centerLongitude + ')'
                + ", radius=" + radius + '}';
    }
}
