package com.geofence.strategy;

import com.geofence.util.GeoUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

/**
 * Pure-Java implementation of {@link DistanceCalculationStrategy} using the
 * <a href="https://en.wikipedia.org/wiki/Haversine_formula">Haversine
 * formula</a> for great-circle distance on a sphere.
 *
 * <p>This strategy does <strong>not</strong> require PostGIS and can be used
 * as a fallback in environments where the database is unavailable (e.g.
 * unit tests).  Accuracy is typically within 0.3 % of the true geodesic
 * distance for short to medium distances.</p>
 *
 * <p>Named {@code "haversine"} for CDI qualification.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
@Named("haversine")
public class HaversineDistanceStrategy implements DistanceCalculationStrategy {

    /**
     * {@inheritDoc}
     *
     * <p>Uses the Haversine formula:
     * <pre>
     *   a = sin²(Δlat/2) + cos(lat1) · cos(lat2) · sin²(Δlon/2)
     *   c = 2 · atan2(√a, √(1−a))
     *   d = R · c
     * </pre>
     * where R is {@link GeoUtils#EARTH_RADIUS_METERS}.</p>
     */
    @Override
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // Convert decimal degrees to radians
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLatRad = Math.toRadians(lat2 - lat1);
        double deltaLonRad = Math.toRadians(lon2 - lon1);

        // Haversine formula
        double a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLonRad / 2) * Math.sin(deltaLonRad / 2);

        // Angular distance in radians
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return GeoUtils.EARTH_RADIUS_METERS * c;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isWithinRadius(double lat1, double lon1, double lat2, double lon2, double radiusMeters) {
        return calculateDistance(lat1, lon1, lat2, lon2) <= radiusMeters;
    }
}
