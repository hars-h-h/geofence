/**
 * @component CoordinateInput
 * @description Manual coordinate input form for checking a single location against geofences.
 * Shows the result inline with a status badge.
 */

import { useState } from 'react';
import type { LocationCheckResponse } from '../../types';

/** Props for the CoordinateInput component. */
interface CoordinateInputProps {
  /** Callback to check a coordinate. */
  onCheck: (lat: number, lng: number) => Promise<LocationCheckResponse | null>;
  /** Whether a check is in progress. */
  loading: boolean;
}

/**
 * Manual latitude/longitude input with an inline result display.
 */
export function CoordinateInput({ onCheck, loading }: CoordinateInputProps) {
  const [lat, setLat] = useState('19.0760');
  const [lng, setLng] = useState('72.8777');
  const [result, setResult] = useState<LocationCheckResponse | null>(null);

  const handleCheck = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await onCheck(parseFloat(lat), parseFloat(lng));
    if (res) setResult(res);
  };

  const topResult = result?.results?.[0];

  return (
    <div className="simulator-section">
      <h3 className="section-label">Manual Check</h3>
      <form className="coord-form" onSubmit={handleCheck}>
        <div className="form-row">
          <div className="form-group">
            <label className="form-label">Latitude</label>
            <input
              type="number"
              className="form-input"
              value={lat}
              onChange={(e) => setLat(e.target.value)}
              step="any"
              required
            />
          </div>
          <div className="form-group">
            <label className="form-label">Longitude</label>
            <input
              type="number"
              className="form-input"
              value={lng}
              onChange={(e) => setLng(e.target.value)}
              step="any"
              required
            />
          </div>
        </div>
        <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
          {loading ? 'Checking…' : '📍 Check Location'}
        </button>
      </form>

      {topResult && (
        <div className="coord-result">
          <span className={`status-badge ${topResult.status.toLowerCase()}`}>
            {topResult.status}
          </span>
          <span className="coord-result-distance">
            {topResult.distance.toFixed(1)}m from {topResult.geofenceName}
          </span>
        </div>
      )}
    </div>
  );
}
