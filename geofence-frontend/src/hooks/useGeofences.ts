/**
 * @module useGeofences
 * @description Custom hook for managing geofence state — fetching, creating, and deleting geofences.
 * Automatically fetches the geofence list on mount.
 */

import { useState, useEffect, useCallback } from 'react';
import type { Geofence, GeofenceRequest } from '../types';
import * as geofenceService from '../services/geofenceService';

/** Return type of the useGeofences hook. */
export interface UseGeofencesReturn {
  /** List of all geofences. */
  geofences: Geofence[];
  /** Whether the initial fetch is in progress. */
  loading: boolean;
  /** Error message if the last operation failed. */
  error: string | null;
  /** Re-fetch geofences from the backend. */
  fetchGeofences: () => Promise<void>;
  /** Create a new geofence and refresh the list. */
  createGeofence: (request: GeofenceRequest) => Promise<Geofence | null>;
  /** Delete a geofence by ID and refresh the list. */
  deleteGeofence: (id: number) => Promise<void>;
}

/**
 * Hook that provides full CRUD state for geofences.
 *
 * @example
 * ```tsx
 * const { geofences, loading, createGeofence } = useGeofences();
 * ```
 */
export function useGeofences(): UseGeofencesReturn {
  const [geofences, setGeofences] = useState<Geofence[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const fetchGeofences = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await geofenceService.getAllGeofences();
      setGeofences(data);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to fetch geofences';
      setError(message);
    } finally {
      setLoading(false);
    }
  }, []);

  const createGeofence = useCallback(async (request: GeofenceRequest): Promise<Geofence | null> => {
    try {
      setError(null);
      const created = await geofenceService.createGeofence(request);
      await fetchGeofences();
      return created;
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to create geofence';
      setError(message);
      return null;
    }
  }, [fetchGeofences]);

  const deleteGeofence = useCallback(async (id: number) => {
    try {
      setError(null);
      await geofenceService.deleteGeofence(id);
      await fetchGeofences();
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to delete geofence';
      setError(message);
    }
  }, [fetchGeofences]);

  useEffect(() => {
    fetchGeofences();
  }, [fetchGeofences]);

  return { geofences, loading, error, fetchGeofences, createGeofence, deleteGeofence };
}
