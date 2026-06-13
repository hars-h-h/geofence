package com.geofence.observer;

import com.geofence.entity.GeofenceEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

/**
 * Concrete observer that logs geofence boundary-crossing events.
 *
 * <p>Implements {@link GeofenceEventObserver} for programmatic usage
 * and also uses the CDI {@link Observes} annotation so the container
 * delivers events automatically.</p>
 *
 * <p>This observer logs key event details at INFO level, providing an
 * audit trail and a clear console indication during development and
 * testing.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class LoggingEventObserver implements GeofenceEventObserver {

    private static final Logger LOG = Logger.getLogger(LoggingEventObserver.class);

    /**
     * {@inheritDoc}
     *
     * <p>Programmatic entry point — delegates to {@link #logEvent}.</p>
     */
    @Override
    public void onGeofenceEvent(GeofenceEvent event) {
        logEvent(event);
    }

    /**
     * CDI event observer method — called automatically by the container
     * when a {@link GeofenceEvent} is fired via
     * {@link GeofenceEventPublisher#publish(GeofenceEvent)}.
     *
     * @param event the fired geofence event
     */
    public void onCdiEvent(@Observes GeofenceEvent event) {
        logEvent(event);
    }

    /**
     * Logs the event details including geofence name, event type,
     * user coordinates, and distance from the geofence centre.
     *
     * @param event the event to log
     */
    private void logEvent(GeofenceEvent event) {
        LOG.infof(
                "Geofence Event [%s] — Geofence: '%s' (id=%d), User: '%s', "
                        + "Coordinates: (%.6f, %.6f), Distance: %.2f m",
                event.getEventType(),
                event.getGeofence() != null ? event.getGeofence().getName() : "unknown",
                event.getGeofence() != null ? event.getGeofence().getId() : -1,
                event.getUserIdentifier(),
                event.getLatitude(),
                event.getLongitude(),
                event.getDistance());
    }
}
