/**
 * @module leafletSetup
 * @description Fixes the Leaflet default marker icon paths for Vite's bundler.
 *
 * Leaflet's default icon URLs are hardcoded relative paths that break when
 * the library is consumed via an ES module bundler. This module patches
 * `L.Icon.Default` to use Vite-resolved asset imports instead.
 *
 * **Import this module once** at app startup (e.g. in App.tsx) before any
 * map component renders.
 */

import L from 'leaflet';
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';

// Remove the broken default icon URL resolver
// eslint-disable-next-line @typescript-eslint/no-explicit-any
delete (L.Icon.Default.prototype as any)._getIconUrl;

L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
});
