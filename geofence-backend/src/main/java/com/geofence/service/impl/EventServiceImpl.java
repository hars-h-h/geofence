package com.geofence.service.impl;

import com.geofence.dto.GeofenceEventResponse;
import com.geofence.entity.GeofenceEvent;
import com.geofence.mapper.EventMapper;
import com.geofence.repository.GeofenceEventRepository;
import com.geofence.service.EventService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * Default implementation of {@link EventService}.
 *
 * <p>Delegates event queries to {@link GeofenceEventRepository} and
 * converts entities to DTOs via {@link EventMapper}.</p>
 *
 * @author Geofence PoC
 * @version 1.0.0
 */
@ApplicationScoped
public class EventServiceImpl implements EventService {

    private static final Logger LOG = Logger.getLogger(EventServiceImpl.class);

    private final GeofenceEventRepository eventRepository;
    private final EventMapper eventMapper;

    @Inject
    public EventServiceImpl(GeofenceEventRepository eventRepository,
                            EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<GeofenceEventResponse> getEventsByGeofenceId(Long geofenceId) {
        LOG.debugf("Retrieving events for geofence id=%d", geofenceId);
        List<GeofenceEvent> events = eventRepository.findByGeofenceId(geofenceId);
        return eventMapper.toResponseList(events);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<GeofenceEventResponse> getEventsByUser(String userIdentifier, int limit) {
        LOG.debugf("Retrieving up to %d events for user '%s'", limit, userIdentifier);
        List<GeofenceEvent> events = eventRepository.findByUserIdentifier(userIdentifier);
        // Apply limit manually since the repository method doesn't accept one
        List<GeofenceEvent> limited = events.size() > limit
                ? events.subList(0, limit)
                : events;
        return eventMapper.toResponseList(limited);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<GeofenceEventResponse> getAllEvents(int limit) {
        LOG.debugf("Retrieving latest %d events", limit);
        List<GeofenceEvent> events = eventRepository.findLatestEvents(limit);
        return eventMapper.toResponseList(events);
    }
}
