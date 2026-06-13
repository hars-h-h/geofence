/**
 * @component LocationSimulator
 * @description Main simulator container that holds CoordinateInput, RouteSimulator,
 * and SimulationControls as collapsible/visible sections.
 */

import type { SimulationPoint, SimulationState, LocationCheckResponse } from '../../types';
import { CoordinateInput } from './CoordinateInput';
import { RouteSimulator } from './RouteSimulator';
import { SimulationControls } from './SimulationControls';
import './LocationSimulator.css';

/** Props for the LocationSimulator component. */
interface LocationSimulatorProps {
  /** Manual coordinate check handler. */
  onCheckLocation: (lat: number, lng: number) => Promise<LocationCheckResponse | null>;
  /** Whether a manual check is loading. */
  checkLoading: boolean;
  /** Current simulation route. */
  route: SimulationPoint[];
  /** Replace the route. */
  onSetRoute: (points: SimulationPoint[]) => void;
  /** Current simulation state. */
  simulationState: SimulationState;
  /** Current simulation step index. */
  currentIndex: number;
  /** Playback speed in ms. */
  speed: number;
  /** Playback callbacks. */
  onStart: () => void;
  onPause: () => void;
  onResume: () => void;
  onStop: () => void;
  onSpeedChange: (ms: number) => void;
}

/**
 * Top-level simulator panel composing the three sub-components.
 */
export function LocationSimulator({
  onCheckLocation,
  checkLoading,
  route,
  onSetRoute,
  simulationState,
  currentIndex,
  speed,
  onStart,
  onPause,
  onResume,
  onStop,
  onSpeedChange,
}: LocationSimulatorProps) {
  return (
    <div className="card location-simulator">
      <div className="card-header">
        <div className="card-icon card-icon-purple">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
            <circle cx="12" cy="10" r="3" />
          </svg>
        </div>
        <h2 className="card-title">Location Simulator</h2>
      </div>

      <CoordinateInput onCheck={onCheckLocation} loading={checkLoading} />

      <RouteSimulator route={route} onSetRoute={onSetRoute} />

      <SimulationControls
        state={simulationState}
        currentIndex={currentIndex}
        totalSteps={route.length}
        speed={speed}
        hasRoute={route.length > 0}
        onStart={onStart}
        onPause={onPause}
        onResume={onResume}
        onStop={onStop}
        onSpeedChange={onSpeedChange}
      />
    </div>
  );
}
