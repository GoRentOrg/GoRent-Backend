/* Shared map helpers (Leaflet + OpenStreetMap). Every page that shows a map loads this after Leaflet. */
window.GoRentMap = (function () {
  'use strict';

  // Centre of each city the app knows about (init.sql). Used to place cars and default pickup points.
  const CITIES = {
    'Riyadh': [24.7136, 46.6753], 'Jeddah': [21.4858, 39.1925], 'Dammam': [26.4207, 50.0888],
    'Al Khobar': [26.2172, 50.1971], 'Dhahran': [26.2361, 50.1039], 'Jubail': [27.0046, 49.6460],
    'Qatif': [26.5196, 50.0115], 'Makkah': [21.3891, 39.8579], 'Madinah': [24.5247, 39.5692],
    'Taif': [21.2703, 40.4158], 'Abha': [18.2164, 42.5053], 'Tabuk': [28.3835, 36.5662],
    'Hail': [27.5114, 41.7208], 'Buraydah': [26.3260, 43.9750], 'Al Ahsa': [25.3648, 49.5878],
    'Yanbu': [24.0895, 38.0618], 'Jazan': [16.8892, 42.5511], 'Najran': [17.4917, 44.1322],
    'Al Kharj': [24.1556, 47.3120], 'Diriyah': [24.7343, 46.5753], 'Dawadmi': [24.5075, 44.3918], 'Majmaah': [25.9039, 45.3462],
    'Wadi ad-Dawasir': [20.4923, 44.7894], 'Rabigh': [22.7986, 39.0349], 'Al Qunfudhah': [19.1264, 41.0790], 'Al Ula': [26.6085, 37.9232],
    'Badr': [23.7800, 38.7900], 'Hafar Al Batin': [28.4328, 45.9708], 'Khafji': [28.4391, 48.4913], 'Ras Tanura': [26.6431, 50.1585],
    'Abqaiq': [25.9340, 49.6700], 'Unaizah': [26.0844, 43.9936], 'Al Rass': [25.8694, 43.4973], 'Al Bukayriyah': [26.1400, 43.6600],
    'Khamis Mushait': [18.3000, 42.7333], 'Bisha': [19.9833, 42.6000], 'Al Namas': [19.1167, 42.1333], 'Duba': [27.3513, 35.6901],
    'Al Wajh': [26.2325, 36.4636], 'Tayma': [27.6300, 38.5500], 'Arar': [30.9753, 41.0381], 'Rafha': [29.6269, 43.4948],
    'Turaif': [31.6725, 38.6637], 'Sabya': [17.1500, 42.6200], 'Abu Arish': [16.9690, 42.8310], 'Samtah': [16.5967, 42.9442],
    'Sharurah': [17.4833, 47.1167], 'Al Baha': [20.0129, 41.4677], 'Baljurashi': [19.8561, 41.5586], 'Al Mandaq': [20.1667, 41.2833],
    'Sakaka': [29.9697, 40.2064], 'Dumat Al Jandal': [29.8115, 39.8700], 'Al Qurayyat': [31.3317, 37.3428]
  };
  const KSA_CENTRE = [24.0, 45.0];

  function cityCentre(name) { return CITIES[name] || KSA_CENTRE; }

  // A stable small offset per car, so cars in the same city do not sit exactly on top of each other.
  function spread(centre, id) {
    const angle = ((id * 137) % 360) * Math.PI / 180;
    const radius = 0.015 + ((id * 29) % 7) * 0.004;
    return [centre[0] + Math.sin(angle) * radius, centre[1] + Math.cos(angle) * radius];
  }

  function createMap(element, centre, zoom) {
    const map = L.map(element, { scrollWheelZoom: true }).setView(centre, zoom);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);
    return map;
  }

  function googleMapsLink(lat, lon) {
    return 'https://www.google.com/maps/search/?api=1&query=' + encodeURIComponent(lat + ',' + lon);
  }
  function googleDirectionsLink(lat, lon) {
    return 'https://www.google.com/maps/dir/?api=1&destination=' + encodeURIComponent(lat + ',' + lon);
  }

  function esc(value) {
    return String(value == null ? '' : value).replace(/[&<>"']/g, (c) =>
      ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function distanceKm(a, b) {
    const rad = Math.PI / 180, dLat = (b[0] - a[0]) * rad, dLon = (b[1] - a[1]) * rad;
    const h = Math.sin(dLat / 2) ** 2 + Math.cos(a[0] * rad) * Math.cos(b[0] * rad) * Math.sin(dLon / 2) ** 2;
    return 6371 * 2 * Math.asin(Math.sqrt(h));
  }

  function mapUnavailable(element) {
    element.innerHTML = '<p class="map-fallback">The map could not be loaded. Check your internet connection.</p>';
  }

  return { CITIES, KSA_CENTRE, cityCentre, spread, createMap, googleMapsLink, googleDirectionsLink, esc, distanceKm, mapUnavailable };
})();
