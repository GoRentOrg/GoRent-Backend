/*
 * Client-side language switch.
 *
 * Mark text with   data-i18n="key"
 * Mark attributes  data-i18n-title="key", data-i18n-aria-label="key",
 *                  data-i18n-placeholder="key"
 * Any button with  data-lang-toggle  switches the language and shows
 * the current language code (EN / AR).
 *
 * The choice is saved in localStorage, so every page opens in the
 * language the person picked.
 */
(function () {
    'use strict';

    var STORAGE_KEY = 'lang';
    var DEFAULT_LANG = 'en';
    var RTL_LANGS = ['ar'];
    var ATTRIBUTES = ['title', 'aria-label', 'placeholder'];

    // Add your own keys here. A missing key leaves the HTML text as it is.
    var TRANSLATIONS = {
        en: {
            'nav.dashboard': 'Dashboard',
            'nav.browse': 'Browse',
            'nav.search': 'Search',
            'nav.rentRequests': 'Rent Requests',
            'nav.returnRequests': 'Return Requests',
            'nav.settings': 'Settings',
            'nav.menu': 'Menu',
            'nav.openMenu': 'Open menu',
            'nav.switchTheme': 'Switch theme',
            'nav.useLightTheme': 'Use light theme',
            'nav.switchLanguage': 'Switch language',
            'nav.logout': 'Log out',
            'footer.about': 'GoRent connects vehicle owners and renters in Saudi Arabia. Discover vehicles, arrange rentals and manage return requests.',
            'footer.aboutUs': 'About us',
            'footer.team': 'Team',
            'footer.college': 'College',
            'footer.help': 'Help & Support',
            'footer.videoGuide': 'Video Guide',
            'footer.contact': 'Contact',
            'footer.myAccount': 'My Account',
            'footer.legal': 'Legal & Privacy',
            'footer.terms': 'Terms of Service',
            'footer.privacy': 'Privacy Policy',
            'footer.cookiesPrefs': 'Cookies & Preferences',
            'footer.cookieSettings': 'Cookie Settings',
            'footer.rights': '© GoRent. All rights reserved.',
            'footer.country': 'Kingdom of Saudi Arabia',
            'footer.termsShort': 'Terms',
            'footer.privacyShort': 'Privacy'
        },
        ar: {
            'nav.dashboard': 'لوحة التحكم',
            'nav.browse': 'تصفح',
            'nav.search': 'بحث',
            'nav.rentRequests': 'طلبات الإيجار',
            'nav.returnRequests': 'طلبات الإرجاع',
            'nav.settings': 'الإعدادات',
            'nav.menu': 'القائمة',
            'nav.openMenu': 'فتح القائمة',
            'nav.switchTheme': 'تبديل المظهر',
            'nav.useLightTheme': 'استخدام المظهر الفاتح',
            'nav.switchLanguage': 'تغيير اللغة',
            'nav.logout': 'تسجيل الخروج',
            'footer.about': 'جو رينت تربط بين ملّاك المركبات والمستأجرين في المملكة العربية السعودية. اكتشف المركبات، ورتّب عمليات الإيجار، وأدر طلبات الإرجاع.',
            'footer.aboutUs': 'من نحن',
            'footer.team': 'الفريق',
            'footer.college': 'الكلية',
            'footer.help': 'المساعدة والدعم',
            'footer.videoGuide': 'دليل الفيديو',
            'footer.contact': 'تواصل معنا',
            'footer.myAccount': 'حسابي',
            'footer.legal': 'القانونية والخصوصية',
            'footer.terms': 'شروط الخدمة',
            'footer.privacy': 'سياسة الخصوصية',
            'footer.cookiesPrefs': 'ملفات تعريف الارتباط والتفضيلات',
            'footer.cookieSettings': 'إعدادات ملفات تعريف الارتباط',
            'footer.rights': '© جو رينت. جميع الحقوق محفوظة.',
            'footer.country': 'المملكة العربية السعودية',
            'footer.termsShort': 'الشروط',
            'footer.privacyShort': 'الخصوصية'
        }
    };

    function has(object, key) {
        return Object.prototype.hasOwnProperty.call(object, key);
    }

    function savedLanguage() {
        try {
            var saved = localStorage.getItem(STORAGE_KEY);
            return saved && has(TRANSLATIONS, saved) ? saved : DEFAULT_LANG;
        } catch (e) {
            return DEFAULT_LANG; // storage blocked
        }
    }

    function translate(lang, key) {
        return has(TRANSLATIONS[lang], key) ? TRANSLATIONS[lang][key] : null;
    }

    function applyToDocument(lang) {
        document.documentElement.lang = lang;
        document.documentElement.dir = RTL_LANGS.indexOf(lang) !== -1 ? 'rtl' : 'ltr';
    }

    function applyToPage(lang) {
        document.querySelectorAll('[data-i18n]').forEach(function (element) {
            var text = translate(lang, element.dataset.i18n);
            if (text !== null) {
                element.textContent = text;
            }
        });

        ATTRIBUTES.forEach(function (attribute) {
            var marker = 'data-i18n-' + attribute;
            document.querySelectorAll('[' + marker + ']').forEach(function (element) {
                var text = translate(lang, element.getAttribute(marker));
                if (text !== null) {
                    element.setAttribute(attribute, text);
                }
            });
        });

        document.querySelectorAll('[data-lang-toggle]').forEach(function (button) {
            button.textContent = lang.toUpperCase();
        });
    }

    var current = savedLanguage();
    applyToDocument(current); // runs right away, so the direction is correct before the page paints

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () { applyToPage(current); });
    } else {
        applyToPage(current);
    }

    document.addEventListener('click', function (event) {
        var button = event.target.closest('[data-lang-toggle]');
        if (!button) {
            return;
        }
        current = current === 'ar' ? 'en' : 'ar';
        try {
            localStorage.setItem(STORAGE_KEY, current);
        } catch (e) { /* storage blocked: the switch still works for this page */ }
        applyToDocument(current);
        applyToPage(current);
    });
})();
