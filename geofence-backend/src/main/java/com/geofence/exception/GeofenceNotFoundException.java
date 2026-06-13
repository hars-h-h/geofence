package com.geofence.exception;

/**
 * Exception thrown when a geofence with the requested identifier
 * cannot be found in the database.
 *
 * <p>Handled by {@link GlobalExceptionHandler} and mapped to
 * HTTP 404 Not Found.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class GeofenceNotFoundException extends RuntimeException {

    /**
     * Constructs the exception with a message identifying the missing
     * geofence by its id.
     *
     * @param id the geofence id that was not found
     */
    public GeofenceNotFoundException(Long id) {
        super("Geofence not found with id: " + id);
    }
}
