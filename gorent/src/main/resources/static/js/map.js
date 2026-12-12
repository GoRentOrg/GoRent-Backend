(() => {
  'use strict';
  const page = document.getElementById('map-page');
  if (!page) return;
  const el = document.getElementById('map');
  if (typeof L === 'undefined') { GoRentMap.mapUnavailable(el); return; }

  const G = GoRentMap;
  const list = document.getElementById('map-list');
  const count = document.getElementById('map-count');
  const filter = document.getElementById('map-category');
  const nearBtn = document.getElementById('near-me');
  const detailsUrl = page.dataset.detailsUrl;
  const map = G.createMap(el, G.KSA_CENTRE, 5);
  const markers = new Map();
  let pins = [];
  let origin = null;

  const money = (v) => (v == null ? 'Price unavailable' : 'SAR ' + Number(v).toLocaleString('en', { minimumFractionDigits: 0 }) + ' / day');

  function popup(p) {
    const img = p.thumbnailURL ? '<img src="' + G.esc(p.thumbnailURL) + '" alt="" class="popup-img">' : '';
    return img + '<strong>' + G.esc(p.make + ' ' + p.model) + '</strong><br>' +
      '<span>' + G.esc(p.categoryName) + ' · ' + G.esc(p.cityName) + '</span><br>' +
      '<span>' + money(p.baseDailyPrice) + '</span><br>' +
      '<a href="' + detailsUrl + p.id + '">View details</a>';
  }

  function render() {
    const cat = filter.value;
    const shown = pins.filter((p) => !cat || p.categoryName === cat);
    markers.forEach((m) => m.remove());
    markers.clear();
    list.replaceChildren();
    const bounds = [];
    shown.forEach((p) => {
      const pos = G.spread(G.cityCentre(p.cityName), p.id);
      p._pos = pos;
      const m = L.marker(pos).addTo(map).bindPopup(popup(p));
      markers.set(p.id, m);
      bounds.push(pos);
    });
    const sorted = origin ? shown.slice().sort((a, b) => G.distanceKm(origin, a._pos) - G.distanceKm(origin, b._pos)) : shown;
    sorted.forEach((p) => {
      const li = document.createElement('li');
      li.className = 'map-item';
      const dist = origin ? ' · ' + G.distanceKm(origin, p._pos).toFixed(0) + ' km away' : '';
      li.innerHTML = '<button type="button"><strong>' + G.esc(p.make + ' ' + p.model) + '</strong>' +
        '<span>' + G.esc(p.cityName) + dist + '</span><span>' + money(p.baseDailyPrice) + '</span></button>';
      li.querySelector('button').addEventListener('click', () => {
        map.setView(p._pos, 11);
        markers.get(p.id).openPopup();
      });
      list.appendChild(li);
    });
    count.textContent = shown.length === 1 ? '1 vehicle on the map' : shown.length + ' vehicles on the map';
    if (bounds.length && !origin) map.fitBounds(bounds, { padding: [40, 40], maxZoom: 9 });
  }

  nearBtn.addEventListener('click', () => {
    if (!navigator.geolocation) { count.textContent = 'Your browser cannot share your location.'; return; }
    nearBtn.disabled = true;
    navigator.geolocation.getCurrentPosition((pos) => {
      origin = [pos.coords.latitude, pos.coords.longitude];
      L.circleMarker(origin, { radius: 9, color: '#2563EB', fillOpacity: 0.9 }).addTo(map).bindPopup('You are here');
      map.setView(origin, 8);
      nearBtn.disabled = false;
      render();
    }, () => { count.textContent = 'Location permission was denied.'; nearBtn.disabled = false; }, { timeout: 8000 });
  });
  filter.addEventListener('change', render);

  fetch(page.dataset.apiUrl, { headers: { Accept: 'application/json' }, credentials: 'same-origin' })
    .then((r) => { if (!r.ok) throw new Error(r.status); return r.json(); })
    .then((data) => {
      pins = data;
      Array.from(new Set(pins.map((p) => p.categoryName))).sort().forEach((c) => {
        const o = document.createElement('option'); o.value = c; o.textContent = c; filter.appendChild(o);
      });
      render();
    })
    .catch(() => { count.textContent = 'Could not load vehicles.'; });
})();
