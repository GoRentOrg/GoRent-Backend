(() => {
  'use strict';
  const tr = (s) => (window.GoRentTr ? window.GoRentTr(s) : s);

  const G = window.GoRentMap;
  const meta = (name) => document.querySelector('meta[name="' + name + '"]')?.content || '';
  const API = '/api/rent-and-return';

  async function send(method, url, body) {
    const headers = { Accept: 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    let token = meta('_csrf'), header = meta('_csrf_header');
    if (!token) {
      const c = await (await fetch('/api/csrf', { credentials: 'same-origin' })).json();
      token = c.token; header = c.headerName;
    }
    if (method !== 'GET') headers[header] = token;
    const res = await fetch(url, { method, headers, credentials: 'same-origin', body: body === undefined ? undefined : JSON.stringify(body) });
    let data = null;
    try { data = await res.json(); } catch (e) { /* empty body */ }
    if (!res.ok) throw new Error((data && (data.error || data.detail || data.message)) || ('Request failed (' + res.status + ')'));
    return data;
  }

  const money = (v) => 'SAR ' + Number(v || 0).toLocaleString('en', { maximumFractionDigits: 2 });
  const badge = (text) => '<span class="rr-badge rr-' + String(text).toLowerCase() + '">' + String(text).replace('_', ' ') + '</span>';
  const fmt = (d) => (d ? new Date(d + 'T00:00:00').toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' }) : '—');
  const showError = (el, message) => { if (el) { el.textContent = message; el.hidden = !message; } };

  // ---- pickup-point picker (rent + return pages) ------------------------------------------
  function pickerMap(el, hiddenLat, hiddenLon, centre, zoom, label, textId, meId) {
    if (typeof L === 'undefined') { G.mapUnavailable(el); return null; }
    const map = G.createMap(el, centre, zoom);
    let marker = null;
    function set(lat, lon) {
      hiddenLat.value = lat.toFixed(6); hiddenLon.value = lon.toFixed(6);
      if (!marker) marker = L.marker([lat, lon], { draggable: true }).addTo(map);
      else marker.setLatLng([lat, lon]);
      marker.bindPopup(label).openPopup();
      marker.off('dragend').on('dragend', () => { const p = marker.getLatLng(); set(p.lat, p.lng); });
      const txt = document.getElementById(textId || 'pickup-text');
      if (txt) txt.textContent = lat.toFixed(5) + ', ' + lon.toFixed(5);
    }
    map.on('click', (e) => set(e.latlng.lat, e.latlng.lng));
    const me = document.getElementById(meId || 'use-my-location');
    if (me) me.addEventListener('click', () => {
      if (!navigator.geolocation) return;
      navigator.geolocation.getCurrentPosition((p) => { set(p.coords.latitude, p.coords.longitude); map.setView([p.coords.latitude, p.coords.longitude], 13); });
    });
    set(centre[0], centre[1]);
    return map;
  }

  // ---- rent page --------------------------------------------------------------------------
  const rentForm = document.getElementById('rent-form');
  if (rentForm) {
    const price = Number(rentForm.dataset.price) || 0;
    const start = document.getElementById('start-date'), end = document.getElementById('end-date');
    const lat = document.getElementById('pickup-lat'), lon = document.getElementById('pickup-lon');
    const err = document.getElementById('rent-error'), summary = document.getElementById('cost-summary');
    const today = new Date().toISOString().slice(0, 10);
    start.min = end.min = today;
    start.value = today;
    const nextDay = new Date(Date.now() + 86400000 * 2).toISOString().slice(0, 10);
    end.value = nextDay;
    function recalc() {
      if (!start.value || !end.value) { summary.textContent = ''; return; }
      const days = Math.round((new Date(end.value) - new Date(start.value)) / 86400000) + 1;
      if (days < 1) { summary.textContent = 'The end date must be on or after the start date.'; return; }
      summary.innerHTML = days + (days === 1 ? ' day' : ' days') + ' × ' + money(price) + ' = <strong>' + money(days * price) + '</strong>';
    }
    start.addEventListener('change', () => { end.min = start.value; recalc(); });
    end.addEventListener('change', recalc);
    recalc();
    pickerMap(document.getElementById('pickup-map'), lat, lon, G.cityCentre(rentForm.dataset.city), 11, 'Pickup point');
    rentForm.addEventListener('submit', async (e) => {
      e.preventDefault(); showError(err, '');
      const btn = rentForm.querySelector('button[type=submit]'); btn.disabled = true;
      try {
        const r = await send('POST', API + '/rent-request/send', {
          vehicleId: Number(rentForm.dataset.vehicleId), startDate: start.value, endDate: end.value,
          message: document.getElementById('message').value, pickupLat: lat.value || null, pickupLon: lon.value || null
        });
        window.location.href = '/rent-request/' + r.id;
      } catch (ex) { showError(err, ex.message); btn.disabled = false; }
    });
  }

  // ---- actions (buttons with data-action) -------------------------------------------------
  const ACTIONS = {
    accept: ['/rent-request/accept', 'Accept this request? The vehicle will be marked as rented.'],
    decline: ['/rent-request/decline', 'Decline this request?'],
    cancel: ['/rent-request/cancel', 'Cancel this request?'],
    returned: ['/return-request/returned', 'Confirm that the vehicle has been returned to you?'],
    'ext-accept': ['/return-request/extension/accept', 'Accept this extension request?'],
    'ext-decline': ['/return-request/extension/decline', 'Decline this extension request?'],
    'ext-cancel': ['/return-request/extension/cancel', 'Cancel your extension request?']
  };
  async function runAction(btn, onDone) {
    const a = ACTIONS[btn.dataset.action];
    if (!a) return;
    const body = { id: Number(btn.dataset.id) };
    if (btn.dataset.action === 'decline') {
      // the owner may explain why (optional)
      const box = document.getElementById('decline-reason');
      if (box) {
        if (!window.confirm(tr(a[1]))) return;
        body.reason = box.value.trim();
      } else {
        const why = window.prompt(tr('Reason for declining (optional). Press Cancel to keep the request.'), '');
        if (why === null) return;
        body.reason = why.trim();
      }
    } else if (!window.confirm(tr(a[1]))) return;
    btn.disabled = true;
    if (btn.dataset.action === 'returned') {
      const fee = document.getElementById('return-fee');
      if (fee && fee.value !== '') body.fee = fee.value;
    }
    try { await send('POST', API + a[0], body); onDone(); }
    catch (ex) { window.alert(tr(ex.message)); btn.disabled = false; }
  }
  document.addEventListener('click', (e) => {
    const btn = e.target.closest('button[data-action]');
    if (btn) runAction(btn, () => window.location.reload());
  });

  // ---- request / rental lists -------------------------------------------------------------
  const listPage = document.getElementById('rental-list-page');
  if (listPage) {
    const rentals = listPage.dataset.mode === 'rentals';
    const out = document.getElementById('rental-list');
    const status = document.getElementById('list-status');
    const tabs = document.querySelectorAll('.rr-tab');
    let role = 'renter';

    function card(r) {
      const open = r.status === 'PENDING' || r.status === 'NEGOTIATING';
      let actions = '';
      if (!rentals) {
        if (r.viewerIsOwner && open) actions += '<button class="primary-button" data-action="accept" data-id="' + r.id + '">Accept</button><button class="danger-button" data-action="decline" data-id="' + r.id + '">Decline</button>';
        if (r.viewerIsRenter && open) actions += '<button class="danger-button" data-action="cancel" data-id="' + r.id + '">Cancel request</button>';
      } else {
        if (r.viewerIsRenter && r.rentalStatus === 'ACTIVE') actions += '<a class="primary-button" href="/return/' + r.id + '">Return or extend</a>';
        if (r.viewerIsOwner && r.rentalStatus === 'RETURN_PENDING') actions += '<a class="primary-button" href="/rent-request/' + r.id + '">Review return</a>';
        if (r.viewerIsOwner && r.rentalStatus === 'ACTIVE' && r.extensionEnd) actions += '<a class="primary-button" href="/rent-request/' + r.id + '">Review extension</a>';
      }
      const uname = role === 'owner' ? r.renterUsername : r.ownerUsername;
      const who = (role === 'owner' ? 'Renter: ' : 'Owner: ') + '<a href="/users/' + encodeURIComponent(uname) + '">' + G.esc(uname) + '</a>';
      const vlink = '/vehicle/' + encodeURIComponent(r.vehicleId); // the vehicle's own page
      const img = r.thumbnailURL ? '<img src="' + G.esc(r.thumbnailURL) + '" alt="" width="160" height="120" loading="lazy">' : '<div class="rr-noimg"></div>';
      return '<li class="rr-card"><a class="rr-thumb" href="' + vlink + '" tabindex="-1" aria-hidden="true">' + img + '</a><div class="rr-body">' +
        '<div class="rr-top"><h3><a class="rr-vlink" href="' + vlink + '">' + G.esc(r.vehicleName) + '</a></h3>' + badge(rentals && r.rentalStatus ? r.rentalStatus : r.status) + '</div>' +
        '<p>' + who + ' · ' + G.esc(r.city) + '</p>' +
        '<p>' + fmt(r.startDate) + ' → ' + fmt(r.endDate) + ' · <strong>' + money(r.cost) + '</strong></p>' +
        (rentals && r.daysLeft != null && (r.rentalStatus === 'ACTIVE' || r.rentalStatus === 'RETURN_PENDING') ? '<p>' + (r.daysLeft > 0 ? r.daysLeft + (r.daysLeft === 1 ? ' day left' : ' days left') : r.daysLeft === 0 ? 'Ends today' : 'Overdue by ' + (-r.daysLeft) + (r.daysLeft === -1 ? ' day' : ' days')) + '</p>' : '') +
        '<div class="rr-actions">' + actions + '<a class="secondary-button" href="/rent-request/' + r.id + '">Details</a></div></div></li>';
    }
    async function load(quiet) {
      if (!quiet) { status.textContent = 'Loading…'; out.replaceChildren(); lastHtml = null; } // a quiet refresh keeps what is on screen
      try {
        const items = await send('GET', API + (rentals ? '/rentals' : '/rent-requests') + '?role=' + role);
        status.textContent = items.length ? '' : (rentals ? 'No rentals yet.' : (role === 'owner' ? 'Nobody has asked to rent your vehicles yet.' : 'You have not sent any rent requests yet.'));
        const html = items.map(card).join('');
        if (html !== lastHtml) { out.innerHTML = html; lastHtml = html; } // only redraw when something changed
      } catch (ex) { status.textContent = ex.message; }
    }
    let lastHtml = null;
    tabs.forEach((t) => t.addEventListener('click', () => {
      role = t.dataset.role;
      tabs.forEach((x) => x.setAttribute('aria-selected', String(x === t)));
      load();
    }));
    load();
    // the other side may have accepted, declined or cancelled: keep the list up to date without a reload
    setInterval(() => { if (!document.hidden) load(true); }, 15000);
    document.addEventListener('visibilitychange', () => { if (!document.hidden) load(true); });
  }

  // ---- request detail page: pickup map + return-confirm ----------------------------------
  const detail = document.getElementById('request-detail');
  if (detail && detail.dataset.lat && document.getElementById('detail-map')) {
    const el = document.getElementById('detail-map');
    const lat = Number(detail.dataset.lat), lon = Number(detail.dataset.lon);
    if (typeof L === 'undefined') G.mapUnavailable(el);
    else {
      const map = G.createMap(el, [lat, lon], 13);
      L.marker([lat, lon]).addTo(map).bindPopup('Pickup point').openPopup();
    }
    const gl = document.getElementById('detail-gmaps');
    if (gl) gl.href = G.googleDirectionsLink(lat, lon);
  }

  // ---- renter changes the pickup point ----------------------------------------------------
  const pickupOpen = document.getElementById('pickup-edit-open');
  if (pickupOpen && detail) {
    const panel = document.getElementById('pickup-edit');
    const lat = document.getElementById('pickup-lat'), lon = document.getElementById('pickup-lon');
    const err = document.getElementById('pickup-error');
    let map = null;
    pickupOpen.addEventListener('click', () => {
      panel.hidden = false; pickupOpen.hidden = true; showError(err, '');
      if (!map) {
        const centre = detail.dataset.lat ? [Number(detail.dataset.lat), Number(detail.dataset.lon)] : [24.7136, 46.6753];
        map = pickerMap(document.getElementById('pickup-edit-map'), lat, lon, centre, 13, 'Pickup point');
      } else if (map.invalidateSize) map.invalidateSize();
    });
    document.getElementById('pickup-cancel').addEventListener('click', () => { panel.hidden = true; pickupOpen.hidden = false; });
    document.getElementById('pickup-save').addEventListener('click', async (e) => {
      if (!lat.value || !lon.value) return showError(err, 'Click the map to choose the new pickup point.');
      const btn = e.currentTarget; btn.disabled = true; showError(err, '');
      try {
        await send('POST', API + '/rent-request/pickup', { id: Number(location.pathname.split('/').pop()), pickupLat: lat.value, pickupLon: lon.value });
        window.location.reload();
      } catch (ex) { showError(err, ex.message); btn.disabled = false; }
    });
  }

  // ---- return point: one map; the renter can move the pin and save, the owner sees it read-only ----
  if (detail && detail.dataset.returnLat && document.getElementById('return-map')) {
    const rl = Number(detail.dataset.returnLat), ro = Number(detail.dataset.returnLon);
    const rel = document.getElementById('return-map');
    const rg = document.getElementById('return-gmaps');
    if (rg) rg.href = G.googleDirectionsLink(rl, ro);
    const saveBtn = document.getElementById('return-save');
    if (saveBtn) {
      const lat = document.getElementById('return-lat'), lon = document.getElementById('return-lon');
      const err = document.getElementById('return-error');
      pickerMap(rel, lat, lon, [rl, ro], 13, 'Return point', 'return-text', 'use-my-location-return');
      saveBtn.addEventListener('click', async (e) => {
        const btn = e.currentTarget; btn.disabled = true; showError(err, '');
        try {
          await send('POST', API + '/return-request/point', { id: Number(location.pathname.split('/').pop()), pickupLat: lat.value, pickupLon: lon.value });
          window.location.reload();
        } catch (ex) { showError(err, ex.message); btn.disabled = false; }
      });
    } else if (typeof L === 'undefined') G.mapUnavailable(rel);
    else { const m = G.createMap(rel, [rl, ro], 13); L.marker([rl, ro]).addTo(m).bindPopup('Return point').openPopup(); }
  }

  // ---- extend form (return page) ----------------------------------------------------------
  const extendForm = document.getElementById('extend-form');
  if (extendForm) {
    const input = document.getElementById('new-end-date');
    const summary = document.getElementById('extend-summary');
    const err = document.getElementById('extend-error');
    const price = Number(extendForm.dataset.price) || 0;
    const oldEnd = new Date(extendForm.dataset.end + 'T00:00:00');
    input.addEventListener('change', () => {
      if (!input.value) { summary.textContent = ''; return; }
      const extra = Math.round((new Date(input.value + 'T00:00:00') - oldEnd) / 86400000);
      summary.innerHTML = extra > 0 ? extra + (extra === 1 ? ' extra day' : ' extra days') + ' × ' + money(price) + ' = <strong>' + money(extra * price) + '</strong>' : 'Pick a date after the current end date.';
    });
    extendForm.addEventListener('submit', async (e) => {
      e.preventDefault(); showError(err, '');
      if (!input.value) return showError(err, 'Choose the new end date.');
      const btn = extendForm.querySelector('button[type=submit]'); btn.disabled = true;
      try {
        await send('POST', API + '/return-request/extend', { id: Number(extendForm.dataset.id), newEndDate: input.value });
        window.location.href = '/rent-request/' + extendForm.dataset.id;
      } catch (ex) { showError(err, ex.message); btn.disabled = false; }
    });
  }

  // ---- return page ------------------------------------------------------------------------
  const returnForm = document.getElementById('return-form');
  if (returnForm) {
    const lat = document.getElementById('pickup-lat'), lon = document.getElementById('pickup-lon');
    const err = document.getElementById('return-error');
    pickerMap(document.getElementById('pickup-map'), lat, lon,
      returnForm.dataset.lat ? [Number(returnForm.dataset.lat), Number(returnForm.dataset.lon)] : G.cityCentre(returnForm.dataset.city), 12, 'Return point');
    returnForm.addEventListener('submit', async (e) => {
      e.preventDefault(); showError(err, '');
      const btn = returnForm.querySelector('button[type=submit]'); btn.disabled = true;
      try {
        await send('POST', API + '/return-request/send', { id: Number(returnForm.dataset.id), pickupLat: lat.value || null, pickupLon: lon.value || null });
        window.location.href = '/rent-request/' + returnForm.dataset.id;
      } catch (ex) { showError(err, ex.message); btn.disabled = false; }
    });
  }

  // ---- request page and return page: when the other person changes the request, show it without a manual refresh ----
  (function watchRequest() {
    const m = location.pathname.match(/^\/(?:rent-request|return)\/(\d+)\/?$/);
    if (!m) return;
    const sig = (v) => JSON.stringify([v.status, v.rentalStatus, v.returnStatus, v.returnType, v.returnDate, v.returnFee, v.extensionEnd, v.extensionCost, v.endDate, v.cost, v.declineReason]);
    let base = null;
    async function check() {
      if (document.hidden) return;
      try {
        const v = await send('GET', API + '/rent-request/' + m[1]);
        const now = sig(v);
        if (base === null) { base = now; return; }
        if (now === base) return;
        const a = document.activeElement;
        const busy = document.querySelector('dialog[open]') || (a && /^(INPUT|TEXTAREA|SELECT)$/.test(a.tagName));
        if (!busy) location.reload(); // otherwise wait: what the person is typing must not be lost
      } catch (e) { /* try again next time */ }
    }
    check();
    setInterval(check, 15000);
    document.addEventListener('visibilitychange', check);
  })();
})();
