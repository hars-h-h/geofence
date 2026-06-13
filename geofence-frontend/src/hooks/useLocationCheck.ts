/**
 * @module useLocationCheck
 * @description Custom hook for checking a geographic coordinate against all active geofences.
 */

import { useState, useCallback } from 'react';
import type { LocationCheckRequest, LocationCheckResponse } from '../types';
import * as locationService from '../services/locationService';

/** Return type of the useLocationCheck hook. */
export interface UseLocationCheckReturn {
  /** The most recent location check result. */
  lastResult: LocationCheckResponse | null;
  /** Whether a check is currently in flight. */
  loading: boolean;
  /** Error message from the last failed check. */
  error: string | null;
  /** Trigger a location check and return the response. */
  checkLocation: (request: LocationCheckRequest) => Promise<LocationCheckResponse | null>;
}

/**
 * Hook that wraps the location check API call with loading/error state.
 *
 * @example
 * ```tsx
 * const { lastResult, checkLocation } = useLocationCheck();
 * await checkLocation({ latitude: 19.076, longitude: 72.8777 });
 * ```
 */
export function useLocationCheck(): UseLocationCheckReturn {
  const [lastResult, setLastResult] = useState<LocationCheckResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const checkLocation = useCallback(async (request: LocationCheckRequest): Promise<LocationCheckResponse | null> => {
    try {
      setLoading(true);
      setError(null);
      const result = await locationService.checkLocation(request);
      setLastResult(result);
      return result;
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Location check failed';
      setError(message);
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  return { lastResult, loading, error, checkLocation };
}
