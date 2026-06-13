package com.geofence.observer;

import com.geofence.entity.GeofenceEvent;

/**
 * Observer interface for reacting to geofence boundary-crossing events
 * (Observer pattern).
 *
 * <p>Implementations register interest in {@link GeofenceEvent} instances
 * and are notified whenever a new event is published.  This decouples
 * event producers (e.g. the location service) from consumers (e.g.
 * logging, push notifications, analytics).</p>
 *
 * <p>Concrete observers may also leverage CDI's {@code @Observes}
 * annotation for framework-managed event delivery.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public interface GeofenceEventObserver {

    /**
     * Called when a geofence boundary-crossing event occurs.
     *
     * @param event the event that was triggered
     */
    void onGeofenceEvent(GeofenceEvent event);
}
