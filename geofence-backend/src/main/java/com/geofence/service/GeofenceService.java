package com.geofence.service;

import com.geofence.dto.GeofenceRequest;
import com.geofence.dto.GeofenceResponse;
import java.util.List;

/**
 * Service interface defining CRUD operations for geofences.
 *
 * <p>Implementations handle persistence, spatial point generation,
 * and entity-to-DTO mapping.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
public interface GeofenceService {

    /**
     * Creates a new circular geofence and persists it with its PostGIS
     * spatial point.
     *
     * @param request the geofence creation request
     * @return the created geofence as a response DTO
     */
    GeofenceResponse createGeofence(GeofenceRequest request);

    /**
     * Retrieves all registered geofences.
     *
     * @return a list of geofence response DTOs
     */
    List<GeofenceResponse> getAllGeofences();

    /**
     * Retrieves a single geofence by its unique identifier.
     *
     * @param id the geofence id
     * @return the matching geofence response DTO
     * @throws com.geofence.exception.GeofenceNotFoundException if not found
     */
    GeofenceResponse getGeofenceById(Long id);

    /**
     * Deletes a geofence by its unique identifier.
     *
     * @param id the geofence id
     * @throws com.geofence.exception.GeofenceNotFoundException if not found
     */
    void deleteGeofence(Long id);
}
