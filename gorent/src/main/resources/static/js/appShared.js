/**
 * GoRent Shared JavaScript Library
 * Spring Security CSRF integration, Thymeleaf-compatible EN/AR localization + RTL,
 * dual theme synchronization, notifications, API helper, and UI session helpers.
 */

const SESSION_STORAGE_KEY = 'gorent_active_session';
const THEME_STORAGE_KEY = 'gorent_theme';
const LANG_STORAGE_KEY = 'gorent_lang';

const SHARED_TRANSLATIONS = {
  en: {
    'brand.name': 'GoRent',
    'nav.login': 'Login',
    'nav.register': 'Register',
    'nav.profile': 'Profile',
    'nav.dashboard': 'Dashboard',
    'nav.browse': 'Browse',
    'nav.search': 'Search',
    'nav.rentRequest': 'Rent Request',
    'nav.returnRequest': 'Return Request',
    'nav.settings': 'Settings',
    'nav.menu': 'Open menu',
    'nav.toggleLanguage': 'Switch to Arabic',
    'nav.toggleTheme': 'Toggle Theme',
    'footer.brand': 'GoRent Mobility Systems',
    'footer.tagline': 'Premium Vehicle Rental Platform',
    'footer.regionTag': 'KSA',
    'footer.description': 'GoRent connects vehicle owners and renters in Saudi Arabia. Discover vehicles, arrange rentals and manage return requests.',
    'footer.aboutTitle': 'About us',
    'footer.about.team': 'Team',
    'footer.about.college': 'College',
    'footer.about.iau': 'IAU',
    'footer.helpTitle': 'Help & Support',
    'footer.help.guide': 'Video Guide',
    'footer.help.contact': 'Contact',
    'footer.help.account': 'My Account',
    'footer.legalTitle': 'Legal & Privacy',
    'footer.legal.termsOfService': 'Terms of Service',
    'footer.legal.privacyPolicy': 'Privacy Policy',
    'footer.legal.cookiesPrefs': 'Cookies & Preferences',
    'footer.legal.cookieSettings': 'Cookie Settings',
    'footer.copyright': '© GoRent. All rights reserved.',
    'footer.country': 'Kingdom of Saudi Arabia',
    'footer.termsShort': 'Terms',
    'footer.privacyShort': 'Privacy',
    'common.loading': 'Please wait...',
    'error.network': 'Network error: unable to reach the authentication server. Please try again.',
    'error.generic': 'Request failed. Please try again.',
    'error.csrfExpired': 'Your security session expired or CSRF token is missing. Please refresh the page and try again.',
  },
  ar: {
    'brand.name': 'جو رينت',
    'nav.login': 'تسجيل الدخول',
    'nav.register': 'إنشاء حساب',
    'nav.profile': 'الملف الشخصي',
    'nav.dashboard': 'لوحة التحكم',
    'nav.browse': 'تصفح',
    'nav.search': 'بحث',
    'nav.rentRequest': 'طلب تأجير',
    'nav.returnRequest': 'طلب إرجاع',
    'nav.settings': 'الإعدادات',
    'nav.menu': 'فتح القائمة',
    'nav.toggleLanguage': 'التحويل إلى الإنجليزية',
    'nav.toggleTheme': 'تغيير المظهر',
    'footer.brand': 'أنظمة جو رينت للتنقل',
    'footer.tagline': 'منصة تأجير السيارات الفاخرة',
    'footer.regionTag': 'السعودية',
    'footer.description': 'تربط منصة جو رينت ملاك المركبات بالمستأجرين في المملكة العربية السعودية. استكشف المركبات، ونسّق الحجوزات، وأدر طلبات الإرجاع.',
    'footer.aboutTitle': 'من نحن',
    'footer.about.team': 'فريق العمل',
    'footer.about.college': 'الكلية',
    'footer.about.iau': 'جامعة الإمام عبدالرحمن بن فيصل',
    'footer.helpTitle': 'المساعدة والدعم',
    'footer.help.guide': 'دليل الفيديو',
    'footer.help.contact': 'تواصل معنا',
    'footer.help.account': 'حسابي',
    'footer.legalTitle': 'الشروط والخصوصية',
    'footer.legal.termsOfService': 'شروط الخدمة',
    'footer.legal.privacyPolicy': 'سياسة الخصوصية',
    'footer.legal.cookiesPrefs': 'ملفات الارتباط والتفضيلات',
    'footer.legal.cookieSettings': 'إعدادات ملفات الارتباط',
    'footer.copyright': '© جو رينت. جميع الحقوق محفوظة.',
    'footer.country': 'المملكة العربية السعودية',
    'footer.termsShort': 'الشروط',
    'footer.privacyShort': 'الخصوصية',
    'common.loading': 'يرجى الانتظار...',
    'error.network': 'خطأ في الشبكة: تعذر الاتصال بالخادم. يرجى المحاولة مرة أخرى.',
    'error.generic': 'فشل الطلب. يرجى المحاولة مرة أخرى.',
    'error.csrfExpired': 'انتهت صلاحية جلسة الأمان أو رمز الحماية (CSRF) مفقود. يرجى تحديث الصفحة والمحاولة مرة أخرى.',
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
  if (!value) return null;
  const lower = String(value).toLowerCase();
  if (lower === 'ar' || lower.startsWith('ar-') || lower.startsWith('ar_')) return 'ar';
  if (lower === 'en' || lower.startsWith('en-') || lower.startsWith('en_')) return 'en';
  return null;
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

let languageInitialized = false;

function resolveInitialLanguage() {
  const urlLang = normalizeLang(new URLSearchParams(window.location.search).get('lang'));
  if (urlLang) return urlLang;

  const cookieLang = normalizeLang(readCookie(LANG_STORAGE_KEY));
  if (cookieLang) return cookieLang;

  const storedLang = normalizeLang(localStorage.getItem(LANG_STORAGE_KEY));
  if (storedLang) return storedLang;

  const htmlLang = normalizeLang(document.documentElement.getAttribute('lang'));
  return htmlLang || 'en';
}

export function getCurrentLanguage() {
  if (languageInitialized) {
    return normalizeLang(document.documentElement.getAttribute('lang')) || 'en';
  }
  return resolveInitialLanguage();
}

export function t(key, vars = null, explicitLang = null) {
  const lang = normalizeLang(explicitLang) || getCurrentLanguage();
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
      el.textContent = t(key, null, lang);
    }
  });

  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
    const key = el.getAttribute('data-i18n-placeholder');
    if (key) {
      el.setAttribute('placeholder', t(key, null, lang));
    }
  });

  document.querySelectorAll('[data-i18n-aria]').forEach((el) => {
    const key = el.getAttribute('data-i18n-aria');
    if (key) {
      el.setAttribute('aria-label', t(key, null, lang));
    }
  });

  document.querySelectorAll('[data-i18n-title]').forEach((el) => {
    const key = el.getAttribute('data-i18n-title');
    if (key) {
      el.setAttribute('title', t(key, null, lang));
    }
  });

  const titleEl = document.querySelector('title[data-i18n-doc-title]');
  if (titleEl) {
    const key = titleEl.getAttribute('data-i18n-doc-title');
    if (key) document.title = t(key, null, lang);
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

// 2. Spring Security CSRF Helpers & Shared API Request Utility
export function getCsrfTokenInfo() {
  const csrfToken = document.querySelector('meta[name="_csrf"]')?.content?.trim() || '';
  const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content?.trim() || '';
  return { csrfToken, csrfHeader };
}

export function getCsrfHeaders(extraHeaders = {}, method = 'POST') {
  const headers = {
    Accept: 'application/json',
    ...extraHeaders,
  };

  const normalizedMethod = String(method).toUpperCase();
  const isMutating = !['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(normalizedMethod);

  if (isMutating) {
    headers['Content-Type'] = headers['Content-Type'] || 'application/json';
    const { csrfToken, csrfHeader } = getCsrfTokenInfo();
    if (csrfToken && csrfHeader) {
      headers[csrfHeader] = csrfToken;
    }
  }

  return headers;
}

export async function apiRequest(url, options = {}) {
  const { body, headers = {}, method = 'GET', ...rest } = options;
  const resolvedHeaders = getCsrfHeaders(headers, method);

  if (body !== undefined && !resolvedHeaders['Content-Type']) {
    resolvedHeaders['Content-Type'] = 'application/json';
  }

  const fetchOptions = {
    method,
    credentials: 'same-origin',
    ...rest,
    headers: resolvedHeaders,
  };

  if (body !== undefined) {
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
    if (response.status === 403) {
      const serverMsg = data && (data.message || data.error || data.detail);
      const looksLikeHtmlOrGeneric =
        !serverMsg ||
        typeof serverMsg !== 'string' ||
        serverMsg.trim().startsWith('<') ||
        /forbidden|csrf/i.test(serverMsg);
      const message = looksLikeHtmlOrGeneric ? t('error.csrfExpired') : serverMsg;
      const err = new Error(message);
      err.status = 403;
      err.isCsrfError = true;
      err.data = data;
      throw err;
    }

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
  textSpan.setAttribute('dir', 'auto');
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

// 4. Theme Management (Dark / Light across both Auth button and App navbar checkbox)
export function initTheme() {
  const saved = localStorage.getItem(THEME_STORAGE_KEY) || 'dark';
  applyTheme(saved);
}

export function applyTheme(theme) {
  const isLight = theme === 'light';
  if (isLight) {
    document.documentElement.setAttribute('data-theme', 'light');
  } else {
    document.documentElement.removeAttribute('data-theme');
  }

  const themeCheckbox = document.getElementById('theme');
  if (themeCheckbox) {
    themeCheckbox.checked = isLight;
  }

  localStorage.setItem(THEME_STORAGE_KEY, isLight ? 'light' : 'dark');
  updateThemeButtonUI(isLight ? 'light' : 'dark');
}

export function toggleTheme() {
  const current = localStorage.getItem(THEME_STORAGE_KEY) || 'dark';
  const next = current === 'dark' ? 'light' : 'dark';
  applyTheme(next);
}

function updateThemeButtonUI(theme, explicitLang = null) {
  const label = t('nav.toggleTheme', null, explicitLang);
  const btn = document.getElementById('theme-toggle-btn');
  if (btn) {
    btn.innerHTML = theme === 'dark' ? '☀️' : '🌙';
    btn.setAttribute('aria-label', label);
    btn.setAttribute('title', label);
  }
  const themeLabel = document.querySelector('label[for="theme"].theme-btn');
  if (themeLabel) {
    themeLabel.setAttribute('title', label);
  }
}

// 5. Language & RTL Support (EN / AR synced with Spring LocaleConfig + static preview fallback)
export function applyLanguageDirection(language) {
  const isArabic = normalizeLang(language) === 'ar';
  const normalized = isArabic ? 'ar' : 'en';
  document.documentElement.lang = normalized;
  document.documentElement.dir = isArabic ? 'rtl' : 'ltr';
  languageInitialized = true;
  return normalized;
}

export function initLanguage() {
  const activeLang = resolveInitialLanguage();
  applyLanguage(activeLang);
}

export function applyLanguage(lang, options = {}) {
  const { syncUrl = false } = options;
  const normalized = applyLanguageDirection(lang);
  localStorage.setItem(LANG_STORAGE_KEY, normalized);
  writeLangCookie(normalized);
  if (syncUrl) {
    const url = new URL(window.location.href);
    url.searchParams.set('lang', normalized);
    window.history.replaceState({}, '', `${url.pathname}${url.search}`);
  }
  updateLangButtonUI(normalized);
  updateThemeButtonUI(localStorage.getItem(THEME_STORAGE_KEY) || 'dark', normalized);
  applyTranslations(normalized);
  return normalized;
}

export function toggleLanguage(options = {}) {
  const current = getCurrentLanguage();
  const next = current === 'en' ? 'ar' : 'en';
  applyLanguage(next, options);
  return next;
}

function updateLangButtonUI(lang) {
  const btn = document.getElementById('lang-toggle-btn');
  if (btn) {
    const nextLang = lang === 'ar' ? 'en' : 'ar';
    btn.textContent = lang === 'ar' ? 'EN' : 'عربي';
    btn.setAttribute('title', t('nav.toggleLanguage', null, lang));
    if (btn.tagName === 'A') {
      const url = new URL(window.location.href);
      url.searchParams.set('lang', nextLang);
      btn.setAttribute('href', `${url.pathname}${url.search}`);
    }
  }
}

// Apply saved direction and theme immediately at module load to prevent flash
applyLanguageDirection(resolveInitialLanguage());
applyTheme(localStorage.getItem(THEME_STORAGE_KEY) === 'light' ? 'light' : 'dark');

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

// Initialization on DOMContentLoaded
document.addEventListener('DOMContentLoaded', () => {
  if (isStaticTemplatePreview()) {
    document.querySelectorAll('[th\\:if], option[th\\:each]').forEach((el) => {
      el.remove();
    });
  }

  initTheme();
  initLanguage();

  const themeBtn = document.getElementById('theme-toggle-btn');
  if (themeBtn) {
    themeBtn.addEventListener('click', toggleTheme);
  }

  const themeCheckbox = document.getElementById('theme');
  if (themeCheckbox) {
    themeCheckbox.addEventListener('change', () => {
      applyTheme(themeCheckbox.checked ? 'light' : 'dark');
    });
  }

  const menuToggle = document.getElementById('menu-toggle');
  if (menuToggle) {
    document.querySelectorAll('header.bar .nav-btn').forEach((link) => {
      link.addEventListener('click', () => {
        menuToggle.checked = false;
      });
    });
  }

  const langBtn = document.getElementById('lang-toggle-btn');
  if (langBtn) {
    langBtn.addEventListener('click', (e) => {
      e.preventDefault();
      toggleLanguage({ syncUrl: true });
    });
  }
});

window.addEventListener('popstate', () => {
  initLanguage();
});

window.addEventListener('pageshow', () => {
  initTheme();
  initLanguage();
});
