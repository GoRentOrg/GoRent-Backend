(() => {
  'use strict';
  const el = document.getElementById('vehicle-map');
  if (!el) return;
  if (typeof L === 'undefined') { GoRentMap.mapUnavailable(el); return; }
  const G = GoRentMap;
  const id = Number(el.dataset.vehicleId) || 0;
  const pos = G.spread(G.cityCentre(el.dataset.city), id);
  const map = G.createMap(el, pos, 11);
  L.marker(pos).addTo(map).bindPopup(G.esc(el.dataset.title) + '<br>' + G.esc(el.dataset.city)).openPopup();
  const link = document.getElementById('vehicle-map-link');
  if (link) link.href = G.googleDirectionsLink(pos[0], pos[1]);
})();
