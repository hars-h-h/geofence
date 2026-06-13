/**
 * @component SimulationControls
 * @description Playback controls for the route simulation.
 * Includes start/pause/resume/stop buttons, a speed slider, step counter, and progress bar.
 */

import type { SimulationState } from '../../types';

/** Props for SimulationControls. */
interface SimulationControlsProps {
  /** Current simulation state. */
  state: SimulationState;
  /** Current step index (0-based). */
  currentIndex: number;
  /** Total number of route waypoints. */
  totalSteps: number;
  /** Interval between steps in ms. */
  speed: number;
  /** Whether the route has any points. */
  hasRoute: boolean;
  /** Callbacks for playback. */
  onStart: () => void;
  onPause: () => void;
  onResume: () => void;
  onStop: () => void;
  onSpeedChange: (ms: number) => void;
}

/**
 * Playback controls with adaptive button states and visual progress.
 */
export function SimulationControls({
  state,
  currentIndex,
  totalSteps,
  speed,
  hasRoute,
  onStart,
  onPause,
  onResume,
  onStop,
  onSpeedChange,
}: SimulationControlsProps) {
  const progress = totalSteps > 0 ? ((currentIndex + 1) / totalSteps) * 100 : 0;
  const displayStep = state === 'idle' ? 0 : currentIndex + 1;

  return (
    <div className="simulator-section">
      <h3 className="section-label">Simulation Controls</h3>

      {/* Playback buttons */}
      <div className="control-buttons">
        {state === 'idle' || state === 'completed' ? (
          <button
            className="btn btn-success"
            onClick={onStart}
            disabled={!hasRoute}
          >
            ▶ Start
          </button>
        ) : state === 'running' ? (
          <button className="btn btn-primary" onClick={onPause}>
            ⏸ Pause
          </button>
        ) : (
          <button className="btn btn-success" onClick={onResume}>
            ▶ Resume
          </button>
        )}

        <button
          className="btn btn-danger"
          onClick={onStop}
          disabled={state === 'idle'}
        >
          ⏹ Stop
        </button>
      </div>

      {/* Progress */}
      <div className="sim-progress">
        <div className="sim-progress-header">
          <span className="sim-step-label">
            Step {displayStep} of {totalSteps}
          </span>
          <span className="sim-state-label">{state.toUpperCase()}</span>
        </div>
        <div className="progress-bar">
          <div
            className="progress-bar-fill"
            style={{ width: `${state === 'idle' ? 0 : progress}%` }}
          />
        </div>
      </div>

      {/* Speed slider */}
      <div className="speed-control">
        <label className="form-label">
          Speed: {(speed / 1000).toFixed(1)}s per step
        </label>
        <input
          type="range"
          className="speed-slider"
          min="300"
          max="5000"
          step="100"
          value={speed}
          onChange={(e) => onSpeedChange(parseInt(e.target.value))}
        />
        <div className="speed-labels">
          <span>Fast</span>
          <span>Slow</span>
        </div>
      </div>
    </div>
  );
}
