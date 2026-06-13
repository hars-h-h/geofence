package com.geofence.repository;

import com.geofence.entity.Geofence;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Geofence} entities providing standard Panache
 * CRUD operations plus custom spatial queries that leverage PostGIS.
 *
 * <p>Spatial columns ({@code center_point}) are managed entirely through
 * native SQL because the JPA entity deliberately does not map them.
 * This keeps the entity POJO-friendly while still enabling metre-accurate
 * distance computations on the WGS-84 ellipsoid via PostGIS
 * {@code geography} type functions.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class GeofenceRepository implements PanacheRepository<Geofence> {

    @Inject
    EntityManager em;

    /**
     * Finds a geofence by its exact name.
     *
     * @param name the geofence name to search for
     * @return an {@link Optional} containing the geofence if found
     */
    public Optional<Geofence> findByName(String name) {
        return find("name", name).firstResultOptional();
    }

    /**
     * Inserts a new geofence using a native SQL query that also populates
     * the {@code center_point} geography column via
     * {@code ST_SetSRID(ST_MakePoint(lng, lat), 4326)::geography}.
     *
     * <p><strong>Important:</strong> {@code ST_MakePoint} takes
     * <em>(longitude, latitude)</em> — <strong>not</strong>
     * {@code (lat, lon)}.</p>
     *
     * @param geofence the geofence to insert (id will be populated on return)
     * @return the persisted geofence with its generated id and timestamps
     */
    @Transactional
    public Geofence insertWithSpatialPoint(Geofence geofence) {
        // Native INSERT so we can populate the geography column atomically
        Long id = (Long) em.createNativeQuery(
                        "INSERT INTO geofences (name, center_latitude, center_longitude, radius, center_point) " +
                                "VALUES (:name, :lat, :lng, :radius, " +
                                "ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography) " +
                                "RETURNING id")
                .setParameter("name", geofence.getName())
                .setParameter("lat", geofence.getCenterLatitude())
                .setParameter("lng", geofence.getCenterLongitude())
                .setParameter("radius", geofence.getRadius())
                .getSingleResult();

        // Flush and refresh to pick up DB-generated defaults (timestamps)
        em.flush();
        Geofence persisted = em.find(Geofence.class, id);
        return persisted;
    }

    /**
     * Finds all geofences whose boundary contains the given point.
     *
     * <p>Uses {@code ST_DWithin(center_point, point, radius)} which
     * returns {@code true} when the distance between the two geographies
     * is less than or equal to the geofence's radius in metres.</p>
     *
     * @param lat latitude of the point in decimal degrees
     * @param lng longitude of the point in decimal degrees
     * @return list of geofences containing the point
     */
    @SuppressWarnings("unchecked")
    public List<Geofence> findGeofencesContainingPoint(double lat, double lng) {
        return em.createNativeQuery(
                        "SELECT g.* FROM geofences g " +
                                "WHERE ST_DWithin(g.center_point, " +
                                "ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, " +
                                "g.radius)",
                        Geofence.class)
                .setParameter("lat", lat)
                .setParameter("lng", lng)
                .getResultList();
    }

    /**
     * Calculates the distance in <strong>metres</strong> between a
     * geofence's centre and the given point using PostGIS
     * {@code ST_Distance} on geography columns.
     *
     * @param geofenceId the id of the geofence
     * @param lat        latitude of the point in decimal degrees
     * @param lng        longitude of the point in decimal degrees
     * @return distance in metres, or {@link Double#MAX_VALUE} if the
     *         geofence does not exist
     */
    public double calculateDistance(Long geofenceId, double lat, double lng) {
        Object result = em.createNativeQuery(
                        "SELECT ST_Distance(g.center_point, " +
                                "ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography) " +
                                "FROM geofences g WHERE g.id = :id")
                .setParameter("id", geofenceId)
                .setParameter("lat", lat)
                .setParameter("lng", lng)
                .getSingleResult();

        return result != null ? ((Number) result).doubleValue() : Double.MAX_VALUE;
    }

    /**
     * Determines whether the given point lies inside a geofence's
     * boundary using PostGIS {@code ST_DWithin}.
     *
     * @param geofenceId the id of the geofence
     * @param lat        latitude of the point in decimal degrees
     * @param lng        longitude of the point in decimal degrees
     * @return {@code true} if the point is within the geofence radius
     */
    public boolean isInsideGeofence(Long geofenceId, double lat, double lng) {
        Object result = em.createNativeQuery(
                        "SELECT ST_DWithin(g.center_point, " +
                                "ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, " +
                                "g.radius) " +
                                "FROM geofences g WHERE g.id = :id")
                .setParameter("id", geofenceId)
                .setParameter("lat", lat)
                .setParameter("lng", lng)
                .getSingleResult();

        return result != null && (Boolean) result;
    }
}
