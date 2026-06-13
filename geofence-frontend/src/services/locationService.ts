/**
 * @module locationService
 * @description Service layer for checking a user's location against all active geofences.
 */

import { post } from './apiClient';
import type { LocationCheckRequest, LocationCheckResponse } from '../types';

/**
 * Check a geographic coordinate against all registered geofences.
 * The backend determines INSIDE/OUTSIDE/ENTER/EXIT status for each geofence and
 * records transition events automatically.
 *
 * @param request - The location check payload containing lat/lng and optional user identifier.
 * @returns Full check response with per-geofence results.
 */
export async function checkLocation(request: LocationCheckRequest): Promise<LocationCheckResponse> {
  return post<LocationCheckResponse>('/api/geofences/check', request);
}
