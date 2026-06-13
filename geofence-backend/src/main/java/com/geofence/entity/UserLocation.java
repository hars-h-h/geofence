package com.geofence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

/**
 * JPA entity recording a user's geographic position at a specific moment.
 *
 * <p>Each row in the {@code user_locations} table captures the raw
 * latitude / longitude as well as a PostGIS {@code GEOGRAPHY(POINT, 4326)}
 * column ({@code location_point}).  The spatial column is populated via
 * native SQL in the repository layer and is <em>not</em> mapped in JPA,
 * mirroring the approach used for {@link Geofence#}.</p>
 *
 * <p>User locations are used to determine previous spatial state when
 * detecting geofence boundary crossings (ENTER / EXIT transitions).</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 * @see BaseEntity
 */
@Entity
@Table(name = "user_locations")
public class UserLocation extends BaseEntity {

    /**
     * Identifier for the user (e.g. device ID, username).
     * Defaults to {@code "default-user"} in the database.
     */
    @Column(name = "user_identifier", nullable = false, length = 255)
    private String userIdentifier;

    /**
     * Latitude of the recorded position in decimal degrees (WGS-84).
     */
    @Column(name = "latitude", nullable = false)
    private Double latitude;

    /**
     * Longitude of the recorded position in decimal degrees (WGS-84).
     */
    @Column(name = "longitude", nullable = false)
    private Double longitude;

    /**
     * Timestamp when this position was recorded.  Defaults to
     * {@code NOW()} in the database.
     */
    @Column(name = "recorded_at", insertable = false, updatable = false)
    private OffsetDateTime recordedAt;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor required by JPA.
     */
    public UserLocation() {
        // JPA
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

    /**
     * Returns the user identifier.
     *
     * @return the user identifier string
     */
    public String getUserIdentifier() {
        return userIdentifier;
    }

    /**
     * Sets the user identifier.
     *
     * @param userIdentifier a non-null identifier for the user
     */
    public void setUserIdentifier(String userIdentifier) {
        this.userIdentifier = userIdentifier;
    }

    /**
     * Returns the latitude of this recorded position.
     *
     * @return the latitude in decimal degrees
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Sets the latitude of this recorded position.
     *
     * @param latitude latitude in the range {@code [-90, 90]}
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Returns the longitude of this recorded position.
     *
     * @return the longitude in decimal degrees
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Sets the longitude of this recorded position.
     *
     * @param longitude longitude in the range {@code [-180, 180]}
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Returns the recording timestamp.
     *
     * @return the timestamp when this position was captured
     */
    public OffsetDateTime getRecordedAt() {
        return recordedAt;
    }

    /**
     * Sets the recording timestamp.
     *
     * @param recordedAt the timestamp
     */
    public void setRecordedAt(OffsetDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    @Override
    public String toString() {
        return "UserLocation{id=" + getId()
                + ", user='" + userIdentifier + '\''
                + ", pos=(" + latitude + ", " + longitude + ')'
                + ", at=" + recordedAt
                + '}';
    }
}
