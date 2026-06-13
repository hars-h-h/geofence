/**
 * @component EventTimeline
 * @description Scrollable reverse-chronological list of geofence transition events.
 * Each event is color-coded: green for ENTER, red for EXIT.
 * Includes a refresh button and a frontend-only clear action.
 */

import type { GeofenceEvent } from '../../types';
import './EventTimeline.css';

/** Props for the EventTimeline component. */
interface EventTimelineProps {
  /** List of geofence events. */
  events: GeofenceEvent[];
  /** Whether events are loading. */
  loading: boolean;
  /** Manually refresh events. */
  onRefresh: () => void;
  /** Clear events from the frontend view. */
  onClear: () => void;
}

/**
 * Formats a date string into a compact time representation.
 */
function formatTime(dateStr: string): string {
  const d = new Date(dateStr);
  return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
}

/**
 * Event timeline with color-coded entries and action buttons.
 */
export function EventTimeline({ events, loading, onRefresh, onClear }: EventTimelineProps) {
  // Reverse chronological order
  const sortedEvents = [...events].sort((a, b) => {
    return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
  });

  return (
    <div className="card event-timeline">
      <div className="card-header">
        <div className="card-icon card-icon-yellow">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <circle cx="12" cy="12" r="10" />
            <polyline points="12 6 12 12 16 14" />
          </svg>
        </div>
        <h2 className="card-title">Event Timeline</h2>
        {events.length > 0 && <span className="card-badge">{events.length}</span>}
      </div>

      <div className="timeline-actions">
        <button className="btn btn-primary btn-sm" onClick={onRefresh} disabled={loading}>
          {loading ? '⟳ Loading…' : '⟳ Refresh'}
        </button>
        <button
          className="btn btn-danger btn-sm"
          onClick={onClear}
          disabled={events.length === 0}
        >
          Clear
        </button>
      </div>

      <div className="timeline-list">
        {sortedEvents.length === 0 && (
          <div className="empty-state">No events recorded yet.</div>
        )}
        {sortedEvents.map((event) => (
          <div
            key={event.id}
            className={`timeline-item ${event.eventType.toLowerCase()}`}
          >
            <div className="timeline-item-indicator">
              <div className={`timeline-dot ${event.eventType.toLowerCase()}`} />
              <div className="timeline-line" />
            </div>
            <div className="timeline-item-content">
              <div className="timeline-item-header">
                <span className={`status-badge status-badge-sm ${event.eventType.toLowerCase()}`}>
                  {event.eventType}
                </span>
                <span className="timeline-time">{formatTime(event.createdAt)}</span>
              </div>
              <div className="timeline-item-details">
                <span className="timeline-geofence">{event.geofenceName}</span>
                <span className="timeline-coords">
                  {event.latitude.toFixed(4)}, {event.longitude.toFixed(4)}
                </span>
                <span className="timeline-distance">{event.distance.toFixed(1)}m</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
