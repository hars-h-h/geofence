/**
 * @component MapView
 * @description Interactive map powered by Leaflet and OpenStreetMap tiles.
 *
 * Renders:
 * - Geofence circles with semi-transparent fill and popups
 * - Center markers for each geofence
 * - Current user position marker (colored by status)
 * - Polyline for the simulation route
 *
 * Automatically flies to the user's position during simulation and
 * fits bounds when geofences change.
 */

import { useEffect, useMemo } from 'react';
import {
  MapContainer,
  TileLayer,
  Circle,
  Marker,
  Popup,
  Polyline,
  useMap,
} from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import type { Geofence, SimulationPoint, LocationCheckResult } from '../../types';
import './MapView.css';

/** Props for the MapView component. */
interface MapViewProps {
  /** List of geofences to render as circles. */
  geofences: Geofence[];
  /** Current user/simulated position (null when idle). */
  userPosition: SimulationPoint | null;
  /** Current status result for the nearest geofence (used for marker coloring). */
  currentStatus: LocationCheckResult | null;
  /** Route waypoints to render as a polyline. */
  route: SimulationPoint[];
}

/** Default map center — Mumbai, India. */
const MUMBAI_CENTER: L.LatLngExpression = [19.0760, 72.8777];
const DEFAULT_ZOOM = 14;

/**
 * Creates a custom colored circle marker icon for the user position.
 */
function createUserIcon(status: string | null): L.DivIcon {
  const color =
    status === 'INSIDE' || status === 'ENTER'
      ? '#22c55e'
      : status === 'EXIT'
      ? '#ef4444'
      : '#3b82f6';

  const pulseColor =
    status === 'INSIDE' || status === 'ENTER'
      ? 'rgba(34,197,94,0.3)'
      : status === 'EXIT'
      ? 'rgba(239,68,68,0.3)'
      : 'rgba(59,130,246,0.3)';

  return L.divIcon({
    className: 'user-marker-icon',
    html: `
      <div style="position:relative;width:40px;height:40px;">
        <div style="
          position:absolute;
          top:50%;left:50%;
          transform:translate(-50%,-50%);
          width:40px;height:40px;
          border-radius:50%;
          background:${pulseColor};
          animation:markerPulse 2s ease-in-out infinite;
        "></div>
        <div style="
          position:absolute;
          top:50%;left:50%;
          transform:translate(-50%,-50%);
          width:16px;height:16px;
          border-radius:50%;
          background:${color};
          border:3px solid white;
          box-shadow:0 2px 8px rgba(0,0,0,0.4);
        "></div>
      </div>
    `,
    iconSize: [40, 40],
    iconAnchor: [20, 20],
  });
}

/**
 * Inner component that reacts to prop changes to fly the map camera.
 */
function MapController({
  geofences,
  userPosition,
}: {
  geofences: Geofence[];
  userPosition: SimulationPoint | null;
}) {
  const map = useMap();

  // Fit to geofence bounds when geofences change
  useEffect(() => {
    if (geofences.length === 0) return;
    const bounds = L.latLngBounds(
      geofences.map((g) => [g.centerLatitude, g.centerLongitude] as L.LatLngTuple),
    );
    // Pad a bit so circles are fully visible
    map.fitBounds(bounds.pad(0.5), { maxZoom: 15, animate: true });
  }, [geofences, map]);

  // Fly to user position during simulation
  useEffect(() => {
    if (userPosition) {
      map.flyTo([userPosition.latitude, userPosition.longitude], map.getZoom(), {
        duration: 0.8,
      });
    }
  }, [userPosition, map]);

  return null;
}

/**
 * Main map component.
 */
export function MapView({ geofences, userPosition, currentStatus, route }: MapViewProps) {
  const statusStr = currentStatus?.status ?? null;
  const userIcon = useMemo(() => createUserIcon(statusStr), [statusStr]);

  const routeLatLngs: L.LatLngExpression[] = route.map((p) => [p.latitude, p.longitude]);

  return (
    <div className="map-wrapper">
      <MapContainer center={MUMBAI_CENTER} zoom={DEFAULT_ZOOM} className="leaflet-map">
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        <MapController geofences={geofences} userPosition={userPosition} />

        {/* Geofence circles */}
        {geofences.map((gf) => (
          <Circle
            key={gf.id}
            center={[gf.centerLatitude, gf.centerLongitude]}
            radius={gf.radius}
            pathOptions={{
              color: '#3b82f6',
              fillColor: '#3b82f6',
              fillOpacity: 0.12,
              weight: 2,
              dashArray: '6 4',
            }}
          >
            <Popup>
              <div style={{ fontFamily: 'Inter, sans-serif', fontSize: '0.85rem' }}>
                <strong>{gf.name}</strong>
                <br />
                Radius: {gf.radius}m
                <br />
                Center: {gf.centerLatitude.toFixed(4)}, {gf.centerLongitude.toFixed(4)}
              </div>
            </Popup>
          </Circle>
        ))}

        {/* Geofence center markers */}
        {geofences.map((gf) => (
          <Marker key={`center-${gf.id}`} position={[gf.centerLatitude, gf.centerLongitude]}>
            <Popup>
              <strong>{gf.name}</strong> — Center
            </Popup>
          </Marker>
        ))}

        {/* Simulation route polyline */}
        {routeLatLngs.length > 1 && (
          <Polyline
            positions={routeLatLngs}
            pathOptions={{
              color: '#8b5cf6',
              weight: 3,
              opacity: 0.7,
              dashArray: '8 6',
            }}
          />
        )}

        {/* User position marker */}
        {userPosition && (
          <Marker
            position={[userPosition.latitude, userPosition.longitude]}
            icon={userIcon}
          >
            <Popup>
              <div style={{ fontFamily: 'Inter, sans-serif', fontSize: '0.85rem' }}>
                <strong>Current Position</strong>
                <br />
                {userPosition.latitude.toFixed(4)}, {userPosition.longitude.toFixed(4)}
                {currentStatus && (
                  <>
                    <br />
                    Status: <strong>{currentStatus.status}</strong>
                    <br />
                    Distance: {currentStatus.distance.toFixed(1)}m
                  </>
                )}
              </div>
            </Popup>
          </Marker>
        )}
      </MapContainer>
    </div>
  );
}
