(() => {
  'use strict';
  const form = document.getElementById('vehicle-form');
  if (!form) return;
  const rows = document.getElementById('attr-rows');
  const err = document.getElementById('vehicle-error');
  const photos = document.getElementById('photos');
  const preview = document.getElementById('photo-preview');
  const meta = (n) => document.querySelector('meta[name="' + n + '"]')?.content || '';
  const show = (m) => { err.textContent = m || ''; err.hidden = !m; };

  // Common attributes come with ready-made choices; "Other" lets the owner type their own.
  const catSel = document.getElementById('category');
  const catName = () => (catSel.selectedOptions[0] ? catSel.selectedOptions[0].textContent : '');
  let PRESETS = window.GR_PRESETS.forCategory(catName());

  const OTHER = '__other__';
  const esc = (t) => String(t).replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));

  function addRow(name, value, unit, fixed) {
    if (rows.children.length >= 10) return;
    const line = document.createElement('div');
    line.className = 'attr-line';
    const nameOpts = Object.keys(PRESETS).map((k) => '<option value="' + esc(k) + '">' + esc(k) + '</option>').join('') +
      '<option value="' + OTHER + '">Other…</option>';
    line.innerHTML = '<div class="a-name-wrap"><span class="a-label"></span><select class="a-pick" aria-label="Attribute">' + nameOpts + '</select>' +
      '<input class="a-name" type="text" maxlength="50" placeholder="Attribute name" hidden></div>' +
      '<div class="a-value-wrap"></div>' +
      '<input class="a-unit" type="text" maxlength="20" placeholder="Unit, e.g. km (optional)" hidden>' +
      '<button class="secondary-button" type="button" aria-label="Remove attribute">✕</button>';
    const pick = line.querySelector('.a-pick'), nameIn = line.querySelector('.a-name');
    const valWrap = line.querySelector('.a-value-wrap'), unitIn = line.querySelector('.a-unit');

    function buildValue(current) {
      const preset = PRESETS[pick.value];
      if (preset && preset.options) {
        const sel = document.createElement('select');
        sel.className = 'a-value';
        sel.setAttribute('aria-label', 'Value');
        sel.innerHTML = preset.options.map((o) => '<option value="' + esc(o) + '">' + esc(o) + '</option>').join('') +
          (current && preset.options.indexOf(current) < 0 ? '<option value="' + esc(current) + '">' + esc(current) + '</option>' : '');
        sel.value = current && (preset.options.indexOf(current) >= 0 || sel.querySelector('option:last-child').value === current) ? current : preset.options[0];
        valWrap.replaceChildren(sel);
      } else {
        const inp = document.createElement('input');
        inp.className = 'a-value'; inp.type = 'text'; inp.maxLength = 100; inp.placeholder = 'Value';
        inp.value = current || '';
        valWrap.replaceChildren(inp);
      }
    }
    function sync(keepValue) {
      const other = pick.value === OTHER;
      nameIn.hidden = !other;
      if (!other) nameIn.value = pick.value;
      else if (!keepValue) nameIn.value = '';
      unitIn.hidden = !other; // ready-made attributes set their own unit
      const preset = PRESETS[pick.value];
      if (!keepValue) unitIn.value = preset && preset.unit ? preset.unit : '';
      buildValue(keepValue ? value : '');
    }
    const usedNames = Array.from(rows.querySelectorAll('.a-name')).map((x) => x.value);
    const startName = name || Object.keys(PRESETS).find((k) => usedNames.indexOf(k) < 0) || 'Other';
    if (PRESETS[startName]) pick.value = startName; else { pick.value = OTHER; nameIn.value = startName; }
    sync(true);
    if (unit) unitIn.value = unit;
    if (fixed) { // Seats and Transmission are always there: the name is a fixed label, only the value changes
      line.querySelector('.a-label').textContent = startName;
      pick.hidden = true;
      line.querySelector('button').hidden = true;
    } else line.querySelector('.a-label').hidden = true;
    pick.addEventListener('change', () => sync(false));
    line.querySelector('button').addEventListener('click', () => line.remove());
    rows.appendChild(line);
  }
  document.getElementById('attr-add').addEventListener('click', () => addRow());
  addRow('Seats', PRESETS.Seats.start, '', true); addRow('Transmission', PRESETS.Transmission.start, '', true);

  // Changing the category swaps the choices: a motorbike has 1-2 seats, no doors, engine size in cc, and so on.
  let lastKind = PRESETS;
  catSel.addEventListener('change', () => {
    const next = window.GR_PRESETS.forCategory(catName());
    if (next === lastKind) return;
    PRESETS = next; lastKind = next;
    Array.from(rows.children).forEach((line) => {
      const pick = line.querySelector('.a-pick');
      if (pick.value !== OTHER && !PRESETS[pick.value]) { line.remove(); return; } // e.g. Doors on a motorbike
      if (pick.value === OTHER) return;
      const p = PRESETS[pick.value];
      const old = line.querySelector('.a-value').value;
      pick.dispatchEvent(new Event('change'));            // rebuilds value choices and unit
      const v = line.querySelector('.a-value');
      if (v.tagName === 'SELECT' && Array.from(v.options).some((o) => o.value === old)) v.value = old;
      else if (v.tagName === 'SELECT' && p.start) v.value = p.start;
    });
  });

  const MAX_PHOTOS = 5, MAX_BYTES = 5 * 1024 * 1024;
  let selected = [];
  function renderPhotos() {
    preview.replaceChildren();
    selected.forEach((f, i) => {
      const box = document.createElement('div');
      box.className = 'photo-tile';
      const img = document.createElement('img');
      img.alt = ''; img.src = URL.createObjectURL(f);
      const rm = document.createElement('button');
      rm.type = 'button'; rm.className = 'photo-remove'; rm.textContent = 'Remove'; rm.setAttribute('aria-label', 'Remove this photo');
      rm.addEventListener('click', () => { selected.splice(i, 1); renderPhotos(); });
      box.append(img, rm);
      if (i === 0) { const tag = document.createElement('span'); tag.className = 'photo-cover'; tag.textContent = 'Cover'; box.appendChild(tag); }
      preview.appendChild(box);
    });
  }
  photos.addEventListener('change', () => {
    show('');
    for (const f of Array.from(photos.files)) {
      if (selected.length >= MAX_PHOTOS) { show('You can add up to 5 photos.'); break; }
      if (f.size > MAX_BYTES) { show('"' + f.name + '" is bigger than 5 MB and was not added.'); continue; }
      selected.push(f);
    }
    photos.value = '';
    renderPhotos();
  });

  form.addEventListener('submit', async (e) => {
    e.preventDefault(); show('');
    const files = selected.slice();
    if (files.length < 1 || files.length > MAX_PHOTOS) return show('Choose between 1 and 5 photos.');
    const lines = Array.from(rows.querySelectorAll('.attr-line')).map((l) => ({
      name: l.querySelector('.a-name').value.trim(), value: l.querySelector('.a-value').value.trim(), unit: l.querySelector('.a-unit').value.trim()
    })).filter((a) => a.name);
    if (lines.length < 1) return show('Add at least one attribute.');
    if (new Set(lines.map((a) => a.name.toLowerCase())).size !== lines.length) return show('Attribute names must be different from each other.');

    const NAME_RE = /^(?=.*\p{L})(?!.*(.)\1{3,})[\p{L}\p{N}][\p{L}\p{N} .+\/\-]{1,49}$/u;
    const makeV = document.getElementById('make').value.trim(), modelV = document.getElementById('model').value.trim();
    if (!NAME_RE.test(makeV)) return show('Make: use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters like "aaaa").');
    if (!NAME_RE.test(modelV)) return show('Model: use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters like "aaaa").');
    const yearV = Number(document.getElementById('year').value), thisYear = new Date().getFullYear();
    if (!Number.isInteger(yearV) || yearV < 1980 || yearV > thisYear) return show('Owned since: enter a year from 1980 to ' + thisYear + '.');
    const priceV = Number(document.getElementById('price').value);
    if (!(priceV >= 20 && priceV <= 5000)) return show('Price per day must be between SAR 20 and SAR 5,000.');
    if (lines.some((a) => a.value === '')) return show('Every attribute needs a value (for example Seats = 5).');
    if (lines.some((a) => a.name.length > 50 || a.value.length > 100 || a.unit.length > 20)) return show('Attribute name up to 50, value up to 100 and unit up to 20 characters.');

    const fd = new FormData();
    fd.append('category', document.getElementById('category').value);
    fd.append('make', document.getElementById('make').value.trim());
    fd.append('model', document.getElementById('model').value.trim());
    fd.append('ownershipYear', document.getElementById('year').value);
    fd.append('baseDailyPrice', document.getElementById('price').value);
    const d = document.getElementById('description').value.trim();
    if (d) fd.append('description', d);
    fd.append('available', document.getElementById('available').checked ? 'true' : 'false');
    lines.forEach((a, i) => {
      fd.append('vehicleAttributes[' + i + '].name', a.name);
      if (a.value !== '' && !isNaN(Number(a.value))) fd.append('vehicleAttributes[' + i + '].valueNumber', a.value);
      else if (a.value !== '') fd.append('vehicleAttributes[' + i + '].valueText', a.value);
      if (a.unit) fd.append('vehicleAttributes[' + i + '].unit', a.unit);
    });
    files.forEach((f) => fd.append('images', f));

    const btn = form.querySelector('button[type=submit]'); btn.disabled = true;
    try {
      let token = meta('_csrf'), header = meta('_csrf_header');
      if (!token) { const c = await (await fetch('/api/csrf', { credentials: 'same-origin' })).json(); token = c.token; header = c.headerName; }
      const res = await fetch('/api/vehicle/add', { method: 'POST', credentials: 'same-origin', headers: { [header]: token, Accept: 'application/json' }, body: fd });
      let data = null; try { data = await res.json(); } catch (x) { /* none */ }
      if (!res.ok) throw new Error((data && (data.error || data.detail)) || ('Could not save the vehicle (' + res.status + ')'));
      window.location.href = '/vehicle/' + data.id;
    } catch (ex) { show(ex.message); btn.disabled = false; }
  });
})();
