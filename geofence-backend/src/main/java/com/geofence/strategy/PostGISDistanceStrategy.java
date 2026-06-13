package com.geofence.strategy;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;

/**
 * PostGIS-backed implementation of {@link DistanceCalculationStrategy}
 * that delegates distance calculations to the database using
 * {@code ST_Distance} on {@code geography} columns for metre-accurate
 * results on the WGS-84 ellipsoid.
 *
 * <p>This strategy requires a running PostgreSQL database with the
 * PostGIS extension enabled.  It executes a lightweight native query
 * per invocation, making it more accurate than the Haversine formula
 * but dependent on database availability.</p>
 *
 * <p>Named {@code "postgis"} for CDI qualification.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
@Named("postgis")
public class PostGISDistanceStrategy implements DistanceCalculationStrategy {

    @Inject
    EntityManager em;

    /**
     * {@inheritDoc}
     *
     * <p>Executes a native SQL query:
     * {@code SELECT ST_Distance(geography1, geography2)} where each
     * geography is constructed with
     * {@code ST_SetSRID(ST_MakePoint(lon, lat), 4326)::geography}.</p>
     */
    @Override
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // ST_MakePoint takes (longitude, latitude) — NOT (lat, lon)
        Object result = em.createNativeQuery(
                        "SELECT ST_Distance(" +
                                "ST_SetSRID(ST_MakePoint(:lon1, :lat1), 4326)::geography, " +
                                "ST_SetSRID(ST_MakePoint(:lon2, :lat2), 4326)::geography)")
                .setParameter("lat1", lat1)
                .setParameter("lon1", lon1)
                .setParameter("lat2", lat2)
                .setParameter("lon2", lon2)
                .getSingleResult();

        return ((Number) result).doubleValue();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Uses {@code ST_DWithin} which is optimised for spatial index
     * usage and short-circuits once the threshold is exceeded.</p>
     */
    @Override
    public boolean isWithinRadius(double lat1, double lon1, double lat2, double lon2, double radiusMeters) {
        // ST_DWithin is index-friendly and avoids computing exact distance
        Object result = em.createNativeQuery(
                        "SELECT ST_DWithin(" +
                                "ST_SetSRID(ST_MakePoint(:lon1, :lat1), 4326)::geography, " +
                                "ST_SetSRID(ST_MakePoint(:lon2, :lat2), 4326)::geography, " +
                                ":radius)")
                .setParameter("lat1", lat1)
                .setParameter("lon1", lon1)
                .setParameter("lat2", lat2)
                .setParameter("lon2", lon2)
                .setParameter("radius", radiusMeters)
                .getSingleResult();

        return (Boolean) result;
    }
}
