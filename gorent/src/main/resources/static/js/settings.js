(() => {
  'use strict';
  if (!document.getElementById('account-line')) return;
  const $ = (id) => document.getElementById(id);
  const meta = (n) => document.querySelector('meta[name="' + n + '"]')?.content || '';
  async function call(method, url, body) {
    let token = meta('_csrf'), header = meta('_csrf_header');
    if (!token) { const c = await (await fetch('/api/csrf', { credentials: 'same-origin' })).json(); token = c.token; header = c.headerName; }
    const headers = { Accept: 'application/json' };
    if (method !== 'GET') headers[header] = token;
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    const res = await fetch(url, { method, headers, credentials: 'same-origin', body: body === undefined ? undefined : JSON.stringify(body) });
    let data = null; try { data = await res.json(); } catch (e) { /* none */ }
    if (!res.ok) {
      let msg = data && (data.error || data.detail || data.message);
      if (data && data.errors) msg = Object.values(data.errors).join(' ');
      throw new Error(msg || ('Request failed (' + res.status + ')'));
    }
    return data;
  }
  const flash = (el, text) => { el.textContent = text; el.hidden = false; setTimeout(() => { el.hidden = true; }, 2500); };
  const fail = (el, text) => { el.textContent = text; el.hidden = false; };

  // ---- tabs
  const tabs = document.querySelectorAll('.st-tab');
  function show(name) {
    tabs.forEach(t => t.classList.toggle('active', t.dataset.tab === name));
    document.querySelectorAll('.st-pane').forEach(p => { p.hidden = p.id !== 'pane-' + name; });
    try { history.replaceState(null, '', '#' + name); } catch (e) {}
  }
  tabs.forEach(t => t.addEventListener('click', () => show(t.dataset.tab)));
  const h = (location.hash || '').slice(1);
  if (['profile', 'privacy', 'account'].includes(h)) show(h);

  // ---- city -> street filter
  const city = $('p-city'), street = $('p-street');
  function filterStreets() {
    let firstVisible = null;
    [...street.options].forEach(o => {
      const ok = o.dataset.cityId === city.value; o.hidden = !ok; o.disabled = !ok;
      if (ok && !firstVisible) firstVisible = o;
    });
    if (street.selectedOptions[0] && street.selectedOptions[0].disabled && firstVisible) street.value = firstVisible.value;
  }
  const cur = street.selectedOptions[0];
  if (cur && cur.dataset.cityId) city.value = cur.dataset.cityId;
  city.addEventListener('change', filterStreets); filterStreets();
  city.dispatchEvent(new Event('change')); // lets the region picker follow the city

  // ---- profile
  let deleteNick = false, deletePhone = false;
  $('p-nick-del').addEventListener('click', () => { $('p-nick').value = ''; deleteNick = true; });
  $('p-phone-del').addEventListener('click', () => {
    if (!confirm(window.GoRentTr('Without a phone number people cannot contact you about a vehicle. Delete it?'))) return;
    $('p-phone').value = ''; deletePhone = true;
  });
  $('p-nick').addEventListener('input', () => { deleteNick = false; });
  $('p-phone').addEventListener('input', () => { deletePhone = false; });
  $('profile-form').addEventListener('submit', async (e) => {
    e.preventDefault(); $('profile-error').hidden = true;
    const nick = $('p-nick').value.trim(), phone = $('p-phone').value.trim();
    const body = {
      fname: $('p-fname').value.trim(), lname: $('p-lname').value.trim(),
      location: Number(street.value) || null, dob: $('p-dob').value || null,
      nickname: nick || null, deleteNickname: deleteNick && !nick,
      phoneNumber: phone || null, deletePhoneNumber: deletePhone && !phone
    };
    try { await call('POST', '/api/account/change-profile-values', body); deleteNick = deletePhone = false; flash($('profile-ok'), 'Saved.'); loadData(); }
    catch (ex) { fail($('profile-error'), ex.message); }
  });

  // ---- privacy
  const PRIV = [['showFullName', 'Show my real name publicly', 'showRealName'], ['showLocation', 'Show my location publicly', 'showLocation'],
                ['showEmail', 'Show my email publicly', 'showEmail'], ['showPhone', 'Show my phone number publicly', 'showPhone'],
                ['showDob', 'Show my date of birth publicly', 'showDob']];
  const state = {};
  function renderPrivacy() {
    const box = $('privacy-rows'); box.replaceChildren();
    PRIV.forEach(([key, label]) => {
      const row = document.createElement('label'); row.className = 'switch-row';
      row.innerHTML = '<span></span><input type="checkbox">'; row.firstChild.textContent = label;
      const input = row.querySelector('input'); input.checked = !!state[key];
      input.addEventListener('change', () => { state[key] = input.checked; });
      box.appendChild(row);
    });
  }
  $('privacy-save').addEventListener('click', async () => {
    try { await call('POST', '/api/account/change-privacy-settings', Object.fromEntries(PRIV.map(([k]) => [k, !!state[k]]))); flash($('privacy-note'), 'Saved.'); }
    catch (ex) { flash($('privacy-note'), ex.message); }
  });

  // ---- account data / 2FA
  let twofa = false;
  function paint2fa() { $('toggle-2fa').textContent = twofa ? 'Disable' : 'Enable'; }
  function loadData() {
    return call('GET', '/api/account/get-data').then((u) => {
      $('account-line').textContent = u.firstName + ' ' + u.lastName + ' (@' + u.username + ') · ' + u.email;
      $('email-current').textContent = 'Current email: ' + u.email;
      twofa = !!u.twoFactorEnabled; paint2fa();
      PRIV.forEach(([k, , f]) => { state[k] = u[f]; }); renderPrivacy();
    }).catch((ex) => { $('account-line').textContent = ex.message; });
  }
  loadData();
  $('toggle-2fa').addEventListener('click', async () => {
    try { await call('POST', '/api/account/toggle-2fa'); twofa = !twofa; paint2fa(); flash($('twofa-note'), twofa ? 'Two-factor authentication is on.' : 'Two-factor authentication is off.'); }
    catch (ex) { flash($('twofa-note'), ex.message); }
  });

  // ---- password
  $('password-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const err = $('password-error'), ok = $('password-ok'); err.hidden = true; ok.hidden = true;
    try {
      await call('POST', '/api/account/change-password', { currentPassword: $('current-password').value, newPassword: $('new-password').value });
      e.target.reset(); ok.hidden = false;
    } catch (ex) { fail(err, ex.message); }
  });

  // ---- email change (password -> emailed code)
  $('email-form').addEventListener('submit', async (e) => {
    e.preventDefault(); $('email-error').hidden = true;
    try {
      await call('POST', '/api/account/change-email', { newEmail: $('new-email').value.trim(), password: $('email-password').value });
      $('email-form').hidden = true; $('email-code-form').hidden = false; $('email-code').focus();
    } catch (ex) { fail($('email-error'), ex.message); }
  });
  $('email-code-form').addEventListener('submit', async (e) => {
    e.preventDefault(); $('email-code-error').hidden = true;
    try {
      await call('POST', '/api/otp/verify', { code: $('email-code').value.trim() });
      $('email-ok').hidden = false; $('email-code-form').querySelector('button').disabled = true; loadData();
    } catch (ex) { fail($('email-code-error'), ex.message); }
  });

  // ---- download my data
  $('get-data').addEventListener('click', async () => {
    try {
      const data = await call('GET', '/api/account/get-data');
      const a = document.createElement('a');
      a.href = URL.createObjectURL(new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' }));
      a.download = 'my-gorent-data.json'; a.click(); setTimeout(() => URL.revokeObjectURL(a.href), 2000);
    } catch (ex) { alert(ex.message); }
  });

  // ---- delete account
  $('delete-form').addEventListener('submit', async (e) => {
    e.preventDefault(); $('delete-error').hidden = true;
    if (!confirm(window.GoRentTr('Delete your account? Within about a minute your account, your vehicles, your requests and your photos are permanently removed. You will be logged out now.'))) return;
    try {
      await call('POST', '/api/account/delete', { password: $('delete-password').value });
      const c = await (await fetch('/api/csrf', { credentials: 'same-origin' })).json();
      const f = document.createElement('form'); f.method = 'post'; f.action = '/logout';
      const i = document.createElement('input'); i.type = 'hidden'; i.name = '_csrf'; i.value = c.token; f.append(i);
      document.body.append(f); f.submit();
    } catch (ex) { fail($('delete-error'), ex.message); }
  });
})();

// ---- profile picture ----
(() => {
  const pick = document.getElementById('avatar-pick');
  if (!pick) return;
  const file = document.getElementById('avatar-file');
  const err = document.getElementById('avatar-error');
  const remove = document.getElementById('avatar-remove');
  const fail = (m) => { err.textContent = m; err.hidden = !m; };
  async function csrf() { const c = await (await fetch('/api/csrf', { credentials: 'same-origin' })).json(); return { [c.headerName]: c.token }; }
  async function call(url, body) {
    const res = await fetch(url, { method: 'POST', credentials: 'same-origin', headers: await csrf(), body });
    if (!res.ok) {
      let d = null; try { d = await res.json(); } catch (x) { /* empty */ }
      throw new Error((d && (d.error || d.detail || d.message)) || 'Could not update the picture');
    }
  }
  pick.addEventListener('click', () => file.click());
  file.addEventListener('change', async () => {
    if (!file.files[0]) return;
    fail(''); pick.disabled = true;
    try { const fd = new FormData(); fd.append('file', file.files[0]); await call('/api/account/avatar', fd); window.location.reload(); }
    catch (e) { fail(e.message); pick.disabled = false; file.value = ''; }
  });
  if (remove) remove.addEventListener('click', async () => {
    fail('');
    try { await call('/api/account/avatar/delete'); window.location.reload(); } catch (e) { fail(e.message); }
  });
})();
