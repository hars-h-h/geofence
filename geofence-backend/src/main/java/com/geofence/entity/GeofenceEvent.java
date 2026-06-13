package com.geofence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

/**
 * JPA entity representing a geofence boundary-crossing event.
 *
 * <p>An event is created whenever the system detects that a user has
 * transitioned from <em>outside</em> a geofence to <em>inside</em>
 * ({@link EventType#ENTER}) or vice-versa ({@link EventType#EXIT}).
 * The event records the user's coordinates and distance from the
 * geofence centre at the moment of detection.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 * @see Geofence
 * @see EventType
 * @see BaseEntity
 */
@Entity
@Table(name = "geofence_events")
public class GeofenceEvent extends BaseEntity {

    /**
     * The geofence that was entered or exited.
     * Loaded lazily to avoid unnecessary joins on bulk queries.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "geofence_id", nullable = false)
    private Geofence geofence;

    /**
     * Identifier of the user who triggered this event.
     */
    @Column(name = "user_identifier", nullable = false, length = 255)
    private String userIdentifier;

    /**
     * Whether this event represents an ENTER or EXIT transition.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 10)
    private EventType eventType;

    /**
     * Latitude of the user at the time of the event (decimal degrees, WGS-84).
     */
    @Column(name = "latitude", nullable = false)
    private Double latitude;

    /**
     * Longitude of the user at the time of the event (decimal degrees, WGS-84).
     */
    @Column(name = "longitude", nullable = false)
    private Double longitude;

    /**
     * Distance in <strong>metres</strong> from the user's position to the
     * geofence centre at the time of detection.
     */
    @Column(name = "distance", nullable = false)
    private Double distance;

    /**
     * Timestamp when the event was created.  Defaults to {@code NOW()} in
     * the database.
     */
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor required by JPA.
     */
    public GeofenceEvent() {
        // JPA
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

    /**
     * Returns the associated geofence.
     *
     * @return the geofence entity
     */
    public Geofence getGeofence() {
        return geofence;
    }

    /**
     * Sets the associated geofence.
     *
     * @param geofence the geofence entity
     */
    public void setGeofence(Geofence geofence) {
        this.geofence = geofence;
    }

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
     * @param userIdentifier a non-null user identifier
     */
    public void setUserIdentifier(String userIdentifier) {
        this.userIdentifier = userIdentifier;
    }

    /**
     * Returns the event type (ENTER or EXIT).
     *
     * @return the {@link EventType}
     */
    public EventType getEventType() {
        return eventType;
    }

    /**
     * Sets the event type.
     *
     * @param eventType ENTER or EXIT
     */
    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    /**
     * Returns the user's latitude at the time of the event.
     *
     * @return latitude in decimal degrees
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Sets the user's latitude at the time of the event.
     *
     * @param latitude latitude in decimal degrees
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Returns the user's longitude at the time of the event.
     *
     * @return longitude in decimal degrees
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Sets the user's longitude at the time of the event.
     *
     * @param longitude longitude in decimal degrees
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Returns the distance from the user to the geofence centre in metres.
     *
     * @return the distance in metres
     */
    public Double getDistance() {
        return distance;
    }

    /**
     * Sets the distance from the user to the geofence centre.
     *
     * @param distance the distance in metres
     */
    public void setDistance(Double distance) {
        this.distance = distance;
    }

    /**
     * Returns the event creation timestamp.
     *
     * @return the creation timestamp
     */
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the event creation timestamp.
     *
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "GeofenceEvent{id=" + getId()
                + ", geofenceId=" + (geofence != null ? geofence.getId() : "null")
                + ", user='" + userIdentifier + '\''
                + ", type=" + eventType
                + ", distance=" + distance
                + '}';
    }
}
