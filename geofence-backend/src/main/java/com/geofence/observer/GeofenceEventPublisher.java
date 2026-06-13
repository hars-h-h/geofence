package com.geofence.observer;

import com.geofence.entity.GeofenceEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;

/**
 * CDI-based publisher that fires {@link GeofenceEvent} instances to all
 * registered observers using the CDI event mechanism.
 *
 * <p>This class acts as the <em>Subject</em> in the Observer pattern,
 * decoupling the event source (location service) from event consumers
 * (loggers, notifiers, analytics, etc.).</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class GeofenceEventPublisher {

    /**
     * CDI event channel for {@link GeofenceEvent} instances.
     */
    @Inject
    Event<GeofenceEvent> eventBus;

    /**
     * Publishes a geofence event to all CDI observers.
     *
     * <p>Any bean with a method annotated
     * {@code void onEvent(@Observes GeofenceEvent e)} will receive
     * the event synchronously.</p>
     *
     * @param event the geofence event to publish
     */
    public void publish(GeofenceEvent event) {
        eventBus.fire(event);
    }
}
