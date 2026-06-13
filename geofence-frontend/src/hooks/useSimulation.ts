/**
 * @module useSimulation
 * @description Custom hook for route simulation playback.
 *
 * Manages a list of waypoints, playback state (idle / running / paused / completed),
 * and a timer that advances through the route calling `onLocationUpdate` at each step.
 *
 * Exports a `DEMO_ROUTE` constant with a predefined path around Mumbai that
 * demonstrates a full OUTSIDE → ENTER → INSIDE → EXIT → OUTSIDE cycle.
 */

import { useState, useRef, useCallback, useEffect } from 'react';
import type { SimulationPoint, SimulationState } from '../types';

/** Predefined demo route around Mumbai (center ≈ 19.0760, 72.8777). */
export const DEMO_ROUTE: SimulationPoint[] = [
  { latitude: 19.0700, longitude: 72.8700 },  // ~900m away
  { latitude: 19.0715, longitude: 72.8720 },  // ~750m away
  { latitude: 19.0730, longitude: 72.8740 },  // ~580m away
  { latitude: 19.0740, longitude: 72.8755 },  // ~430m away
  { latitude: 19.0750, longitude: 72.8768 },  // ~250m away — approaching
  { latitude: 19.0755, longitude: 72.8773 },  // ~150m away — ENTER
  { latitude: 19.0760, longitude: 72.8777 },  // ~0m — center INSIDE
  { latitude: 19.0765, longitude: 72.8780 },  // ~80m away — INSIDE
  { latitude: 19.0775, longitude: 72.8790 },  // ~250m away — INSIDE
  { latitude: 19.0785, longitude: 72.8800 },  // ~400m away — INSIDE
  { latitude: 19.0798, longitude: 72.8815 },  // ~560m away — EXIT
  { latitude: 19.0820, longitude: 72.8840 },  // ~900m away — OUTSIDE
  { latitude: 19.0840, longitude: 72.8860 },  // ~1200m away — OUTSIDE
];

/** Options for initializing the simulation hook. */
export interface UseSimulationOptions {
  /** Callback invoked at each simulation step with the current waypoint. */
  onLocationUpdate: (point: SimulationPoint) => void;
}

/** Return type of the useSimulation hook. */
export interface UseSimulationReturn {
  /** Current simulation state. */
  state: SimulationState;
  /** Index of the current waypoint being visited. */
  currentIndex: number;
  /** Interval between steps in milliseconds. */
  speed: number;
  /** The route being simulated. */
  route: SimulationPoint[];
  /** Start playback from the beginning or current index. */
  start: () => void;
  /** Pause playback, preserving current position. */
  pause: () => void;
  /** Resume from the paused position. */
  resume: () => void;
  /** Stop playback and reset to the beginning. */
  stop: () => void;
  /** Reset to idle state, clearing the current index. */
  reset: () => void;
  /** Set the playback speed (interval in ms). */
  setSpeed: (ms: number) => void;
  /** Replace the current route with a new set of waypoints. */
  setRoute: (points: SimulationPoint[]) => void;
}

/**
 * Hook for controlling route simulation playback.
 *
 * @param options - Configuration including the `onLocationUpdate` callback.
 * @returns Controls and state for the simulation.
 */
export function useSimulation({ onLocationUpdate }: UseSimulationOptions): UseSimulationReturn {
  const [state, setState] = useState<SimulationState>('idle');
  const [currentIndex, setCurrentIndex] = useState<number>(0);
  const [speed, setSpeedState] = useState<number>(1500);
  const [route, setRouteState] = useState<SimulationPoint[]>([]);

  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const callbackRef = useRef(onLocationUpdate);
  const routeRef = useRef(route);
  const indexRef = useRef(currentIndex);

  // Keep refs in sync with state so the interval callback sees fresh values.
  useEffect(() => { callbackRef.current = onLocationUpdate; }, [onLocationUpdate]);
  useEffect(() => { routeRef.current = route; }, [route]);
  useEffect(() => { indexRef.current = currentIndex; }, [currentIndex]);

  /** Clear the active interval timer. */
  const clearTimer = useCallback(() => {
    if (intervalRef.current !== null) {
      clearInterval(intervalRef.current);
      intervalRef.current = null;
    }
  }, []);

  /** Start the interval that advances through route waypoints. */
  const startTimer = useCallback((fromIndex: number, intervalMs: number) => {
    clearTimer();

    // Fire immediately for the first point
    if (routeRef.current[fromIndex]) {
      callbackRef.current(routeRef.current[fromIndex]);
    }

    let idx = fromIndex;
    intervalRef.current = setInterval(() => {
      idx += 1;
      if (idx >= routeRef.current.length) {
        clearTimer();
        setState('completed');
        setCurrentIndex(routeRef.current.length - 1);
        return;
      }
      setCurrentIndex(idx);
      indexRef.current = idx;
      callbackRef.current(routeRef.current[idx]);
    }, intervalMs);
  }, [clearTimer]);

  const start = useCallback(() => {
    if (route.length === 0) return;
    setCurrentIndex(0);
    setState('running');
    startTimer(0, speed);
  }, [route, speed, startTimer]);

  const pause = useCallback(() => {
    clearTimer();
    setState('paused');
  }, [clearTimer]);

  const resume = useCallback(() => {
    if (state !== 'paused') return;
    setState('running');
    startTimer(indexRef.current + 1, speed);
  }, [state, speed, startTimer]);

  const stop = useCallback(() => {
    clearTimer();
    setState('idle');
    setCurrentIndex(0);
  }, [clearTimer]);

  const reset = useCallback(() => {
    clearTimer();
    setState('idle');
    setCurrentIndex(0);
  }, [clearTimer]);

  const setSpeed = useCallback((ms: number) => {
    setSpeedState(ms);
    // If currently running, restart the timer with the new speed from the current position
    if (state === 'running') {
      clearTimer();
      startTimer(indexRef.current + 1, ms);
    }
  }, [state, clearTimer, startTimer]);

  const setRoute = useCallback((points: SimulationPoint[]) => {
    clearTimer();
    setState('idle');
    setCurrentIndex(0);
    setRouteState(points);
  }, [clearTimer]);

  // Cleanup on unmount
  useEffect(() => {
    return () => clearTimer();
  }, [clearTimer]);

  return {
    state,
    currentIndex,
    speed,
    route,
    start,
    pause,
    resume,
    stop,
    reset,
    setSpeed,
    setRoute,
  };
}
