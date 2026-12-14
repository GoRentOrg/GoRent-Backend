(() => {
  const page = document.querySelector('[data-vehicle-id][data-csrf-url]') || document.querySelector('[data-vehicle-id]');
  const dialog = document.getElementById('edit-dialog'); // the photos are managed inside the Edit vehicle dialog
  const delDialog = document.getElementById('delete-dialog');
  if (!page) return;
  const vehicleId = page.dataset.vehicleId;
  const MAX_BYTES = 5 * 1024 * 1024;

  const csrf = async () => {
    const t = document.querySelector('meta[name="_csrf"]'), h = document.querySelector('meta[name="_csrf_header"]');
    if (t && h && t.content && h.content) return { [h.content]: t.content };
    const r = await fetch('/api/csrf', { credentials: 'same-origin', headers: { Accept: 'application/json' } });
    const d = await r.json();
    return { [d.headerName]: d.token };
  };
  async function call(method, url, body, extraHeaders) {
    const res = await fetch(url, { method, body, credentials: 'same-origin',
      headers: Object.assign({ Accept: 'application/json' }, extraHeaders || {}, await csrf()) });
    if (!res.ok) {
      let msg = 'Request failed (' + res.status + ').';
      try { const d = await res.json(); msg = d.error || d.detail || msg; } catch (e) { /* none */ }
      throw new Error(msg);
    }
    return res.status === 204 ? null : res.json().catch(() => null);
  }
  const showErr = (el, msg) => { if (!el) return; el.textContent = msg || ''; el.hidden = !msg; };

  // ---------- photo manager ----------
  if (dialog) {
    const grid = document.getElementById('photo-grid');
    const err = document.getElementById('photos-error');
    const input = document.createElement('input');
    input.type = 'file'; input.multiple = true; input.accept = 'image/jpeg,image/png,image/gif,image/webp'; input.hidden = true;
    document.body.appendChild(input);
    let changed = false;

    async function load() {
      showErr(err, '');
      const res = await fetch('/api/vehicle/' + vehicleId + '/images', { credentials: 'same-origin', headers: { Accept: 'application/json' } });
      const list = res.ok ? await res.json() : [];
      grid.replaceChildren();
      if (!list.length) { const p = document.createElement('p'); p.className = 'field-hint'; p.textContent = 'No photos yet.'; grid.appendChild(p); }
      list.forEach((im) => {
        const tile = document.createElement('div'); tile.className = 'photo-tile';
        const img = document.createElement('img'); img.alt = 'Vehicle photo'; img.src = im.url;
        const rm = document.createElement('button'); rm.type = 'button'; rm.className = 'photo-remove'; rm.textContent = 'Remove';
        rm.addEventListener('click', async () => {
          rm.disabled = true;
          try { await call('DELETE', '/api/vehicle/' + vehicleId + '/images/' + im.imageId); changed = true; await load(); }
          catch (e) { showErr(err, e.message); rm.disabled = false; }
        });
        tile.append(img, rm);
        if (im.thumbnail) { const tag = document.createElement('span'); tag.className = 'photo-cover'; tag.textContent = 'Cover'; tile.appendChild(tag); }
        else {
          const cv = document.createElement('button'); cv.type = 'button'; cv.className = 'photo-make-cover'; cv.textContent = 'Make cover';
          cv.addEventListener('click', async () => {
            try { await call('POST', '/api/vehicle/' + vehicleId + '/images/' + im.imageId + '/cover'); changed = true; await load(); }
            catch (e) { showErr(err, e.message); }
          });
          tile.appendChild(cv);
        }
        grid.appendChild(tile);
      });
    }
    load(); // the photos are shown as soon as the Edit vehicle dialog opens
    document.querySelectorAll('[data-open="edit-dialog"]').forEach((b) => b.addEventListener('click', () => load()));
    document.getElementById('photos-add').addEventListener('click', () => input.click());
    // the page behind (cover photo, gallery) is refreshed once the dialog closes, so unsaved edits in it are never lost
    dialog.addEventListener('close', () => { if (changed) location.reload(); });
    input.addEventListener('change', async () => {
      const files = Array.from(input.files || []); input.value = '';
      if (!files.length) return;
      if (files.length > 5) return showErr(err, 'Please choose at most 5 photos at a time.');
      const big = files.find((f) => f.size > MAX_BYTES);
      if (big) return showErr(err, '"' + big.name + '" is bigger than 5 MB.');
      const body = new FormData(); files.forEach((f) => body.append('images', f));
      const add = document.getElementById('photos-add'); add.disabled = true; add.textContent = 'Uploading...';
      try { await call('POST', '/api/vehicle/' + vehicleId + '/images', body); changed = true; await load(); }
      catch (e) { showErr(err, e.message); }
      finally { add.disabled = false; add.textContent = 'Add photos'; }
    });
  }

  // ---------- delete vehicle ----------
  if (delDialog) {
    const err = document.getElementById('delete-error');
    delDialog.addEventListener('click', (e) => { if (e.target.closest('[data-cancel]')) delDialog.close(); });
    document.getElementById('delete-confirm').addEventListener('click', async (e) => {
      const btn = e.currentTarget; btn.disabled = true; showErr(err, '');
      try {
        await call('POST', '/api/vehicle/delete', vehicleId, { 'Content-Type': 'application/json' });
        window.location.href = '/dashboard';
      } catch (ex) { showErr(err, ex.message); btn.disabled = false; }
    });
  }
})();
