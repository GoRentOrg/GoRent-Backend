(() => {
  'use strict';
  const root = document.getElementById('browse');
  if (!root || !document.getElementById('filter-form')) return;

  const $ = (id) => document.getElementById(id);
  const form = $('filter-form'), grid = $('vehicle-grid'), summary = $('results-summary'), pager = $('pagination');
  const empty = $('empty-state'), banner = $('error-banner'), loading = $('loading-indicator');
  const FIELDS = { q: 'f-q', category: 'f-category', region: 'f-region', city: 'f-city', minPrice: 'f-min', maxPrice: 'f-max', sort: 'f-sort' };
  const fmt = new Intl.NumberFormat('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  let page = 1, seq = 0, timer = null;

  function el(tag, cls, text) { const n = document.createElement(tag); if (cls) n.className = cls; if (text !== undefined && text !== null) n.textContent = String(text); return n; }

  // ---- state <-> address bar
  function readUrl() {
    const sp = new URLSearchParams(location.search);
    Object.entries(FIELDS).forEach(([k, id]) => { $(id).value = sp.get(k) || (k === 'sort' ? 'newest' : ''); });
    page = Math.max(1, parseInt(sp.get('page'), 10) || 1);
  }
  function params(withPage) {
    const sp = new URLSearchParams();
    Object.entries(FIELDS).forEach(([k, id]) => { const v = $(id).value.trim(); if (v && !(k === 'sort' && v === 'newest')) sp.set(k, v); });
    if (withPage && page > 1) sp.set('page', page);
    return sp;
  }

  // ---- card
  function card(v) {
    const li = el('li', 'vehicle-card');
    const media = el('div', 'vehicle-card-media'); media.setAttribute('aria-hidden', 'true');
    if (v.thumbnailURL) { const img = document.createElement('img'); img.src = v.thumbnailURL; img.alt = ''; img.width = 640; img.height = 480; img.loading = 'lazy'; media.append(img); }
    const body = el('div', 'vehicle-card-body');
    const h = el('h3', 'vehicle-card-title'); const a = el('a', 'vehicle-card-link', v.make + ' ' + v.model); a.href = root.dataset.detailsUrl + encodeURIComponent(v.id); h.append(a);
    const owner = el('p', 'vehicle-card-owner', 'Listed by ');
    const ol = el('a', 'vehicle-card-owner-link', v.nickname || v.username); ol.href = '/users/' + encodeURIComponent(v.username); ol.title = 'View ' + v.username + "'s profile"; owner.append(ol);
    const price = el('p', 'vehicle-card-price');
    price.append(el('strong', '', v.baseDailyPrice != null ? 'SAR ' + fmt.format(v.baseDailyPrice) : 'Price unavailable'));
    if (v.baseDailyPrice != null) price.append(' ', el('span', 'price-unit', '/ day'));
    body.append(el('p', 'vehicle-card-category', v.categoryName), h, owner);
    if (v.cityName && v.cityName !== 'Not specified') body.append(el('p', 'vehicle-card-city', '📍 ' + v.cityName));
    body.append(price);
    li.append(media, body);
    return li;
  }

  function pagerBtn(label, target, cls) {
    if (target === null) { const s = el('span', 'page-btn is-disabled', label); s.setAttribute('aria-disabled', 'true'); return s; }
    const b = el('a', 'page-btn' + (cls ? ' ' + cls : ''), label); b.href = '#'; b.addEventListener('click', (e) => { e.preventDefault(); page = target; run(true); }); return b;
  }

  async function run(scroll) {
    const my = ++seq;
    banner.hidden = true; empty.hidden = true; loading.hidden = false;
    const qs = params(true);
    history.replaceState(null, '', location.pathname + (qs.toString() ? '?' + qs : ''));
    const api = new URLSearchParams(params(false)); api.set('page', page);
    try {
      const res = await fetch(root.dataset.apiUrl + '?' + api, { credentials: 'same-origin', headers: { Accept: 'application/json' } });
      if (res.status === 401 || res.status === 403) { location.href = '/login'; return; }
      if (!res.ok) throw new Error('The server returned ' + res.status);
      const json = await res.json();
      if (my !== seq) return;
      const items = json.content || [], info = json.page || {};
      const total = info.totalElements || 0, pages = info.totalPages || 0;
      if (items.length === 0 && page > 1 && pages > 0) { page = pages; return run(false); }
      loading.hidden = true;
      grid.replaceChildren(...items.map(card)); grid.hidden = items.length === 0;
      empty.hidden = items.length !== 0;
      const active = params(false); active.delete('sort');
      summary.textContent = total === 0 ? 'No vehicles found' : (total === 1 ? '1 vehicle' : total + ' vehicles') + (active.toString() ? ' match your search' : ' available');
      pager.hidden = pages <= 1;
      if (pages > 1) {
        const status = el('p', 'page-status', 'Page '); status.append(el('strong', '', page), ' of ', el('strong', '', pages));
        pager.replaceChildren(pagerBtn('Previous', page > 1 ? page - 1 : null), status, pagerBtn('Next', page < pages ? page + 1 : null));
      }
      if (scroll) window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (ex) {
      if (my !== seq) return;
      loading.hidden = true; grid.hidden = true; pager.hidden = true;
      $('error-message').textContent = 'Could not load vehicles. ' + ex.message; banner.hidden = false;
      summary.textContent = '';
    }
  }

  function clearAll() {
    Object.entries(FIELDS).forEach(([k, id]) => { $(id).value = k === 'sort' ? 'newest' : ''; });
    page = 1; run(false);
  }

  form.addEventListener('submit', (e) => { e.preventDefault(); page = 1; run(false); });
  ['f-category', 'f-region', 'f-city', 'f-sort'].forEach((id) => $(id).addEventListener('change', () => { page = 1; run(false); }));
  ['f-q', 'f-min', 'f-max'].forEach((id) => $(id).addEventListener('input', () => { clearTimeout(timer); timer = setTimeout(() => { page = 1; run(false); }, 350); }));
  $('f-clear').addEventListener('click', clearAll);
  $('empty-clear').addEventListener('click', clearAll);
  $('retry-button').addEventListener('click', () => run(false));
  window.addEventListener('popstate', () => { readUrl(); if (window.GoRentRegionSync) window.GoRentRegionSync(); run(false); });

  readUrl(); if (window.GoRentRegionSync) window.GoRentRegionSync(); run(false);
})();
