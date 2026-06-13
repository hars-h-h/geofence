package com.geofence.service;

import com.geofence.dto.LocationCheckRequest;
import com.geofence.dto.LocationCheckResponse;

/**
 * Service interface for checking a user's location against all registered
 * geofences and detecting boundary-crossing events.
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public interface LocationService {

    /**
     * Checks the given coordinates against every registered geofence,
     * determines the user's spatial relationship (INSIDE / OUTSIDE)
     * and detects any state transitions (ENTER / EXIT).
     *
     * <p>For each transition, a {@link com.geofence.entity.GeofenceEvent}
     * is created, persisted, and published to observers.  The user's
     * new location is also recorded.</p>
     *
     * @param request the location check request containing coordinates
     *                and optional user identifier
     * @return a response containing per-geofence results
     */
    LocationCheckResponse checkLocation(LocationCheckRequest request);
}
