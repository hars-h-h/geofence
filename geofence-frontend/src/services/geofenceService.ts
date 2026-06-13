/**
 * @module geofenceService
 * @description Service layer for geofence CRUD operations.
 */

import { get, post, del } from './apiClient';
import type { Geofence, GeofenceRequest } from '../types';

/**
 * Create a new geofence.
 * @param request - The geofence creation payload.
 * @returns The newly created Geofence entity from the backend.
 */
export async function createGeofence(request: GeofenceRequest): Promise<Geofence> {
  return post<Geofence>('/api/geofences', request);
}

/**
 * Fetch all geofences.
 * @returns An array of all Geofence entities.
 */
export async function getAllGeofences(): Promise<Geofence[]> {
  return get<Geofence[]>('/api/geofences');
}

/**
 * Delete a geofence by ID.
 * @param id - The ID of the geofence to delete.
 */
export async function deleteGeofence(id: number): Promise<void> {
  return del(`/api/geofences/${id}`);
}
