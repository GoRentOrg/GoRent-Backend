(() => {
  'use strict';
  // Friendlier attribute rows for the Edit vehicle dialog. The original inputs (name / text value / number value / unit)
  // stay in the page, hidden; this layer shows ready-made choices and copies what the owner picks into them.
  const list = document.getElementById('attribute-rows');
  if (!list) return;
  const catSel = document.getElementById('edit-category');
  const catName = () => (catSel && catSel.selectedOptions[0] ? catSel.selectedOptions[0].textContent : '');
  let PRESETS = window.GR_PRESETS.forCategory(catName());
  let coerce = false; // true right after the category changed: values that do not fit the new category fall back to a valid choice

  const OTHER = '__other__';
  const esc = (t) => String(t).replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
  const field = (row, f) => row.querySelector('[data-field="' + f + '"]');
  const fire = (el) => el.dispatchEvent(new Event('input', { bubbles: true }));
  const tidy = (n) => (n === '' ? '' : String(n).replace(/(\.\d*?)0+$/, '$1').replace(/\.$/, ''));

  function usedNames(except) {
    return Array.from(list.querySelectorAll('.attr-row')).filter((r) => r !== except && r.dataset.removed !== '1')
      .map((r) => field(r, 'name').value.trim().toLowerCase());
  }

  function build(row) {
    const old = row.querySelector('.attr-friendly');
    if (old) old.remove();
    row.classList.add('enhanced');
    const nameIn = field(row, 'name'), textIn = field(row, 'valueText'), numIn = field(row, 'valueNumber'), unitIn = field(row, 'unit');
    const isNew = row.classList.contains('is-new');
    let name = nameIn.value.trim();
    if (isNew && !name) name = Object.keys(PRESETS).find((k) => usedNames(row).indexOf(k.toLowerCase()) < 0) || '';
    const presetKey = Object.keys(PRESETS).find((k) => k.toLowerCase() === name.toLowerCase());
    const fixed = !!presetKey && window.GR_PRESETS.fixed(PRESETS).indexOf(presetKey) >= 0 && !isNew;

    const ui = document.createElement('div');
    ui.className = 'attr-friendly';
    const nameOpts = Object.keys(PRESETS).map((k) => '<option value="' + esc(k) + '">' + esc(k) + '</option>').join('') +
      '<option value="' + OTHER + '">Other…</option>';
    ui.innerHTML = '<div class="af-name"><span class="af-label"></span><select class="af-pick" aria-label="Attribute">' + nameOpts + '</select>' +
      '<input class="af-custom" type="text" maxlength="50" placeholder="Attribute name" hidden></div>' +
      '<div class="af-value"></div>' +
      '<input class="af-unit" type="text" maxlength="20" placeholder="Unit, e.g. km (optional)" hidden>';
    const label = ui.querySelector('.af-label'), pick = ui.querySelector('.af-pick'), custom = ui.querySelector('.af-custom');
    const valBox = ui.querySelector('.af-value'), unitUi = ui.querySelector('.af-unit');

    const currentValue = () => (textIn.value.trim() !== '' ? textIn.value.trim() : tidy(numIn.value.trim()));

    function writeValue(v) {
      const preset = PRESETS[pick.value];
      const numeric = (preset && preset.numeric) || (!preset && /^-?\d+(\.\d+)?$/.test(v));
      if (numeric && /^-?\d+(\.\d+)?$/.test(v)) { numIn.value = v; textIn.value = ''; }
      else { textIn.value = v; numIn.value = ''; }
      fire(textIn); fire(numIn);
    }
    function drawValue(v) {
      const preset = PRESETS[pick.value];
      let ctl;
      if (preset && preset.options) {
        ctl = document.createElement('select');
        const opts = preset.options.slice();
        if (v && opts.indexOf(v) < 0 && !coerce) opts.push(v);
        ctl.innerHTML = opts.map((o) => '<option value="' + esc(o) + '">' + esc(o) + '</option>').join('');
        ctl.value = v && opts.indexOf(v) >= 0 ? v : (preset.start || opts[0]);
      } else {
        ctl = document.createElement('input');
        ctl.type = 'text'; ctl.maxLength = 100; ctl.placeholder = (preset && preset.placeholder) || 'Value'; ctl.value = v || '';
      }
      ctl.className = 'af-val'; ctl.setAttribute('aria-label', 'Value');
      ctl.addEventListener(ctl.tagName === 'SELECT' ? 'change' : 'input', () => writeValue(ctl.value.trim()));
      valBox.replaceChildren(ctl);
      return ctl;
    }
    function applyName(userChange) {
      const other = pick.value === OTHER;
      custom.hidden = !other;
      unitUi.hidden = !other;
      const preset = PRESETS[pick.value];
      if (userChange) {
        nameIn.value = other ? custom.value.trim() : pick.value;
        unitIn.value = preset && preset.unit ? preset.unit : (other ? unitUi.value.trim() : '');
        fire(nameIn); fire(unitIn);
        const ctl = drawValue('');
        if (ctl.tagName === 'SELECT') writeValue(ctl.value); else { textIn.value = ''; numIn.value = ''; fire(textIn); fire(numIn); }
      }
    }

    if (presetKey) pick.value = presetKey;
    else { pick.value = OTHER; custom.value = name; unitUi.value = unitIn.value; }
    applyName(false);
    if (isNew && presetKey) { // a fresh row starts on a real choice
      nameIn.value = presetKey; const p = PRESETS[presetKey]; unitIn.value = p.unit || ''; fire(nameIn); fire(unitIn);
      const ctl = drawValue('');
      if (ctl.tagName === 'SELECT') writeValue(ctl.value);
    } else {
      const ctl = drawValue(currentValue());
      if (coerce && ctl.tagName === 'SELECT') writeValue(ctl.value);
    }

    if (fixed) {
      label.textContent = presetKey; pick.hidden = true;
      const rm = row.querySelector('[data-attr-remove]'); if (rm) rm.hidden = true;
    } else label.hidden = true;

    pick.addEventListener('change', () => applyName(true));
    custom.addEventListener('input', () => { nameIn.value = custom.value.trim(); fire(nameIn); });
    unitUi.addEventListener('input', () => { unitIn.value = unitUi.value.trim(); fire(unitIn); });

    const fields = row.querySelector('.attr-fields');
    fields.before(ui);
  }

  const enhanceAll = () => list.querySelectorAll('.attr-row:not(.enhanced)').forEach(build);
  enhanceAll();
  new MutationObserver(enhanceAll).observe(list, { childList: true });
  if (catSel) catSel.addEventListener('change', () => {
    const next = window.GR_PRESETS.forCategory(catName());
    if (next === PRESETS) return;
    PRESETS = next;
    coerce = true;
    list.querySelectorAll('.attr-row').forEach(build); // choices follow the new category
    coerce = false;
  });
  const form = list.closest('form');
  if (form) form.addEventListener('reset', () => setTimeout(() => list.querySelectorAll('.attr-row').forEach(build), 0));
})();
