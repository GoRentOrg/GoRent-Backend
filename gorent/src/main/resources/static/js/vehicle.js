(() => {
  'use strict';

  const page = document.getElementById('vehicle-page');
  if (!page) return;

  // ---------- Gallery ----------
  const stage = document.querySelector('#gallery .gallery-stage');
  const thumbsList = document.getElementById('gallery-thumbs');
  const prev = document.getElementById('gallery-prev');
  const next = document.getElementById('gallery-next');
  const count = document.getElementById('gallery-count');
  const title = document.getElementById('vehicle-title').textContent;

  let urls = thumbsList
    ? Array.from(thumbsList.querySelectorAll('button[data-src]')).map((button) => button.dataset.src)
    : [];
  let image = document.getElementById('gallery-image');
  let index = 0;

  if (!urls.length && image && image.getAttribute('src')) urls = [image.getAttribute('src')];

  function removeUrl(url) {
    urls = urls.filter((candidate) => candidate !== url);
    if (thumbsList) {
      thumbsList.querySelectorAll('button[data-src]').forEach((button) => {
        if (button.dataset.src === url) button.closest('li').remove();
      });
    }
  }

  function updateControls() {
    const several = urls.length > 1;
    prev.hidden = !several;
    next.hidden = !several;
    count.hidden = !several;
    if (thumbsList) thumbsList.hidden = !several;
    if (several) count.textContent = (index + 1) + ' / ' + urls.length;
    if (thumbsList) {
      thumbsList.querySelectorAll('button[data-src]').forEach((button) => {
        if (button.dataset.src === urls[index]) button.setAttribute('aria-current', 'true');
        else button.removeAttribute('aria-current');
      });
    }
  }

  function show(newIndex) {
    if (!urls.length) {
      if (image) image.remove();
      image = null;
      updateControls();
      return;
    }
    index = (newIndex + urls.length) % urls.length;
    if (!image) {
      image = document.createElement('img');
      image.id = 'gallery-image';
      image.width = 1200;
      image.height = 900;
      image.addEventListener('error', onImageError);
      stage.prepend(image);
    }
    image.alt = title;
    image.src = urls[index];
    updateControls();
  }

  function onImageError() {
    removeUrl(image.getAttribute('src'));
    show(Math.min(index, urls.length - 1));
  }

  if (image) image.addEventListener('error', onImageError);
  if (image && image.complete && image.naturalWidth === 0) onImageError();

  if (thumbsList) {
    thumbsList.addEventListener('error', (event) => {
      if (event.target instanceof HTMLImageElement) {
        const button = event.target.closest('button[data-src]');
        if (button) {
          removeUrl(button.dataset.src);
          show(Math.min(index, urls.length - 1));
        }
      }
    }, true);
    thumbsList.addEventListener('click', (event) => {
      const button = event.target instanceof Element ? event.target.closest('button[data-src]') : null;
      if (button) show(urls.indexOf(button.dataset.src));
    });
  }

  prev.addEventListener('click', () => show(index - 1));
  next.addEventListener('click', () => show(index + 1));
  updateControls();

  let busy = false;

  // ---------- Request cooldown ----------
  // The server sends the absolute end of the cooldown and its own clock, so reloading never restarts the wait.
  // The rent link only gets its href after the cooldown; the server must still reject requests made earlier.
  const cooldownLink = document.getElementById('cooldown-button');
  const cooldownMessage = document.getElementById('cooldown-message');

  if (cooldownLink) {
    const endsAt = Number(cooldownLink.dataset.cooldownEnds);
    const serverNow = Number(cooldownLink.dataset.serverNow);

    if (Number.isFinite(endsAt) && Number.isFinite(serverNow)) {
      const loadedAt = performance.now();

      const tick = () => {
        const left = endsAt - serverNow - (performance.now() - loadedAt);
        if (left <= 0) {
          cooldownLink.setAttribute('href', cooldownLink.dataset.href);
          cooldownLink.removeAttribute('aria-disabled');
          if (cooldownMessage) cooldownMessage.textContent = 'You can send a new request now.';
          return;
        }
        if (cooldownMessage) {
          const total = Math.ceil(left / 1000);
          const seconds = String(total % 60).padStart(2, '0');
          cooldownMessage.textContent = 'You can send a new request in ' + Math.floor(total / 60) + ':' + seconds + '.';
        }
        setTimeout(tick, Math.min(left, 1000));
      };
      tick();
    }
  }

  // ---------- Mutations ----------
  const panelError = document.getElementById('panel-error');
  const panelStatus = document.getElementById('panel-status');
  const vehicleId = Number(page.dataset.vehicleId);
  const endpoints = {
    toRentable: page.dataset.rentableUrl,
    toUnavailable: page.dataset.unavailableUrl,
    modify: page.dataset.modifyUrl
  };

  // A decimal typed by the user, kept as text so it is sent as an exact JSON number literal
  // (no rounding, no exponent notation, trailing zeros kept).
  class DecimalText {
    constructor(text) { this.text = text; }
  }

  // Integration assumption: the endpoints accept a JSON body. Only this function chooses the encoding.
  function encodeBody(payload) {
    const tag = 'decimal-' + Math.random().toString(36).slice(2) + '-';
    const literals = [];
    const json = JSON.stringify(payload, (key, value) => {
      if (value instanceof DecimalText) {
        literals.push(value.text);
        return tag + (literals.length - 1);
      }
      return value;
    });
    const body = json.replace(new RegExp('"' + tag + '(\\d+)"', 'g'), (match, index) => literals[Number(index)]);
    return { contentType: 'application/json', body };
  }

  async function csrfHeader() {
    const token = document.querySelector('meta[name="_csrf"]');
    const header = document.querySelector('meta[name="_csrf_header"]');
    if (token && header && token.content && header.content) return { [header.content]: token.content };
    const response = await fetch(page.dataset.csrfUrl, { credentials: 'same-origin', headers: { Accept: 'application/json' } });
    if (!response.ok) throw new Error('Could not obtain a security token. Reload the page and try again.');
    const data = await response.json();
    if (!data || !data.token || !data.headerName) throw new Error('Could not obtain a security token. Reload the page and try again.');
    return { [data.headerName]: data.token };
  }

  async function readProblem(response) {
    try {
      const data = await response.json();
      if (data && typeof data === 'object') {
        if (typeof data.detail === 'string' && data.detail) return data.detail;
        if (typeof data.message === 'string' && data.message) return data.message;
        if (typeof data.error === 'string' && data.error) return data.error;
      }
    } catch (ignored) { /* body is not JSON */ }
    return '';
  }

  async function failureMessage(response) {
    const detail = await readProblem(response);
    if (response.status === 401) return 'Please sign in again to continue.';
    if (response.status === 403) return detail || 'You are not allowed to do this, or your session expired. Reload the page and try again.';
    if (response.status === 404) return detail || 'This vehicle could not be found.';
    if (response.status === 409) return detail || 'This action conflicts with the current state of the vehicle. Reload the page and try again.';
    if (response.status === 429) return detail || 'Too many attempts. Please wait a moment and try again.';
    if (response.status >= 500) return detail || 'The server had a problem. Please try again later.';
    return detail || 'The server rejected this request (' + response.status + ').';
  }

  async function postJson(url, payload) {
    const encoded = encodeBody(payload);
    const response = await fetch(url, {
      method: 'POST',
      credentials: 'same-origin',
      headers: Object.assign({ 'Content-Type': encoded.contentType, Accept: 'application/json' }, await csrfHeader()),
      body: encoded.body
    });
    if (response.redirected || response.status === 401) throw new Error('Please sign in again to continue.');
    if (!response.ok) throw new Error(await failureMessage(response));
  }

  function setBusy(value) {
    busy = value;
    page.setAttribute('aria-busy', String(value));
    page.querySelectorAll('[data-action], dialog form button[type="submit"]').forEach((button) => {
      if (value) {
        button.dataset.wasDisabled = button.disabled ? '1' : '';
        button.disabled = true;
      } else {
        button.disabled = button.dataset.wasDisabled === '1';
        delete button.dataset.wasDisabled;
      }
    });
    refreshAttributeControls();
  }

  // Runs one mutation at a time. Success is only announced after the server answered 2xx; the page then
  // reloads so the server-rendered state is authoritative.
  async function mutate(url, payload, showError) {
    if (busy) return false;
    setBusy(true);
    showError('');
    try {
      await postJson(url, payload);
    } catch (error) {
      setBusy(false);
      showError(error instanceof TypeError ? 'Could not reach the server. Check your connection and try again.' : error.message);
      return false;
    }
    if (panelStatus) {
      panelStatus.textContent = 'Done. Updating the page…';
      panelStatus.hidden = false;
    }
    window.location.reload();
    return true;
  }

  function showPanelError(message) {
    panelError.textContent = message;
    panelError.hidden = !message;
  }

  page.addEventListener('click', (event) => {
    const button = event.target instanceof Element ? event.target.closest('[data-action]') : null;
    if (!button || button.disabled) return;
    if (button.dataset.action === 'to-rentable') {
      mutate(endpoints.toRentable, { vehicleId }, showPanelError);
    }
  });

  const editForm = document.getElementById('edit-form');

  // ---------- Dialogs ----------
  page.addEventListener('click', (event) => {
    const opener = event.target instanceof Element ? event.target.closest('[data-open]') : null;
    if (!opener) return;
    const dialog = document.getElementById(opener.dataset.open);
    if (dialog && typeof dialog.showModal === 'function' && !dialog.open) dialog.showModal();
  });

  page.querySelectorAll('dialog').forEach((dialog) => {
    dialog.addEventListener('cancel', (event) => { if (busy) event.preventDefault(); });
    const cancel = dialog.querySelector('[data-cancel]');
    if (cancel) {
      cancel.addEventListener('click', () => {
        if (busy) return;
        const form = dialog.querySelector('form');
        if (form === editForm) resetAttributeRows();
        form.reset();
        clearErrors(form);
        dialog.close();
      });
    }
  });

  function clearErrors(form) {
    form.querySelectorAll('.field-error, .row-error').forEach((node) => { node.hidden = true; node.textContent = ''; });
    form.querySelectorAll('[aria-invalid]').forEach((node) => node.removeAttribute('aria-invalid'));
    const general = form.querySelector('[data-form-error]');
    if (general) { general.hidden = true; general.textContent = ''; }
  }

  function showFieldErrors(form, errors) {
    let first = null;
    form.querySelectorAll('.field-error[id]').forEach((node) => {
      const name = node.id.replace(/-error$/, '');
      const message = errors[name];
      node.textContent = message || '';
      node.hidden = !message;
      const control = form.elements[name];
      if (control && control.setAttribute) {
        if (message) { control.setAttribute('aria-invalid', 'true'); first = first || control; }
        else control.removeAttribute('aria-invalid');
      }
    });
    if (first) first.focus();
    else if (errors.temporary) form.querySelector('input[name="temporary"]').focus();
    return Object.keys(errors).length === 0;
  }

  function showFormError(form) {
    const general = form.querySelector('[data-form-error]');
    return (message) => {
      general.textContent = message;
      general.hidden = !message;
    };
  }

  // ---------- Unavailable dialog ----------
  const unavailableForm = document.getElementById('unavailable-form');
  if (unavailableForm) {
    unavailableForm.addEventListener('submit', async (event) => {
      event.preventDefault();
      if (busy) return;
      clearErrors(unavailableForm);
      const choice = unavailableForm.querySelector('input[name="temporary"]:checked');
      const endDate = unavailableForm.elements.endDate.value;
      const errors = {};
      if (!choice) errors.temporary = 'Choose whether this is temporary or permanent.';
      if (endDate && !/^\d{4}-\d{2}-\d{2}$/.test(endDate)) errors.endDate = 'Enter a valid date.';
      if (!showFieldErrors(unavailableForm, errors)) return;
      const reason = unavailableForm.elements.reason.value.trim();
      await mutate(endpoints.toUnavailable, {
        vehicleId,
        temporary: choice.value === 'true',
        reason: reason || null,
        endDate: endDate || null
      }, showFormError(unavailableForm));
    });
  }

  // ---------- Edit dialog ----------
  const MAX_ATTRIBUTES = 10;
  const rowList = document.getElementById('attribute-rows');
  const rowTemplate = document.getElementById('attribute-row-template');
  const addButton = document.getElementById('attribute-add');
  const attributeNote = document.getElementById('attribute-empty');
  let rowCounter = 0;

  const rows = () => (rowList ? Array.from(rowList.querySelectorAll('.attr-row')) : []);
  const isRemoved = (row) => row.dataset.removed === '1';
  const liveRows = () => rows().filter((row) => !isRemoved(row));
  const rowInput = (row, field) => row.querySelector('[data-field="' + field + '"]');

  function numberLabelFor(row) {
    rowCounter += 1;
    row.setAttribute('role', 'group');
    row.setAttribute('aria-label', row.classList.contains('is-new') ? 'New attribute' : 'Attribute ' + rowInput(row, 'name').defaultValue);
    row.querySelectorAll('input').forEach((input) => {
      const label = input.closest('label');
      input.id = 'attr-' + rowCounter + '-' + input.dataset.field;
      label.htmlFor = input.id;
    });
  }

  function refreshAttributeControls() {
    const count = liveRows().length;
    if (addButton) addButton.disabled = busy || count >= MAX_ATTRIBUTES;
    if (attributeNote) attributeNote.hidden = count > 0;
  }

  function setRemoved(row, removed) {
    row.dataset.removed = removed ? '1' : '';
    row.classList.toggle('is-removed', removed);
    row.querySelectorAll('input').forEach((input) => { input.disabled = removed; });
    const button = row.querySelector('[data-attr-remove]');
    button.textContent = removed ? 'Undo remove' : 'Remove';
    const errorNode = row.querySelector('.row-error');
    errorNode.hidden = true;
    refreshAttributeControls();
  }

  function resetAttributeRows() {
    rows().forEach((row) => {
      if (row.classList.contains('is-new')) row.remove();
      else setRemoved(row, false);
    });
    refreshAttributeControls();
  }

  if (rowList) {
    rows().forEach(numberLabelFor);
    refreshAttributeControls();

    rowList.addEventListener('click', (event) => {
      const button = event.target instanceof Element ? event.target.closest('[data-attr-remove]') : null;
      if (!button || busy) return;
      const row = button.closest('.attr-row');
      if (row.classList.contains('is-new')) {
        row.remove();
        refreshAttributeControls();
      } else {
        setRemoved(row, !isRemoved(row));
      }
    });

    addButton.addEventListener('click', () => {
      if (busy || liveRows().length >= MAX_ATTRIBUTES) return;
      const row = rowTemplate.content.firstElementChild.cloneNode(true);
      rowList.append(row);
      numberLabelFor(row);
      refreshAttributeControls();
      rowInput(row, 'name').focus();
    });
  }

  function priceToCents(value) {
    if (!/^\d+(\.\d{1,2})?$/.test(value)) return null;
    const [whole, fraction = ''] = value.split('.');
    return Number(whole) * 100 + Number((fraction + '00').slice(0, 2));
  }

  const DECIMAL = /^[+-]?(\d+(\.\d*)?|\.\d+)$/;

  // Rewrites a validated decimal in JSON number grammar without changing a digit:
  // no '+', no leading '.', no trailing '.', no superfluous leading zeros; fraction digits (including trailing zeros) are kept.
  function jsonDecimal(text) {
    const negative = text.startsWith('-');
    const unsigned = text.replace(/^[+-]/, '');
    const dot = unsigned.indexOf('.');
    const whole = (dot === -1 ? unsigned : unsigned.slice(0, dot)).replace(/^0+(?=\d)/, '') || '0';
    const fraction = dot === -1 ? '' : unsigned.slice(dot + 1);
    const isZero = /^0*$/.test(whole + fraction);
    return (negative && !isZero ? '-' : '') + whole + (fraction ? '.' + fraction : '');
  }

  // Exact comparison form of a decimal (value, not spelling): '0.50' and '0.5' are the same.
  function decimalKey(text) {
    const literal = jsonDecimal(text.trim());
    const [whole, fraction = ''] = literal.replace(/^-/, '').split('.');
    const trimmed = fraction.replace(/0+$/, '');
    return (literal.startsWith('-') ? '-' : '') + whole + (trimmed ? '.' + trimmed : '');
  }

  // valueNumber is BigDecimal(12, 2) with the inclusive range -999999999.99 .. 9999999999.99 (the bounds are
  // deliberately asymmetric). It is checked with BigInt arithmetic on the typed digits, never through Number.
  const MIN_CENTS = -99999999999n;
  const MAX_CENTS = 999999999999n;
  const NUMBER_RANGE_MESSAGE = 'Enter a number from -999999999.99 to 9999999999.99.';

  function checkNumber(text) {
    if (!DECIMAL.test(text)) return { error: 'Enter a number such as 2.4 or 0.' };
    const literal = jsonDecimal(text);
    const negative = literal.startsWith('-');
    const [whole, fraction = ''] = literal.replace(/^-/, '').split('.');
    const significant = fraction.replace(/0+$/, '');
    if (significant.length > 2) return { error: 'Use at most two decimal places.' };
    const cents = BigInt(whole) * 100n + BigInt((significant + '00').slice(0, 2));
    const signed = negative ? -cents : cents;
    if (signed < MIN_CENTS || signed > MAX_CENTS) return { error: NUMBER_RANGE_MESSAGE };
    // Any characters after the second decimal are zeros here, so cutting them changes nothing.
    const kept = fraction.slice(0, 2);
    return { literal: (negative ? '-' : '') + whole + (kept ? '.' + kept : '') };
  }

  // Attribute names identify the same attribute regardless of case (confirmed by the backend developer).
  const nameKey = (name) => name.trim().toLowerCase();

  // Reads one attribute row. Exactly one of valueText / valueNumber must be supplied; numeric zero is supplied.
  // The text and unit lengths are unconfirmed and not limited here.
  function readAttributeRow(row) {
    const text = (field) => rowInput(row, field).value;
    const result = { errors: {}, dto: null };
    const name = text('name').trim();
    if (!name) result.errors.name = 'Enter a name for this attribute.';

    const textRaw = text('valueText');
    let valueText = null;
    if (textRaw !== '') {
      valueText = textRaw.trim();
      if (!valueText) result.errors.valueText = 'The text value cannot be blank. Leave it empty to omit it.';
    }

    const unitRaw = text('unit');
    let unit = null;
    if (unitRaw !== '') {
      unit = unitRaw.trim();
      if (!unit) result.errors.unit = 'The unit cannot be blank. Leave it empty to omit it.';
    }

    const numberRaw = text('valueNumber').trim();
    let valueNumber = null;
    if (numberRaw !== '') {
      const checked = checkNumber(numberRaw);
      if (checked.error) result.errors.valueNumber = checked.error;
      else valueNumber = new DecimalText(checked.literal);
    }

    if (!result.errors.valueText && !result.errors.valueNumber) {
      if (valueText !== null && numberRaw !== '') result.errors.value = 'Give either a text value or a number, not both.';
      else if (valueText === null && numberRaw === '') result.errors.value = 'Give a text value or a number.';
    }

    result.dto = { name, valueText, valueNumber, unit };
    return result;
  }

  // A saved row is unchanged when every field still has its original value (numbers compare by value).
  const isUnchanged = (row) => {
    const same = (field) => rowInput(row, field).value.trim() === rowInput(row, field).defaultValue.trim();
    const now = rowInput(row, 'valueNumber').value.trim();
    const before = rowInput(row, 'valueNumber').defaultValue.trim();
    const sameNumber = now === before || (now !== '' && before !== '' && DECIMAL.test(now) && DECIMAL.test(before) && decimalKey(now) === decimalKey(before));
    return same('name') && same('valueText') && same('unit') && sameNumber;
  };

  const rowFlag = (row, field) => (field === 'value'
    ? [rowInput(row, 'valueText'), rowInput(row, 'valueNumber')]
    : [rowInput(row, field)]);

  // Builds the attribute part of the modify payload.
  // remove: IDs of saved attributes that were removed or edited. add: DTOs of new rows and of edited rows.
  // Unsaved rows that were removed never reach this function, so they never add anything to remove.
  // Unchanged saved rows are not validated or sent. The backend applies remove before add.
  function collectAttributes() {
    const remove = [];
    const add = [];
    const problems = [];
    let firstBad = null;

    const entries = rows().map((row) => {
      const errorNode = row.querySelector('.row-error');
      errorNode.hidden = true;
      errorNode.textContent = '';
      row.querySelectorAll('input').forEach((input) => input.removeAttribute('aria-invalid'));
      const saved = !row.classList.contains('is-new');
      const removed = isRemoved(row);
      const changed = !saved || (!removed && !isUnchanged(row));
      return { row, saved, removed, changed, key: nameKey(rowInput(row, 'name').value) };
    });

    const live = entries.filter((entry) => !entry.removed);
    const distinct = new Set(live.filter((entry) => entry.key).map((entry) => entry.key));
    if (distinct.size > MAX_ATTRIBUTES) problems.push('A vehicle can have at most ' + MAX_ATTRIBUTES + ' attributes.');

    const byKey = new Map();
    live.forEach((entry) => { if (entry.key) byKey.set(entry.key, (byKey.get(entry.key) || 0) + 1); });

    entries.forEach((entry) => {
      const { row, saved, removed, changed } = entry;
      if (removed) {
        if (saved) remove.push(Number(row.dataset.id));
        return;
      }
      if (!changed) return;

      const { errors, dto } = readAttributeRow(row);
      if (!errors.name && byKey.get(entry.key) > 1) {
        errors.name = 'Another attribute already has the name "' + dto.name + '" (names are not case-sensitive). Edit that one instead.';
      }
      const fields = Object.keys(errors);
      if (fields.length) {
        const errorNode = row.querySelector('.row-error');
        const first = ['name', 'value', 'valueText', 'valueNumber', 'unit'].find((field) => errors[field]);
        errorNode.textContent = errors[first];
        errorNode.hidden = false;
        fields.forEach((field) => rowFlag(row, field).forEach((input) => input.setAttribute('aria-invalid', 'true')));
        firstBad = firstBad || rowFlag(row, first)[0];
        return;
      }
      if (saved) remove.push(Number(row.dataset.id));
      add.push(dto);
    });

    return { remove, add, problems, firstBad };
  }

  function validateEdit(form) {
    const get = (name) => form.elements[name].value;
    const values = {};
    const errors = {};

    const category = get('category');
    if (!category) errors.category = 'Choose a category.';
    else if (!/^\d+$/.test(category)) errors.category = 'Choose a valid category.';
    values.category = Number(category);

    for (const [name, label] of [['make', 'Make'], ['model', 'Model']]) {
      const text = get(name).trim();
      if (!text) errors[name] = label + ' is required.';
      else if (!/^(?=.*\p{L})(?!.*(.)\1{3,})[\p{L}\p{N}][\p{L}\p{N} .+\/\-]{1,49}$/u.test(text)) errors[name] = label + ': use letters and numbers only (2 to 50 characters, at least one letter, no repeated characters).';
      values[name] = text;
    }

    const yearText = get('ownershipYear').trim();
    const currentYear = Number(page.dataset.currentYear) || new Date().getFullYear();
    if (!/^\d{4}$/.test(yearText) || Number(yearText) < 1980 || Number(yearText) > currentYear) {
      errors.ownershipYear = 'Enter a year from 1980 to ' + currentYear + '.';
    }
    values.ownershipYear = Number(yearText);

    const priceText = get('baseDailyPrice').trim();
    const cents = priceToCents(priceText);
    if (cents === null) errors.baseDailyPrice = 'Enter a price with at most two decimal places.';
    else if (cents < 2000 || cents > 500000) errors.baseDailyPrice = 'The daily price must be between SAR 20 and SAR 5,000.';
    values.baseDailyPrice = Number(priceText);

    const description = get('description').trim();
    if (description.length > 1024) errors.description = 'The description must be 1024 characters or fewer.';
    values.description = description;

    const attributes = collectAttributes();
    if (attributes.problems.length) errors.attributes = attributes.problems[0];
    values.remove = attributes.remove;
    values.add = attributes.add;

    return { values, errors, attributeFocus: attributes.firstBad };
  }

  if (editForm) {
    editForm.addEventListener('submit', async (event) => {
      event.preventDefault();
      if (busy) return;
      clearErrors(editForm);
      const { values, errors, attributeFocus } = validateEdit(editForm);
      const fieldsOk = showFieldErrors(editForm, errors);
      if (attributeFocus) {
        if (fieldsOk) attributeFocus.focus();
        return;
      }
      if (!fieldsOk) return;
      await mutate(endpoints.modify, Object.assign({ id: vehicleId }, values), showFormError(editForm));
    });
  }

  // ---------- Shared navbar theme checkbox ----------
  const themeCheckbox = document.getElementById('theme');
  if (themeCheckbox && themeCheckbox.type === 'checkbox') {
    const syncTheme = () => {
      document.documentElement.dataset.theme = themeCheckbox.checked ? 'light' : 'dark';
    };
    themeCheckbox.addEventListener('change', syncTheme);
    syncTheme();
    document.addEventListener('DOMContentLoaded', syncTheme);
  }
})();
