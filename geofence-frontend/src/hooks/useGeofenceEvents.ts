/**
 * @module useGeofenceEvents
 * @description Custom hook for fetching and auto-polling geofence transition events.
 * Polls every 5 seconds while `active` is true.
 */

import { useState, useCallback, useEffect, useRef } from 'react';
import type { GeofenceEvent } from '../types';
import * as eventService from '../services/eventService';

/** Return type of the useGeofenceEvents hook. */
export interface UseGeofenceEventsReturn {
  /** List of events in the order returned by the API. */
  events: GeofenceEvent[];
  /** Whether a fetch is in progress. */
  loading: boolean;
  /** Manually trigger a refresh. */
  fetchEvents: () => Promise<void>;
  /** Clear events on the frontend (does not delete from backend). */
  clearEvents: () => void;
}

/**
 * Hook for event timeline state with optional auto-polling.
 *
 * @param active - When true, the hook polls the backend every 5 seconds.
 * @param limit  - Maximum events to retrieve per poll (default 50).
 */
export function useGeofenceEvents(active: boolean = false, limit: number = 50): UseGeofenceEventsReturn {
  const [events, setEvents] = useState<GeofenceEvent[]>([]);
  const [loading, setLoading] = useState<boolean>(false);
  const pollRef = useRef<ReturnType<typeof setInterval> | null>(null);

  const fetchEvents = useCallback(async () => {
    try {
      setLoading(true);
      const data = await eventService.getAllEvents(limit);
      setEvents(data);
    } catch {
      // Silently ignore polling errors to avoid UI noise
    } finally {
      setLoading(false);
    }
  }, [limit]);

  const clearEvents = useCallback(() => {
    setEvents([]);
  }, []);

  // Auto-poll when active
  useEffect(() => {
    if (active) {
      fetchEvents();
      pollRef.current = setInterval(fetchEvents, 5000);
    }

    return () => {
      if (pollRef.current) {
        clearInterval(pollRef.current);
        pollRef.current = null;
      }
    };
  }, [active, fetchEvents]);

  return { events, loading, fetchEvents, clearEvents };
}
