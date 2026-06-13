package com.geofence.repository;

import com.geofence.entity.GeofenceEvent;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/**
 * Repository for {@link GeofenceEvent} entities providing query methods
 * for retrieving geofence boundary-crossing events filtered by geofence,
 * user, or recency.
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class GeofenceEventRepository implements PanacheRepository<GeofenceEvent> {

    /**
     * Finds all events for a specific geofence, ordered by creation
     * timestamp descending (most recent first).
     *
     * @param geofenceId the id of the geofence
     * @return list of events, newest first
     */
    public List<GeofenceEvent> findByGeofenceId(Long geofenceId) {
        return list("geofence.id = ?1 ORDER BY createdAt DESC", geofenceId);
    }

    /**
     * Finds all events for a specific geofence, ordered by creation
     * timestamp descending.  Alias for {@link #findByGeofenceId(Long)}.
     *
     * @param geofenceId the id of the geofence
     * @return list of events, newest first
     */
    public List<GeofenceEvent> findByGeofenceIdOrderByCreatedAtDesc(Long geofenceId) {
        return findByGeofenceId(geofenceId);
    }

    /**
     * Finds all events triggered by a specific user, ordered by creation
     * timestamp descending.
     *
     * @param userIdentifier the user identifier
     * @return list of events, newest first
     */
    public List<GeofenceEvent> findByUserIdentifier(String userIdentifier) {
        return list("userIdentifier = ?1 ORDER BY createdAt DESC", userIdentifier);
    }

    /**
     * Finds the most recent events across all geofences and users,
     * limited to the specified count.
     *
     * @param limit maximum number of events to return
     * @return list of the most recent events
     */
    public List<GeofenceEvent> findLatestEvents(int limit) {
        return find("ORDER BY createdAt DESC")
                .page(0, limit)
                .list();
    }

    /**
     * Finds the latest event for a specific user–geofence combination.
     *
     * <p>This is used by the location service to determine the user's
     * previous state (INSIDE or OUTSIDE) relative to a geofence for
     * state-transition detection.</p>
     *
     * @param userIdentifier the user identifier
     * @param geofenceId     the geofence id
     * @return the most recent event, or {@code null} if none exists
     */
    public GeofenceEvent findLatestByUserAndGeofence(String userIdentifier, Long geofenceId) {
        return find("userIdentifier = ?1 AND geofence.id = ?2 ORDER BY createdAt DESC",
                userIdentifier, geofenceId)
                .firstResult();
    }
}
