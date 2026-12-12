(() => {
  'use strict';

  const root = document.getElementById('browse');
  if (!root) return;

  const config = {
    apiUrl: root.dataset.apiUrl,
    searchUrl: root.dataset.searchUrl.replace(/\/$/, ''),
    detailsUrl: root.dataset.detailsUrl.endsWith('/') ? root.dataset.detailsUrl : root.dataset.detailsUrl + '/',
    currency: root.dataset.currency || ''
  };

  const FILTERS = ['owner', 'category', 'brand', 'model', 'minBaseDailyPrice', 'maxBaseDailyPrice'];
  const MAX_LENGTH = { owner: 30, brand: 50, model: 50 };
  const MAX_PRICE_CENTS = 99999900;
  const MAX_CATEGORY_ID = 9223372036854775807n;

  const form = document.getElementById('search-form');
  const inputs = Object.fromEntries(FILTERS.map((name) => [name, document.getElementById(name)]));
  const categorySelect = inputs.category instanceof HTMLSelectElement ? inputs.category : null;
  const fieldErrors = Object.fromEntries(FILTERS.map((name) => [name, document.getElementById(name + '-error')]));
  const formError = document.getElementById('form-error');

  const el = {
    results: document.getElementById('results'),
    grid: document.getElementById('vehicle-grid'),
    summary: document.getElementById('results-summary'),
    pagination: document.getElementById('pagination'),
    empty: document.getElementById('empty-state'),
    emptyTitle: document.getElementById('empty-title'),
    emptyText: document.getElementById('empty-text'),
    emptyFirst: document.getElementById('empty-first-link'),
    emptyClear: document.getElementById('empty-clear-link'),
    clear: document.getElementById('clear-filters'),
    activeFilters: document.getElementById('active-filters'),
    removeCategory: document.getElementById('remove-category'),
    errorBanner: document.getElementById('error-banner'),
    errorMessage: document.getElementById('error-message'),
    retry: document.getElementById('retry-button'),
    loading: document.getElementById('loading-indicator')
  };

  // Adapter: the only place that reads the JSON of GET /api/vehicle/search?page=N&... (N starts at 1).
  // Shape follows Spring Data's PagedModel: { content: [...], page: { size, number, totalElements, totalPages } },
  // where page.number is zero-based. The item fields follow the VehicleSummary record.
  function adaptVehiclePage(json) {
    const items = json && json.content;
    const info = json && json.page;
    if (!Array.isArray(items) || !info ||
        !Number.isInteger(info.number) ||
        !Number.isInteger(info.totalPages) ||
        !Number.isInteger(info.totalElements)) {
      throw new ShapeError('Unexpected response shape');
    }
    return {
      page: info.number + 1,
      totalPages: info.totalPages,
      totalElements: info.totalElements,
      vehicles: items.map((item) => {
        if (!item || item.id === null || item.id === undefined) {
          throw new ShapeError('Vehicle without an id');
        }
        return {
          id: item.id,
          username: item.username,
          make: item.make,
          model: item.model,
          categoryName: item.categoryName,
          baseDailyPrice: item.baseDailyPrice,
          thumbnailUrl: item.thumbnailURL
        };
      })
    };
  }

  class ShapeError extends Error {}
  class HttpError extends Error {
    constructor(status) { super('HTTP ' + status); this.status = status; }
  }
  class SessionError extends Error {}

  function metaContent(name) {
    const meta = document.querySelector('meta[name="' + name + '"]');
    return meta && meta.content ? meta.content.trim() : '';
  }

  function csrfHeaders() {
    const token = metaContent('_csrf');
    const header = metaContent('_csrf_header');
    return token && header ? { [header]: token } : {};
  }

  // ---------- Filters: validation, query strings ----------

  function priceToCents(text) {
    const match = /^(\d+)(?:\.(\d{1,2}))?$/.exec(text);
    return match ? Number(match[1]) * 100 + Number((match[2] || '').padEnd(2, '0')) : null;
  }

  function validateFilters(raw) {
    const values = {};
    const errors = {};

    for (const name of FILTERS) {
      const original = raw[name] || '';
      if (original === '') continue;
      const value = original.trim();
      if (value === '') {
        errors[name] = 'Enter a value or leave this field empty.';
        continue;
      }
      if (MAX_LENGTH[name] && value.length > MAX_LENGTH[name]) {
        errors[name] = 'Use at most ' + MAX_LENGTH[name] + ' characters.';
        continue;
      }
      if (name === 'category') {
        if (!/^\d+$/.test(value) || BigInt(value) < 1n || BigInt(value) > MAX_CATEGORY_ID) {
          errors[name] = 'The category in this link is not valid. Choose a category from the list or remove the filter.';
          continue;
        }
        values[name] = BigInt(value).toString();
        continue;
      }
      if (name === 'minBaseDailyPrice' || name === 'maxBaseDailyPrice') {
        const cents = priceToCents(value);
        if (cents === null) {
          errors[name] = 'Use a number with at most two decimal places, like 150 or 99.50.';
        } else if (cents <= 0) {
          errors[name] = 'Must be greater than 0.';
        } else if (cents > MAX_PRICE_CENTS) {
          errors[name] = 'Must be 999999.00 or less.';
        } else {
          values[name] = value;
        }
        continue;
      }
      values[name] = value;
    }

    if (!errors.minBaseDailyPrice && !errors.maxBaseDailyPrice &&
        values.minBaseDailyPrice && values.maxBaseDailyPrice &&
        priceToCents(values.minBaseDailyPrice) > priceToCents(values.maxBaseDailyPrice)) {
      errors.maxBaseDailyPrice = 'Maximum price must not be lower than the minimum price.';
    }

    return { values, errors };
  }

  function buildQuery(values) {
    const params = new URLSearchParams();
    for (const name of FILTERS) {
      if (values[name]) params.append(name, values[name]);
    }
    return params.toString();
  }

  // Reads the six known filters from a query string; empty values are dropped and the rest trimmed.
  function filtersFromSearch(search) {
    const params = new URLSearchParams(search);
    const values = {};
    for (const name of FILTERS) {
      const value = (params.get(name) || '').trim();
      if (value) values[name] = value;
    }
    return values;
  }

  function showFieldErrors(errors) {
    let firstInvalid = null;
    for (const name of FILTERS) {
      const message = errors[name];
      const target = fieldErrors[name];
      if (!target) continue;
      target.textContent = message || '';
      target.hidden = !message;
      if (message) {
        inputs[name].setAttribute('aria-invalid', 'true');
        firstInvalid = firstInvalid || inputs[name];
      } else {
        inputs[name].removeAttribute('aria-invalid');
      }
    }
    formError.textContent = errors.category || '';
    formError.hidden = !errors.category;
    return firstInvalid;
  }

  function setField(name, value) {
    const input = inputs[name];
    if (input === categorySelect && value && !Array.from(input.options).some((option) => option.value === value)) {
      const option = document.createElement('option');
      option.value = value;
      option.textContent = 'Category #' + value + ' (not in list)';
      input.append(option);
    }
    input.value = value || '';
  }

  function fillForm(values) {
    for (const name of FILTERS) setField(name, values[name]);
    showFieldErrors({});
  }

  // ---------- Formatting and URLs ----------

  const priceFormatter = new Intl.NumberFormat('en-US', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  });

  function formatPrice(value) {
    let formatted = null;
    if (typeof value === 'number' && Number.isFinite(value)) {
      formatted = priceFormatter.format(value);
    } else if (typeof value === 'string' && /^\d+(\.\d+)?$/.test(value.trim())) {
      formatted = priceFormatter.format(value.trim());
    }
    return formatted === null ? null : (config.currency + ' ' + formatted).trim();
  }

  // Pages are one-based: /search is page 1, /search/2 is page 2. Filters stay in the query string.
  function pageUrl(page, query) {
    return config.searchUrl + (page > 1 ? '/' + page : '') + (query ? '?' + query : '');
  }

  function pageFromLocation() {
    const base = new URL(config.searchUrl, location.href).pathname.replace(/\/$/, '');
    const rest = location.pathname.startsWith(base) ? location.pathname.slice(base.length) : '';
    const match = /^\/?(\d+)?\/?$/.exec(rest);
    return match && match[1] ? Math.max(1, Number(match[1])) : 1;
  }

  function stateFromLocation() {
    const values = filtersFromSearch(location.search);
    return { page: pageFromLocation(), query: buildQuery(values), values };
  }

  // ---------- Rendering (all text via textContent) ----------

  function text(tag, className, value) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    node.textContent = value === null || value === undefined ? '' : String(value);
    return node;
  }

  function buildCard(vehicle) {
    const card = document.createElement('li');
    card.className = 'vehicle-card';

    const link = document.createElement('a');
    link.className = 'vehicle-card-link';
    link.href = config.detailsUrl + encodeURIComponent(vehicle.id);
    link.textContent = vehicle.make + ' ' + vehicle.model;

    const media = document.createElement('div');
    media.className = 'vehicle-card-media';
    media.setAttribute('aria-hidden', 'true');
    if (typeof vehicle.thumbnailUrl === 'string' && vehicle.thumbnailUrl.trim()) {
      const img = document.createElement('img');
      img.src = vehicle.thumbnailUrl.trim();
      img.alt = '';
      img.width = 640;
      img.height = 480;
      img.loading = 'lazy';
      media.append(img);
    }

    const body = document.createElement('div');
    body.className = 'vehicle-card-body';

    const owner = text('p', 'vehicle-card-owner', 'Listed by ');
    const ownerLink = text('a', 'vehicle-card-owner-link', vehicle.username);
    ownerLink.href = '/users/' + encodeURIComponent(vehicle.username);
    ownerLink.title = 'View ' + vehicle.username + "'s profile";
    owner.append(ownerLink);

    const price = text('p', 'vehicle-card-price');
    const formatted = formatPrice(vehicle.baseDailyPrice);
    price.append(text('strong', '', formatted || 'Price unavailable'));
    if (formatted) price.append(' ', text('span', 'price-unit', '/ day'));

    body.append(
      text('p', 'vehicle-card-category', vehicle.categoryName),
      (() => { const h = text('h3', 'vehicle-card-title'); h.append(link); return h; })(),
      owner,
      price
    );

    card.append(media, body);
    return card;
  }

  function pagerButton(label, rel, targetPage, query) {
    if (targetPage === null) {
      const disabled = text('span', 'page-btn is-disabled', label);
      disabled.setAttribute('aria-disabled', 'true');
      return disabled;
    }
    const link = text('a', 'page-btn', label);
    link.rel = rel;
    link.dataset.page = String(targetPage);
    link.href = pageUrl(targetPage, query);
    return link;
  }

  function renderPagination(page, totalPages, query, hasVehicles) {
    el.pagination.hidden = !hasVehicles;
    const status = text('p', 'page-status', 'Page ');
    status.id = 'page-status';
    status.append(text('strong', '', page), ' of ', text('strong', '', totalPages));
    el.pagination.replaceChildren(
      pagerButton('Previous', 'prev', page > 1 ? page - 1 : null, query),
      status,
      pagerButton('Next', 'next', page < totalPages ? page + 1 : null, query)
    );
  }

  function syncActiveFilters(query) {
    const hasCategory = new URLSearchParams(query).has('category') && !categorySelect;
    el.activeFilters.hidden = !hasCategory;
    if (hasCategory) {
      const rest = filtersFromSearch(query);
      delete rest.category;
      el.removeCategory.href = pageUrl(1, buildQuery(rest));
    }
  }

  function render(data, query) {
    const hasVehicles = data.vehicles.length > 0;

    el.grid.replaceChildren(...data.vehicles.map(buildCard));
    el.grid.hidden = !hasVehicles;
    el.empty.hidden = hasVehicles;
    if (!hasVehicles) {
      const noResults = data.totalPages === 0;
      el.emptyFirst.hidden = noResults;
      el.emptyFirst.href = pageUrl(1, query);
      el.emptyClear.hidden = !(noResults && query);
      if (!noResults) {
        el.emptyTitle.textContent = 'This page has no vehicles';
        el.emptyText.textContent = 'That page is past the last page of results.';
      } else if (query) {
        el.emptyTitle.textContent = 'No vehicles match your search';
        el.emptyText.textContent = 'Try changing or clearing your filters.';
      } else {
        el.emptyTitle.textContent = 'No vehicles available';
        el.emptyText.textContent = 'Check back soon for new listings.';
      }
    }

    el.summary.textContent = data.totalElements === 1
      ? '1 vehicle found'
      : data.totalElements + ' vehicles found';

    renderPagination(data.page, data.totalPages, query, hasVehicles);
    syncActiveFilters(query);
  }

  function setLoading(isLoading) {
    root.classList.toggle('is-loading', isLoading);
    root.setAttribute('aria-busy', String(isLoading));
    el.loading.hidden = !isLoading;
  }

  function showError(error, target) {
    let message;
    if (error instanceof SessionError || (error instanceof HttpError && (error.status === 401 || error.status === 403))) {
      message = 'Your session may have expired. Reload the page or sign in again, then try again.';
    } else if (error instanceof HttpError && error.status === 400) {
      message = 'The server could not accept these search filters. Check them and try again.';
    } else if (error instanceof HttpError || error instanceof ShapeError) {
      message = 'Vehicles could not be loaded right now. Please try again.';
    } else {
      message = 'We could not reach the server. Check your connection and try again.';
    }
    el.errorMessage.textContent = message;
    el.errorBanner.hidden = false;
    retryTarget = target;
  }

  function hideError() {
    el.errorBanner.hidden = true;
    retryTarget = null;
  }

  // ---------- Navigation ----------

  const initial = stateFromLocation();
  let active = { page: Number(root.dataset.currentPage) || initial.page, query: initial.query };
  let controller = null;
  let requestId = 0;
  let loading = false;
  let loadingKey = null;
  let retryTarget = null;

  const keyOf = (page, query) => page + '?' + query;

  async function fetchPage(page, query, signal) {
    const url = config.apiUrl + '?page=' + encodeURIComponent(page) + (query ? '&' + query : '');
    const response = await fetch(url, {
      method: 'GET',
      credentials: 'same-origin',
      headers: Object.assign({ Accept: 'application/json' }, csrfHeaders()),
      signal
    });
    const type = response.headers.get('content-type') || '';
    if (response.redirected || (response.ok && !type.includes('json'))) throw new SessionError();
    if (!response.ok) throw new HttpError(response.status);
    return adaptVehiclePage(await response.json());
  }

  async function loadPage(page, query, push) {
    if (controller) controller.abort();
    controller = new AbortController();
    const id = ++requestId;
    loading = true;
    loadingKey = keyOf(page, query);
    hideError();
    setLoading(true);

    try {
      const data = await fetchPage(page, query, controller.signal);
      if (id !== requestId) return;

      render(data, query);
      active = { page: data.page, query };
      const current = stateFromLocation();
      if (push && (current.page !== data.page || current.query !== query)) {
        history.pushState({ page: data.page, query }, '', pageUrl(data.page, query));
      } else {
        history.replaceState({ page: data.page, query }, '', pageUrl(data.page, query));
      }
      el.results.scrollIntoView({ block: 'start' });
      el.results.focus({ preventScroll: true });
    } catch (error) {
      if (id !== requestId || (error && error.name === 'AbortError')) return;
      showError(error, { page, query, push });
    } finally {
      if (id === requestId) {
        loading = false;
        loadingKey = null;
        setLoading(false);
      }
    }
  }

  // A new search or clear always starts at page 1; the newest request wins.
  function startSearch(values) {
    const query = buildQuery(values);
    if (loading && loadingKey === keyOf(1, query)) return;
    loadPage(1, query, true);
  }

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    const raw = {};
    for (const name of FILTERS) raw[name] = inputs[name].value;
    const { values, errors } = validateFilters(raw);
    const firstInvalid = showFieldErrors(errors);
    if (firstInvalid) {
      firstInvalid.focus();
      return;
    }
    if (errors.category) return;
    for (const name of FILTERS) setField(name, values[name]);
    startSearch(values);
  });

  function clearFilters(event) {
    event.preventDefault();
    fillForm({});
    startSearch({});
  }

  function removeCategoryFilter(event) {
    event.preventDefault();
    const values = filtersFromSearch(active.query);
    delete values.category;
    fillForm(values);
    startSearch(values);
  }

  el.removeCategory.addEventListener('click', removeCategoryFilter);
  el.clear.addEventListener('click', clearFilters);
  el.emptyClear.addEventListener('click', clearFilters);

  document.addEventListener('click', (event) => {
    if (event.defaultPrevented || event.button !== 0 ||
        event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
    const link = event.target instanceof Element ? event.target.closest('a[data-page]') : null;
    if (!link || !root.contains(link)) return;
    event.preventDefault();
    if (loading) return;
    const page = Number(link.dataset.page);
    if (page === active.page && el.errorBanner.hidden) return;
    loadPage(page, active.query, true);
  });

  el.retry.addEventListener('click', () => {
    if (retryTarget) loadPage(retryTarget.page, retryTarget.query, retryTarget.push);
  });

  window.addEventListener('popstate', (event) => {
    const fromLocation = stateFromLocation();
    const state = event.state && Number.isInteger(event.state.page) && typeof event.state.query === 'string'
      ? event.state
      : fromLocation;
    fillForm(filtersFromSearch(state.query));
    if (state.page === active.page && state.query === active.query && !loading && el.errorBanner.hidden) return;
    loadPage(state.page, state.query, false);
  });

  const themeCheckbox = document.getElementById('theme');
  if (themeCheckbox && themeCheckbox.type === 'checkbox') {
    const syncTheme = () => {
      document.documentElement.dataset.theme = themeCheckbox.checked ? 'light' : 'dark';
    };
    themeCheckbox.addEventListener('change', syncTheme);
    syncTheme();
    document.addEventListener('DOMContentLoaded', syncTheme);
  }

  el.grid.addEventListener('error', (event) => {
    if (event.target instanceof HTMLImageElement) event.target.remove();
  }, true);

  el.grid.querySelectorAll('img').forEach((img) => {
    if (img.complete && img.naturalWidth === 0) img.remove();
  });

  fillForm(initial.values);
  history.replaceState({ page: active.page, query: active.query }, '', location.href);
})();
