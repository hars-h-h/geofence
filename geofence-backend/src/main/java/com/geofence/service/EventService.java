package com.geofence.service;

import com.geofence.dto.GeofenceEventResponse;
import java.util.List;

/**
 * Service interface for querying geofence boundary-crossing events.
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public interface EventService {

    /**
     * Retrieves all events associated with a specific geofence.
     *
     * @param geofenceId the geofence id
     * @return list of event response DTOs, newest first
     */
    List<GeofenceEventResponse> getEventsByGeofenceId(Long geofenceId);

    /**
     * Retrieves events for a specific user, limited to the given count.
     *
     * @param userIdentifier the user identifier
     * @param limit          maximum number of events to return
     * @return list of event response DTOs, newest first
     */
    List<GeofenceEventResponse> getEventsByUser(String userIdentifier, int limit);

    /**
     * Retrieves the most recent events across all geofences and users.
     *
     * @param limit maximum number of events to return
     * @return list of event response DTOs, newest first
     */
    List<GeofenceEventResponse> getAllEvents(int limit);
}
