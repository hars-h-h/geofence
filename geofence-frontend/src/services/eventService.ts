/**
 * @module eventService
 * @description Service layer for fetching geofence transition events.
 */

import { get } from './apiClient';
import type { GeofenceEvent } from '../types';

/**
 * Fetch all geofence events, optionally limited.
 * @param limit - Maximum number of events to return (default: 50).
 * @returns Array of GeofenceEvent entries.
 */
export async function getAllEvents(limit: number = 50): Promise<GeofenceEvent[]> {
  return get<GeofenceEvent[]>(`/api/geofences/events?limit=${limit}`);
}

/**
 * Fetch events for a specific geofence.
 * @param id - The geofence ID.
 * @returns Array of GeofenceEvent entries for that geofence.
 */
export async function getEventsByGeofenceId(id: number): Promise<GeofenceEvent[]> {
  return get<GeofenceEvent[]>(`/api/geofences/${id}/events`);
}
