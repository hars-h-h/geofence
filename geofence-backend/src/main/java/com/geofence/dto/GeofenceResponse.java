package com.geofence.dto;

import java.time.OffsetDateTime;

/**
 * Response DTO representing a geofence returned to API consumers.
 *
 * <p>Instances are created via the static {@link #builder()} method
 * to keep construction readable when multiple optional fields are
 * involved.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class GeofenceResponse {

    private Long id;
    private String name;
    private Double centerLatitude;
    private Double centerLongitude;
    private Double radius;
    private OffsetDateTime createdAt;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor for Jackson serialization.
     */
    public GeofenceResponse() {
    }

    private GeofenceResponse(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.centerLatitude = builder.centerLatitude;
        this.centerLongitude = builder.centerLongitude;
        this.radius = builder.radius;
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
     * Fluent builder for {@link GeofenceResponse}.
     */
    public static final class Builder {
        private Long id;
        private String name;
        private Double centerLatitude;
        private Double centerLongitude;
        private Double radius;
        private OffsetDateTime createdAt;

        private Builder() {
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder centerLatitude(Double centerLatitude) {
            this.centerLatitude = centerLatitude;
            return this;
        }

        public Builder centerLongitude(Double centerLongitude) {
            this.centerLongitude = centerLongitude;
            return this;
        }

        public Builder radius(Double radius) {
            this.radius = radius;
            return this;
        }

        public Builder createdAt(OffsetDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        /**
         * Builds the {@link GeofenceResponse} instance.
         *
         * @return the constructed response
         */
        public GeofenceResponse build() {
            return new GeofenceResponse(this);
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

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
