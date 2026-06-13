package com.geofence.entity;

/**
 * Enumeration representing the type of geofence boundary event.
 *
 * <p>An {@code ENTER} event is triggered when a user crosses from outside
 * a geofence boundary to inside it. An {@code EXIT} event is triggered
 * when the user crosses from inside to outside.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public enum EventType {

    /** The user has entered a geofence boundary. */
    ENTER,

    /** The user has exited a geofence boundary. */
    EXIT
}
