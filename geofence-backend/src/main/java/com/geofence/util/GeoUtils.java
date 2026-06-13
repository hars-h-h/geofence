package com.geofence.util;

import com.geofence.exception.InvalidCoordinatesException;

/**
 * Utility class providing geographic coordinate validation and constants.
 *
 * <p>All methods are static; the class cannot be instantiated.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public final class GeoUtils {

    /**
     * Mean radius of the Earth in metres (WGS-84 approximation).
     * Used by the Haversine formula for great-circle distance calculations.
     */
    public static final double EARTH_RADIUS_METERS = 6_371_000.0;

    /** Minimum valid latitude value in decimal degrees. */
    private static final double MIN_LATITUDE = -90.0;

    /** Maximum valid latitude value in decimal degrees. */
    private static final double MAX_LATITUDE = 90.0;

    /** Minimum valid longitude value in decimal degrees. */
    private static final double MIN_LONGITUDE = -180.0;

    /** Maximum valid longitude value in decimal degrees. */
    private static final double MAX_LONGITUDE = 180.0;

    /**
     * Private constructor to prevent instantiation.
     */
    private GeoUtils() {
        throw new UnsupportedOperationException("Utility class — do not instantiate");
    }

    /**
     * Validates that the given latitude and longitude are within the
     * WGS-84 coordinate bounds.
     *
     * @param lat latitude in decimal degrees
     * @param lon longitude in decimal degrees
     * @throws InvalidCoordinatesException if either value is out of range
     */
    public static void validateCoordinates(double lat, double lon) {
        if (!isValidLatitude(lat)) {
            throw new InvalidCoordinatesException(
                    "Latitude must be between " + MIN_LATITUDE + " and " + MAX_LATITUDE
                            + ", but was: " + lat);
        }
        if (!isValidLongitude(lon)) {
            throw new InvalidCoordinatesException(
                    "Longitude must be between " + MIN_LONGITUDE + " and " + MAX_LONGITUDE
                            + ", but was: " + lon);
        }
    }

    /**
     * Checks whether the given latitude is within the valid range
     * {@code [-90, 90]}.
     *
     * @param lat latitude in decimal degrees
     * @return {@code true} if valid, {@code false} otherwise
     */
    public static boolean isValidLatitude(double lat) {
        return lat >= MIN_LATITUDE && lat <= MAX_LATITUDE;
    }

    /**
     * Checks whether the given longitude is within the valid range
     * {@code [-180, 180]}.
     *
     * @param lon longitude in decimal degrees
     * @return {@code true} if valid, {@code false} otherwise
     */
    public static boolean isValidLongitude(double lon) {
        return lon >= MIN_LONGITUDE && lon <= MAX_LONGITUDE;
    }
}
