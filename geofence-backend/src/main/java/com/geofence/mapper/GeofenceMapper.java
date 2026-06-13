package com.geofence.mapper;

import com.geofence.dto.GeofenceRequest;
import com.geofence.dto.GeofenceResponse;
import com.geofence.entity.Geofence;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CDI-managed mapper responsible for converting between {@link Geofence}
 * entities and their corresponding DTOs.
 *
 * <p>Centralising mapping logic in a dedicated bean keeps controllers
 * and services free from low-level field-copy boilerplate and makes
 * it straightforward to adjust mappings if the entity or DTO evolves.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class GeofenceMapper {

    /**
     * Converts a {@link GeofenceRequest} DTO into a new, un-persisted
     * {@link Geofence} entity.
     *
     * <p>The returned entity does <strong>not</strong> have an
     * {@code id} or timestamp values; those are assigned during
     * persistence.</p>
     *
     * @param request the incoming request DTO, must not be {@code null}
     * @return a new {@link Geofence} entity populated from the request
     */
    public Geofence toEntity(GeofenceRequest request) {
        Geofence entity = new Geofence();
        entity.setName(request.getName());
        entity.setCenterLatitude(request.getCenterLatitude());
        entity.setCenterLongitude(request.getCenterLongitude());
        entity.setRadius(request.getRadius());
        return entity;
    }

    /**
     * Converts a {@link Geofence} entity into a {@link GeofenceResponse} DTO.
     *
     * @param entity the persisted geofence entity, must not be {@code null}
     * @return a response DTO populated from the entity
     */
    public GeofenceResponse toResponse(Geofence entity) {
        return GeofenceResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .centerLatitude(entity.getCenterLatitude())
                .centerLongitude(entity.getCenterLongitude())
                .radius(entity.getRadius())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    /**
     * Converts a list of {@link Geofence} entities into a list of
     * {@link GeofenceResponse} DTOs.
     *
     * @param entities the entities to convert, must not be {@code null}
     * @return a list of response DTOs
     */
    public List<GeofenceResponse> toResponseList(List<Geofence> entities) {
        return entities.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
