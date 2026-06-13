package com.geofence.strategy;

/**
 * Strategy interface for computing the distance between two geographic
 * coordinates and determining containment within a radius.
 *
 * <p>Implementations may use different algorithms — for example a pure-Java
 * Haversine formula or a PostGIS-backed calculation — allowing the
 * application to swap strategies at runtime or test time without changing
 * calling code (Strategy pattern).</p>
 *
 * <p>This interface is designed with the <strong>Open/Closed Principle</strong>
 * in mind: future geometry types (e.g. polygon geofences) can be supported
 * by introducing new strategy implementations without modifying existing
 * ones.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public interface DistanceCalculationStrategy {

    /**
     * Calculates the distance in <strong>metres</strong> between two
     * WGS-84 coordinates.
     *
     * @param lat1 latitude of the first point in decimal degrees
     * @param lon1 longitude of the first point in decimal degrees
     * @param lat2 latitude of the second point in decimal degrees
     * @param lon2 longitude of the second point in decimal degrees
     * @return the distance in metres
     */
    double calculateDistance(double lat1, double lon1, double lat2, double lon2);

    /**
     * Determines whether two WGS-84 coordinates are within the specified
     * radius of each other.
     *
     * @param lat1         latitude of the first point in decimal degrees
     * @param lon1         longitude of the first point in decimal degrees
     * @param lat2         latitude of the second point in decimal degrees
     * @param lon2         longitude of the second point in decimal degrees
     * @param radiusMeters the maximum allowed distance in metres
     * @return {@code true} if the distance is ≤ {@code radiusMeters}
     */
    boolean isWithinRadius(double lat1, double lon1, double lat2, double lon2, double radiusMeters);
}
