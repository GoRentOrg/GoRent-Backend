/**
 * GoRent Login Page Script (Self-Contained)
 * - Deterministic EN (LTR) / AR (RTL) handling: Thymeleaf <html lang> is authoritative on server-rendered pages.
 * - Independent Light/Dark theme persistence.
 * - Spring Security CSRF token meta-tag integration for all POST requests.
 * - 2-Step Login Flow:
 *     Step 1: Username & Password -> POST /api/account/login
 *     Step 2: Conditional 2FA OTP -> POST /api/otp/verify, POST /api/otp/regenerate, POST /api/account/login/cancel
 *     Redirects to /dashboard on successful login/verification.
 */

const SESSION_STORAGE_KEY = 'gorent_active_session';
const THEME_STORAGE_KEY = 'gorent_theme';
const LANG_STORAGE_KEY = 'gorent_lang';

const TRANSLATIONS = {
  en: {
    'doc.title': 'GoRent - Driver Sign In',
    'brand.name': 'GoRent',
    'nav.login': 'Login',
    'nav.register': 'Register',
    'nav.profile': 'Profile',
    'nav.settings': 'Settings',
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
    'common.showPassword': 'Show password',
    'common.hidePassword': 'Hide password',
    'error.network': 'Network error: unable to reach the authentication server. Please try again.',
    'error.generic': 'Request failed. Please try again.',
    'error.csrfExpired': 'Your security session expired or CSRF token is missing. Please refresh the page and try again.',
    'login.heading': 'Sign In to GoRent',
    'login.subtitle': 'Enter your username and password to sign in to your account.',
    'login.step1.title': 'Credentials',
    'login.step2.title': '2FA Verification',
    'login.username.label': 'Username',
    'login.username.placeholder': 'Enter your username',
    'login.password.label': 'Password',
    'login.password.placeholder': 'Enter your password',
    'login.submit': 'Login',
    'login.otp.prompt': 'Enter the 6-digit verification code for',
    'login.otp.accountPlaceholder': 'your account',
    'login.otp.label': '6-Digit Verification Code',
    'login.otp.placeholder': '000000',
    'login.otp.verify': 'Verify',
    'login.otp.resend': 'Resend',
    'login.otp.cancel': 'Cancel',
    'login.noAccount': "Don't have an account yet?",
    'login.registerLink': 'Register here',
    'login.err.username': 'Please enter your username.',
    'login.err.password': 'Please enter your password.',
    'login.err.credentials': 'Invalid username or password.',
    'login.err.otpFormat': 'Please enter a valid 6-digit verification code.',
    'login.err.otpInvalid': 'Invalid or expired verification code. Please try again.',
    'login.err.resend': 'Unable to resend OTP right now.',
    'login.err.cancel': 'Unable to cancel login cleanly.',
    'login.msg.2fa': 'Two-factor authentication is enabled. Enter the 6-digit OTP code.',
    'login.msg.success': 'Login successful! Redirecting...',
    'login.msg.verified': 'Verification successful! Redirecting...',
    'login.msg.toastSuccess': 'Signed in successfully!',
    'login.msg.resent': 'A new 6-digit OTP has been sent.',
    'login.loading.login': 'Logging in...',
    'login.loading.verify': 'Verifying...',
    'login.loading.resend': 'Resending...',
    'login.loading.cancel': 'Cancelling...',
    'login.resendCountdown': 'Resend ({sec}s)',
  },
  ar: {
    'doc.title': 'جو رينت - تسجيل الدخول',
    'brand.name': 'جو رينت',
    'nav.login': 'تسجيل الدخول',
    'nav.register': 'إنشاء حساب',
    'nav.profile': 'الملف الشخصي',
    'nav.settings': 'الإعدادات',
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
    'common.showPassword': 'إظهار كلمة المرور',
    'common.hidePassword': 'إخفاء كلمة المرور',
    'error.network': 'خطأ في الشبكة: تعذر الاتصال بالخادم. يرجى المحاولة مرة أخرى.',
    'error.generic': 'فشل الطلب. يرجى المحاولة مرة أخرى.',
    'error.csrfExpired': 'انتهت صلاحية جلسة الأمان أو رمز الحماية (CSRF) مفقود. يرجى تحديث الصفحة والمحاولة مرة أخرى.',
    'login.heading': 'تسجيل الدخول إلى جو رينت',
    'login.subtitle': 'أدخل اسم المستخدم وكلمة المرور لتسجيل الدخول إلى حسابك.',
    'login.step1.title': 'بيانات الدخول',
    'login.step2.title': 'التحقق الثنائي (OTP)',
    'login.username.label': 'اسم المستخدم',
    'login.username.placeholder': 'أدخل اسم المستخدم',
    'login.password.label': 'كلمة المرور',
    'login.password.placeholder': 'أدخل كلمة المرور',
    'login.submit': 'تسجيل الدخول',
    'login.otp.prompt': 'أدخل رمز التحقق المكون من 6 أرقام لحساب',
    'login.otp.accountPlaceholder': 'حسابك',
    'login.otp.label': 'رمز التحقق (6 أرقام)',
    'login.otp.placeholder': '000000',
    'login.otp.verify': 'تحقق',
    'login.otp.resend': 'إعادة الإرسال',
    'login.otp.cancel': 'إلغاء',
    'login.noAccount': 'ليس لديك حساب بعد؟',
    'login.registerLink': 'سجل الآن',
    'login.err.username': 'يرجى إدخال اسم المستخدم.',
    'login.err.password': 'يرجى إدخال كلمة المرور.',
    'login.err.credentials': 'اسم المستخدم أو كلمة المرور غير صحيحة.',
    'login.err.otpFormat': 'يرجى إدخال رمز تحقق صحيح مكون من 6 أرقام.',
    'login.err.otpInvalid': 'رمز التحقق غير صحيح أو منتهي الصلاحية. يرجى المحاولة مرة أخرى.',
    'login.err.resend': 'تعذر إعادة إرسال الرمز حالياً.',
    'login.err.cancel': 'تعذر إلغاء تسجيل الدخول.',
    'login.msg.2fa': 'التحقق بخطوتين مفعل. أدخل رمز التحقق المكون من 6 أرقام.',
    'login.msg.success': 'تم تسجيل الدخول بنجاح! جاري التحويل...',
    'login.msg.verified': 'تم التحقق بنجاح! جاري التحويل...',
    'login.msg.toastSuccess': 'تم تسجيل الدخول بنجاح!',
    'login.msg.resent': 'تم إرسال رمز تحقق جديد مكون من 6 أرقام.',
    'login.loading.login': 'جاري تسجيل الدخول...',
    'login.loading.verify': 'جاري التحقق...',
    'login.loading.resend': 'جاري الإرسال...',
    'login.loading.cancel': 'جاري الإلغاء...',
    'login.resendCountdown': 'إعادة الإرسال ({sec}ث)',
  },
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
  const lower = String(value).trim().toLowerCase();
  if (lower === 'ar' || lower.startsWith('ar-') || lower.startsWith('ar_')) return 'ar';
  if (lower === 'en' || lower.startsWith('en-') || lower.startsWith('en_')) return 'en';
  return null;
}

function isStaticTemplatePreview() {
  return document.documentElement.hasAttribute('th:lang');
}

let languageInitialized = false;

function resolveInitialLanguage() {
  const urlLang = normalizeLang(new URLSearchParams(window.location.search).get('lang'));
  if (urlLang) return urlLang;

  const sharedLang = normalizeLang(localStorage.getItem('lang')); // the navbar language button (i18n.js)
  if (sharedLang) return sharedLang;

  const cookieLang = normalizeLang(readCookie(LANG_STORAGE_KEY));
  if (cookieLang) return cookieLang;

  const storedLang = normalizeLang(localStorage.getItem(LANG_STORAGE_KEY));
  if (storedLang) return storedLang;

  const htmlLang = normalizeLang(document.documentElement.getAttribute('lang'));
  return htmlLang || 'en';
}

function getCurrentLanguage() {
  if (languageInitialized) {
    return normalizeLang(document.documentElement.getAttribute('lang')) || 'en';
  }
  return resolveInitialLanguage();
}

function t(key, vars = null, explicitLang = null) {
  const lang = normalizeLang(explicitLang) || getCurrentLanguage();
  let template =
    (TRANSLATIONS[lang] && TRANSLATIONS[lang][key]) ||
    (TRANSLATIONS.en && TRANSLATIONS.en[key]) ||
    key;

  if (vars && typeof template === 'string') {
    Object.keys(vars).forEach((varKey) => {
      template = template.replace(new RegExp(`\\{${varKey}\\}`, 'g'), String(vars[varKey]));
    });
  }
  return template;
}

function applyLanguageDirection(language) {
  const isArabic = normalizeLang(language) === 'ar';
  const normalized = isArabic ? 'ar' : 'en';
  document.documentElement.lang = normalized;
  document.documentElement.dir = isArabic ? 'rtl' : 'ltr';
  languageInitialized = true;
  return normalized;
}

function applyStaticTranslations(lang) {
  document.querySelectorAll('[data-i18n]').forEach((el) => {
    if (el.closest('footer, .app-navbar')) return; // the shared footer and navbar are translated by i18n.js
    const key = el.getAttribute('data-i18n');
    if (key) el.textContent = t(key, null, lang);
  });

  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
    const key = el.getAttribute('data-i18n-placeholder');
    if (key) el.setAttribute('placeholder', t(key, null, lang));
  });

  document.querySelectorAll('[data-i18n-title]').forEach((el) => {
    const key = el.getAttribute('data-i18n-title');
    if (key) el.setAttribute('title', t(key, null, lang));
  });

  document.querySelectorAll('[data-i18n-aria]').forEach((el) => {
    const key = el.getAttribute('data-i18n-aria');
    if (key) el.setAttribute('aria-label', t(key, null, lang));
  });

  const titleEl = document.querySelector('title[data-i18n-doc-title]');
  if (titleEl) {
    const key = titleEl.getAttribute('data-i18n-doc-title');
    if (key) document.title = t(key, null, lang);
  }

  const langBtn = document.getElementById('lang-toggle-btn');
  if (langBtn) {
    const nextLang = lang === 'ar' ? 'en' : 'ar';
    langBtn.textContent = lang === 'ar' ? 'EN' : 'عربي';
    langBtn.setAttribute('title', t('nav.toggleLanguage', null, lang));
    if (langBtn.tagName === 'A') {
      const url = new URL(window.location.href);
      url.searchParams.set('lang', nextLang);
      langBtn.setAttribute('href', `${url.pathname}${url.search}`);
    }
  }
}

// Messages already on screen (alerts, field errors) were written in the language of that moment.
// When the language changes, find the matching text in the other language and swap it.
function retranslateMessages() {
  const reverse = {};
  ['en', 'ar'].forEach((lng) => {
    Object.keys(TRANSLATIONS[lng] || {}).forEach((key) => {
      const text = TRANSLATIONS[lng][key];
      if (typeof text === 'string' && text.indexOf('{') < 0) reverse[text] = key;
    });
  });
  document.querySelectorAll('.app-alert span[dir="auto"], .input-feedback.error-text, .input-feedback.success-text').forEach((el) => {
    const key = reverse[el.textContent.trim()];
    if (key) el.textContent = t(key);
  });
}

function applyLanguage(lang, options = {}) {
  const { syncUrl = false } = options;
  const normalized = applyLanguageDirection(lang);
  localStorage.setItem(LANG_STORAGE_KEY, normalized);
  writeLangCookie(normalized);

  if (syncUrl) {
    const url = new URL(window.location.href);
    url.searchParams.set('lang', normalized);
    window.history.replaceState({}, '', `${url.pathname}${url.search}`);
  }

  applyStaticTranslations(normalized);
  updateThemeButtonUI(localStorage.getItem(THEME_STORAGE_KEY) || 'dark', normalized);
  retranslateMessages();
  document.dispatchEvent(new CustomEvent('gorent:langchange', { detail: { lang: normalized } }));
  return normalized;
}

function initLanguage() {
  const initial = resolveInitialLanguage();
  applyLanguage(initial);
}

// Theme Management (Strictly independent of language/direction)
function updateThemeButtonUI(theme, explicitLang = null) {
  const label = t('nav.toggleTheme', null, explicitLang);
  const btn = document.getElementById('theme-toggle-btn');
  if (btn) {
    btn.textContent = theme === 'light' ? '🌙' : '☀️';
    btn.setAttribute('aria-label', label);
    btn.setAttribute('title', label);
  }
}

function applyTheme(theme) {
  const normalizedTheme = theme === 'light' ? 'light' : 'dark';
  if (normalizedTheme === 'light') {
    document.documentElement.setAttribute('data-theme', 'light');
  } else {
    document.documentElement.removeAttribute('data-theme');
  }
  localStorage.setItem(THEME_STORAGE_KEY, normalizedTheme);
  updateThemeButtonUI(normalizedTheme);
}

function initTheme() {
  const saved = localStorage.getItem(THEME_STORAGE_KEY) === 'light' ? 'light' : 'dark';
  applyTheme(saved);
}

function toggleTheme() {
  const current = localStorage.getItem(THEME_STORAGE_KEY) === 'light' ? 'light' : 'dark';
  applyTheme(current === 'dark' ? 'light' : 'dark');
}

// Apply saved direction and theme immediately at module execution to avoid flicker
applyLanguageDirection(resolveInitialLanguage());
applyTheme(localStorage.getItem(THEME_STORAGE_KEY) === 'light' ? 'light' : 'dark');

// Spring Security CSRF & API Request Helpers
function getCsrfTokenInfo() {
  const csrfToken = document.querySelector('meta[name="_csrf"]')?.content?.trim() || '';
  const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content?.trim() || '';
  return { csrfToken, csrfHeader };
}

function getCsrfHeaders(extraHeaders = {}, method = 'POST') {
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

async function apiRequest(url, options = {}) {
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
      const looksGenericOrHtml =
        !serverMsg ||
        typeof serverMsg !== 'string' ||
        serverMsg.trim().startsWith('<') ||
        /forbidden|csrf/i.test(serverMsg);
      const err = new Error(looksGenericOrHtml ? t('error.csrfExpired') : serverMsg);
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

// UI Feedback Helpers
function showAlert(container, message, type = 'error') {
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

function clearAlert(container) {
  if (container) container.innerHTML = '';
}

function showFieldError(inputEl, message) {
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

function clearFieldError(inputEl) {
  if (!inputEl) return;
  inputEl.classList.remove('error');
  const group = inputEl.closest('.app-input-group');
  const feedback = group ? group.querySelector('.input-feedback') : null;
  if (feedback) {
    feedback.className = 'input-feedback';
    feedback.textContent = '';
  }
}

function setButtonLoading(buttonEl, isLoading, loadingLabel = t('common.loading')) {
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

function showToast(message, type = 'success') {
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

function setCurrentSession(user) {
  if (!user) return;
  localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(user));
}

function requiresTwoFactor(response, data) {
  if (response && response.status === 202) return true;
  if (!data || typeof data !== 'object') return false;
  return Boolean(
    data.twoFactorRequired ||
    data.requires2FA ||
    data.requiresOtp ||
    data.otpRequired ||
    data.mfaRequired ||
    data.twoFactor ||
    data.is2FAEnabled ||
    data.step === 'otp'
  );
}

function buildSessionPayload(data, fallbackUsername) {
  if (data && typeof data === 'object') {
    const userObj = data.user || data.account || data.profile || data;
    if (userObj && typeof userObj === 'object') {
      const fullName =
        userObj.fullName ||
        [userObj.fname, userObj.lname].filter(Boolean).join(' ').trim() ||
        userObj.username ||
        fallbackUsername;
      return {
        ...userObj,
        username: userObj.username || fallbackUsername,
        fullName,
      };
    }
  }
  return {
    username: fallbackUsername,
    fullName: fallbackUsername,
  };
}

document.addEventListener('DOMContentLoaded', () => {
  if (isStaticTemplatePreview()) {
    document.querySelectorAll('[th\\:if]').forEach((el) => el.remove());
  }

  initTheme();
  initLanguage();

  const themeBtn = document.getElementById('theme-toggle-btn');
  if (themeBtn) {
    themeBtn.addEventListener('click', toggleTheme);
  }

  const langBtn = document.getElementById('lang-toggle-btn');
  if (langBtn) {
    langBtn.addEventListener('click', (e) => {
      e.preventDefault();
      const current = getCurrentLanguage();
      const next = current === 'ar' ? 'en' : 'ar';
      applyLanguage(next, { syncUrl: true });
    });
  }

  let currentStep = 1;
  let isSubmitting = false;
  let pendingUsername = '';
  let resendTimerId = null;
  let resendRemaining = 0;

  const alertContainer = document.getElementById('alert-container');

  // Stepper & Panels
  const step1Badge = document.getElementById('login-stepper-1');
  const step2Badge = document.getElementById('login-stepper-2');
  const step1Panel = document.getElementById('login-step-1');
  const step2Panel = document.getElementById('login-step-2');

  // Step 1 Elements
  const loginForm = document.getElementById('login-form');
  const usernameInput = document.getElementById('username');
  const passwordInput = document.getElementById('password');
  const togglePasswordBtn = document.getElementById('toggle-password');
  const submitBtn = document.getElementById('submit-btn');

  // Step 2 (2FA) Elements
  const otpForm = document.getElementById('login-otp-form');
  const otpAccountLabel = document.getElementById('otp-account-label');
  const otpCodeInput = document.getElementById('login-otp-code');
  const verifyOtpBtn = document.getElementById('verify-login-otp-btn');
  const resendOtpBtn = document.getElementById('resend-login-otp-btn');
  const cancelOtpBtn = document.getElementById('cancel-login-otp-btn');

  function showStep(step) {
    currentStep = step;
    if (step1Panel) step1Panel.classList.toggle('active', step === 1);
    if (step2Panel) step2Panel.classList.toggle('active', step === 2);

    if (step1Badge) {
      step1Badge.classList.remove('active', 'completed');
      step1Badge.classList.add(step === 1 ? 'active' : 'completed');
    }
    if (step2Badge) {
      step2Badge.classList.remove('active', 'completed');
      if (step === 2) step2Badge.classList.add('active');
    }
  }

  function updateResendButtonText() {
    if (!resendOtpBtn) return;
    if (resendRemaining > 0) {
      resendOtpBtn.textContent = t('login.resendCountdown', { sec: resendRemaining });
    } else {
      resendOtpBtn.textContent = t('login.otp.resend');
    }
  }

  function stopResendCooldown() {
    if (resendTimerId) {
      clearInterval(resendTimerId);
      resendTimerId = null;
    }
    resendRemaining = 0;
    if (resendOtpBtn) {
      resendOtpBtn.disabled = false;
      updateResendButtonText();
    }
  }

  function startResendCooldown(seconds = 30) {
    if (!resendOtpBtn) return;
    if (resendTimerId) clearInterval(resendTimerId);

    resendRemaining = seconds;
    resendOtpBtn.disabled = true;
    updateResendButtonText();

    resendTimerId = setInterval(() => {
      resendRemaining -= 1;
      if (resendRemaining <= 0) {
        stopResendCooldown();
      } else {
        updateResendButtonText();
      }
    }, 1000);
  }

  function syncPasswordToggleAria() {
    if (!togglePasswordBtn || !passwordInput) return;
    const isVisible = passwordInput.type === 'text';
    togglePasswordBtn.setAttribute(
      'aria-label',
      isVisible ? t('common.hidePassword') : t('common.showPassword')
    );
  }

  document.addEventListener('gorent:langchange', () => {
    updateResendButtonText();
    syncPasswordToggleAria();
  });

  [usernameInput, passwordInput, otpCodeInput].filter(Boolean).forEach((el) => {
    el.addEventListener('input', () => clearFieldError(el));
  });

  if (otpCodeInput) {
    otpCodeInput.addEventListener('input', () => {
      otpCodeInput.value = otpCodeInput.value.replace(/\D/g, '').slice(0, 6);
    });
  }

  if (togglePasswordBtn && passwordInput) {
    togglePasswordBtn.addEventListener('click', () => {
      const isPassword = passwordInput.type === 'password';
      passwordInput.type = isPassword ? 'text' : 'password';
      togglePasswordBtn.textContent = isPassword ? '🙈' : '👁️';
      syncPasswordToggleAria();
    });
    syncPasswordToggleAria();
  }

  // STEP 1: Username & Password -> POST /api/account/login
  if (loginForm) {
    loginForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (isSubmitting || currentStep !== 1) return;
      clearAlert(alertContainer);

      const username = usernameInput ? usernameInput.value.trim() : '';
      const password = passwordInput ? passwordInput.value : '';
      let valid = true;

      if (!username) {
        showFieldError(usernameInput, t('login.err.username'));
        valid = false;
      }

      if (!password) {
        showFieldError(passwordInput, t('login.err.password'));
        valid = false;
      }

      if (!valid) return;

      isSubmitting = true;
      setButtonLoading(submitBtn, true, t('login.loading.login'));

      try {
        const { response, data } = await apiRequest('/api/account/login', {
          method: 'POST',
          body: { username, password },
        });

        pendingUsername = username;

        if (requiresTwoFactor(response, data)) {
          if (otpAccountLabel) otpAccountLabel.textContent = username;
          if (otpCodeInput) {
            otpCodeInput.value = '';
            clearFieldError(otpCodeInput);
          }
          showStep(2);
          startResendCooldown(30);
          showAlert(alertContainer, (data && data.message) || t('login.msg.2fa'), 'info');
          return;
        }

        setCurrentSession(buildSessionPayload(data, username));
        showAlert(alertContainer, (data && data.message) || t('login.msg.success'), 'success');
        showToast(t('login.msg.toastSuccess'), 'success');

        setTimeout(() => {
          window.location.href = '/dashboard';
        }, 400);
      } catch (err) {
        showAlert(alertContainer, err.message || t('login.err.credentials'), 'error');
      } finally {
        isSubmitting = false;
        setButtonLoading(submitBtn, false);
      }
    });
  }

  // STEP 2: 2FA Verification -> Verify, Resend, Cancel
  if (otpForm) {
    otpForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (isSubmitting || currentStep !== 2) return;
      clearAlert(alertContainer);

      const code = otpCodeInput ? otpCodeInput.value.trim() : '';
      if (!/^\d{6}$/.test(code)) {
        showFieldError(otpCodeInput, t('login.err.otpFormat'));
        return;
      }

      isSubmitting = true;
      setButtonLoading(verifyOtpBtn, true, t('login.loading.verify'));

      try {
        const { data } = await apiRequest('/api/otp/verify', {
          method: 'POST',
          body: { code },
        });

        stopResendCooldown();
        setCurrentSession(buildSessionPayload(data, pendingUsername));
        showAlert(alertContainer, (data && data.message) || t('login.msg.verified'), 'success');
        showToast(t('login.msg.toastSuccess'), 'success');

        setTimeout(() => {
          window.location.href = '/dashboard';
        }, 400);
      } catch (err) {
        showFieldError(otpCodeInput, err.message || t('login.err.otpInvalid'));
        showAlert(alertContainer, err.message || t('login.err.otpInvalid'), 'error');
      } finally {
        isSubmitting = false;
        setButtonLoading(verifyOtpBtn, false);
      }
    });
  }

  if (resendOtpBtn) {
    resendOtpBtn.addEventListener('click', async () => {
      if (isSubmitting || resendOtpBtn.disabled) return;
      clearAlert(alertContainer);

      isSubmitting = true;
      resendOtpBtn.disabled = true;
      resendOtpBtn.textContent = t('login.loading.resend');

      try {
        const { data } = await apiRequest('/api/otp/regenerate', {
          method: 'POST',
        });

        showAlert(alertContainer, (data && data.message) || t('login.msg.resent'), 'info');
        startResendCooldown(30);
      } catch (err) {
        resendOtpBtn.disabled = false;
        updateResendButtonText();
        showAlert(alertContainer, err.message || t('login.err.resend'), 'error');
      } finally {
        isSubmitting = false;
      }
    });
  }

  if (cancelOtpBtn) {
    cancelOtpBtn.addEventListener('click', async () => {
      if (isSubmitting || currentStep !== 2) return;
      clearAlert(alertContainer);

      isSubmitting = true;
      setButtonLoading(cancelOtpBtn, true, t('login.loading.cancel'));

      try {
        await apiRequest('/api/account/login/cancel', {
          method: 'POST',
        });
        stopResendCooldown();
        window.location.reload();
      } catch (err) {
        showAlert(alertContainer, err.message || t('login.err.cancel'), 'error');
        isSubmitting = false;
        setButtonLoading(cancelOtpBtn, false);
      }
    });
  }
});

window.addEventListener('popstate', () => {
  initLanguage();
});

// Guard against Chrome back/forward cache leaving stale direction or theme
window.addEventListener('pageshow', () => {
  initTheme();
  initLanguage();
});

// The navbar language button is handled by i18n.js (which runs first); keep this page's own texts in step with it.
document.addEventListener('click', (event) => {
  if (!event.target.closest('[data-lang-toggle]')) return;
  const lang = normalizeLang(document.documentElement.getAttribute('lang'));
  if (lang) applyLanguage(lang, { syncUrl: true });
});
