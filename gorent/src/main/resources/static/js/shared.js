
const SESSION_STORAGE_KEY = 'gorent_active_session';
const THEME_STORAGE_KEY = 'gorent_theme';
const LANG_STORAGE_KEY = 'gorent_lang';

const SHARED_TRANSLATIONS = {
  en: {
    'brand.name': 'GoRent',
    'nav.login': 'Login',
    'nav.register': 'Register',
    'nav.profile': 'Profile',
    'nav.settings': 'Settings',
    'nav.toggleLanguage': 'Switch to Arabic',
    'nav.toggleTheme': 'Toggle Theme',
    'footer.brand': 'GoRent Mobility Systems',
    'footer.tagline': 'Premium Vehicle Rental Platform',
    'common.loading': 'Please wait...',
    'error.network': 'Network error: unable to reach the authentication server. Please try again.',
    'error.generic': 'Request failed. Please try again.',
  },
  ar: {
    'brand.name': 'جو رينت',
    'nav.login': 'تسجيل الدخول',
    'nav.register': 'إنشاء حساب',
    'nav.profile': 'الملف الشخصي',
    'nav.settings': 'الإعدادات',
    'nav.toggleLanguage': 'التحويل إلى الإنجليزية',
    'nav.toggleTheme': 'تغيير المظهر',
    'footer.brand': 'أنظمة جو رينت للتنقل',
    'footer.tagline': 'منصة تأجير السيارات الفاخرة',
    'common.loading': 'يرجى الانتظار...',
    'error.network': 'خطأ في الشبكة: تعذر الاتصال بالخادم. يرجى المحاولة مرة أخرى.',
    'error.generic': 'فشل الطلب. يرجى المحاولة مرة أخرى.',
  },
};

const pageTranslations = {
  en: {},
  ar: {},
};

function readCookie(name) {
  const prefix = `${name}=`;
  const parts = document.cookie ? document.cookie.split('; ') : [];
  for (const part of parts) {
    if (part.startsWith(prefix)) {
      return decodeURIComponent(part.slice(prefix.length));
    }
  }
  return null;
}

function writeLangCookie(lang) {
  document.cookie = `${LANG_STORAGE_KEY}=${encodeURIComponent(lang)}; path=/; max-age=31536000; SameSite=Lax`;
}

function normalizeLang(value) {
  return value === 'ar' ? 'ar' : value === 'en' ? 'en' : null;
}

export function isStaticTemplatePreview() {
  return document.documentElement.hasAttribute('th:lang');
}

export function registerTranslations(dict) {
  if (!dict) return;
  if (dict.en) Object.assign(pageTranslations.en, dict.en);
  if (dict.ar) Object.assign(pageTranslations.ar, dict.ar);
  applyTranslations(getCurrentLanguage());
}

export function getCurrentLanguage() {
  const urlLang = normalizeLang(new URLSearchParams(window.location.search).get('lang'));
  if (urlLang) return urlLang;

  const cookieLang = normalizeLang(readCookie(LANG_STORAGE_KEY));
  if (cookieLang) return cookieLang;

  const storedLang = normalizeLang(localStorage.getItem(LANG_STORAGE_KEY));
  if (storedLang) return storedLang;

  const htmlLang = normalizeLang(document.documentElement.getAttribute('lang'));
  return htmlLang || 'en';
}

export function t(key, vars = null) {
  const lang = getCurrentLanguage();
  let template =
    (pageTranslations[lang] && pageTranslations[lang][key]) ||
    (SHARED_TRANSLATIONS[lang] && SHARED_TRANSLATIONS[lang][key]) ||
    (pageTranslations.en && pageTranslations.en[key]) ||
    (SHARED_TRANSLATIONS.en && SHARED_TRANSLATIONS.en[key]) ||
    key;

  if (vars && typeof template === 'string') {
    Object.keys(vars).forEach((varKey) => {
      template = template.replace(new RegExp(`\\{${varKey}\\}`, 'g'), String(vars[varKey]));
    });
  }
  return template;
}

export function applyTranslations(lang = getCurrentLanguage()) {
  document.querySelectorAll('[data-i18n]').forEach((el) => {
    const key = el.getAttribute('data-i18n');
    if (key) {
      el.textContent = t(key);
    }
  });

  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
    const key = el.getAttribute('data-i18n-placeholder');
    if (key) {
      el.setAttribute('placeholder', t(key));
    }
  });

  document.querySelectorAll('[data-i18n-aria]').forEach((el) => {
    const key = el.getAttribute('data-i18n-aria');
    if (key) {
      el.setAttribute('aria-label', t(key));
    }
  });

  document.querySelectorAll('[data-i18n-title]').forEach((el) => {
    const key = el.getAttribute('data-i18n-title');
    if (key) {
      el.setAttribute('title', t(key));
    }
  });

  const titleEl = document.querySelector('title[data-i18n-doc-title]');
  if (titleEl) {
    const key = titleEl.getAttribute('data-i18n-doc-title');
    if (key) document.title = t(key);
  }

  document.dispatchEvent(new CustomEvent('gorent:langchange', { detail: { lang } }));
}

// 1. UI Session Storage Helpers (populated only from real backend responses)
export function getCurrentSession() {
  try {
    const raw = localStorage.getItem(SESSION_STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function setCurrentSession(user) {
  if (!user) return;
  localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(user));
}

export function clearSession() {
  localStorage.removeItem(SESSION_STORAGE_KEY);
}

// 2. Shared API Request Utility (cookie-session friendly, safe JSON/text error parsing)
export async function apiRequest(url, options = {}) {
  const { body, headers = {}, ...rest } = options;
  const fetchOptions = {
    credentials: 'include',
    ...rest,
    headers: {
      Accept: 'application/json',
      ...headers,
    },
  };

  if (body !== undefined) {
    fetchOptions.headers['Content-Type'] = 'application/json';
    fetchOptions.body = typeof body === 'string' ? body : JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(url, fetchOptions);
  } catch {
    throw new Error(t('error.network'));
  }

  const contentType = response.headers.get('content-type') || '';
  let data = null;

  if (contentType.includes('application/json')) {
    try {
      data = await response.json();
    } catch {
      data = null;
    }
  } else {
    try {
      const text = await response.text();
      if (text) {
        try {
          data = JSON.parse(text);
        } catch {
          data = { message: text };
        }
      }
    } catch {
      data = null;
    }
  }

  if (!response.ok) {
    const apiMessage =
      (data && (data.message || data.error || data.detail || data.title)) ||
      `Request failed with status ${response.status}.`;
    const err = new Error(typeof apiMessage === 'string' ? apiMessage : t('error.generic'));
    err.status = response.status;
    err.data = data;
    throw err;
  }

  return { response, data };
}

// 3. Form Alert & Field Feedback Helpers
export function showAlert(container, message, type = 'error') {
  if (!container) return;
  const icon = type === 'success' ? '✓' : type === 'info' ? 'ℹ️' : '⚠️';
  container.innerHTML = '';
  const alertEl = document.createElement('div');
  alertEl.className = `app-alert alert-${type}`;
  alertEl.setAttribute('role', 'alert');

  const iconSpan = document.createElement('span');
  iconSpan.textContent = icon;

  const textSpan = document.createElement('span');
  textSpan.textContent = message;

  alertEl.appendChild(iconSpan);
  alertEl.appendChild(textSpan);
  container.appendChild(alertEl);
}

export function clearAlert(container) {
  if (container) container.innerHTML = '';
}

export function showFieldError(inputEl, message) {
  if (!inputEl) return;
  inputEl.classList.remove('success');
  inputEl.classList.add('error');
  const group = inputEl.closest('.app-input-group');
  const feedback = group ? group.querySelector('.input-feedback') : null;
  if (feedback) {
    feedback.className = 'input-feedback error-text';
    feedback.textContent = message;
  }
}

export function clearFieldError(inputEl) {
  if (!inputEl) return;
  inputEl.classList.remove('error');
  const group = inputEl.closest('.app-input-group');
  const feedback = group ? group.querySelector('.input-feedback') : null;
  if (feedback) {
    feedback.className = 'input-feedback';
    feedback.textContent = '';
  }
}

export function setButtonLoading(buttonEl, isLoading, loadingLabel = t('common.loading')) {
  if (!buttonEl) return;
  if (isLoading) {
    if (!buttonEl.dataset.originalHtml) {
      buttonEl.dataset.originalHtml = buttonEl.innerHTML;
    }
    buttonEl.disabled = true;
    buttonEl.innerHTML = `<span class="btn-spinner" aria-hidden="true"></span><span>${loadingLabel}</span>`;
  } else {
    buttonEl.disabled = false;
    if (buttonEl.dataset.originalHtml) {
      buttonEl.innerHTML = buttonEl.dataset.originalHtml;
      delete buttonEl.dataset.originalHtml;
    }
    if (buttonEl.hasAttribute('data-i18n')) {
      buttonEl.textContent = t(buttonEl.getAttribute('data-i18n'));
    }
  }
}

// 4. Theme Management (Dark / Light)
export function initTheme() {
  const saved = localStorage.getItem(THEME_STORAGE_KEY) || 'dark';
  applyTheme(saved);
}

export function applyTheme(theme) {
  if (theme === 'light') {
    document.documentElement.setAttribute('data-theme', 'light');
  } else {
    document.documentElement.removeAttribute('data-theme');
  }
  localStorage.setItem(THEME_STORAGE_KEY, theme);
  updateThemeButtonUI(theme);
}

export function toggleTheme() {
  const current = localStorage.getItem(THEME_STORAGE_KEY) || 'dark';
  const next = current === 'dark' ? 'light' : 'dark';
  applyTheme(next);
}

function updateThemeButtonUI(theme) {
  const btn = document.getElementById('theme-toggle-btn');
  if (btn) {
    btn.innerHTML = theme === 'dark' ? '☀️' : '🌙';
    const label = t('nav.toggleTheme');
    btn.setAttribute('aria-label', label);
    btn.setAttribute('title', label);
  }
}

// 5. Language & RTL Support (EN / AR with Cairo font + Spring Locale sync)
export function initLanguage() {
  const activeLang = getCurrentLanguage();
  applyLanguage(activeLang);
}

export function applyLanguage(lang) {
  const normalized = normalizeLang(lang) || 'en';
  document.documentElement.setAttribute('dir', normalized === 'ar' ? 'rtl' : 'ltr');
  document.documentElement.setAttribute('lang', normalized);
  if (normalized === 'ar') {
    document.body.classList.add('rtl');
  } else {
    document.body.classList.remove('rtl');
  }
  localStorage.setItem(LANG_STORAGE_KEY, normalized);
  writeLangCookie(normalized);
  updateLangButtonUI(normalized);
  updateThemeButtonUI(localStorage.getItem(THEME_STORAGE_KEY) || 'dark');
  applyTranslations(normalized);
}

export function toggleLanguage() {
  const current = getCurrentLanguage();
  const next = current === 'en' ? 'ar' : 'en';
  applyLanguage(next);
  return next;
}

function updateLangButtonUI(lang) {
  const btn = document.getElementById('lang-toggle-btn');
  if (btn) {
    const nextLang = lang === 'ar' ? 'en' : 'ar';
    btn.textContent = lang === 'ar' ? 'EN' : 'عربي';
    btn.setAttribute('title', t('nav.toggleLanguage'));
    if (btn.tagName === 'A') {
      const url = new URL(window.location.href);
      url.searchParams.set('lang', nextLang);
      btn.setAttribute('href', `${url.pathname}${url.search}`);
    }
  }
}

// 6. Toast Notifications
export function showToast(message, type = 'success') {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    document.body.appendChild(container);
  }

  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;

  const iconSpan = document.createElement('span');
  iconSpan.textContent = type === 'success' ? '✓' : '⚠️';

  const msgSpan = document.createElement('span');
  msgSpan.textContent = message;

  toast.appendChild(iconSpan);
  toast.appendChild(msgSpan);
  container.appendChild(toast);

  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateY(10px)';
    toast.style.transition = 'all 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 3500);
}

// Clean up any unrendered th:if placeholders in static preview & initialize controls
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('[th\\:if]').forEach((el) => {
    el.remove();
  });

  initTheme();
  initLanguage();

  const themeBtn = document.getElementById('theme-toggle-btn');
  if (themeBtn) {
    themeBtn.addEventListener('click', toggleTheme);
  }

  const langBtn = document.getElementById('lang-toggle-btn');
  if (langBtn) {
    langBtn.addEventListener('click', (e) => {
      if (isStaticTemplatePreview()) {
        // Static Vite preview: switch immediately in-place without server roundtrip
        e.preventDefault();
        const next = toggleLanguage();
        const url = new URL(window.location.href);
        url.searchParams.set('lang', next);
        window.history.replaceState({}, '', `${url.pathname}${url.search}`);
      } else {
        // Spring Boot Thymeleaf runtime: persist preference and follow ?lang= link so LocaleChangeInterceptor re-renders template
        const current = getCurrentLanguage();
        const next = current === 'en' ? 'ar' : 'en';
        localStorage.setItem(LANG_STORAGE_KEY, next);
        writeLangCookie(next);
      }
    });
  }
});
