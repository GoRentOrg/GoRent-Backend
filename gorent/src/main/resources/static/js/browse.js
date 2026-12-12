(() => {
  'use strict';

  const root = document.getElementById('browse');
  if (!root) return;

  const config = {
    apiUrl: root.dataset.apiUrl,
    browseUrl: root.dataset.browseUrl.replace(/\/$/, ''),
    detailsUrl: root.dataset.detailsUrl.endsWith('/') ? root.dataset.detailsUrl : root.dataset.detailsUrl + '/',
    currency: root.dataset.currency || ''
  };

  const el = {
    results: document.getElementById('results'),
    grid: document.getElementById('vehicle-grid'),
    summary: document.getElementById('results-summary'),
    pagination: document.getElementById('pagination'),
    empty: document.getElementById('empty-state'),
    emptyTitle: document.getElementById('empty-title'),
    emptyText: document.getElementById('empty-text'),
    emptyLink: document.getElementById('empty-first-link'),
    errorBanner: document.getElementById('error-banner'),
    errorMessage: document.getElementById('error-message'),
    retry: document.getElementById('retry-button'),
    loading: document.getElementById('loading-indicator')
  };

  // Adapter: the only place that reads the JSON of GET /api/vehicle/browse?page=N (N starts at 1).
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

  // Pages are one-based in URLs and requests: /browse is page 1, /browse/2 is page 2.
  function pageUrl(page) {
    return page <= 1 ? config.browseUrl : config.browseUrl + '/' + page;
  }

  function pageFromLocation() {
    const base = new URL(config.browseUrl, location.href).pathname.replace(/\/$/, '');
    const rest = location.pathname.startsWith(base) ? location.pathname.slice(base.length) : '';
    const match = /^\/?(\d+)?\/?$/.exec(rest);
    return match && match[1] ? Math.max(1, Number(match[1])) : 1;
  }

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

  function pagerButton(label, rel, targetPage) {
    if (targetPage === null) {
      const disabled = text('span', 'page-btn is-disabled', label);
      disabled.setAttribute('aria-disabled', 'true');
      return disabled;
    }
    const link = text('a', 'page-btn', label);
    link.rel = rel;
    link.dataset.page = String(targetPage);
    link.href = pageUrl(targetPage);
    return link;
  }

  function renderPagination(page, totalPages, hasVehicles) {
    el.pagination.hidden = !hasVehicles;
    const status = text('p', 'page-status', 'Page ');
    status.id = 'page-status';
    status.append(text('strong', '', page), ' of ', text('strong', '', totalPages));
    el.pagination.replaceChildren(
      pagerButton('Previous', 'prev', page > 1 ? page - 1 : null),
      status,
      pagerButton('Next', 'next', page < totalPages ? page + 1 : null)
    );
  }

  function render(data) {
    const hasVehicles = data.vehicles.length > 0;

    el.grid.replaceChildren(...data.vehicles.map(buildCard));
    el.grid.hidden = !hasVehicles;
    el.empty.hidden = hasVehicles;
    if (!hasVehicles) {
      const noVehicles = data.totalPages === 0;
      el.emptyTitle.textContent = noVehicles ? 'No vehicles available' : 'This page has no vehicles';
      el.emptyText.textContent = noVehicles
        ? 'Check back soon for new listings.'
        : 'That page is past the last page of results.';
      el.emptyLink.hidden = noVehicles;
    }

    el.summary.textContent = data.totalElements === 1
      ? '1 vehicle available'
      : data.totalElements + ' vehicles available';

    renderPagination(data.page, data.totalPages, hasVehicles);
  }

  function setLoading(isLoading) {
    root.classList.toggle('is-loading', isLoading);
    root.setAttribute('aria-busy', String(isLoading));
    el.loading.hidden = !isLoading;
  }

  function showError(error, target, push) {
    let message;
    if (error instanceof SessionError || (error instanceof HttpError && (error.status === 401 || error.status === 403))) {
      message = 'Your session may have expired. Reload the page or sign in again, then try again.';
    } else if (error instanceof HttpError || error instanceof ShapeError) {
      message = 'Vehicles could not be loaded right now. Please try again.';
    } else {
      message = 'We could not reach the server. Check your connection and try again.';
    }
    el.errorMessage.textContent = message;
    el.errorBanner.hidden = false;
    retryTarget = { target, push };
  }

  function hideError() {
    el.errorBanner.hidden = true;
    retryTarget = null;
  }

  let currentPage = Number(root.dataset.currentPage) || 1;
  let controller = null;
  let requestId = 0;
  let loading = false;
  let loadingTarget = null;
  let retryTarget = null;

  async function fetchPage(target, signal) {
    const response = await fetch(config.apiUrl + '?page=' + encodeURIComponent(target), {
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

  async function loadPage(target, push) {
    if (controller) controller.abort();
    controller = new AbortController();
    const id = ++requestId;
    loading = true;
    loadingTarget = target;
    hideError();
    setLoading(true);

    try {
      const data = await fetchPage(target, controller.signal);
      if (id !== requestId) return;

      render(data);
      currentPage = data.page;
      if (push && pageFromLocation() !== currentPage) {
        history.pushState({ page: currentPage }, '', pageUrl(currentPage));
      } else {
        history.replaceState({ page: currentPage }, '', pageUrl(currentPage));
      }
      el.results.scrollIntoView({ block: 'start' });
      el.results.focus({ preventScroll: true });
    } catch (error) {
      if (id !== requestId || (error && error.name === 'AbortError')) return;
      showError(error, target, push);
    } finally {
      if (id === requestId) {
        loading = false;
        loadingTarget = null;
        setLoading(false);
      }
    }
  }

  function requestPage(target, push) {
    if (loading && loadingTarget === target) return;
    if (!loading && target === currentPage && el.errorBanner.hidden) return;
    loadPage(target, push);
  }

  document.addEventListener('click', (event) => {
    if (event.defaultPrevented || event.button !== 0 ||
        event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
    const link = event.target instanceof Element ? event.target.closest('a[data-page]') : null;
    if (!link || !root.contains(link)) return;
    event.preventDefault();
    if (loading) return;
    requestPage(Number(link.dataset.page), true);
  });

  el.retry.addEventListener('click', () => {
    if (retryTarget) loadPage(retryTarget.target, retryTarget.push);
  });

  window.addEventListener('popstate', (event) => {
    const page = event.state && Number.isInteger(event.state.page)
      ? event.state.page
      : pageFromLocation();
    if (page === currentPage && !loading && el.errorBanner.hidden) return;
    loadPage(page, false);
  });

  // The shared navbar switches theme with a checkbox (#theme); keep this page's palette in step with it.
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

  history.replaceState({ page: currentPage }, '', location.href);
})();
