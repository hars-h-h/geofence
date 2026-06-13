package com.geofence.exception;

import com.geofence.dto.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global JAX-RS exception handler that translates application and
 * validation exceptions into structured {@link ErrorResponse} JSON
 * bodies with appropriate HTTP status codes.
 *
 * <p>Mapping rules:</p>
 * <ul>
 *     <li>{@link GeofenceNotFoundException} → 404 Not Found</li>
 *     <li>{@link InvalidCoordinatesException} → 400 Bad Request</li>
 *     <li>{@link ConstraintViolationException} → 400 Bad Request
 *         (with individual violation messages in {@code details})</li>
 *     <li>Any other {@link Exception} → 500 Internal Server Error</li>
 * </ul>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class);

    /**
     * Maps the given exception to an HTTP {@link Response} containing
     * an {@link ErrorResponse} body.
     *
     * @param exception the thrown exception
     * @return the JAX-RS response with the appropriate status and body
     */
    @Override
    public Response toResponse(Exception exception) {

        if (exception instanceof GeofenceNotFoundException) {
            LOG.debugf("Geofence not found: %s", exception.getMessage());
            ErrorResponse error = new ErrorResponse(
                    exception.getMessage(),
                    Response.Status.NOT_FOUND.getStatusCode());
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(error)
                    .build();
        }

        if (exception instanceof InvalidCoordinatesException) {
            LOG.debugf("Invalid coordinates: %s", exception.getMessage());
            ErrorResponse error = new ErrorResponse(
                    exception.getMessage(),
                    Response.Status.BAD_REQUEST.getStatusCode());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(error)
                    .build();
        }

        if (exception instanceof ConstraintViolationException cve) {
            // Collect every individual validation violation message
            List<String> details = cve.getConstraintViolations().stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.toList());
            LOG.debugf("Validation failed with %d violation(s)", details.size());
            ErrorResponse error = new ErrorResponse(
                    "Validation failed",
                    Response.Status.BAD_REQUEST.getStatusCode(),
                    details);
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(error)
                    .build();
        }

        // Catch-all for unexpected errors
        LOG.errorf(exception, "Unhandled exception: %s", exception.getMessage());
        ErrorResponse error = new ErrorResponse(
                "An unexpected error occurred",
                Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error)
                .build();
    }
}
