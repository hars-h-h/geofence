/**
 * @component GeofenceManager
 * @description Sidebar panel for creating new geofences and viewing/deleting existing ones.
 * Uses glassmorphism card styling.
 */

import { useState } from 'react';
import type { Geofence, GeofenceRequest } from '../../types';
import './GeofenceManager.css';

/** Props for the GeofenceManager component. */
interface GeofenceManagerProps {
  /** Currently loaded geofences. */
  geofences: Geofence[];
  /** Whether the geofence list is loading. */
  loading: boolean;
  /** Error message, if any. */
  error: string | null;
  /** Callback to create a new geofence. */
  onCreateGeofence: (request: GeofenceRequest) => Promise<Geofence | null>;
  /** Callback to delete a geofence by ID. */
  onDeleteGeofence: (id: number) => Promise<void>;
}

/**
 * Geofence management panel with create form and list view.
 */
export function GeofenceManager({
  geofences,
  loading,
  error,
  onCreateGeofence,
  onDeleteGeofence,
}: GeofenceManagerProps) {
  const [name, setName] = useState('Mumbai HQ');
  const [lat, setLat] = useState('19.0760');
  const [lng, setLng] = useState('72.8777');
  const [radius, setRadius] = useState('500');
  const [creating, setCreating] = useState(false);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;

    setCreating(true);
    await onCreateGeofence({
      name: name.trim(),
      centerLatitude: parseFloat(lat),
      centerLongitude: parseFloat(lng),
      radius: parseFloat(radius),
    });
    setCreating(false);
  };

  return (
    <div className="card geofence-manager">
      <div className="card-header">
        <div className="card-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <polygon points="12 2 22 8.5 22 15.5 12 22 2 15.5 2 8.5 12 2" />
          </svg>
        </div>
        <h2 className="card-title">Geofences</h2>
        {geofences.length > 0 && (
          <span className="card-badge">{geofences.length}</span>
        )}
      </div>

      {/* Create form */}
      <form className="geofence-form" onSubmit={handleCreate}>
        <div className="form-group">
          <label className="form-label">Name</label>
          <input
            type="text"
            className="form-input"
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="Geofence name"
            required
          />
        </div>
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
        <div className="form-group">
          <label className="form-label">Radius (meters)</label>
          <input
            type="number"
            className="form-input"
            value={radius}
            onChange={(e) => setRadius(e.target.value)}
            min="1"
            required
          />
        </div>
        <button type="submit" className="btn btn-primary btn-full" disabled={creating}>
          {creating ? 'Creating…' : '+ Create Geofence'}
        </button>
      </form>

      {error && <div className="error-message">{error}</div>}

      {/* Geofence list */}
      <div className="geofence-list">
        {loading && geofences.length === 0 && (
          <div className="empty-state">Loading geofences…</div>
        )}
        {!loading && geofences.length === 0 && (
          <div className="empty-state">No geofences yet. Create one above.</div>
        )}
        {geofences.map((gf) => (
          <div key={gf.id} className="geofence-item">
            <div className="geofence-item-info">
              <span className="geofence-item-name">{gf.name}</span>
              <span className="geofence-item-meta">
                {gf.centerLatitude.toFixed(4)}, {gf.centerLongitude.toFixed(4)} · {gf.radius}m
              </span>
            </div>
            <button
              className="btn-icon btn-icon-danger"
              onClick={() => onDeleteGeofence(gf.id)}
              title="Delete geofence"
            >
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <polyline points="3 6 5 6 21 6" />
                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
              </svg>
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
