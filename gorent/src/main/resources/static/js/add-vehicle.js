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
        inp.className = 'a-value'; inp.type = 'text'; if (preset && preset.numeric) inp.inputMode = 'decimal'; inp.maxLength = 100; inp.placeholder = (preset && preset.placeholder) || 'Value';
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
    else if (PRESETS[startName] && PRESETS[startName].unit) unitIn.value = PRESETS[startName].unit; // ready-made attributes carry their own unit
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
  window.GR_PRESETS.fixed(PRESETS).forEach((k) => addRow(k, PRESETS[k].start, '', true));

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
    // add the attributes the new category always needs (e.g. Max speed for an e-scooter) and keep them at the top
    const have = Array.from(rows.querySelectorAll('.a-pick')).map((x) => x.value);
    window.GR_PRESETS.fixed(PRESETS).filter((k) => have.indexOf(k) < 0).reverse().forEach((k) => {
      addRow(k, PRESETS[k].start, '', true);
      rows.prepend(rows.lastElementChild);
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

  // ---- Checks happen field by field: a field is checked when the user leaves it, then re-checked as they fix it ----
  form.noValidate = true; // we show our own messages instead of the browser's pop-ups
  const NAME_RE = /^(?=.*\p{L})(?!.*(.)\1{3,})[\p{L}\p{N}][\p{L}\p{N} .+\/\-]{1,49}$/u;
  const thisYear = new Date().getFullYear();
  const $ = (id) => document.getElementById(id);
  const touched = new Set();
  const rules = {
    make: () => {
      const v = $('make').value.trim();
      if (!v) return 'Enter the make, for example Toyota.';
      return NAME_RE.test(v) ? '' : 'Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters like "aaaa").';
    },
    model: () => {
      const v = $('model').value.trim();
      if (!v) return 'Enter the model, for example Camry.';
      return NAME_RE.test(v) ? '' : 'Use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters like "aaaa").';
    },
    year: () => {
      const raw = $('year').value.trim();
      if (raw === '') return 'Enter the year you owned it since.';
      const n = Number(raw);
      return Number.isInteger(n) && n >= 1980 && n <= thisYear ? '' : 'Enter a year from 1980 to ' + thisYear + '.';
    },
    price: () => {
      const raw = $('price').value.trim();
      if (raw === '') return 'Enter the price per day.';
      const n = Number(raw);
      if (!(n >= 20 && n <= 5000)) return 'Price per day must be between SAR 20 and SAR 5,000.';
      return /^\d+(\.\d{1,2})?$/.test(raw) ? '' : 'Use at most 2 decimal places, for example 180.50.';
    },
    photos: () => (selected.length < 1 ? 'Add at least one photo.' : '')
  };
  function msgFor(key) {
    let m = form.querySelector('.fv-msg[data-for="' + key + '"]');
    if (m) return m;
    m = document.createElement('p');
    m.className = 'fv-msg'; m.dataset.for = key; m.setAttribute('role', 'alert'); m.hidden = true;
    if (key === 'photos') preview.after(m); else $(key).closest('label').appendChild(m);
    return m;
  }
  function mark(input, text) {
    if (!input) return;
    input.setAttribute('aria-invalid', text ? 'true' : 'false');
  }
  function checkField(key) {
    const text = rules[key]();
    const m = msgFor(key);
    m.textContent = text; m.hidden = !text;
    mark(key === 'photos' ? null : $(key), text);
    return text;
  }
  // Attribute rows
  function lineProblem(line) {
    const name = line.querySelector('.a-name').value.trim();
    const value = line.querySelector('.a-value').value.trim();
    if (!name) return { box: '.a-name', text: 'Enter the attribute name.' };
    const same = Array.from(rows.querySelectorAll('.attr-line')).filter((l) => l !== line &&
      l.querySelector('.a-name').value.trim().toLowerCase() === name.toLowerCase());
    if (same.length) return { box: '.a-name', text: name + ' is already added. Each attribute can only be used once.' };
    if (value === '') return { box: '.a-value', text: 'Enter a value for ' + name + '.' };
    if (value.length > 100) return { box: '.a-value', text: 'The value can be up to 100 characters.' };
    if (PRESETS[name] && PRESETS[name].numeric && !/^\d+(\.\d+)?$/.test(value)) return { box: '.a-value', text: name + ' must be a number, for example 25.' };
    return null;
  }
  function checkLine(line) {
    let m = line.querySelector('.fv-msg');
    if (!m) { m = document.createElement('p'); m.className = 'fv-msg'; m.setAttribute('role', 'alert'); line.appendChild(m); }
    const p = lineProblem(line);
    m.textContent = p ? p.text : ''; m.hidden = !p;
    line.querySelectorAll('.a-name, .a-value').forEach((x) => x.setAttribute('aria-invalid', 'false'));
    if (p) { const box = line.querySelector(p.box); if (box && !box.hidden) box.setAttribute('aria-invalid', 'true'); }
    return !!p;
  }
  form.addEventListener('focusout', (e) => {
    const id = e.target.id, line = e.target.closest && e.target.closest('.attr-line');
    if (rules[id]) { touched.add(id); checkField(id); }
    else if (line && rows.contains(line)) { line.dataset.touched = '1'; checkLine(line); }
  });
  const recheck = (e) => {
    const id = e.target.id, line = e.target.closest && e.target.closest('.attr-line');
    if (rules[id] && touched.has(id)) checkField(id);
    else if (line && rows.contains(line)) {
      // a change can also fix or cause a "used twice" message on the other lines
      rows.querySelectorAll('.attr-line').forEach((l) => { if (l.dataset.touched === '1' || l === line) checkLine(l); });
    }
  };
  form.addEventListener('input', recheck);
  form.addEventListener('change', recheck);
  const photoObserver = new MutationObserver(() => { if (touched.has('photos')) checkField('photos'); });
  photoObserver.observe(preview, { childList: true });
  photos.addEventListener('change', () => { touched.add('photos'); setTimeout(() => checkField('photos'), 0); });

  form.addEventListener('submit', async (e) => {
    e.preventDefault(); show('');
    const files = selected.slice();
    Object.keys(rules).forEach((k) => touched.add(k));
    const problems = Object.keys(rules).filter((k) => checkField(k));
    const lineEls = Array.from(rows.querySelectorAll('.attr-line'));
    lineEls.forEach((l) => { l.dataset.touched = '1'; });
    const badLines = lineEls.filter((l) => checkLine(l));
    if (problems.length || badLines.length) {
      const first = problems.length ? (problems[0] === 'photos' ? photos : $(problems[0])) : badLines[0].querySelector('[aria-invalid="true"]');
      if (first && first.scrollIntoView) first.scrollIntoView({ block: 'center', behavior: 'smooth' });
      if (first && first !== photos && first.focus) first.focus({ preventScroll: true });
      return show('Please fix the fields marked in red.');
    }
    const lines = lineEls.map((l) => ({
      name: l.querySelector('.a-name').value.trim(), value: l.querySelector('.a-value').value.trim(), unit: l.querySelector('.a-unit').value.trim()
    })).filter((a) => a.name);
    if (lines.length < 1) return show('Add at least one attribute.');
    if (lines.some((a) => a.name.length > 50 || a.unit.length > 20)) return show('Attribute name up to 50 and unit up to 20 characters.');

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
