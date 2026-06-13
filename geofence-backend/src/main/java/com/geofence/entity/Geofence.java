package com.geofence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

/**
 * JPA entity representing a circular geofence boundary.
 *
 * <p>A geofence is defined by a centre coordinate (latitude / longitude)
 * and a radius in <strong>metres</strong>.  The corresponding
 * {@code center_point} column in the database is a PostGIS
 * {@code GEOGRAPHY(POINT, 4326)} value that is populated via native SQL
 * in the repository layer; it is <em>not</em> mapped as a JPA field because
 * all spatial operations are executed through native PostGIS queries
 * (e.g. {@code ST_DWithin}, {@code ST_Distance}).</p>
 *
 * <p>This design keeps the entity POJO-friendly while still leveraging
 * PostGIS for metre-accurate distance calculations on the WGS-84
 * ellipsoid.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 * @see BaseEntity
 */
@Entity
@Table(name = "geofences")
public class Geofence extends BaseEntity {

    /**
     * Human-readable name for the geofence (e.g. "Office", "Home").
     */
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    /**
     * Latitude of the geofence centre in decimal degrees (WGS-84).
     * Valid range: {@code -90.0} to {@code 90.0}.
     */
    @Column(name = "center_latitude", nullable = false)
    private Double centerLatitude;

    /**
     * Longitude of the geofence centre in decimal degrees (WGS-84).
     * Valid range: {@code -180.0} to {@code 180.0}.
     */
    @Column(name = "center_longitude", nullable = false)
    private Double centerLongitude;

    /**
     * Radius of the circular geofence boundary in <strong>metres</strong>.
     */
    @Column(name = "radius", nullable = false)
    private Double radius;

    /**
     * Timestamp when the geofence was created.  Defaults to {@code NOW()}
     * in the database if not explicitly set.
     */
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    /**
     * Timestamp when the geofence was last updated.  Defaults to
     * {@code NOW()} in the database if not explicitly set.
     */
    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor required by JPA.
     */
    public Geofence() {
        // JPA
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

    /**
     * Returns the name of this geofence.
     *
     * @return the geofence name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of this geofence.
     *
     * @param name the geofence name, must not be blank
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the centre latitude in decimal degrees.
     *
     * @return the centre latitude
     */
    public Double getCenterLatitude() {
        return centerLatitude;
    }

    /**
     * Sets the centre latitude in decimal degrees.
     *
     * @param centerLatitude latitude value in the range {@code [-90, 90]}
     */
    public void setCenterLatitude(Double centerLatitude) {
        this.centerLatitude = centerLatitude;
    }

    /**
     * Returns the centre longitude in decimal degrees.
     *
     * @return the centre longitude
     */
    public Double getCenterLongitude() {
        return centerLongitude;
    }

    /**
     * Sets the centre longitude in decimal degrees.
     *
     * @param centerLongitude longitude value in the range {@code [-180, 180]}
     */
    public void setCenterLongitude(Double centerLongitude) {
        this.centerLongitude = centerLongitude;
    }

    /**
     * Returns the radius of the geofence in metres.
     *
     * @return the radius in metres
     */
    public Double getRadius() {
        return radius;
    }

    /**
     * Sets the radius of the geofence in metres.
     *
     * @param radius the radius, must be positive
     */
    public void setRadius(Double radius) {
        this.radius = radius;
    }

    /**
     * Returns the creation timestamp.
     *
     * @return the creation timestamp
     */
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp.
     *
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns the last-updated timestamp.
     *
     * @return the last-updated timestamp
     */
    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last-updated timestamp.
     *
     * @param updatedAt the last-updated timestamp
     */
    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Geofence{id=" + getId()
                + ", name='" + name + '\''
                + ", center=(" + centerLatitude + ", " + centerLongitude + ')'
                + ", radius=" + radius
                + '}';
    }
}
