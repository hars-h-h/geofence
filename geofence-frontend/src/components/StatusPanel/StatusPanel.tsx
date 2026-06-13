/**
 * @component StatusPanel
 * @description Displays the current geofence status for the user's position.
 * Shows a large animated status badge, coordinates, distance, and timestamp.
 */

import type { LocationCheckResult, SimulationPoint } from '../../types';
import './StatusPanel.css';

/** Props for the StatusPanel component. */
interface StatusPanelProps {
  /** The most recent check result for the primary geofence. */
  currentStatus: LocationCheckResult | null;
  /** The current user/simulated position. */
  userPosition: SimulationPoint | null;
}

/**
 * Status display panel with pulse-animated badge and real-time metrics.
 */
export function StatusPanel({ currentStatus, userPosition }: StatusPanelProps) {
  const statusClass = currentStatus
    ? currentStatus.status.toLowerCase()
    : 'outside';

  const isActive = currentStatus !== null;

  return (
    <div className="card status-panel">
      <div className="card-header">
        <div className="card-icon card-icon-green">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M22 12h-4l-3 9L9 3l-3 9H2" />
          </svg>
        </div>
        <h2 className="card-title">Status</h2>
      </div>

      <div className="status-display">
        <div className={`status-badge status-badge-lg ${statusClass} ${isActive ? 'active' : ''}`}>
          <span className="status-dot" />
          {currentStatus ? currentStatus.status : 'WAITING'}
        </div>
      </div>

      <div className="status-metrics">
        <div className="status-metric">
          <span className="status-metric-label">Coordinates</span>
          <span className="status-metric-value">
            {userPosition
              ? `${userPosition.latitude.toFixed(4)}, ${userPosition.longitude.toFixed(4)}`
              : '—'}
          </span>
        </div>
        <div className="status-metric">
          <span className="status-metric-label">Distance</span>
          <span className="status-metric-value">
            {currentStatus ? `${currentStatus.distance.toFixed(1)}m` : '—'}
          </span>
        </div>
        <div className="status-metric">
          <span className="status-metric-label">Geofence</span>
          <span className="status-metric-value">
            {currentStatus ? currentStatus.geofenceName : '—'}
          </span>
        </div>
        <div className="status-metric">
          <span className="status-metric-label">Timestamp</span>
          <span className="status-metric-value status-metric-time">
            {currentStatus
              ? new Date(currentStatus.timestamp).toLocaleTimeString()
              : '—'}
          </span>
        </div>
      </div>
    </div>
  );
}
