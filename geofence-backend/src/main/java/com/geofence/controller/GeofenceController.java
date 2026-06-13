package com.geofence.controller;

import com.geofence.dto.GeofenceEventResponse;
import com.geofence.dto.GeofenceRequest;
import com.geofence.dto.GeofenceResponse;
import com.geofence.dto.LocationCheckRequest;
import com.geofence.dto.LocationCheckResponse;
import com.geofence.service.EventService;
import com.geofence.service.GeofenceService;
import com.geofence.service.LocationService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.jboss.logging.Logger;

import java.util.List;

/**
 * REST controller exposing all geofencing API endpoints.
 *
 * <p>This controller follows the <strong>Single Responsibility Principle</strong>
 * by handling only HTTP-level concerns (request mapping, status codes,
 * content negotiation).  All business logic is delegated to the injected
 * service interfaces.</p>
 *
 * <h3>Endpoints</h3>
 * <ul>
 *   <li>{@code POST   /api/geofences}          — Create a new geofence</li>
 *   <li>{@code GET    /api/geofences}          — List all geofences</li>
 *   <li>{@code GET    /api/geofences/{id}}     — Get a geofence by ID</li>
 *   <li>{@code DELETE /api/geofences/{id}}     — Delete a geofence</li>
 *   <li>{@code POST   /api/geofences/check}   — Check location against all geofences</li>
 *   <li>{@code GET    /api/geofences/events}   — Get all geofence events</li>
 *   <li>{@code GET    /api/geofences/{id}/events} — Get events for a specific geofence</li>
 * </ul>
 *
 * <h3>Design Decisions</h3>
 * <ul>
 *   <li><strong>Dependency Inversion</strong> — depends on service interfaces,
 *       not concrete implementations.</li>
 *   <li><strong>Interface Segregation</strong> — uses three focused service
 *       interfaces ({@link GeofenceService}, {@link LocationService},
 *       {@link EventService}) instead of a single monolithic service.</li>
 * </ul>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@Path("/api/geofences")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GeofenceController {

    private static final Logger LOG = Logger.getLogger(GeofenceController.class);

    /** Service handling geofence CRUD operations. */
    private final GeofenceService geofenceService;

    /** Service handling location checking and event detection. */
    private final LocationService locationService;

    /** Service handling geofence event queries. */
    private final EventService eventService;

    // ------------------------------------------------------------------ //
    // Constructor Injection
    // ------------------------------------------------------------------ //

    /**
     * CDI constructor injection — preferred over field injection for
     * testability and explicit dependency declaration.
     *
     * @param geofenceService the geofence CRUD service
     * @param locationService the location checking service
     * @param eventService    the event query service
     */
    @Inject
    public GeofenceController(GeofenceService geofenceService,
                              LocationService locationService,
                              EventService eventService) {
        this.geofenceService = geofenceService;
        this.locationService = locationService;
        this.eventService = eventService;
    }

    // ================================================================== //
    //  Geofence CRUD Endpoints
    // ================================================================== //

    /**
     * Creates a new circular geofence.
     *
     * <p>The request body is validated using Jakarta Bean Validation
     * constraints defined on {@link GeofenceRequest}.  On success the
     * newly created geofence is returned with a {@code 201 Created}
     * status.</p>
     *
     * @param request the geofence creation request containing name,
     *                center coordinates, and radius
     * @return HTTP 201 with the created {@link GeofenceResponse}
     */
    @POST
    public Response createGeofence(@Valid GeofenceRequest request) {
        LOG.infof("Creating geofence: %s", request);
        GeofenceResponse response = geofenceService.createGeofence(request);
        LOG.infof("Geofence created with id=%d, name='%s'", response.getId(), response.getName());
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    /**
     * Retrieves all registered geofences.
     *
     * @return HTTP 200 with a list of {@link GeofenceResponse} DTOs
     */
    @GET
    public List<GeofenceResponse> getAllGeofences() {
        LOG.debug("Retrieving all geofences");
        return geofenceService.getAllGeofences();
    }

    /**
     * Retrieves a single geofence by its unique identifier.
     *
     * @param id the geofence ID (path parameter)
     * @return HTTP 200 with the matching {@link GeofenceResponse}
     * @throws com.geofence.exception.GeofenceNotFoundException if not found (→ 404)
     */
    @GET
    @Path("/{id}")
    public GeofenceResponse getGeofenceById(@PathParam("id") Long id) {
        LOG.debugf("Retrieving geofence id=%d", id);
        return geofenceService.getGeofenceById(id);
    }

    /**
     * Deletes a geofence by its unique identifier.
     *
     * <p>Associated events are cascade-deleted by the database
     * foreign key constraint.</p>
     *
     * @param id the geofence ID (path parameter)
     * @return HTTP 204 No Content on success
     * @throws com.geofence.exception.GeofenceNotFoundException if not found (→ 404)
     */
    @DELETE
    @Path("/{id}")
    public Response deleteGeofence(@PathParam("id") Long id) {
        LOG.infof("Deleting geofence id=%d", id);
        geofenceService.deleteGeofence(id);
        LOG.infof("Geofence id=%d deleted", id);
        return Response.noContent().build();
    }

    // ================================================================== //
    //  Location Check Endpoint
    // ================================================================== //

    /**
     * Checks a user's coordinates against all registered geofences.
     *
     * <p>For each geofence the service determines whether the user is
     * {@code INSIDE} or {@code OUTSIDE}.  It also detects state
     * transitions:</p>
     * <ul>
     *   <li>{@code OUTSIDE → INSIDE} = {@code ENTER} event</li>
     *   <li>{@code INSIDE → OUTSIDE} = {@code EXIT} event</li>
     * </ul>
     *
     * <p>ENTER and EXIT events are persisted and published to observers.</p>
     *
     * @param request the location check request containing latitude,
     *                longitude, and an optional user identifier
     * @return HTTP 200 with a {@link LocationCheckResponse} containing
     *         per-geofence results
     */
    @POST
    @Path("/check")
    public LocationCheckResponse checkLocation(@Valid LocationCheckRequest request) {
        LOG.infof("Location check: lat=%.6f, lon=%.6f, user='%s'",
                request.getLatitude(), request.getLongitude(), request.getUserIdentifier());
        LocationCheckResponse response = locationService.checkLocation(request);
        LOG.infof("Location check completed: %d geofence(s) evaluated",
                response.getResults() != null ? response.getResults().size() : 0);
        return response;
    }

    // ================================================================== //
    //  Event Query Endpoints
    // ================================================================== //

    /**
     * Retrieves the most recent geofence events across all geofences.
     *
     * <p>Results are ordered by creation timestamp descending (newest
     * first).  The {@code limit} query parameter controls how many
     * events are returned — defaults to {@code 50}.</p>
     *
     * @param limit maximum number of events to return (default 50)
     * @return HTTP 200 with a list of {@link GeofenceEventResponse} DTOs
     */
    @GET
    @Path("/events")
    public List<GeofenceEventResponse> getAllEvents(
            @QueryParam("limit") @DefaultValue("50") int limit) {
        LOG.debugf("Retrieving all events, limit=%d", limit);
        return eventService.getAllEvents(limit);
    }

    /**
     * Retrieves events associated with a specific geofence, ordered by
     * creation timestamp descending.
     *
     * @param id the geofence ID (path parameter)
     * @return HTTP 200 with a list of {@link GeofenceEventResponse} DTOs
     */
    @GET
    @Path("/{id}/events")
    public List<GeofenceEventResponse> getEventsByGeofenceId(@PathParam("id") Long id) {
        LOG.debugf("Retrieving events for geofence id=%d", id);
        return eventService.getEventsByGeofenceId(id);
    }
}
