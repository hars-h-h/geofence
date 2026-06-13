package com.geofence.service.impl;

import com.geofence.dto.GeofenceRequest;
import com.geofence.dto.GeofenceResponse;
import com.geofence.entity.Geofence;
import com.geofence.exception.GeofenceNotFoundException;
import com.geofence.mapper.GeofenceMapper;
import com.geofence.repository.GeofenceRepository;
import com.geofence.service.GeofenceService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * Default implementation of {@link GeofenceService}.
 *
 * <p>Handles geofence CRUD operations, delegating persistence to
 * {@link GeofenceRepository} (which manages the PostGIS spatial column
 * via native SQL) and entity/DTO mapping to {@link GeofenceMapper}.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class GeofenceServiceImpl implements GeofenceService {

    private static final Logger LOG = Logger.getLogger(GeofenceServiceImpl.class);

    private final GeofenceRepository geofenceRepository;
    private final GeofenceMapper geofenceMapper;

    @Inject
    public GeofenceServiceImpl(GeofenceRepository geofenceRepository,
                               GeofenceMapper geofenceMapper) {
        this.geofenceRepository = geofenceRepository;
        this.geofenceMapper = geofenceMapper;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The geofence is inserted using a native SQL query that
     * atomically populates the {@code center_point} geography column.</p>
     */
    @Override
    @Transactional
    public GeofenceResponse createGeofence(GeofenceRequest request) {
        LOG.debugf("Creating geofence: %s", request);

        Geofence entity = geofenceMapper.toEntity(request);
        // Use native INSERT to populate the PostGIS geography column
        Geofence persisted = geofenceRepository.insertWithSpatialPoint(entity);

        LOG.infof("Created geofence id=%d, name='%s'", persisted.getId(), persisted.getName());
        return geofenceMapper.toResponse(persisted);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<GeofenceResponse> getAllGeofences() {
        LOG.debug("Retrieving all geofences");
        List<Geofence> geofences = geofenceRepository.listAll();
        return geofenceMapper.toResponseList(geofences);
    }

    /**
     * {@inheritDoc}
     *
     * @throws GeofenceNotFoundException if no geofence exists with the given id
     */
    @Override
    public GeofenceResponse getGeofenceById(Long id) {
        LOG.debugf("Retrieving geofence id=%d", id);
        Geofence geofence = geofenceRepository.findByIdOptional(id)
                .orElseThrow(() -> new GeofenceNotFoundException(id));
        return geofenceMapper.toResponse(geofence);
    }

    /**
     * {@inheritDoc}
     *
     * @throws GeofenceNotFoundException if no geofence exists with the given id
     */
    @Override
    @Transactional
    public void deleteGeofence(Long id) {
        LOG.debugf("Deleting geofence id=%d", id);
        Geofence geofence = geofenceRepository.findByIdOptional(id)
                .orElseThrow(() -> new GeofenceNotFoundException(id));
        geofenceRepository.delete(geofence);
        LOG.infof("Deleted geofence id=%d, name='%s'", id, geofence.getName());
    }
}
