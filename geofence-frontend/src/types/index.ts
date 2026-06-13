/**
 * Represents a geofence entity returned from the backend.
 */
export interface Geofence {
  id: number;
  name: string;
  centerLatitude: number;
  centerLongitude: number;
  radius: number;
  createdAt: string;
}

/**
 * Request payload for creating a new geofence.
 */
export interface GeofenceRequest {
  name: string;
  centerLatitude: number;
  centerLongitude: number;
  radius: number;
}

/**
 * Request payload for checking a user's location against geofences.
 */
export interface LocationCheckRequest {
  latitude: number;
  longitude: number;
  userIdentifier?: string;
}

/**
 * Individual result for a single geofence in a location check response.
 */
export interface LocationCheckResult {
  geofenceId: number;
  geofenceName: string;
  status: 'INSIDE' | 'OUTSIDE' | 'ENTER' | 'EXIT';
  distance: number;
  isInside: boolean;
  timestamp: string;
}

/**
 * Full response from a location check, containing results for all geofences.
 */
export interface LocationCheckResponse {
  results: LocationCheckResult[];
  latitude: number;
  longitude: number;
  timestamp: string;
}

/**
 * Represents an ENTER or EXIT event recorded by the backend.
 */
export interface GeofenceEvent {
  id: number;
  geofenceId: number;
  geofenceName: string;
  userIdentifier: string;
  eventType: 'ENTER' | 'EXIT';
  latitude: number;
  longitude: number;
  distance: number;
  createdAt: string;
}

/**
 * A single waypoint in a simulation route.
 */
export interface SimulationPoint {
  latitude: number;
  longitude: number;
}

/**
 * Possible states for the route simulation.
 */
export type SimulationState = 'idle' | 'running' | 'paused' | 'completed';
