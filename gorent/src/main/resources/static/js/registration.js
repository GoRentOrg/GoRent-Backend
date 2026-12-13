/**
 * GoRent Registration Page Script (Self-Contained)
 * - Deterministic EN (LTR) / AR (RTL) handling: Thymeleaf <html lang> is authoritative on server-rendered pages.
 * - Independent Light/Dark theme persistence.
 * - Spring Security CSRF token meta-tag integration for all POST requests.
 * - 3-Step Sequential Registration Flow:
 *     Step 1: Username & Email        -> POST /api/account/register/start ("Register")
 *     Step 2: 6-Digit Email OTP       -> POST /api/otp/verify ("Verify"), POST /api/otp/regenerate ("Resend"), POST /api/account/register/cancel ("Cancel")
 *     Step 3: Finish Registration     -> POST /api/account/register/finish ("Finish"), POST /api/account/register/cancel ("Cancel")
 *
 * Thymeleaf Model Attributes:
 * - cities:  List<{ id: Long, name: String }>
 * - streets: List<{ id: Long, name: String, cityId: Long }>
 * City selection filters the available streets; only street id (Long) is sent as `location`.
 */

const THEME_STORAGE_KEY = 'gorent_theme';
const LANG_STORAGE_KEY = 'gorent_lang';

const TRANSLATIONS = {
  en: {
    'doc.title': 'GoRent - Driver Registration',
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
    'reg.heading': 'Create Driver Account',
    'reg.subtitle': 'Complete the three verification steps below to activate your GoRent account.',
    'reg.step1.caption': 'Step 1',
    'reg.step1.shortTitle': 'Account Info',
    'reg.step2.caption': 'Step 2',
    'reg.step2.shortTitle': 'Email OTP',
    'reg.step3.caption': 'Step 3',
    'reg.step3.shortTitle': 'Profile Details',
    'reg.step1.heading': '1. Choose Username & Email',
    'reg.step1.desc': 'We will send a 6-digit verification code (OTP) to your email address.',
    'reg.username.label': 'Username',
    'reg.username.placeholder': 'e.g. hussain_ahmed',
    'reg.email.label': 'Email Address',
    'reg.email.placeholder': 'name@example.com',
    'reg.step1.submit': 'Register',
    'reg.step2.heading': '2. Verify Your Email',
    'reg.step2.desc': 'Enter the 6-digit OTP sent to your email address to unlock the final step.',
    'reg.otp.sentTo': 'OTP sent to',
    'reg.otp.emailPlaceholder': 'your email',
    'reg.otp.label': '6-Digit Verification Code (OTP)',
    'reg.otp.placeholder': '000000',
    'reg.otp.verify': 'Verify',
    'reg.otp.resend': 'Resend',
    'reg.cancel': 'Cancel',
    'reg.step3.heading': '3. Finish Registration',
    'reg.step3.desc': 'Provide your personal details, phone number, city and account password.',
    'reg.fname.label': 'First Name',
    'reg.fname.placeholder': 'First name',
    'reg.lname.label': 'Last Name',
    'reg.lname.placeholder': 'Last name',
    'reg.dob.label': 'Date of Birth',
    'reg.location.heading': 'Location',
    'reg.location.country': 'Saudi Arabia',
    'reg.city.label': 'City',
    'reg.city.placeholder': 'Select City',
    'reg.street.label': 'Street',
    'reg.street.placeholder': 'Select Street',
    'reg.street.placeholderFirst': 'Select City First',
    'reg.street.none': 'No streets available',
    'reg.password.label': 'Password',
    'reg.password.placeholder': 'Min 8 characters',
    'reg.password.security': 'Security',
    'reg.password.min': 'Min 8 chars',
    'reg.password.weak': 'Weak',
    'reg.password.fair': 'Fair',
    'reg.password.good': 'Good',
    'reg.password.strong': 'Strong',
    'reg.step3.submit': 'Finish',
    'reg.hasAccount': 'Already have an account?',
    'reg.loginLink': 'Login here',
    'reg.err.username': 'Username must be at least 3 characters with no spaces.',
    'reg.err.email': 'Please enter a valid email address.',
    'reg.err.start': 'Unable to start registration. Please try again.',
    'reg.err.otpFormat': 'Please enter a valid 6-digit OTP code.',
    'reg.err.otpInvalid': 'Invalid or expired verification code. Please try again.',
    'reg.err.otpRequired': 'OTP verification is required before finishing registration.',
    'reg.err.resend': 'Failed to resend OTP. Please try again.',
    'reg.err.cancel': 'Unable to cancel registration cleanly.',
    'reg.err.fname': 'Please enter your first name.',
    'reg.err.lname': 'Please enter your last name.',
    'reg.err.dobFormat': 'Please select a valid date of birth (YYYY-MM-DD).',
    'reg.err.dobPast': 'Date of birth must be in the past.',
    'reg.err.city': 'Please select your city.',
    'reg.err.street': 'Please select your street.',
    'reg.err.password': 'Password must be at least 8 characters.',
    'reg.err.finish': 'Unable to complete registration. Please check your details.',
    'reg.msg.otpSent': 'Verification code sent to {email}. Enter the 6-digit OTP below.',
    'reg.msg.verified': 'Email verified! Complete your details to finish registration.',
    'reg.msg.resent': 'A new 6-digit OTP has been sent to {email}.',
    'reg.msg.complete': 'Registration complete! Redirecting to login...',
    'reg.msg.toastSuccess': 'Account registered successfully!',
    'reg.loading.register': 'Registering...',
    'reg.loading.verify': 'Verifying...',
    'reg.loading.resend': 'Resending...',
    'reg.loading.cancel': 'Cancelling...',
    'reg.loading.finish': 'Finishing...',
    'reg.resendCountdown': 'Resend ({sec}s)',
  },
  ar: {
    'doc.title': 'جو رينت - إنشاء حساب',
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
    'reg.heading': 'إنشاء حساب سائق',
    'reg.subtitle': 'أكمل خطوات التحقق الثلاث أدناه لتفعيل حسابك في جو رينت.',
    'reg.step1.caption': 'الخطوة 1',
    'reg.step1.shortTitle': 'بيانات الحساب',
    'reg.step2.caption': 'الخطوة 2',
    'reg.step2.shortTitle': 'رمز التحقق',
    'reg.step3.caption': 'الخطوة 3',
    'reg.step3.shortTitle': 'تفاصيل الملف',
    'reg.step1.heading': '1. اختر اسم المستخدم والبريد الإلكتروني',
    'reg.step1.desc': 'سنرسل رمز تحقق مكون من 6 ارقام الى بريدك الإلكتروني.',
    'reg.username.label': 'اسم المستخدم',
    'reg.username.placeholder': 'مثال: hussain_ahmed',
    'reg.email.label': 'البريد الإلكتروني',
    'reg.email.placeholder': 'name@example.com',
    'reg.step1.submit': 'تسجيل',
    'reg.step2.heading': '2. تأكيد البريد الإلكتروني',
    'reg.step2.desc': 'أدخل رمز التحقق المكون من 6 أرقام المرسل إلى بريدك الإلكتروني للمتابعة.',
    'reg.otp.sentTo': 'تم إرسال الرمز إلى',
    'reg.otp.emailPlaceholder': 'بريدك الإلكتروني',
    'reg.otp.label': 'رمز التحقق المكون من 6 أرقام (OTP)',
    'reg.otp.placeholder': '000000',
    'reg.otp.verify': 'تحقق',
    'reg.otp.resend': 'إعادة الإرسال',
    'reg.cancel': 'إلغاء',
    'reg.step3.heading': '3. إكمال التسجيل',
    'reg.step3.desc': 'أدخل بياناتك الشخصية ورقم الهاتف والمدينة وكلمة المرور.',
    'reg.fname.label': 'الاسم الأول',
    'reg.fname.placeholder': 'الاسم الأول',
    'reg.lname.label': 'اسم العائلة',
    'reg.lname.placeholder': 'اسم العائلة',
    'reg.dob.label': 'تاريخ الميلاد',
    'reg.location.heading': 'الموقع',
    'reg.location.country': 'المملكة العربية السعودية',
    'reg.city.label': 'المدينة',
    'reg.city.placeholder': 'اختر المدينة',
    'reg.street.label': 'الشارع',
    'reg.street.placeholder': 'اختر الشارع',
    'reg.street.placeholderFirst': 'اختر المدينة أولاً',
    'reg.street.none': 'لا توجد شوارع متاحة',
    'reg.password.label': 'كلمة المرور',
    'reg.password.placeholder': '8 أحرف على الأقل',
    'reg.password.security': 'الأمان',
    'reg.password.min': '8 أحرف على الأقل',
    'reg.password.weak': 'ضعيفة',
    'reg.password.fair': 'متوسطة',
    'reg.password.good': 'جيدة',
    'reg.password.strong': 'قوية',
    'reg.step3.submit': 'إنهاء',
    'reg.hasAccount': 'لديك حساب بالفعل؟',
    'reg.loginLink': 'سجل الدخول هنا',
    'reg.err.username': 'يجب أن يكون اسم المستخدم 3 أحرف على الأقل بدون مسافات.',
    'reg.err.email': 'يرجى إدخال بريد إلكتروني صحيح.',
    'reg.err.start': 'تعذر بدء التسجيل. يرجى المحاولة مرة أخرى.',
    'reg.err.otpFormat': 'يرجى إدخال رمز تحقق صحيح مكون من 6 أرقام.',
    'reg.err.otpInvalid': 'رمز التحقق غير صحيح أو منتهي الصلاحية. يرجى المحاولة مرة أخرى.',
    'reg.err.otpRequired': 'يلزم التحقق من الرمز قبل إكمال التسجيل.',
    'reg.err.resend': 'فشل إعادة إرسال رمز التحقق. يرجى المحاولة مرة أخرى.',
    'reg.err.cancel': 'تعذر إلغاء التسجيل.',
    'reg.err.fname': 'يرجى إدخال الاسم الأول.',
    'reg.err.lname': 'يرجى إدخال اسم العائلة.',
    'reg.err.dobFormat': 'يرجى اختيار تاريخ ميلاد صحيح.',
    'reg.err.dobPast': 'يجب أن يكون تاريخ الميلاد في الماضي.',
    'reg.err.city': 'يرجى اختيار المدينة.',
    'reg.err.street': 'يرجى اختيار الشارع.',
    'reg.err.password': 'يجب أن تكون كلمة المرور 8 أحرف على الأقل.',
    'reg.err.finish': 'تعذر إكمال التسجيل. يرجى التحقق من البيانات.',
    'reg.msg.otpSent': 'تم إرسال رمز التحقق إلى {email}. أدخل الرمز المكون من 6 أرقام أدناه.',
    'reg.msg.verified': 'تم تأكيد البريد الإلكتروني! أكمل بياناتك لإنهاء التسجيل.',
    'reg.msg.resent': 'تم إرسال رمز تحقق جديد إلى {email}.',
    'reg.msg.complete': 'تم التسجيل بنجاح! جاري التحويل إلى صفحة الدخول...',
    'reg.msg.toastSuccess': 'تم إنشاء الحساب بنجاح!',
    'reg.loading.register': 'جاري التسجيل...',
    'reg.loading.verify': 'جاري التحقق...',
    'reg.loading.resend': 'جاري الإرسال...',
    'reg.loading.cancel': 'جاري الإلغاء...',
    'reg.loading.finish': 'جاري الإنهاء...',
    'reg.resendCountdown': 'إعادة الإرسال ({sec}ث)',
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

document.addEventListener('DOMContentLoaded', () => {
  if (isStaticTemplatePreview()) {
    document.querySelectorAll('[th\\:if], option[th\\:each]').forEach((el) => el.remove());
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
  let step1Completed = false;
  let otpVerified = false;
  let isSubmitting = false;
  let resendTimerId = null;
  let resendRemaining = 0;

  const state = {
    username: '',
    email: '',
  };

  const alertContainer = document.getElementById('alert-container');

  // Stepper & Panels
  const stepIndicators = {
    1: document.getElementById('stepper-1'),
    2: document.getElementById('stepper-2'),
    3: document.getElementById('stepper-3'),
  };
  const stepPanels = {
    1: document.getElementById('step-1-panel'),
    2: document.getElementById('step-2-panel'),
    3: document.getElementById('step-3-panel'),
  };

  // Step 1 Elements
  const step1Form = document.getElementById('step-1-form');
  const usernameInput = document.getElementById('username');
  const emailInput = document.getElementById('email');
  const step1SubmitBtn = document.getElementById('step-1-submit-btn');

  // Step 2 Elements
  const step2Form = document.getElementById('step-2-form');
  const otpTargetEmail = document.getElementById('otp-target-email');
  const otpCodeInput = document.getElementById('otp-code');
  const verifyOtpBtn = document.getElementById('verify-otp-btn');
  const resendOtpBtn = document.getElementById('resend-otp-btn');
  const cancelStep2Btn = document.getElementById('cancel-step-2-btn');

  // Step 3 Elements
  const step3Form = document.getElementById('step-3-form');
  const fnameInput = document.getElementById('fname');
  const lnameInput = document.getElementById('lname');
  const dobInput = document.getElementById('dob');
  const phoneInput = document.getElementById('phone');
  const citySelect = document.getElementById('city');
  const streetSelect = document.getElementById('street');
  const passwordInput = document.getElementById('password');
  const togglePasswordBtn = document.getElementById('toggle-password');
  const strengthBars = document.querySelectorAll('.strength-bar');
  const strengthText = document.getElementById('strength-text');
  const step3SubmitBtn = document.getElementById('step-3-submit-btn');
  const cancelStep3Btn = document.getElementById('cancel-step-3-btn');

  if (dobInput) {
    dobInput.max = new Date().toISOString().split('T')[0];
  }

  // Extract Thymeleaf-rendered cities & streets from DOM options (city filters streets; street id sent as `location`)
  const allStreets = [];

  function initThymeleafCityStreet() {
    if (citySelect) {
      Array.from(citySelect.options).forEach((opt) => {
        if (opt.hasAttribute('th:each')) {
          opt.remove();
        }
      });
    }

    if (streetSelect) {
      Array.from(streetSelect.options).forEach((opt) => {
        if (opt.hasAttribute('th:each')) {
          opt.remove();
          return;
        }
        const streetId = opt.value;
        const cityId = opt.dataset.cityId;
        if (streetId && cityId !== undefined) {
          allStreets.push({
            id: streetId,
            name: opt.textContent.trim(),
            cityId: String(cityId),
          });
        }
      });

      populateStreetsForCity(citySelect ? citySelect.value : '');
    }
  }

  function populateStreetsForCity(selectedCityId) {
    if (!streetSelect) return;
    const prevValue = streetSelect.value;

    streetSelect.innerHTML = '';
    const defaultOpt = document.createElement('option');
    defaultOpt.value = '';

    if (!selectedCityId) {
      defaultOpt.textContent = t('reg.street.placeholderFirst');
      streetSelect.appendChild(defaultOpt);
      streetSelect.disabled = true;
      return;
    }

    const matchingStreets = allStreets.filter((s) => s.cityId === String(selectedCityId));

    if (matchingStreets.length === 0) {
      defaultOpt.textContent = t('reg.street.none');
      streetSelect.appendChild(defaultOpt);
      streetSelect.disabled = true;
      return;
    }

    defaultOpt.textContent = t('reg.street.placeholder');
    streetSelect.appendChild(defaultOpt);

    matchingStreets.forEach((street) => {
      const option = document.createElement('option');
      option.value = street.id;
      option.textContent = street.name;
      streetSelect.appendChild(option);
    });

    streetSelect.disabled = false;
    if (matchingStreets.some((s) => s.id === prevValue)) {
      streetSelect.value = prevValue;
    }
  }

  initThymeleafCityStreet();

  if (citySelect) {
    citySelect.addEventListener('change', () => {
      clearFieldError(citySelect);
      clearFieldError(streetSelect);
      populateStreetsForCity(citySelect.value);
    });
  }

  function renderStep(targetStep) {
    currentStep = targetStep;

    [1, 2, 3].forEach((step) => {
      const panel = stepPanels[step];
      const indicator = stepIndicators[step];

      if (panel) {
        panel.classList.toggle('active', step === targetStep);
      }

      if (indicator) {
        indicator.classList.remove('active', 'completed');
        if (step < targetStep) {
          indicator.classList.add('completed');
        } else if (step === targetStep) {
          indicator.classList.add('active');
        }
      }
    });
  }

  function goToStep(targetStep) {
    if (targetStep === 2 && !step1Completed) return;
    if (targetStep === 3 && !otpVerified) {
      showAlert(alertContainer, t('reg.err.otpRequired'), 'error');
      return;
    }
    renderStep(targetStep);
  }

  function updateResendButtonText() {
    if (!resendOtpBtn) return;
    if (resendRemaining > 0) {
      resendOtpBtn.textContent = t('reg.resendCountdown', { sec: resendRemaining });
    } else {
      resendOtpBtn.textContent = t('reg.otp.resend');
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

  function updatePasswordStrength() {
    if (!passwordInput || strengthBars.length === 0 || !strengthText) return;
    const val = passwordInput.value;
    let score = 0;
    if (val.length >= 8) score += 1;
    if (/[A-Z]/.test(val)) score += 1;
    if (/[0-9]/.test(val)) score += 1;
    if (/[^A-Za-z0-9]/.test(val)) score += 1;

    const colors = ['var(--border-color)', '#EF4444', '#F59E0B', '#3B82F6', '#10B981'];
    const labels = [
      t('reg.password.min'),
      t('reg.password.weak'),
      t('reg.password.fair'),
      t('reg.password.good'),
      t('reg.password.strong'),
    ];

    strengthBars.forEach((bar, idx) => {
      bar.style.backgroundColor = idx < score ? colors[score] : 'var(--border-color)';
    });

    strengthText.textContent = val.length === 0 ? labels[0] : labels[score];
    strengthText.style.color = val.length === 0 ? 'var(--muted-color)' : colors[score];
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
    updatePasswordStrength();
    syncPasswordToggleAria();
    populateStreetsForCity(citySelect ? citySelect.value : '');
  });

  async function handleCancelRegistration(triggerButton) {
    if (isSubmitting) return;
    clearAlert(alertContainer);

    isSubmitting = true;
    setButtonLoading(triggerButton, true, t('reg.loading.cancel'));

    try {
      await apiRequest('/api/account/register/cancel', {
        method: 'POST',
      });
      stopResendCooldown();
      window.location.reload();
    } catch (err) {
      showAlert(alertContainer, err.message || t('reg.err.cancel'), 'error');
      isSubmitting = false;
      setButtonLoading(triggerButton, false);
    }
  }

  [usernameInput, emailInput, otpCodeInput, fnameInput, lnameInput, dobInput, phoneInput, citySelect, streetSelect, passwordInput]
    .filter(Boolean)
    .forEach((el) => {
      const evt = el.tagName === 'SELECT' || el.type === 'date' ? 'change' : 'input';
      el.addEventListener(evt, () => clearFieldError(el));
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

  if (passwordInput) {
    passwordInput.addEventListener('input', updatePasswordStrength);
  }

  // STEP 1: Start Registration -> POST /api/account/register/start
  if (step1Form) {
    step1Form.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (isSubmitting || currentStep !== 1) return;
      clearAlert(alertContainer);

      const username = usernameInput ? usernameInput.value.trim() : '';
      const email = emailInput ? emailInput.value.trim() : '';
      let valid = true;

      if (!username || username.length < 3 || /\s/.test(username)) {
        showFieldError(usernameInput, t('reg.err.username'));
        valid = false;
      }

      if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        showFieldError(emailInput, t('reg.err.email'));
        valid = false;
      }

      if (!valid) return;

      isSubmitting = true;
      setButtonLoading(step1SubmitBtn, true, t('reg.loading.register'));

      try {
        const { data } = await apiRequest('/api/account/register/start', {
          method: 'POST',
          body: { username, email },
        });

        state.username = username;
        state.email = email;
        step1Completed = true;
        otpVerified = false;

        if (otpTargetEmail) {
          otpTargetEmail.textContent = email;
        }
        if (otpCodeInput) {
          otpCodeInput.value = '';
          clearFieldError(otpCodeInput);
        }

        goToStep(2);
        startResendCooldown(30);
        showAlert(alertContainer, (data && data.message) || t('reg.msg.otpSent', { email }), 'success');
      } catch (err) {
        showAlert(alertContainer, err.message || t('reg.err.start'), 'error');
      } finally {
        isSubmitting = false;
        setButtonLoading(step1SubmitBtn, false);
      }
    });
  }

  // STEP 2: 6-Digit Email OTP -> Verify, Resend, Cancel
  if (step2Form) {
    step2Form.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (isSubmitting || currentStep !== 2) return;
      clearAlert(alertContainer);

      const code = otpCodeInput ? otpCodeInput.value.trim() : '';
      if (!/^\d{6}$/.test(code)) {
        showFieldError(otpCodeInput, t('reg.err.otpFormat'));
        return;
      }

      isSubmitting = true;
      setButtonLoading(verifyOtpBtn, true, t('reg.loading.verify'));

      try {
        const { data } = await apiRequest('/api/otp/verify', {
          method: 'POST',
          body: { code },
        });

        otpVerified = true;
        stopResendCooldown();

        goToStep(3);
        showAlert(alertContainer, (data && data.message) || t('reg.msg.verified'), 'success');
      } catch (err) {
        otpVerified = false;
        showFieldError(otpCodeInput, err.message || t('reg.err.otpInvalid'));
        showAlert(alertContainer, err.message || t('reg.err.otpInvalid'), 'error');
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
      resendOtpBtn.textContent = t('reg.loading.resend');

      try {
        const { data } = await apiRequest('/api/otp/regenerate', {
          method: 'POST',
        });

        showAlert(
          alertContainer,
          (data && data.message) || t('reg.msg.resent', { email: state.email || '' }),
          'info'
        );
        startResendCooldown(30);
      } catch (err) {
        resendOtpBtn.disabled = false;
        updateResendButtonText();
        showAlert(alertContainer, err.message || t('reg.err.resend'), 'error');
      } finally {
        isSubmitting = false;
      }
    });
  }

  if (cancelStep2Btn) {
    cancelStep2Btn.addEventListener('click', () => handleCancelRegistration(cancelStep2Btn));
  }

  // STEP 3: Finish Registration -> POST /api/account/register/finish, Cancel
  if (step3Form) {
    step3Form.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (isSubmitting || currentStep !== 3) return;
      clearAlert(alertContainer);

      if (!otpVerified) {
        showAlert(alertContainer, t('reg.err.otpRequired'), 'error');
        goToStep(2);
        return;
      }

      const fname = fnameInput ? fnameInput.value.trim() : '';
      const lname = lnameInput ? lnameInput.value.trim() : '';
      const dob = dobInput ? dobInput.value.trim() : '';
      const phone = phoneInput ? phoneInput.value.trim() : '';
      const cityId = citySelect ? citySelect.value.trim() : '';
      let streetId = streetSelect ? streetSelect.value.trim() : '';
      if (!streetId && cityId) {
        // the street is not asked from the user: use one of the chosen city's streets
        const fallback = allStreets.find((st) => st.cityId === String(cityId));
        if (fallback) streetId = String(fallback.id);
      }
      const password = passwordInput ? passwordInput.value : '';

      let valid = true;

      if (!fname || fname.length < 2) {
        showFieldError(fnameInput, t('reg.err.fname'));
        valid = false;
      }

      if (!lname || lname.length < 2) {
        showFieldError(lnameInput, t('reg.err.lname'));
        valid = false;
      }

      if (!dob || !/^\d{4}-\d{2}-\d{2}$/.test(dob)) {
        showFieldError(dobInput, t('reg.err.dobFormat'));
        valid = false;
      } else {
        const parsedDob = new Date(`${dob}T00:00:00`);
        const today = new Date();
        if (Number.isNaN(parsedDob.getTime()) || parsedDob >= today) {
          showFieldError(dobInput, t('reg.err.dobPast'));
          valid = false;
        }
      }

      {
        const digits = phone.replace(/[\s\-().]/g, '').replace(/^(\+966|00966|966)/, '').replace(/^0/, '');
        if (!/^5\d{8}$/.test(digits) && !/^1[1-467]\d{7}$/.test(digits)) {
          showFieldError(phoneInput, 'Enter a valid Saudi phone number, for example 0551234567.');
          valid = false;
        }
      }

      // The city is asked here; every vehicle the user lists shows this city.
      const parsedStreetId = Number(streetId);
      if (!cityId) {
        showFieldError(citySelect, t('reg.err.city'));
        valid = false;
      } else if (!Number.isInteger(parsedStreetId) || parsedStreetId <= 0) {
        showFieldError(citySelect, t('reg.err.street'));
        valid = false;
      }

      if (!password || password.length < 8) {
        showFieldError(passwordInput, t('reg.err.password'));
        valid = false;
      }

      if (!valid) return;

      isSubmitting = true;
      setButtonLoading(step3SubmitBtn, true, t('reg.loading.finish'));

      // Only street ID (Long) is sent back as `location`; `city` acts as the UI filter.
      const payload = {
        fname,
        lname,
        password,
        dob,
        phone,
      };
      payload.location = parsedStreetId;

      try {
        const { data } = await apiRequest('/api/account/register/finish', {
          method: 'POST',
          body: payload,
        });

        showAlert(alertContainer, (data && data.message) || t('reg.msg.complete'), 'success');
        showToast(t('reg.msg.toastSuccess'), 'success');

        setTimeout(() => {
          window.location.href = '/login';
        }, 700);
      } catch (err) {
        showAlert(alertContainer, err.message || t('reg.err.finish'), 'error');
      } finally {
        isSubmitting = false;
        setButtonLoading(step3SubmitBtn, false);
      }
    });
  }

  if (cancelStep3Btn) {
    cancelStep3Btn.addEventListener('click', () => handleCancelRegistration(cancelStep3Btn));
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
