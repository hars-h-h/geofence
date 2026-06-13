package com.geofence.factory;

import com.geofence.entity.EventType;
import com.geofence.entity.Geofence;
import com.geofence.entity.GeofenceEvent;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Factory for creating {@link GeofenceEvent} instances (Factory pattern).
 *
 * <p>Using a factory centralises event construction logic, ensuring that
 * every event is created consistently with all required fields populated.
 * This is especially valuable because:</p>
 * <ul>
 *     <li>Event creation involves multiple related fields that must be
 *         set atomically (geofence, coordinates, distance, user, type).</li>
 *     <li>Future enhancements (e.g. adding severity, metadata, or
 *         notification flags) only require changes in one place.</li>
 *     <li>It simplifies testing — tests can verify that the factory
 *         produces correct events without duplicating construction logic.</li>
 * </ul>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class GeofenceEventFactory {

    /**
     * Creates a new, un-persisted {@link GeofenceEvent}.
     *
     * @param geofence       the geofence that was entered or exited
     * @param eventType      the type of boundary crossing (ENTER or EXIT)
     * @param latitude       the user's latitude at the time of the event
     * @param longitude      the user's longitude at the time of the event
     * @param distance       the user's distance from the geofence centre in metres
     * @param userIdentifier the identifier of the user who triggered the event
     * @return a fully populated (but un-persisted) {@link GeofenceEvent}
     */
    public GeofenceEvent createEvent(Geofence geofence,
                                     EventType eventType,
                                     double latitude,
                                     double longitude,
                                     double distance,
                                     String userIdentifier) {
        GeofenceEvent event = new GeofenceEvent();
        event.setGeofence(geofence);
        event.setEventType(eventType);
        event.setLatitude(latitude);
        event.setLongitude(longitude);
        event.setDistance(distance);
        event.setUserIdentifier(userIdentifier);
        return event;
    }
}
