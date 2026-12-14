/* Notification bell: unread badge + dropdown. Polls /api/notifications every 30 s. */
(function () {
  const tools = document.querySelector('header.bar .tools');
  if (!tools) return;
  const wrap = document.createElement('div');
  wrap.className = 'notif-wrap';
  wrap.innerHTML =
    '<button type="button" class="icon-btn notif-btn" aria-label="Notifications" title="Notifications">' +
    '<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 0 1-3.4 0"/></svg>' +
    '<span class="notif-badge" hidden>0</span></button>' +
    '<div class="notif-panel" hidden><div class="notif-head"><strong>Notifications</strong><button type="button" class="notif-readall">Mark all read</button></div><ul class="notif-list"></ul></div>';
  tools.prepend(wrap);
  const btn = wrap.querySelector('.notif-btn'), badge = wrap.querySelector('.notif-badge');
  const panel = wrap.querySelector('.notif-panel'), list = wrap.querySelector('.notif-list');
  const meta = n => document.querySelector('meta[name="_csrf"]');
  async function csrf() {
    try { return await (await fetch('/api/csrf', {credentials: 'same-origin'})).json(); } catch (e) { return null; }
  }
  async function post(url) {
    const c = await csrf(); const h = {};
    if (c) h[c.headerName] = c.token;
    return fetch(url, {method: 'POST', headers: h, credentials: 'same-origin'});
  }
  // "5 minutes ago", or the date for older ones, in the language chosen on the site
  function when(iso) {
    if (!iso) return null;
    const d = new Date(iso); if (isNaN(d)) return null;
    let lang = 'en'; try { lang = localStorage.getItem('lang') === 'ar' ? 'ar' : 'en'; } catch (e) {}
    const loc = lang === 'ar' ? 'ar-u-ca-gregory-nu-latn' : 'en';
    const sec = Math.round((Date.now() - d.getTime()) / 1000);
    let text;
    if (sec < 45) text = lang === 'ar' ? 'الآن' : 'just now';
    else {
      const rtf = new Intl.RelativeTimeFormat(loc, { numeric: 'auto' });
      if (sec < 3600) text = rtf.format(-Math.max(1, Math.round(sec / 60)), 'minute');
      else if (sec < 86400) text = rtf.format(-Math.round(sec / 3600), 'hour');
      else if (sec < 7 * 86400) text = rtf.format(-Math.round(sec / 86400), 'day');
      else text = new Intl.DateTimeFormat(loc, { day: 'numeric', month: 'short', year: 'numeric' }).format(d);
    }
    const full = new Intl.DateTimeFormat(loc, { dateStyle: 'medium', timeStyle: 'short' }).format(d);
    return { text, full };
  }
  let lastData = null;
  function render(data) {
    lastData = data;
    const u = data.unread || 0;
    badge.textContent = u > 99 ? '99+' : u; badge.hidden = u === 0;
    list.textContent = '';
    if (!data.items || !data.items.length) {
      const li = document.createElement('li'); li.className = 'notif-empty'; li.textContent = 'No notifications yet.'; list.append(li); return;
    }
    data.items.slice(0, 20).forEach(n => {
      const li = document.createElement('li'); li.className = 'notif-item' + (n.read ? '' : ' unread');
      const a = document.createElement(n.link ? 'a' : 'span'); if (n.link) a.href = n.link;
      const t = document.createElement('strong'); t.textContent = n.title || '';
      const m = document.createElement('span'); m.textContent = n.message || n.body || '';
      a.append(t, m);
      const w = when(n.createdAt);
      if (w) { const tm = document.createElement('time'); tm.className = 'notif-time'; tm.dateTime = n.createdAt; tm.textContent = w.text; tm.title = w.full; a.append(tm); }
      a.addEventListener('click', () => { if (!n.read) post('/api/notifications/' + n.id + '/read'); });
      li.append(a); list.append(li);
    });
  }
  async function load() {
    try { const r = await fetch('/api/notifications', {credentials: 'same-origin'}); if (r.ok) render(await r.json()); } catch (e) {}
  }
  btn.addEventListener('click', e => { e.stopPropagation(); panel.hidden = !panel.hidden; if (!panel.hidden) load(); });
  document.addEventListener('click', e => { if (!wrap.contains(e.target)) panel.hidden = true; });
  wrap.querySelector('.notif-readall').addEventListener('click', async () => { await post('/api/notifications/read-all'); load(); });
  load(); setInterval(load, 30000);
  // switching language: redraw the times in the new language (the texts themselves are translated by i18n.js)
  new MutationObserver(() => { if (lastData) render(lastData); }).observe(document.documentElement, { attributes: true, attributeFilter: ['lang'] });
})();
