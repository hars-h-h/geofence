/**
 * @component Header
 * @description App header bar displaying the application title and subtitle.
 * Uses a gradient accent bar and glassmorphism styling.
 */

import './Header.css';

export function Header() {
  return (
    <header className="app-header">
      <div className="header-content">
        <div className="header-brand">
          <div className="header-icon">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="12" cy="12" r="10" />
              <circle cx="12" cy="12" r="3" />
              <line x1="12" y1="2" x2="12" y2="5" />
              <line x1="12" y1="19" x2="12" y2="22" />
              <line x1="2" y1="12" x2="5" y2="12" />
              <line x1="19" y1="12" x2="22" y2="12" />
            </svg>
          </div>
          <div>
            <h1 className="header-title">Geofence PoC</h1>
            <p className="header-subtitle">Geospatial Detection System</p>
          </div>
        </div>
        <div className="header-status">
          <span className="header-dot" />
          <span className="header-status-text">System Active</span>
        </div>
      </div>
    </header>
  );
}
