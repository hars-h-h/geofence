package com.geofence.entity;

/**
 * Enumeration representing the current spatial relationship between a user
 * and a geofence boundary.
 *
 * <p>This is used in location-check results to communicate both the current
 * state and any transition that has occurred:</p>
 * <ul>
 *     <li>{@code INSIDE}  — user is within the geofence and was already inside (no transition)</li>
 *     <li>{@code OUTSIDE} — user is outside the geofence and was already outside (no transition)</li>
 *     <li>{@code ENTER}   — user has just crossed from outside to inside</li>
 *     <li>{@code EXIT}    — user has just crossed from inside to outside</li>
 * </ul>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public enum GeofenceStatus {

    /** User is inside the geofence and was previously inside as well. */
    INSIDE,

    /** User is outside the geofence and was previously outside as well. */
    OUTSIDE,

    /** User has just entered the geofence (transition from OUTSIDE → INSIDE). */
    ENTER,

    /** User has just exited the geofence (transition from INSIDE → OUTSIDE). */
    EXIT
}
