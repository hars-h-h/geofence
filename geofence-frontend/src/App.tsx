/**
 * @component App
 * @description Root application component that wires together all hooks, state, and UI panels.
 *
 * Layout: Header (top) → Main area (sidebar left + map right)
 * Sidebar: GeofenceManager → LocationSimulator → StatusPanel → EventTimeline
 *
 * On each simulation step, the app calls checkLocation against the backend,
 * updates the status, and refreshes events.
 */

import { useState, useCallback } from 'react';
import './App.css';

// Leaflet icon fix — must be imported before any map component
import './utils/leafletSetup';

import type { SimulationPoint, LocationCheckResult } from './types';
import { useGeofences } from './hooks/useGeofences';
import { useLocationCheck } from './hooks/useLocationCheck';
import { useSimulation } from './hooks/useSimulation';
import { useGeofenceEvents } from './hooks/useGeofenceEvents';

import { Header } from './components/Header/Header';
import { MapView } from './components/MapView/MapView';
import { GeofenceManager } from './components/GeofenceManager/GeofenceManager';
import { LocationSimulator } from './components/LocationSimulator/LocationSimulator';
import { StatusPanel } from './components/StatusPanel/StatusPanel';
import { EventTimeline } from './components/EventTimeline/EventTimeline';

/**
 * Root App component.
 */
export default function App() {
  // ----- State -----
  const [userPosition, setUserPosition] = useState<SimulationPoint | null>(null);
  const [currentStatus, setCurrentStatus] = useState<LocationCheckResult | null>(null);

  // ----- Hooks -----
  const {
    geofences,
    loading: geofencesLoading,
    error: geofencesError,
    createGeofence,
    deleteGeofence,
  } = useGeofences();

  const {
    checkLocation,
    loading: checkLoading,
  } = useLocationCheck();

  const {
    events,
    loading: eventsLoading,
    fetchEvents,
    clearEvents,
  } = useGeofenceEvents(true);

  /**
   * Called at each simulation step to check the location and update UI.
   */
  const handleLocationUpdate = useCallback(
    async (point: SimulationPoint) => {
      setUserPosition(point);
      const result = await checkLocation({
        latitude: point.latitude,
        longitude: point.longitude,
        userIdentifier: 'simulator',
      });
      if (result && result.results.length > 0) {
        setCurrentStatus(result.results[0]);
      }
      // Refresh events to pick up any new ENTER/EXIT
      fetchEvents();
    },
    [checkLocation, fetchEvents],
  );

  const simulation = useSimulation({
    onLocationUpdate: handleLocationUpdate,
  });

  /**
   * Handler for the manual coordinate check in CoordinateInput.
   */
  const handleManualCheck = useCallback(
    async (lat: number, lng: number) => {
      setUserPosition({ latitude: lat, longitude: lng });
      const result = await checkLocation({
        latitude: lat,
        longitude: lng,
        userIdentifier: 'manual',
      });
      if (result && result.results.length > 0) {
        setCurrentStatus(result.results[0]);
      }
      fetchEvents();
      return result;
    },
    [checkLocation, fetchEvents],
  );

  return (
    <div className="app-layout">
      <Header />

      <main className="main-content">
        {/* Sidebar */}
        <aside className="sidebar">
          <GeofenceManager
            geofences={geofences}
            loading={geofencesLoading}
            error={geofencesError}
            onCreateGeofence={createGeofence}
            onDeleteGeofence={deleteGeofence}
          />

          <LocationSimulator
            onCheckLocation={handleManualCheck}
            checkLoading={checkLoading}
            route={simulation.route}
            onSetRoute={simulation.setRoute}
            simulationState={simulation.state}
            currentIndex={simulation.currentIndex}
            speed={simulation.speed}
            onStart={simulation.start}
            onPause={simulation.pause}
            onResume={simulation.resume}
            onStop={simulation.stop}
            onSpeedChange={simulation.setSpeed}
          />

          <StatusPanel
            currentStatus={currentStatus}
            userPosition={userPosition}
          />

          <EventTimeline
            events={events}
            loading={eventsLoading}
            onRefresh={fetchEvents}
            onClear={clearEvents}
          />
        </aside>

        {/* Map */}
        <div className="map-container">
          <MapView
            geofences={geofences}
            userPosition={userPosition}
            currentStatus={currentStatus}
            route={simulation.route}
          />
        </div>
      </main>
    </div>
  );
}
