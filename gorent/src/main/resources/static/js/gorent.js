/* GoRent public-page interactions. Public-page enhancements only; no authentication or transactional API requests. */
(() => {
  'use strict';
  const root = document.documentElement;
  const $ = (selector, base = document) => base.querySelector(selector);
  const $$ = (selector, base = document) => [...base.querySelectorAll(selector)];
  let toastTimeout;
  const toast = message => {
    const el = $('#app-toast');
    if (!el) return;
    el.textContent = message;
    el.classList.add('visible');
    clearTimeout(toastTimeout);
    toastTimeout = setTimeout(() => el.classList.remove('visible'), 4500);
  };

  // Theme setting is a UI preference only; never store authentication tokens in localStorage.
  const storedTheme = (() => {try { return localStorage.getItem('gorent-theme'); } catch {return null;} })();
  root.dataset.theme = storedTheme === 'light' ? 'light' : 'dark';
  const syncTheme = () => {
    const light = root.dataset.theme === 'light';
    $$('[data-theme-toggle]').forEach(button => {
      button.setAttribute('aria-label', light ? 'Switch to dark mode' : 'Switch to light mode');
      button.title = light ? 'Dark mode' : 'Light mode';
      const label = $('[data-theme-name]',button);
      if (label) label.textContent = light ? 'Dark Mode' : 'Light Mode';
    });
  };
  $$('[data-theme-toggle]').forEach(button => button.addEventListener('click', () => {
    root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark';
    try {localStorage.setItem('gorent-theme',root.dataset.theme);} catch {}
    syncTheme();
  }));
  syncTheme();
  // Shared teammate fragment uses a checkbox for the theme, not data-theme-toggle.
  const sharedTheme = $('#theme');
  if (sharedTheme) {
    sharedTheme.checked = root.dataset.theme === 'light';
    sharedTheme.addEventListener('change', () => {
      root.dataset.theme = sharedTheme.checked ? 'light' : 'dark';
      try {localStorage.setItem('gorent-theme', root.dataset.theme);} catch {}
      syncTheme();
    });
  }
  const authThemeButton = $('#theme-toggle-btn');
  authThemeButton?.addEventListener('click', () => {
    root.dataset.theme = root.dataset.theme === 'light' ? 'dark' : 'light';
    try {localStorage.setItem('gorent-theme', root.dataset.theme);} catch {}
    syncTheme();
  });

  const menuButton = $('[data-menu-button]');
  const siteNav = $('#site-navigation');
  menuButton?.addEventListener('click', () => {
    const open = siteNav.classList.toggle('open');
    menuButton.setAttribute('aria-expanded', String(open));
  });
  $$('#site-navigation a').forEach(a => a.addEventListener('click', () => {
    siteNav?.classList.remove('open');
    menuButton?.setAttribute('aria-expanded','false');
  }));

  $$('[data-steps-tab]').forEach(tab => tab.addEventListener('click', () => {
    $$('[data-steps-tab]').forEach(t => t.setAttribute('aria-selected',String(t === tab)));
    $$('[data-steps-panel]').forEach(p => {p.hidden = p.dataset.stepsPanel !== tab.dataset.stepsTab;});
  }));
  const days = $('#sample-days');
  if (days) {
    const update = () => {
      const total = Number(days.value) * 250;
      $('#sample-days-value').textContent = `${days.value} days`;
      $('#sample-total').textContent = `${total.toLocaleString('en-US')} SAR`;
    };
    days.addEventListener('input',update);
    update();
  }

  // Front-end consent demonstration; this does not claim to record consent on the server.
  const cookieBanner = $('#cookie-banner');
  if (cookieBanner) {
    let consent;
    try {consent = localStorage.getItem('gorent-cookie-preference');} catch {}
    if (!consent) cookieBanner.classList.add('visible');
    $$('[data-cookie-choice]').forEach(button => button.addEventListener('click', () => {
      try {localStorage.setItem('gorent-cookie-preference',button.dataset.cookieChoice);} catch {}
      cookieBanner.classList.remove('visible');
      toast('Your preference was saved in this browser for the UI preview.');
    }));
    $$('[data-open-cookies]').forEach(button => button.addEventListener('click', () => cookieBanner.classList.add('visible')));
  }

  $$('[data-print]').forEach(button => button.addEventListener('click', () => window.print()));
})();



/* Shared GoRent API helper. All mutating requests include a CSRF header from Thymeleaf meta tags. */
(() => {
  'use strict';
  const $ = s => document.querySelector(s);
  const text = (id, value) => { const node = document.getElementById(id); if (node) node.textContent = value == null || value === '' ? '—' : String(value); };
  const first = (...values) => values.find(v => v !== null && v !== undefined && v !== '');
  const unwrap = data => data && typeof data === 'object' && data.data && typeof data.data === 'object' ? data.data : data;
  const listOf = data => { const v=unwrap(data); return Array.isArray(v) ? v : Array.isArray(v?.content) ? v.content : Array.isArray(v?.items) ? v.items : Array.isArray(v?.vehicles) ? v.vehicles : []; };
  const csrf = () => {
    const token = $('meta[name="_csrf"]')?.getAttribute('content');
    const header = $('meta[name="_csrf_header"]')?.getAttribute('content');
    return token && header ? { [header]: token } : null;
  };
  const basePath = (document.querySelector('script[src*="/js/gorent.js"]')?.getAttribute('src') || '').split('/js/')[0];
  const urlAt = path => basePath + path;
  async function apiFetch(path, options={}) {
    const method = (options.method || 'GET').toUpperCase();
    const headers = new Headers(options.headers || {});
    if (['POST','PATCH','PUT','DELETE'].includes(method)) {
      const h = csrf();
      if (!h) throw new Error('CSRF token unavailable. Reload this page from the GoRent server.');
      Object.entries(h).forEach(([name,value]) => headers.set(name,value));
    }
    if (options.body != null && !(options.body instanceof FormData) && !headers.has('Content-Type')) headers.set('Content-Type','application/json');
    const result = await fetch(urlAt(path), {...options, method, headers, credentials:'same-origin'});
    if (!result.ok) throw new Error(result.status === 401 ? 'Please log in to continue.' : `Unable to load data (${result.status}).`);
    return result.status === 204 ? null : await result.json();
  }
  // Available to teammate JS without duplicating CSRF handling.
  window.GoRent = Object.freeze({ apiFetch });

  const brandStatus = vehicle => {
    const raw = first(vehicle.vehicleStatus,vehicle.vehicle_status,vehicle.status);
    if (raw === 2 || raw === '2' || raw === 'RENTED' || raw === 'IS_RENTED') return 'RENTED';
    if (raw === 1 || raw === '1' || raw === 'RENTABLE') return 'RENTABLE';
    if (raw === 0 || raw === '0' || raw === 'NOT_RENTABLE' || raw === 'UNAVAILABLE') return 'NOT_RENTABLE';
    return 'UNKNOWN';
  };
  const vehicleName = v => [first(v.brand,v.make,v.manufacturer),first(v.model,v.vehicleModel)].filter(Boolean).join(' ') || first(v.name,v.title,'Vehicle');
  const emptyNote = (node, message) => { node.replaceChildren(); const p=document.createElement('p');p.className='info-message';p.textContent=message;node.append(p); };
  const el = (tag, cls, txt) => { const n=document.createElement(tag); if(cls)n.className=cls; if(txt!=null)n.textContent=txt; return n; };
  const money = v => 'SAR ' + Number(v||0).toLocaleString('en',{maximumFractionDigits:2});
  const timeLeft = d => d == null ? '' : d > 0 ? d + (d === 1 ? ' day left' : ' days left') : d === 0 ? 'Ends today' : 'Overdue by ' + (-d) + (d === -1 ? ' day' : ' days');
  const carCard = v => {
    const item = el('div','dashboard-vehicle dv-card');
    const media = el('div','dv-media');
    if (v.thumbnailURL) { const img=document.createElement('img'); img.src=urlAt(v.thumbnailURL); img.alt=''; img.loading='lazy'; media.append(img); }
    else media.append(el('span','dv-noimg','No photo'));
    const body = el('div','dv-body');
    const top = el('div','dv-top');
    top.append(el('strong',null,[v.make,v.model].filter(Boolean).join(' ') || 'Vehicle'));
    const st = brandStatus(v);
    top.append(el('span','dv-status dv-'+st.toLowerCase(), st === 'NOT_RENTABLE' ? 'UNAVAILABLE' : st));
    body.append(top);
    body.append(el('small',null,[v.category, v.year, v.dailyPrice != null ? money(v.dailyPrice)+' / day' : null].filter(Boolean).join(' · ')));
    if (v.attributes && v.attributes.length) {
      const chips = el('div','dv-chips');
      v.attributes.slice(0,6).forEach(a => chips.append(el('span','dv-chip', a.name + ': ' + a.value)));
      body.append(chips);
    }
    if (v.rental) {
      const r = v.rental;
      const box = el('div','dv-rental');
      const by = el('div',null,'Rented by '); const byA = document.createElement('a'); byA.href = urlAt('/users/' + encodeURIComponent(r.renterUsername)); byA.textContent = r.renterUsername; by.append(byA); box.append(by);
      box.append(el('div','dv-days'+(r.daysLeft != null && r.daysLeft < 0 ? ' dv-overdue':''), timeLeft(r.daysLeft) + (r.endDate ? ' (ends ' + r.endDate + ')' : '')));
      if (r.rentalStatus === 'RETURN_PENDING') box.append(el('div',null,'Return requested - confirm it and set any fee'));
      else if (r.extensionEnd) box.append(el('div',null,'Extension requested until ' + r.extensionEnd));
      else if (r.daysLeft != null && r.daysLeft < 0) box.append(el('div',null,'Overdue: you decide any late fee when it is returned (or forgive it)'));
      const ra = document.createElement('a'); ra.href = urlAt('/rent-request/' + r.requestId); ra.textContent = 'Manage rental'; box.append(ra);
      body.append(box);
    }
    const links = el('div','dv-links');
    const id=first(v.vehicleId,v.vehicle_id,v.id);
    if (id !== undefined && /^\d+$/.test(String(id))) {const a=document.createElement('a');a.href=urlAt('/vehicle/'+encodeURIComponent(String(id)));a.textContent='View';links.append(a);}
    body.append(links);
    item.append(media, body);
    return item;
  };
  const rentingCard = r => {
    const item = el('div','dashboard-vehicle dv-card');
    const media = el('div','dv-media');
    if (r.thumbnailURL) { const img=document.createElement('img'); img.src=urlAt(r.thumbnailURL); img.alt=''; img.loading='lazy'; media.append(img); }
    else media.append(el('span','dv-noimg','No photo'));
    const body = el('div','dv-body');
    const top = el('div','dv-top'); top.append(el('strong',null,r.vehicleName), el('span','dv-status dv-rented', r.rentalStatus === 'RETURN_PENDING' ? 'RETURN PENDING' : 'RENTING'));
    body.append(top);
    body.append(el('small',null,'Owner: ' + r.ownerUsername + ' · ' + r.startDate + ' to ' + r.endDate + ' · ' + money(r.cost)));
    body.append(el('div','dv-days'+(r.daysLeft != null && r.daysLeft < 0 ? ' dv-overdue':''), timeLeft(r.daysLeft)));
    const links = el('div','dv-links');
    const a=document.createElement('a'); a.href=urlAt('/rent-request/'+r.requestId); a.textContent='Details'; links.append(a);
    if (r.rentalStatus === 'ACTIVE') { const b=document.createElement('a'); b.href=urlAt('/return/'+r.requestId); b.textContent='Return or extend'; links.append(b); }
    body.append(links);
    item.append(media, body);
    return item;
  };
  async function loadDashboard() {
    const root=$('[data-dashboard]'); if (!root) return;
    const containers = ['dashboard-all','dashboard-rented','dashboard-rentable','dashboard-unavailable'].map(id => document.getElementById(id));
    try {
      const [rawUser,dash] = await Promise.all([apiFetch('/api/account'),apiFetch('/api/dashboard')]);
      const user=unwrap(rawUser) || {};
      const name=first(user.fullName,user.full_name, [first(user.firstName,user.first_name),first(user.lastName,user.last_name)].filter(Boolean).join(' '),user.nickname,user.username,'there');
      text('dashboard-name',name); text('dashboard-username',first(user.username,user.userName));
      const vehicles=dash.owned || [], renting=dash.renting || [];
      const groups={RENTED:[],RENTABLE:[],NOT_RENTABLE:[]};
      vehicles.forEach(v => {const status=brandStatus(v); if(groups[status])groups[status].push(v);});
      text('dashboard-count',vehicles.length);text('rented-count',groups.RENTED.length + renting.length);text('rentable-count',groups.RENTABLE.length);text('unavailable-count',groups.NOT_RENTABLE.length);
      const sets=[vehicles,groups.RENTED,groups.RENTABLE,groups.NOT_RENTABLE];
      containers.forEach((node,i)=>{
        node.replaceChildren();
        if (i === 1) {
          if (groups.RENTED.length) { node.append(el('h3','dv-sub','Rented out by me')); groups.RENTED.forEach(v=>node.append(carCard(v))); }
          if (renting.length) { node.append(el('h3','dv-sub','Vehicles I am renting')); renting.forEach(r=>node.append(rentingCard(r))); }
          if (!groups.RENTED.length && !renting.length) emptyNote(node,'No rented vehicles right now.');
          return;
        }
        if (!sets[i].length) emptyNote(node,i===0?'You have not added a vehicle yet.':'No vehicles in this category.'); else sets[i].forEach(v=>node.append(carCard(v)));
      });
    } catch(e) { containers.forEach(node=>emptyNote(node,e.message));text('dashboard-count','—'); }
  }
  async function loadProfile() {
    const root=$('[data-profile]'); if(!root)return;
    const own=root.dataset.ownProfile === 'true';
    let username=root.dataset.profileUsername;
    if (!own && !username) {const m=window.location.pathname.match(/\/users\/([^/]+)\/?$/); if(m)username=decodeURIComponent(m[1]);}
    try {
      if (!own && !username) throw new Error('Profile username is not available.');
      const raw=await apiFetch(own?'/api/account':'/api/users/'+encodeURIComponent(username));
      const user=unwrap(raw)||{};
      const name=first(user.displayName,user.fullName,user.full_name,[first(user.firstName,user.first_name),first(user.lastName,user.last_name)].filter(Boolean).join(' '),user.nickname,user.username,username);
      text('profile-name',name);text('profile-username','@'+first(user.username,username,''));text('profile-nickname',first(user.nickname,user.displayName));
      // For public profiles, the API is responsible for returning only public values.
      // Never infer private values from local state or expose fields not returned by the API.
      const fields={ email:first(user.email),phone:first(user.phoneNumber,user.phone_number,user.phone),dob:first(user.dateOfBirth,user.birthDate,user.dob),verified:first(user.verificationStatus,user.verified),joined:first(user.createdAt,user.joinDate,user.joinedAt),location:first(user.location, user.city,user.address?.city)};
      Object.entries(fields).forEach(([key,value])=>{const wrapper=document.querySelector(`[data-private-field="${key}"]`);if(wrapper && value !== undefined && value !== null && value !== ''){wrapper.hidden=false;text('profile-'+key,value);}else if(wrapper){wrapper.hidden=true;}});
      text('profile-message',own?'This is your account profile. Edit your account in Settings.':'Only details made public by the account owner are displayed.');
    }catch(e){text('profile-name','Profile unavailable');text('profile-message',e.message);}
  }
  document.addEventListener('DOMContentLoaded',()=>{loadDashboard();loadProfile();});
})();
