/**
 * @component RouteSimulator
 * @description Route management panel for building a simulation route.
 * Allows adding/removing individual waypoints and loading the predefined demo route.
 */

import { useState } from 'react';
import type { SimulationPoint } from '../../types';
import { DEMO_ROUTE } from '../../hooks/useSimulation';

/** Props for the RouteSimulator component. */
interface RouteSimulatorProps {
  /** The current route waypoints. */
  route: SimulationPoint[];
  /** Callback to replace the entire route. */
  onSetRoute: (points: SimulationPoint[]) => void;
}

/**
 * Route builder with waypoint add/remove, load demo, and clear.
 */
export function RouteSimulator({ route, onSetRoute }: RouteSimulatorProps) {
  const [lat, setLat] = useState('');
  const [lng, setLng] = useState('');

  const handleAdd = (e: React.FormEvent) => {
    e.preventDefault();
    if (!lat || !lng) return;
    const point: SimulationPoint = {
      latitude: parseFloat(lat),
      longitude: parseFloat(lng),
    };
    onSetRoute([...route, point]);
    setLat('');
    setLng('');
  };

  const handleRemove = (index: number) => {
    onSetRoute(route.filter((_, i) => i !== index));
  };

  const handleLoadDemo = () => {
    onSetRoute([...DEMO_ROUTE]);
  };

  const handleClear = () => {
    onSetRoute([]);
  };

  return (
    <div className="simulator-section">
      <h3 className="section-label">Route Waypoints</h3>

      <div className="route-actions">
        <button type="button" className="btn btn-success btn-sm" onClick={handleLoadDemo}>
          🗺️ Load Demo Route
        </button>
        <button
          type="button"
          className="btn btn-danger btn-sm"
          onClick={handleClear}
          disabled={route.length === 0}
        >
          Clear
        </button>
      </div>

      <form className="coord-form" onSubmit={handleAdd}>
        <div className="form-row">
          <div className="form-group">
            <input
              type="number"
              className="form-input"
              value={lat}
              onChange={(e) => setLat(e.target.value)}
              placeholder="Lat"
              step="any"
              required
            />
          </div>
          <div className="form-group">
            <input
              type="number"
              className="form-input"
              value={lng}
              onChange={(e) => setLng(e.target.value)}
              placeholder="Lng"
              step="any"
              required
            />
          </div>
          <button type="submit" className="btn btn-primary btn-sm">
            +
          </button>
        </div>
      </form>

      {route.length > 0 && (
        <div className="waypoint-list">
          {route.map((point, i) => (
            <div key={i} className="waypoint-item">
              <span className="waypoint-index">{i + 1}</span>
              <span className="waypoint-coords">
                {point.latitude.toFixed(4)}, {point.longitude.toFixed(4)}
              </span>
              <button
                className="btn-icon btn-icon-danger btn-icon-sm"
                onClick={() => handleRemove(i)}
                title="Remove waypoint"
              >
                ×
              </button>
            </div>
          ))}
        </div>
      )}

      {route.length === 0 && (
        <div className="empty-state" style={{ marginTop: '0.5rem' }}>
          No waypoints. Add manually or load the demo route.
        </div>
      )}
    </div>
  );
}
