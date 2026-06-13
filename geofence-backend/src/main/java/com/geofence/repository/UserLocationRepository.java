package com.geofence.repository;

import com.geofence.entity.UserLocation;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.Optional;

/**
 * Repository for {@link UserLocation} entities providing persistence
 * with spatial point population and lookup of the most recent location
 * for a given user.
 *
 * <p>The {@code location_point} geography column is populated via a
 * native SQL INSERT to keep the JPA entity free of PostGIS type
 * dependencies.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class UserLocationRepository implements PanacheRepository<UserLocation> {

    @Inject
    EntityManager em;

    /**
     * Persists a new user location record, including the PostGIS
     * {@code location_point} geography column via a native SQL INSERT.
     *
     * <p><strong>Important:</strong> {@code ST_MakePoint} takes
     * <em>(longitude, latitude)</em>.</p>
     *
     * @param location the user location to persist
     * @return the persisted entity with its generated id and timestamp
     */
    @Transactional
    public UserLocation persistWithSpatialPoint(UserLocation location) {
        Long id = (Long) em.createNativeQuery(
                        "INSERT INTO user_locations (user_identifier, latitude, longitude, location_point) " +
                                "VALUES (:userId, :lat, :lng, " +
                                "ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography) " +
                                "RETURNING id")
                .setParameter("userId", location.getUserIdentifier())
                .setParameter("lat", location.getLatitude())
                .setParameter("lng", location.getLongitude())
                .getSingleResult();

        em.flush();
        return em.find(UserLocation.class, id);
    }

    /**
     * Retrieves the most recent location record for the specified user,
     * ordered by {@code recorded_at DESC}.
     *
     * @param userIdentifier the user whose latest location is requested
     * @return an {@link Optional} containing the latest location, or
     *         empty if no records exist for this user
     */
    public Optional<UserLocation> findLatestByUser(String userIdentifier) {
        return find("userIdentifier = ?1 ORDER BY recordedAt DESC", userIdentifier)
                .firstResultOptional();
    }
}
