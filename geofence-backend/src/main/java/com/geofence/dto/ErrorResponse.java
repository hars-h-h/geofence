package com.geofence.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Standard error response DTO returned by the
 * {@link com.geofence.exception.GlobalExceptionHandler} when an exception
 * is caught during request processing.
 *
 * <p>The {@code details} list is populated for validation errors where
 * multiple constraint violations may be reported at once.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public class ErrorResponse {

    private String message;
    private int status;
    private OffsetDateTime timestamp;
    private List<String> details;

    // ------------------------------------------------------------------ //
    // Constructors
    // ------------------------------------------------------------------ //

    /**
     * Default no-arg constructor for Jackson serialization.
     */
    public ErrorResponse() {
    }

    /**
     * Constructs an {@link ErrorResponse} with a message and HTTP status.
     *
     * @param message human-readable error message
     * @param status  HTTP status code
     */
    public ErrorResponse(String message, int status) {
        this.message = message;
        this.status = status;
        this.timestamp = OffsetDateTime.now();
    }

    /**
     * Constructs an {@link ErrorResponse} with a message, HTTP status, and
     * detailed validation messages.
     *
     * @param message human-readable error message
     * @param status  HTTP status code
     * @param details list of individual validation error descriptions
     */
    public ErrorResponse(String message, int status, List<String> details) {
        this.message = message;
        this.status = status;
        this.timestamp = OffsetDateTime.now();
        this.details = details;
    }

    // ------------------------------------------------------------------ //
    // Getters & Setters
    // ------------------------------------------------------------------ //

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}
