package com.geofence.service.impl;

import com.geofence.dto.LocationCheckRequest;
import com.geofence.dto.LocationCheckResponse;
import com.geofence.dto.LocationCheckResult;
import com.geofence.entity.EventType;
import com.geofence.entity.Geofence;
import com.geofence.entity.GeofenceEvent;
import com.geofence.entity.GeofenceStatus;
import com.geofence.entity.UserLocation;
import com.geofence.factory.GeofenceEventFactory;
import com.geofence.observer.GeofenceEventPublisher;
import com.geofence.repository.GeofenceEventRepository;
import com.geofence.repository.GeofenceRepository;
import com.geofence.repository.UserLocationRepository;
import com.geofence.strategy.DistanceCalculationStrategy;
import com.geofence.util.GeoUtils;
import com.geofence.service.LocationService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core implementation of {@link LocationService} responsible for:
 * <ol>
 *     <li>Computing the distance from a user's position to every registered geofence</li>
 *     <li>Determining whether the user is inside or outside each geofence</li>
 *     <li>Detecting state transitions (ENTER / EXIT) by comparing current state
 *         with the user's most recent event for each geofence</li>
 *     <li>Creating, persisting, and publishing events for any transitions</li>
 *     <li>Recording the user's new location</li>
 * </ol>
 *
 * <p>Distance calculations are delegated to a {@link DistanceCalculationStrategy}
 * (by default the Haversine strategy, which requires no database call).
 * Event creation uses the {@link GeofenceEventFactory} (Factory pattern)
 * and notifications are dispatched via {@link GeofenceEventPublisher}
 * (Observer pattern).</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class LocationServiceImpl implements LocationService {

    private static final Logger LOG = Logger.getLogger(LocationServiceImpl.class);

    /** Default user identifier when the client does not specify one. */
    private static final String DEFAULT_USER = "default-user";

    private final GeofenceRepository geofenceRepository;
    private final UserLocationRepository userLocationRepository;
    private final GeofenceEventRepository geofenceEventRepository;
    private final GeofenceEventFactory eventFactory;
    private final GeofenceEventPublisher eventPublisher;
    private final DistanceCalculationStrategy distanceStrategy;

    @Inject
    public LocationServiceImpl(GeofenceRepository geofenceRepository,
                               UserLocationRepository userLocationRepository,
                               GeofenceEventRepository geofenceEventRepository,
                               GeofenceEventFactory eventFactory,
                               GeofenceEventPublisher eventPublisher,
                               @Named("haversine") DistanceCalculationStrategy distanceStrategy) {
        this.geofenceRepository = geofenceRepository;
        this.userLocationRepository = userLocationRepository;
        this.geofenceEventRepository = geofenceEventRepository;
        this.eventFactory = eventFactory;
        this.eventPublisher = eventPublisher;
        this.distanceStrategy = distanceStrategy;
    }

    /**
     * {@inheritDoc}
     *
     * <h3>State Transition Logic</h3>
     * <p>For each geofence the algorithm determines the <em>previous</em>
     * state by looking up the most recent {@link GeofenceEvent} for the
     * user + geofence combination.  If no previous event exists, the user
     * is assumed to have been <strong>OUTSIDE</strong>.</p>
     *
     * <table>
     *     <tr><th>Previous</th><th>Current</th><th>Result</th></tr>
     *     <tr><td>OUTSIDE</td><td>INSIDE</td><td>ENTER (event created)</td></tr>
     *     <tr><td>INSIDE</td><td>OUTSIDE</td><td>EXIT (event created)</td></tr>
     *     <tr><td>OUTSIDE</td><td>OUTSIDE</td><td>OUTSIDE (no event)</td></tr>
     *     <tr><td>INSIDE</td><td>INSIDE</td><td>INSIDE (no event)</td></tr>
     * </table>
     */
    @Override
    @Transactional
    public LocationCheckResponse checkLocation(LocationCheckRequest request) {
        double lat = request.getLatitude();
        double lon = request.getLongitude();

        // Validate coordinates defensively (Bean Validation covers the DTO,
        // but this guards against programmatic callers)
        GeoUtils.validateCoordinates(lat, lon);

        // Resolve user identifier, defaulting if blank or null
        String userId = (request.getUserIdentifier() != null
                && !request.getUserIdentifier().isBlank())
                ? request.getUserIdentifier()
                : DEFAULT_USER;

        LOG.debugf("Checking location for user '%s' at (%.6f, %.6f)", userId, lat, lon);

        // 1. Retrieve all geofences
        List<Geofence> geofences = geofenceRepository.listAll();
        List<LocationCheckResult> results = new ArrayList<>();
        OffsetDateTime now = OffsetDateTime.now();

        // 2. Evaluate each geofence
        for (Geofence geofence : geofences) {
            // Calculate distance from user to geofence centre (in metres)
            double distance = distanceStrategy.calculateDistance(
                    lat, lon,
                    geofence.getCenterLatitude(), geofence.getCenterLongitude());

            // Determine current spatial state
            boolean currentlyInside = distance <= geofence.getRadius();

            // 3. Determine previous state from the last recorded event
            boolean previouslyInside = determinePreviousState(userId, geofence.getId());

            // 4. Detect state transition
            GeofenceStatus status = resolveStatus(previouslyInside, currentlyInside);

            // 5. If a transition occurred, create and persist an event
            if (status == GeofenceStatus.ENTER || status == GeofenceStatus.EXIT) {
                EventType eventType = (status == GeofenceStatus.ENTER)
                        ? EventType.ENTER
                        : EventType.EXIT;

                GeofenceEvent event = eventFactory.createEvent(
                        geofence, eventType, lat, lon, distance, userId);

                geofenceEventRepository.persist(event);
                LOG.infof("State transition: %s for geofence '%s', user '%s', distance=%.2f m",
                        eventType, geofence.getName(), userId, distance);

                // Publish event to CDI observers
                eventPublisher.publish(event);
            }

            // 6. Build result for this geofence
            LocationCheckResult result = LocationCheckResult.builder()
                    .geofenceId(geofence.getId())
                    .geofenceName(geofence.getName())
                    .status(status)
                    .distance(Math.round(distance * 100.0) / 100.0) // round to 2 decimal places
                    .isInside(currentlyInside)
                    .timestamp(now)
                    .build();

            results.add(result);
        }

        // 7. Persist the user's new location
        UserLocation userLocation = new UserLocation();
        userLocation.setUserIdentifier(userId);
        userLocation.setLatitude(lat);
        userLocation.setLongitude(lon);
        userLocationRepository.persistWithSpatialPoint(userLocation);

        // 8. Build and return the aggregate response
        return LocationCheckResponse.builder()
                .results(results)
                .latitude(lat)
                .longitude(lon)
                .timestamp(now)
                .build();
    }

    /**
     * Determines the user's previous spatial state relative to a geofence
     * by looking up the most recent event for the user + geofence pair.
     *
     * <p>If no prior event exists the user is assumed to have been
     * <strong>OUTSIDE</strong> the geofence.</p>
     *
     * @param userId     the user identifier
     * @param geofenceId the geofence id
     * @return {@code true} if the user was previously inside
     */
    private boolean determinePreviousState(String userId, Long geofenceId) {
        GeofenceEvent lastEvent = geofenceEventRepository
                .findLatestByUserAndGeofence(userId, geofenceId);

        if (lastEvent == null) {
            // No previous event recorded — assume OUTSIDE
            return false;
        }

        // If the last event was ENTER, the user was inside;
        // if EXIT, the user was outside.
        return lastEvent.getEventType() == EventType.ENTER;
    }

    /**
     * Resolves the {@link GeofenceStatus} based on the transition from
     * the previous state to the current state.
     *
     * @param previouslyInside whether the user was inside before
     * @param currentlyInside  whether the user is inside now
     * @return the resolved status / transition
     */
    private GeofenceStatus resolveStatus(boolean previouslyInside, boolean currentlyInside) {
        if (!previouslyInside && currentlyInside) {
            return GeofenceStatus.ENTER;   // Crossed boundary inward
        } else if (previouslyInside && !currentlyInside) {
            return GeofenceStatus.EXIT;    // Crossed boundary outward
        } else if (currentlyInside) {
            return GeofenceStatus.INSIDE;  // Remained inside
        } else {
            return GeofenceStatus.OUTSIDE; // Remained outside
        }
    }
}
