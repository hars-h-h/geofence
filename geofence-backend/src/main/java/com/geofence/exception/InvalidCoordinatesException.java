package com.geofence.exception;

/**
 * Exception thrown when coordinates supplied in a request are outside the
 * valid WGS-84 range (latitude {@code [-90, 90]}, longitude
 * {@code [-180, 180]}).
 *
 * <p>Handled by {@link GlobalExceptionHandler} and mapped to
 * HTTP 400 Bad Request.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class InvalidCoordinatesException extends RuntimeException {

    /**
     * Constructs the exception with a descriptive message.
     *
     * @param message description of the invalid coordinates
     */
    public InvalidCoordinatesException(String message) {
        super(message);
    }
}
