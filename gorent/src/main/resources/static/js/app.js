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
