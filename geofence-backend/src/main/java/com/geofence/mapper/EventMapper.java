package com.geofence.mapper;

import com.geofence.dto.GeofenceEventResponse;
import com.geofence.entity.GeofenceEvent;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CDI-managed mapper responsible for converting between
 * {@link GeofenceEvent} entities and {@link GeofenceEventResponse} DTOs.
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class EventMapper {

    /**
     * Converts a {@link GeofenceEvent} entity into a
     * {@link GeofenceEventResponse} DTO.
     *
     * <p>The geofence name is eagerly resolved from the associated
     * {@link com.geofence.entity.Geofence} entity.  Callers should
     * ensure the association is initialised (e.g. within a transaction)
     * before invoking this method.</p>
     *
     * @param event the persisted event entity, must not be {@code null}
     * @return a response DTO populated from the event
     */
    public GeofenceEventResponse toResponse(GeofenceEvent event) {
        return GeofenceEventResponse.builder()
                .id(event.getId())
                .geofenceId(event.getGeofence().getId())
                .geofenceName(event.getGeofence().getName())
                .userIdentifier(event.getUserIdentifier())
                .eventType(event.getEventType())
                .latitude(event.getLatitude())
                .longitude(event.getLongitude())
                .distance(event.getDistance())
                .createdAt(event.getCreatedAt())
                .build();
    }

    /**
     * Converts a list of {@link GeofenceEvent} entities into a list of
     * {@link GeofenceEventResponse} DTOs.
     *
     * @param events the events to convert, must not be {@code null}
     * @return a list of response DTOs
     */
    public List<GeofenceEventResponse> toResponseList(List<GeofenceEvent> events) {
        return events.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
