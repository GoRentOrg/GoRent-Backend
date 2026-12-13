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
            button.textContent = lang === 'ar' ? 'English' : 'عربي'; // shows the language you will switch TO
        });
    }

    // ---- Whole-page phrase translation (exact text match, works for text added by scripts too) ----
    var PHRASES_AR = {
        'Dashboard': 'لوحة التحكم', 'Skip to content': 'انتقل إلى المحتوى', 'My Dashboard': 'لوحتي', 'My profile': 'ملفي الشخصي',
        'Add a vehicle': 'إضافة مركبة', 'My Vehicles': 'مركباتي', 'All statuses': 'كل الحالات', 'Vehicles registered on your account.': 'المركبات المسجلة في حسابك.',
        'Loading your vehicles…': 'جارٍ تحميل مركباتك…', 'Loading…': 'جارٍ التحميل…', 'Rented Vehicles': 'المركبات المؤجرة', 'Rentable Vehicles': 'المركبات المتاحة للإيجار',
        'Unavailable Vehicles': 'المركبات غير المتاحة', 'Vehicle': 'المركبة', 'Browse': 'تصفح', 'Listed by': 'معروضة من', 'Rental': 'الإيجار',
        'Create an account to rent this vehicle.': 'أنشئ حسابًا لاستئجار هذه المركبة.', 'Explore Vehicles': 'استكشف المركبات', 'How It Works': 'كيف يعمل', 'List Your Car': 'اعرض سيارتك', 'Terms': 'الشروط', 'Privacy': 'الخصوصية', 'Log In': 'تسجيل الدخول', 'Register': 'تسجيل', 'This vehicle is available to rent.': 'هذه المركبة متاحة للإيجار.',
        'Send rental request': 'إرسال طلب إيجار', 'Your rental request has been sent and has not been accepted yet.': 'تم إرسال طلب الإيجار ولم تتم الموافقة عليه بعد.',
        'View rental request': 'عرض طلب الإيجار', 'Your last request was declined.': 'تم رفض طلبك الأخير.', 'You own this vehicle. It is listed as available.': 'أنت تملك هذه المركبة وهي معروضة للإيجار.',
        'Make unavailable': 'جعلها غير متاحة', 'Edit vehicle': 'تعديل المركبة', 'Manage photos': 'إدارة الصور', 'Edit photos': 'تعديل الصور', 'Delete vehicle': 'حذف المركبة',
        'You own this vehicle. It is not listed for rent.': 'أنت تملك هذه المركبة وهي غير معروضة للإيجار.', 'Make available for rent': 'عرضها للإيجار',
        'This vehicle is currently rented.': 'هذه المركبة مؤجرة حاليًا.', 'Rental terms': 'شروط الإيجار', 'You are renting this vehicle.': 'أنت تستأجر هذه المركبة.',
        'Return vehicle': 'إرجاع المركبة', 'This vehicle is not available to rent right now.': 'هذه المركبة غير متاحة للإيجار حاليًا.', 'Why is it unavailable?': 'لماذا هي غير متاحة؟',
        'View attributes': 'عرض المواصفات', 'Vehicle information': 'معلومات المركبة', 'Description': 'الوصف', 'Category': 'الفئة', 'Make': 'الشركة المصنعة', 'Model': 'الطراز',
        'Owned since': 'مملوكة منذ', 'Daily price': 'السعر اليومي', 'Location': 'الموقع', 'Get directions in Google Maps': 'الاتجاهات في خرائط جوجل', 'Vehicle attributes': 'مواصفات المركبة',
        'No attributes have been listed for this vehicle.': 'لم تتم إضافة مواصفات لهذه المركبة.', 'Close': 'إغلاق', 'Why this vehicle is unavailable': 'سبب عدم توفر المركبة',
        'Reason': 'السبب', 'Started': 'بدأت', 'Will return': 'ستعود', 'Add photos': 'إضافة صور', 'Done': 'تم', 'Delete this vehicle?': 'حذف هذه المركبة؟',
        'Cancel': 'إلغاء', 'Delete permanently': 'حذف نهائي', 'Make this vehicle unavailable': 'جعل هذه المركبة غير متاحة', 'How long?': 'لكم من الوقت؟', 'Temporarily': 'مؤقتًا',
        'Permanently': 'بشكل دائم', 'Reason (optional)': 'السبب (اختياري)', 'End date (optional)': 'تاريخ الانتهاء (اختياري)', 'Select a category': 'اختر فئة',
        'Owned since (year)': 'مملوكة منذ (سنة)', 'Attributes': 'المواصفات', '(up to 10)': '(حتى 10)', 'Name': 'الاسم', 'Text value': 'قيمة نصية', 'Number value': 'قيمة رقمية',
        'Unit': 'الوحدة', 'Remove': 'إزالة', 'No attributes yet.': 'لا توجد مواصفات بعد.', 'Add attribute': 'إضافة مواصفة', 'Save changes': 'حفظ التغييرات',
        'Browse Vehicles': 'تصفح المركبات', 'BROWSE': 'تصفح', 'Browse vehicles': 'تصفح المركبات', 'Available vehicles': 'المركبات المتاحة', 'Try again': 'حاول مرة أخرى',
        'Loading vehicles…': 'جارٍ تحميل المركبات…', '/ day': '/ يوم', 'Previous': 'السابق', 'Next': 'التالي', 'Page': 'صفحة', 'of': 'من',
        'Search Vehicles': 'البحث عن مركبات', 'SEARCH': 'بحث', 'Search vehicles': 'البحث عن مركبات', 'Owner': 'المالك', 'Any category': 'أي فئة', 'Brand': 'العلامة التجارية',
        'Minimum daily price': 'أدنى سعر يومي', 'Maximum daily price': 'أعلى سعر يومي', 'Clear': 'مسح', 'Search': 'بحث', 'Search results': 'نتائج البحث', 'Clear filters': 'مسح الفلاتر',
        'Rent requests': 'طلبات الإيجار', 'RENTALS': 'الإيجارات', 'RENT REQUEST': 'طلب إيجار', 'Requests you sent, and requests people sent for your vehicles.': 'الطلبات التي أرسلتها والطلبات الواردة على مركباتك.',
        'My requests': 'طلباتي', 'Requests for my vehicles': 'الطلبات على مركباتي', 'Rentals and returns': 'الإيجارات والإرجاع', 'Your active rentals and the vehicles you have rented out.': 'إيجاراتك الحالية والمركبات التي أجّرتها.',
        'Vehicles I rent': 'المركبات التي أستأجرها', 'My vehicles rented out': 'مركباتي المؤجرة', 'Rent request': 'طلب إيجار', 'Renter': 'المستأجر', 'From': 'من', 'To': 'إلى',
        'Rental cost': 'تكلفة الإيجار', 'Time left': 'الوقت المتبقي', 'Return': 'إرجاع', 'Owner fee': 'رسوم المالك', 'Total due': 'الإجمالي المستحق', 'City': 'المدينة', 'Message': 'الرسالة',
        'Accept': 'قبول', 'Decline': 'رفض', 'Cancel request': 'إلغاء الطلب', 'Return or extend': 'إرجاع أو تمديد', 'Extension request': 'طلب تمديد', 'Accept extension': 'قبول التمديد',
        'Confirm the return': 'تأكيد الإرجاع', 'Fee in SAR': 'الرسوم بالريال', '(0 = forgive)': '(0 = إعفاء)', 'Confirm returned': 'تأكيد الاستلام',
        'Pickup point': 'نقطة الاستلام', 'Open in Google Maps': 'فتح في خرائط جوجل', 'No pickup point was chosen.': 'لم يتم اختيار نقطة استلام.', 'RETURN OR EXTEND': 'إرجاع أو تمديد',
        'Extend': 'تمديد', 'Cancel the extension request': 'إلغاء طلب التمديد', 'New end date': 'تاريخ الانتهاء الجديد', 'Ask to extend': 'طلب التمديد', 'Return point': 'نقطة الإرجاع',
        'Use my location': 'استخدم موقعي', 'Back': 'رجوع', 'Return early': 'إرجاع مبكر', 'Return late': 'إرجاع متأخر',
        'Settings': 'الإعدادات', 'ACCOUNT': 'الحساب', 'Loading your account…': 'جارٍ تحميل حسابك…', 'Profile': 'الملف الشخصي', 'Privacy': 'الخصوصية', 'Account and Security': 'الحساب والأمان',
        'First name': 'الاسم الأول', 'Last name': 'اسم العائلة', 'Nickname': 'اللقب', 'Delete': 'حذف', 'Phone number': 'رقم الهاتف', 'Needed so renters and owners can talk about a vehicle.': 'مطلوب ليتواصل المستأجرون والملّاك بشأن المركبة.',
        'Date of birth': 'تاريخ الميلاد', 'Street': 'الشارع', 'Saved.': 'تم الحفظ.', 'Save': 'حفظ', 'Choose what other members can see on your public profile.': 'اختر ما يمكن للأعضاء الآخرين رؤيته في ملفك العام.',
        'Show my real name publicly': 'إظهار اسمي الحقيقي للعامة', 'Show my location publicly': 'إظهار موقعي للعامة', 'Show my email publicly': 'إظهار بريدي الإلكتروني للعامة',
        'Show my phone number publicly': 'إظهار رقم هاتفي للعامة', 'Show my date of birth publicly': 'إظهار تاريخ ميلادي للعامة',
        'Two-factor authentication': 'المصادقة الثنائية', 'Ask for an emailed code every time you log in.': 'طلب رمز عبر البريد الإلكتروني عند كل تسجيل دخول.', 'Enable': 'تفعيل', 'Disable': 'تعطيل',
        'Change password': 'تغيير كلمة المرور', 'Current password': 'كلمة المرور الحالية', 'New password': 'كلمة المرور الجديدة', 'Password changed.': 'تم تغيير كلمة المرور.',
        'Change email': 'تغيير البريد الإلكتروني', 'New email': 'البريد الإلكتروني الجديد', 'Your password': 'كلمة مرورك', 'Send verification code': 'إرسال رمز التحقق', 'Email changed.': 'تم تغيير البريد الإلكتروني.',
        'Verify': 'تحقق', 'Your data': 'بياناتك', 'Get my data': 'تنزيل بياناتي', 'Delete account': 'حذف الحساب', 'Member': 'عضو',
        'Contact details are shown only when the member allows it.': 'تظهر بيانات التواصل فقط عندما يسمح بها العضو.', 'Edit in Settings': 'تعديل من الإعدادات', 'Hidden by this member': 'مخفي من قبل هذا العضو',
        'Not provided': 'غير مُدخل', '(only you can see it)': '(أنت فقط ترى هذا)', 'Email': 'البريد الإلكتروني', 'Member since': 'عضو منذ', 'Call': 'اتصال', 'WhatsApp': 'واتساب',
        'Vehicles for rent': 'مركبات للإيجار', 'My vehicles for rent': 'مركباتي للإيجار', 'No vehicles are available right now.': 'لا توجد مركبات متاحة حاليًا.', 'View': 'عرض', 'Details': 'التفاصيل',
        'LIST A VEHICLE': 'إضافة مركبة', 'Price per day (SAR)': 'السعر اليومي (ريال)', 'Photos': 'الصور', 'Publish vehicle': 'نشر المركبة',
        'Rent a vehicle': 'استئجار مركبة', 'RENT': 'إيجار', 'Start date': 'تاريخ البدء', 'End date': 'تاريخ الانتهاء', 'Message to the owner': 'رسالة إلى المالك', '(optional)': '(اختياري)',
        'Send rent request': 'إرسال طلب الإيجار', 'Vehicle map': 'خريطة المركبات', 'MAP': 'الخريطة', 'Map': 'الخريطة', 'Find a vehicle near you': 'ابحث عن مركبة قريبة منك', 'All categories': 'كل الفئات', 'Near me': 'بالقرب مني',
        'Region': 'المنطقة', 'All regions': 'كل المناطق',
        'Sort by': 'ترتيب حسب', 'Newest first': 'الأحدث أولاً', 'Price: low to high': 'السعر: من الأقل للأعلى', 'Price: high to low': 'السعر: من الأعلى للأقل', 'Name (A to Z)': 'الاسم (أ إلى ي)',
        'All cities': 'كل المدن', 'Min price': 'أدنى سعر', 'Max price': 'أعلى سعر', 'No vehicles found': 'لم يتم العثور على مركبات', 'No vehicles match your search': 'لا توجد مركبات مطابقة لبحثك',
        'Try a different word, a wider price range, or clear the filters.': 'جرّب كلمة مختلفة أو نطاق سعر أوسع أو امسح الفلاتر.', 'Search by brand, model, category or owner (e.g. camry)': 'ابحث بالماركة أو الطراز أو الفئة أو المالك (مثال: كامري)',
        'Category': 'الفئة', 'City': 'المدينة', 'Clear filters': 'مسح الفلاتر',
        'Notifications': 'الإشعارات', 'Mark all read': 'تحديد الكل كمقروء', 'No notifications yet.': 'لا توجد إشعارات بعد.',
        'PENDING': 'قيد الانتظار', 'ACCEPTED': 'مقبول', 'DECLINED': 'مرفوض', 'RENTABLE': 'متاحة', 'RENTED': 'مؤجرة', 'NOT_RENTABLE': 'غير متاحة', 'COMPLETED': 'مكتمل', 'ACTIVE': 'نشط',
        'CAR': 'سيارة', 'Car': 'سيارة', 'Motorbike': 'دراجة نارية', 'Truck': 'شاحنة', 'Van': 'فان', 'Bus': 'حافلة', 'MOTORBIKE': 'دراجة نارية', 'TRUCK': 'شاحنة', 'VAN': 'فان', 'BUS': 'حافلة', 'No vehicles in this category.': 'لا توجد مركبات في هذه الفئة.',
        'Rented out by me': 'مؤجرة من قبلي', 'Vehicles I am renting': 'مركبات أستأجرها', 'Manage rental': 'إدارة الإيجار', 'Review return': 'مراجعة الإرجاع', 'Review extension': 'مراجعة التمديد'
    };
    Object.assign(PHRASES_AR, {
        'Hello,': 'مرحباً،', 'Username:': 'اسم المستخدم:', 'No photo': 'لا توجد صورة', 'Rented by': 'مؤجرة من', 'View': 'عرض',
        'UNAVAILABLE': 'غير متاحة', 'RENTING': 'مستأجرة', 'RETURN PENDING': 'بانتظار الإرجاع', 'Ends today': 'ينتهي اليوم',
        'Return requested - confirm it and set any fee': 'تم طلب الإرجاع - أكّده وحدد أي رسوم',
        'Overdue: you decide any late fee when it is returned (or forgive it)': 'متأخرة: تقرر رسوم التأخير عند الإرجاع (أو تعفيه منها)',
        'Details': 'التفاصيل', 'Loading…': 'جارٍ التحميل…', 'Loading your vehicles…': 'جارٍ تحميل مركباتك…',
        'Rented Vehicles': 'المركبات المؤجرة', 'Rentable Vehicles': 'المركبات المتاحة للإيجار', 'Unavailable Vehicles': 'المركبات غير المتاحة',
        'Reason for declining': 'سبب الرفض', 'Reason if you decline': 'السبب في حال الرفض', '(optional, the renter will see it)': '(اختياري، سيراه المستأجر)',
        'Change pickup point': 'تغيير نقطة الاستلام', 'Save pickup point': 'حفظ نقطة الاستلام', 'Cancel': 'إلغاء',
        'Click the map or drag the pin. Selected:': 'انقر على الخريطة أو اسحب الدبوس. المحدد:',
        'Please add your phone number so renters and owners can reach you about vehicles.': 'يرجى إضافة رقم هاتفك ليتمكن المستأجرون والملاك من التواصل معك بشأن المركبات.',
        'Add it in Settings': 'أضفه من الإعدادات', 'Owner': 'المالك', 'Renter': 'المستأجر', 'Vehicle': 'المركبة', 'From': 'من', 'To': 'إلى',
        'Daily price': 'السعر اليومي', 'Message': 'الرسالة', 'Rental terms': 'شروط الإيجار', 'Rent requests': 'طلبات الإيجار'
    });
    Object.assign(PHRASES_AR, {'Make this vehicle available for rent right away': 'اجعل هذه المركبة متاحة للإيجار فوراً', '(leave unticked to keep it hidden until you turn it on from the vehicle page)': '(اتركه غير محدد لإبقائها مخفية حتى تفعّلها من صفحة المركبة)'});
    Object.assign(PHRASES_AR, {
        "PEER-TO-PEER VEHICLE RENTAL": "تأجير المركبات بين الأفراد",
        "Rent a Car from": "استأجر سيارة من",
        "Local Vehicle Owners": "ملّاك مركبات محليين",
        "Across Saudi Arabia": "في جميع أنحاء المملكة العربية السعودية",
        "GoRent helps people find motor vehicles offered by other users. Browse listings, send a rental request, agree on the conditions with the owner, and manage the rental and return through your account.": "يساعدك GoRent في العثور على مركبات يعرضها مستخدمون آخرون. تصفّح القوائم، أرسل طلب إيجار، اتفق مع المالك على الشروط، وأدر الإيجار والإرجاع من حسابك.",
        "Register Now": "سجّل الآن",
        "Explore Example Vehicles": "استكشف مركبات تجريبية",
        "Vehicle Listings": "قوائم المركبات",
        "Owners add vehicles for other users to discover": "يضيف الملّاك مركباتهم ليكتشفها المستخدمون",
        "Owner Approval": "موافقة المالك",
        "Requests are reviewed by the vehicle owner": "يراجع مالك المركبة الطلبات",
        "Agreed Terms": "شروط متفق عليها",
        "Price, duration and conditions accepted by both sides": "السعر والمدة والشروط يوافق عليها الطرفان",
        "Rental & Return": "الإيجار والإرجاع",
        "Manage active rentals and return requests": "أدر الإيجارات الجارية وطلبات الإرجاع",
        "Vehicle browsing preview": "معاينة تصفّح المركبات",
        "Explore Vehicles Available for Rent": "استكشف المركبات المتاحة للإيجار",
        "These cards demonstrate the vehicle listing layout. Actual images, prices and availability will be supplied by vehicle owners.": "توضح هذه البطاقات شكل قائمة المركبات. الصور والأسعار والتوفر الفعلية يحددها ملّاك المركبات.",
        "Open Vehicle Browser": "افتح تصفّح المركبات",
        "Riyadh — Al Olaya": "الرياض — العليا",
        "Example vehicle preview": "معاينة مركبة تجريبية",
        "Luxury SUV": "سيارة دفع رباعي فاخرة",
        "7 seats": "7 مقاعد",
        "Sample image": "صورة توضيحية",
        "Rental rate:": "سعر الإيجار:",
        "[Owner's rate]": "[سعر المالك]",
        "Browse Listings": "تصفّح القوائم",
        "Jeddah": "جدة",
        "SUV & 4x4": "دفع رباعي",
        "Riyadh": "الرياض",
        "Electric": "كهربائية",
        "5 seats": "5 مقاعد",
        "Simple rental process": "عملية إيجار بسيطة",
        "How GoRent Works": "كيف يعمل GoRent",
        "Whether you want to rent a vehicle or offer your own, each agreement goes through clear steps inside the platform.": "سواء أردت استئجار مركبة أو عرض مركبتك، يمر كل اتفاق بخطوات واضحة داخل المنصة.",
        "For Renters": "للمستأجرين",
        "For Vehicle Owners": "لملّاك المركبات",
        "Browse vehicles": "تصفّح المركبات",
        "Explore available motor vehicles by category and location. Open a listing to review its details.": "استكشف المركبات المتاحة حسب الفئة والموقع. افتح أي إعلان لمراجعة تفاصيله.",
        "Browse listings": "تصفّح القوائم",
        "Send a rental request": "أرسل طلب إيجار",
        "Send your request to the vehicle owner. The owner can approve or decline it.": "أرسل طلبك إلى مالك المركبة، ويمكنه قبوله أو رفضه.",
        "Owner approval": "موافقة المالك",
        "Agree and confirm": "اتفق وأكّد",
        "Discuss the rental period, cost and conditions. The rental starts after both sides accept.": "ناقش مدة الإيجار والتكلفة والشروط. يبدأ الإيجار بعد موافقة الطرفين.",
        "Mutual acceptance": "قبول الطرفين",
        "List your vehicle": "اعرض مركبتك",
        "Provide vehicle information and photos, then set its availability for rental requests.": "أدخل معلومات المركبة وصورها، ثم حدد توفرها لطلبات الإيجار.",
        "Vehicle management": "إدارة المركبات",
        "Review requests": "راجع الطلبات",
        "See incoming requests and decide whether to accept or decline them.": "اطلع على الطلبات الواردة وقرر قبولها أو رفضها.",
        "Request management": "إدارة الطلبات",
        "Confirm rental terms": "أكّد شروط الإيجار",
        "Set the cost, duration and conditions for the renter to review and accept.": "حدد التكلفة والمدة والشروط ليراجعها المستأجر ويوافق عليها.",
        "Agreement record": "سجل الاتفاق",
        "LIST YOUR OWN VEHICLE": "اعرض مركبتك الخاصة",
        "Have a car you would like to rent out?": "هل لديك سيارة تود تأجيرها؟",
        "GoRent lets vehicle owners list motor vehicles, manage availability and review rental requests. The owner and renter agree on price and conditions before a rental begins.": "يتيح GoRent لملّاك المركبات عرض مركباتهم وإدارة توفرها ومراجعة طلبات الإيجار. يتفق المالك والمستأجر على السعر والشروط قبل بدء الإيجار.",
        "Update vehicle information and availability.": "حدّث معلومات المركبة وتوفرها.",
        "Rental agreement": "اتفاق الإيجار",
        "Both parties accept the rental terms.": "يوافق الطرفان على شروط الإيجار.",
        "Example Rental Calculation": "مثال على حساب الإيجار",
        "Illustrative only": "للتوضيح فقط",
        "Example daily price": "سعر يومي تجريبي",
        "250 SAR": "250 ريال",
        "Rental duration": "مدة الإيجار",
        "7 days": "7 أيام",
        "Example range": "النطاق التجريبي",
        "1 to 30 days": "من 1 إلى 30 يوماً",
        "Example Rental Cost": "تكلفة الإيجار التجريبية",
        "Daily amount × duration. Not a quote or a guaranteed payout.": "المبلغ اليومي × المدة. ليس عرض سعر ولا دفعة مضمونة.",
        "1,750 SAR": "1,750 ريال",
        "Register to List a Vehicle": "سجّل لعرض مركبة",
        "GoRent Walkthrough": "جولة تعريفية بـ GoRent",
        "[Introduction video — to be provided by the team]": "[فيديو تعريفي — سيوفره الفريق]",
        "Video guide": "دليل الفيديو",
        "See How Renting Works": "تعرّف على طريقة الإيجار",
        "An introductory video will explain browsing, rental requests, owner approval and the return process. The media file will be added when the project video is available.": "سيشرح فيديو تعريفي التصفّح وطلبات الإيجار وموافقة المالك وعملية الإرجاع. ستتم إضافة الملف عند توفر فيديو المشروع.",
        "Read the Steps Instead": "اقرأ الخطوات بدلاً من ذلك",
        "What you can do": "ماذا يمكنك أن تفعل",
        "One Platform for Owners and Renters": "منصة واحدة للملّاك والمستأجرين",
        "A GoRent account can be used to rent another person's vehicle and to offer a vehicle you own.": "يمكنك استخدام حساب GoRent لاستئجار مركبة شخص آخر ولعرض مركبة تملكها.",
        "Browse & Discover": "تصفّح واكتشف",
        "Find motor vehicles by location or type and view available listing details.": "ابحث عن المركبات حسب الموقع أو النوع واطلع على تفاصيل القوائم المتاحة.",
        "Manage Requests": "إدارة الطلبات",
        "Send, review, accept or decline rental requests and follow their status.": "أرسل طلبات الإيجار وراجعها واقبلها أو ارفضها وتابع حالتها.",
        "Return or Extend": "إرجاع أو تمديد",
        "Request an on-time return, early return or extension when applicable.": "اطلب إرجاعاً في الموعد أو مبكراً أو تمديداً عند الإمكان.",
        "Ready to get started with GoRent?": "هل أنت مستعد للبدء مع GoRent؟",
        "Create your account or log in to manage vehicles and rental requests.": "أنشئ حسابك أو سجّل الدخول لإدارة المركبات وطلبات الإيجار."
    });
    Object.assign(PHRASES_AR, {
        "Service information": "معلومات الخدمة",
        "Terms of Service": "شروط الخدمة",
        "Read the service rules for GoRent accounts, vehicle listings, rental requests, returns, personal information and acceptable use.": "اقرأ قواعد الخدمة الخاصة بحسابات GoRent وقوائم المركبات وطلبات الإيجار والإرجاع والمعلومات الشخصية والاستخدام المقبول.",
        "Service area: Saudi Arabia": "منطقة الخدمة: المملكة العربية السعودية",
        "Effective date:": "تاريخ السريان:",
        "12 December 2026": "12 ديسمبر 2026",
        "Contact:": "التواصل:",
        "Contact page": "صفحة التواصل",
        "Print / Save as PDF": "طباعة / حفظ كملف PDF",
        "Table of Contents": "المحتويات",
        "GoRent and Your Account": "GoRent وحسابك",
        "Listing a Vehicle": "عرض مركبة",
        "Rental Requests and Acceptance": "طلبات الإيجار والموافقة عليها",
        "Rental Price, Deposits and Payments": "سعر الإيجار والتأمينات والمدفوعات",
        "Using and Caring for a Vehicle": "استخدام المركبة والعناية بها",
        "Returns, Early Returns and Extensions": "الإرجاع والإرجاع المبكر والتمديد",
        "Prohibited Use and Account Conduct": "الاستخدام المحظور وسلوك الحساب",
        "Moderation, Suspension and Bans": "الإشراف والإيقاف والحظر",
        "Privacy, Contact and Disputes": "الخصوصية والتواصل والنزاعات",
        "Questions about these terms?": "هل لديك أسئلة حول هذه الشروط؟",
        "For a question about a rental or policy, use the support contact shown by GoRent.": "لأي سؤال عن إيجار أو سياسة، استخدم وسيلة التواصل التي يوفرها GoRent.",
        "GoRent is a peer-to-peer service that connects people offering motor vehicles with people who wish to rent them in Saudi Arabia. You can use the same account to rent one vehicle and list another.": "GoRent خدمة بين الأفراد تربط من يعرضون مركبات بمن يرغبون في استئجارها داخل المملكة العربية السعودية. يمكنك استخدام الحساب نفسه لاستئجار مركبة وعرض مركبة أخرى.",
        "Who Can Register": "من يمكنه التسجيل",
        "Users must be adults and meet the driving or ownership requirements applicable to the vehicles they use.": "يجب أن يكون المستخدمون بالغين وأن يستوفوا متطلبات القيادة أو الملكية المنطبقة على المركبات التي يستخدمونها.",
        "Account Details": "بيانات الحساب",
        "Registration uses a username, email address, password and a location within Saudi Arabia. Keep your contact and location information accurate.": "يتطلب التسجيل اسم مستخدم وبريداً إلكترونياً وكلمة مرور وموقعاً داخل المملكة العربية السعودية. حافظ على دقة بيانات التواصل والموقع.",
        "Vehicle-Specific Roles": "الأدوار الخاصة بكل مركبة",
        "An owner is the person who owns a particular vehicle; a renter is the person who rents that vehicle. These are not permanent account categories.": "المالك هو من يملك مركبة معينة، والمستأجر هو من يستأجر تلك المركبة. وهذه ليست فئات دائمة للحساب.",
        "Your email address is verified with a one-time code when you register.": "يتم التحقق من بريدك الإلكتروني برمز لمرة واحدة عند التسجيل.",
        "If you own a motor vehicle, you can add it to GoRent by providing the information necessary for visitors to understand the listing. A newly added vehicle is initially not rentable until its owner makes it available.": "إذا كنت تملك مركبة، يمكنك إضافتها إلى GoRent بتقديم المعلومات اللازمة ليفهم الزوار الإعلان. المركبة المضافة حديثاً لا تكون متاحة للإيجار حتى يجعلها مالكها متاحة.",
        "Listing Information": "معلومات الإعلان",
        "Provide the vehicle make, model, category, ownership year, daily price, a short description, its attributes and at least one photo. The vehicle is shown in the city of your account.": "أدخل ماركة المركبة وموديلها وفئتها وسنة الملكية والسعر اليومي ووصفاً قصيراً وخصائصها وصورة واحدة على الأقل. تظهر المركبة في مدينة حسابك.",
        "Accurate Description": "وصف دقيق",
        "Keep your listing accurate and update its information when appropriate. Do not present a vehicle as available if it cannot be rented.": "حافظ على دقة إعلانك وحدّث معلوماته عند الحاجة. لا تعرض مركبة على أنها متاحة إن تعذر تأجيرها.",
        "Availability": "التوفر",
        "Owners can manage whether their vehicles are rentable, currently rented or not rentable.": "يمكن للملّاك إدارة ما إذا كانت مركباتهم متاحة للإيجار أو مؤجرة حالياً أو غير متاحة.",
        "The service covers motor vehicles in Saudi Arabia; it does not support selling vehicles or renting non-motorized items.": "تغطي الخدمة المركبات الآلية في المملكة العربية السعودية، ولا تدعم بيع المركبات أو تأجير الأدوات غير الآلية.",
        "A rental is not confirmed simply by clicking a button. The owner first receives your request and may accept or decline it. If the owner does not respond within seven days, the request expires.": "لا يتأكد الإيجار بمجرد الضغط على زر. يستلم المالك طلبك أولاً ويمكنه قبوله أو رفضه. وإذا لم يرد المالك خلال سبعة أيام ينتهي الطلب.",
        "Request": "الطلب",
        "The renter submits a request for a vehicle. The owner can accept or deny the request.": "يرسل المستأجر طلباً لمركبة، ويمكن للمالك قبول الطلب أو رفضه.",
        "Agree on Terms": "الاتفاق على الشروط",
        "The owner provides the price, rental duration and other applicable rental conditions for the renter to review.": "يحدد المالك السعر ومدة الإيجار وأي شروط أخرى ليراجعها المستأجر.",
        "Final Confirmation": "التأكيد النهائي",
        "The rental begins when both the owner and renter accept the same terms. If those terms change, both must accept them again.": "يبدأ الإيجار عندما يوافق المالك والمستأجر على الشروط نفسها. وإذا تغيرت الشروط فعلى الطرفين الموافقة عليها من جديد.",
        "Before confirmation, either party can cancel the request. A record of the accepted rental terms remains available in the account.": "قبل التأكيد، يمكن لأي من الطرفين إلغاء الطلب. ويبقى سجل شروط الإيجار المقبولة متاحاً في الحساب.",
        "The vehicle owner and renter agree on the rental price and duration before the rental is confirmed. Any other costs that apply must be clear before both parties accept the agreement.": "يتفق مالك المركبة والمستأجر على سعر الإيجار ومدته قبل تأكيد الإيجار. ويجب أن تكون أي تكاليف أخرى واضحة قبل موافقة الطرفين على الاتفاق.",
        "Rental Price": "سعر الإيجار",
        "The amount agreed by both parties is recorded with the rental terms.": "يُسجَّل المبلغ المتفق عليه بين الطرفين مع شروط الإيجار.",
        "Service Fees": "رسوم الخدمة",
        "GoRent does not charge a platform fee or commission. The daily price is set by the vehicle owner.": "لا يفرض GoRent رسوم منصة ولا عمولة. يحدد مالك المركبة السعر اليومي.",
        "Deposits and Payment": "التأمينات والدفع",
        "GoRent does not take payments or hold deposits. The owner and renter arrange payment, any deposit and any refund between themselves.": "لا يستلم GoRent مدفوعات ولا يحتفظ بتأمينات. يرتب المالك والمستأجر الدفع وأي تأمين وأي استرداد فيما بينهما.",
        "GoRent does not provide insurance. Owners and renters are responsible for any insurance a vehicle needs.": "لا يوفر GoRent تأميناً. الملّاك والمستأجرون مسؤولون عن أي تأمين تحتاجه المركبة.",
        "During a rental, follow applicable traffic laws and the conditions accepted with the owner. The rental agreement may cover maintenance responsibilities, duration, location and other details.": "أثناء الإيجار، التزم بأنظمة المرور المعمول بها وبالشروط المتفق عليها مع المالك. وقد يشمل اتفاق الإيجار مسؤوليات الصيانة والمدة والموقع وتفاصيل أخرى.",
        "Driver Requirements": "متطلبات السائق",
        "Only people legally entitled to drive the vehicle should operate it. The renter must hold a valid driving licence and may not let anyone else drive the vehicle without the owner's agreement.": "يجب ألا يقود المركبة إلا من يحق له نظاماً قيادتها. وعلى المستأجر حمل رخصة قيادة سارية، وألا يسمح لغيره بقيادة المركبة دون موافقة المالك.",
        "Care and Maintenance": "العناية والصيانة",
        "Follow the vehicle care or maintenance responsibilities stated in the accepted rental terms.": "التزم بمسؤوليات العناية بالمركبة أو صيانتها المذكورة في شروط الإيجار المقبولة.",
        "Honest Information": "معلومات صادقة",
        "Do not submit misleading details about your identity, licence, ownership or the vehicle condition.": "لا تقدم معلومات مضللة عن هويتك أو رخصتك أو ملكيتك أو حالة المركبة.",
        "If an accident or safety issue occurs, follow the applicable official procedures. Tell the vehicle owner as soon as possible, and contact the GoRent team through the": "إذا وقع حادث أو مشكلة تتعلق بالسلامة، اتبع الإجراءات الرسمية المعمول بها. أخبر مالك المركبة في أقرب وقت، وتواصل مع فريق GoRent عبر",
        "When you are ready to return a rented vehicle, start a return request. The platform supports returning on time, requesting an early return or seeking an extension.": "عندما تكون جاهزاً لإرجاع مركبة مستأجرة، ابدأ طلب إرجاع. تدعم المنصة الإرجاع في الموعد أو طلب إرجاع مبكر أو طلب تمديد.",
        "Return on Time": "الإرجاع في الموعد",
        "Start the return request at the end of the agreed period and complete the confirmation steps with the vehicle owner.": "ابدأ طلب الإرجاع عند نهاية المدة المتفق عليها وأكمل خطوات التأكيد مع مالك المركبة.",
        "Return Early": "الإرجاع المبكر",
        "If you wish to return before the agreed date, request an early return and review any resulting conditions or costs.": "إذا رغبت في الإرجاع قبل التاريخ المتفق عليه، اطلب إرجاعاً مبكراً وراجع أي شروط أو تكاليف ناتجة.",
        "Extend the Rental": "تمديد الإيجار",
        "If you need more time, request an extension and review the updated duration and rental terms.": "إذا احتجت وقتاً أطول، اطلب تمديداً وراجع المدة وشروط الإيجار المحدّثة.",
        "Fees for early returns, extensions or delays are set by the vehicle owner when the return is confirmed, and the owner may choose to forgive them.": "يحدد مالك المركبة رسوم الإرجاع المبكر أو التمديد أو التأخير عند تأكيد الإرجاع، وله أن يعفي المستأجر منها.",
        "GoRent is intended for lawful vehicle rentals. Treat other users respectfully and use the platform only for activities related to listing, renting and returning eligible vehicles.": "GoRent مخصص لتأجير المركبات بشكل نظامي. تعامل مع المستخدمين الآخرين باحترام، واستخدم المنصة فقط في الأنشطة المتعلقة بعرض المركبات المؤهلة واستئجارها وإرجاعها.",
        "Prohibited Activity": "النشاط المحظور",
        "Do not use the service for fraud, identity impersonation, intentionally false listings or unlawful rental activities.": "لا تستخدم الخدمة في الاحتيال أو انتحال الهوية أو الإعلانات الكاذبة عمداً أو أنشطة الإيجار غير النظامية.",
        "Misuse of Accounts": "إساءة استخدام الحسابات",
        "Do not attempt to access another person’s account or misuse someone else’s personal information.": "لا تحاول الوصول إلى حساب شخص آخر أو إساءة استخدام معلوماته الشخصية.",
        "Unsupported Transactions": "معاملات غير مدعومة",
        "GoRent is not a marketplace for buying and selling goods or renting bicycles, scooters and other non-motorized items.": "GoRent ليس سوقاً لبيع السلع وشرائها ولا لتأجير الدراجات الهوائية والسكوترات وغيرها من الأدوات غير الآلية.",
        "Misuse may lead to a warning, a temporary suspension or the removal of the account and its listings.": "قد تؤدي إساءة الاستخدام إلى إنذار أو إيقاف مؤقت أو حذف الحساب وإعلاناته.",
        "GoRent may need to address reports of deceptive listings, abusive conduct or breaches of the service rules. The exact moderation process and whether moderator tools are enabled are subject to the project’s approved implementation.": "قد يحتاج GoRent إلى معالجة البلاغات عن الإعلانات المضللة أو السلوك المسيء أو مخالفة قواعد الخدمة. وتخضع آلية الإشراف وتفعيل أدوات المشرفين للتنفيذ المعتمد للمشروع.",
        "Reporting a Concern": "الإبلاغ عن مشكلة",
        "Report suspected misuse using the contact route provided by GoRent: the": "أبلغ عن أي إساءة استخدام مشتبه بها عبر وسيلة التواصل التي يوفرها GoRent، وهي",
        "Possible Account Restrictions": "قيود محتملة على الحساب",
        "Depending on how serious the misuse is, GoRent may warn a user, suspend an account for a period, permanently ban it, or remove a listing that breaks these terms.": "بحسب جسامة إساءة الاستخدام، قد ينذر GoRent المستخدم أو يوقف حسابه مؤقتاً أو يحظره نهائياً أو يزيل إعلاناً يخالف هذه الشروط.",
        "Appeals and Reviews": "الاعتراضات والمراجعات",
        "A user who believes an action was a mistake can ask the GoRent team to review it through the": "يمكن للمستخدم الذي يرى أن إجراءً ما كان خاطئاً أن يطلب من فريق GoRent مراجعته عبر",
        ". The team may reinstate the account or listing if the review finds the action was not justified.": ". وقد يعيد الفريق الحساب أو الإعلان إذا تبين من المراجعة أن الإجراء لم يكن مبرراً.",
        "A moderation report does not automatically mean that a user has violated the rules.": "لا يعني بلاغ الإشراف تلقائياً أن المستخدم خالف القواعد.",
        "GoRent uses account and rental information to provide the service. Contact details may be shared between an owner and renter as part of an accepted rental-request process. Read the separate Privacy Policy for more information.": "يستخدم GoRent معلومات الحساب والإيجار لتقديم الخدمة. وقد تتم مشاركة بيانات التواصل بين المالك والمستأجر ضمن إجراءات طلب الإيجار المقبول. اقرأ سياسة الخصوصية المنفصلة لمزيد من المعلومات.",
        "Privacy Policy": "سياسة الخصوصية",
        "Read how personal information is used, shared and managed in the separate Privacy Policy.": "اقرأ في سياسة الخصوصية المنفصلة كيف تُستخدم المعلومات الشخصية وتُشارك وتُدار.",
        "Service Area": "منطقة الخدمة",
        "Vehicle rental through GoRent is intended for use within the Kingdom of Saudi Arabia.": "تأجير المركبات عبر GoRent مخصص للاستخدام داخل المملكة العربية السعودية.",
        "Disputes and Support": "النزاعات والدعم",
        "Owners and renters should first try to settle a disagreement directly. If that fails, contact the GoRent team through the": "على الملّاك والمستأجرين محاولة حل الخلاف مباشرة أولاً. وإذا تعذر ذلك، تواصلوا مع فريق GoRent عبر",
        "Last updated: 12 December 2026. Any revised policy must be made available to users before it takes effect.": "آخر تحديث: 12 ديسمبر 2026. يجب إتاحة أي سياسة معدّلة للمستخدمين قبل سريانها.",
        "Have questions about GoRent's terms?": "هل لديك أسئلة حول شروط GoRent؟",
        "View Privacy Policy": "عرض سياسة الخصوصية"
    });
    Object.assign(PHRASES_AR, {'Delete vehicle (admin)': 'حذف المركبة (مشرف)'});
    Object.assign(PHRASES_AR, {"Rate your experience": "قيّم تجربتك", "Tell others about your experience (optional)": "أخبر الآخرين عن تجربتك (اختياري)", "Submit rating": "إرسال التقييم", "Thanks for rating this rental.": "شكراً لتقييمك هذا الإيجار.", "Rating": "التقييم", "No ratings yet": "لا توجد تقييمات بعد", "review": "تقييم", "reviews": "تقييمات"});
    Object.assign(PHRASES_AR, {"Post comment": "نشر التعليق", "Write a comment or ask the owner a question…": "اكتب تعليقاً أو اسأل المالك سؤالاً…", "No comments yet. Be the first to comment.": "لا توجد تعليقات بعد. كن أول من يعلّق.", "Log in": "تسجيل الدخول", "to write a comment.": "لكتابة تعليق.", "Delete": "حذف"});
    Object.assign(PHRASES_AR, {"Reply": "رد", "Post reply": "نشر الرد", "Write a reply…": "اكتب رداً…", "Owner": "المالك"});
    Object.assign(PHRASES_AR, {"Profile picture (JPG, PNG or GIF, up to 5 MB)": "الصورة الشخصية (JPG أو PNG أو GIF، حتى 5 ميغابايت)", "Upload picture": "رفع صورة", "Remove picture": "إزالة الصورة"});
    Object.assign(PHRASES_AR, {"Available": "متاحة", "Rented": "مؤجرة", "Unavailable": "غير متاحة"});
    Object.assign(PHRASES_AR, {"This vehicle is currently rented. You can still edit its details and photos; the current rental keeps its agreed cost.": "هذه المركبة مؤجرة حالياً. يمكنك تعديل تفاصيلها وصورها، وتحتفظ عملية الإيجار الحالية بالتكلفة المتفق عليها.", "Up to 10 photos, 5 MB each (JPG, PNG, GIF or WebP). The cover photo is the one shown in listings.": "حتى 10 صور، بحجم 5 ميغابايت لكل صورة (JPG أو PNG أو GIF أو WebP). صورة الغلاف هي التي تظهر في القوائم.", "This permanently removes the vehicle, its photos and its request history. It cannot be undone. If you only want to stop renters for now, use": "يؤدي هذا إلى حذف المركبة وصورها وسجل طلباتها نهائياً ولا يمكن التراجع عنه. إذا أردت فقط إيقاف المستأجرين مؤقتاً فاستخدم", "instead.": "بدلاً من ذلك.", "The current category could not be identified. Please choose one.": "تعذر تحديد الفئة الحالية. يرجى اختيار فئة."});
    Object.assign(PHRASES_AR, {"Return point": "نقطة الإرجاع", "Where the renter will hand the vehicle back. It can differ from the pickup point.": "المكان الذي سيسلّم فيه المستأجر المركبة. يمكن أن يختلف عن نقطة الاستلام.", "Change return point": "تغيير نقطة الإرجاع", "Save return point": "حفظ نقطة الإرجاع"});
    Object.assign(PHRASES_AR, {"Click the map or drag the pin to move the return point, then save. Selected:": "انقر على الخريطة أو اسحب الدبوس لتحريك نقطة الإرجاع ثم احفظ. المحدد:"});
    Object.assign(PHRASES_AR, {"This vehicle is currently rented. Its details cannot be changed until it is returned; you can still manage its photos.": "هذه المركبة مؤجرة حالياً. لا يمكن تغيير تفاصيلها حتى يتم إرجاعها، ويمكنك إدارة صورها."});
    Object.assign(PHRASES_AR, {"Latest listings": "أحدث الإعلانات", "The newest vehicles listed by owners on GoRent.": "أحدث المركبات التي عرضها الملّاك على GoRent.", "View vehicle": "عرض المركبة", "No vehicles are listed yet. Be the first to list one!": "لا توجد مركبات معروضة بعد. كن أول من يعرض مركبة!"});
    Object.assign(PHRASES_AR, {"Explore Vehicles": "استكشف المركبات"});
    Object.assign(PHRASES_AR, {
        "Watch a short walkthrough of browsing vehicles, listing your own, sending a rental request, owner approval and the return process.": "شاهد جولة قصيرة تشرح تصفّح المركبات وإضافة مركبتك وإرسال طلب الإيجار وموافقة المالك وعملية الإرجاع."
    });
    Object.assign(PHRASES_AR, {
        "Video Guide | GoRent": "دليل الفيديو | GoRent",
        "GoRent Walkthrough": "جولة في GoRent",
        "Walkthrough": "جولة تعريفية"
    });
    Object.assign(PHRASES_AR, {
 "Abha": "أبها",
 "Abqaiq": "بقيق",
 "Abu Arish": "أبو عريش",
 "Al Ahsa": "الأحساء",
 "Al Baha": "الباحة",
 "Al Bukayriyah": "البكيرية",
 "Al Jouf": "الجوف",
 "Al Kharj": "الخرج",
 "Al Khobar": "الخبر",
 "Al Mandaq": "المندق",
 "Al Namas": "النماص",
 "Al Qassim": "القصيم",
 "Al Qunfudhah": "القنفذة",
 "Al Qurayyat": "القريات",
 "Al Rass": "الرس",
 "Al Ula": "العلا",
 "Al Wajh": "الوجه",
 "Arar": "عرعر",
 "Asir": "عسير",
 "Badr": "بدر",
 "Baljurashi": "بلجرشي",
 "Bisha": "بيشة",
 "Buraydah": "بريدة",
 "Dammam": "الدمام",
 "Dawadmi": "الدوادمي",
 "Dhahran": "الظهران",
 "Diriyah": "الدرعية",
 "Duba": "ضباء",
 "Dumat Al Jandal": "دومة الجندل",
 "Eastern Province": "المنطقة الشرقية",
 "Hafar Al Batin": "حفر الباطن",
 "Hail": "حائل",
 "Jazan": "جازان",
 "Jubail": "الجبيل",
 "Khafji": "الخفجي",
 "Khamis Mushait": "خميس مشيط",
 "Madinah": "المدينة المنورة",
 "Majmaah": "المجمعة",
 "Makkah": "مكة المكرمة",
 "Najran": "نجران",
 "Northern Borders": "الحدود الشمالية",
 "Qatif": "القطيف",
 "Rabigh": "رابغ",
 "Rafha": "رفحاء",
 "Ras Tanura": "رأس تنورة",
 "Sabya": "صبيا",
 "Sakaka": "سكاكا",
 "Samtah": "صامطة",
 "Sharurah": "شرورة",
 "Tabuk": "تبوك",
 "Taif": "الطائف",
 "Tayma": "تيماء",
 "Turaif": "طريف",
 "Unaizah": "عنيزة",
 "Wadi ad-Dawasir": "وادي الدواسر",
 "Yanbu": "ينبع",
 "Riyadh": "الرياض",
 "Jeddah": "جدة",
 "Seats": "المقاعد",
 "Transmission": "ناقل الحركة",
 "Fuel": "الوقود",
 "Fuel type": "نوع الوقود",
 "Color": "اللون",
 "Mileage": "المسافة المقطوعة",
 "Doors": "الأبواب",
 "Engine": "المحرك",
 "Drive": "الدفع",
 "Capacity": "السعة",
 "Horsepower": "القوة الحصانية",
 "Automatic": "أوتوماتيك",
 "Manual": "يدوي",
 "Petrol": "بنزين",
 "Diesel": "ديزل",
 "Electric": "كهرباء",
 "Hybrid": "هجين",
 "Beige": "بيج",
 "Black": "أسود",
 "Blue": "أزرق",
 "Brown": "بني",
 "Gold": "ذهبي",
 "Gray": "رمادي",
 "Green": "أخضر",
 "Orange": "برتقالي",
 "Red": "أحمر",
 "Silver": "فضي",
 "White": "أبيض",
 "Yellow": "أصفر",
 "Notifications": "الإشعارات",
 "Mark all read": "تحديد الكل كمقروء", "Other…": "أخرى…",
 "Contact": "تواصل معنا",
 "About": "حول",
 "Not set": "غير محدد",
 "Optional": "اختياري",
 "Value": "القيمة",
 "Attribute name": "اسم الخاصية",
 "Attribute": "الخاصية",
 "Remove attribute": "حذف الخاصية",
 "Unit, e.g. km (optional)": "الوحدة، مثل كم (اختياري)",
 "Condition, features, rules for renters": "الحالة والمزايا وقواعد المستأجرين",
 "SAR": "ريال",
 "Your browser does not support video.": "متصفحك لا يدعم تشغيل الفيديو.",
 "Behind GoRent": "خلف GoRent",
 "A university software engineering project exploring peer-to-peer vehicle rental and the tools needed to manage listings, rental requests and returns.": "مشروع جامعي في هندسة البرمجيات يستكشف تأجير المركبات بين الأفراد والأدوات اللازمة لإدارة القوائم وطلبات الإيجار والإرجاع.",
 "Our team": "فريقنا",
 "The people behind GoRent": "الفريق الذي يقف خلف GoRent",
 "GoRent is designed and developed by a team of Computer Science students. The team works across account management, vehicle listings, renting and returning, and general improvements.": "صمّم GoRent وطوّره فريق من طلاب علوم الحاسب. يعمل الفريق على إدارة الحسابات وقوائم المركبات والإيجار والإرجاع والتحسينات العامة.",
 "Project leader": "قائد المشروع",
 "Team member": "عضو الفريق",
 "Our college": "كليتنا",
 "College of Computer Science and Information Technology": "كلية علوم الحاسب وتقنية المعلومات",
 "The project is completed as part of CSC 305 Software Engineering coursework at the College of Computer Science and Information Technology.": "أُنجز المشروع ضمن مقرر هندسة البرمجيات CSC 305 في كلية علوم الحاسب وتقنية المعلومات.",
 "Our university": "جامعتنا",
 "Imam Abdulrahman Bin Faisal University": "جامعة الإمام عبدالرحمن بن فيصل",
 "GoRent is an academic software project developed by students at Imam Abdulrahman Bin Faisal University in Saudi Arabia. This does not imply that the project is an officially operated university rental service.": "GoRent مشروع برمجي أكاديمي طوّره طلاب في جامعة الإمام عبدالرحمن بن فيصل في المملكة العربية السعودية. وهذا لا يعني أن المشروع خدمة تأجير تديرها الجامعة رسمياً.",
 "Questions?": "لديك أسئلة؟",
 "For questions about the project, please use": "للاستفسار عن المشروع، يرجى استخدام",
 "[Project contact email]": "[البريد الإلكتروني للمشروع]",
 "once the team publishes a contact address. No customer support service is claimed at this stage.": "عندما ينشر الفريق عنوان تواصل. لا تُقدَّم خدمة دعم عملاء في هذه المرحلة.",
 "Go to Video Guide": "الانتقال إلى دليل الفيديو",
 "IAU": "جامعة الإمام",
 "KSA": "السعودية",
 "I have read and agree to the": "لقد قرأت الشروط وأوافق على",
 "and the": "و",
 "Please accept the Terms of Service to continue.": "يرجى قبول شروط الخدمة للمتابعة.",
 "Other users use this to contact you about vehicles. You can hide it later in Settings.": "يستخدمه المستخدمون الآخرون للتواصل معك بشأن المركبات. يمكنك إخفاؤه لاحقاً من الإعدادات.",
 "Your region and city. Renters see this city on every vehicle you list.": "منطقتك ومدينتك. يرى المستأجرون هذه المدينة على كل مركبة تعرضها.",
 "User Profile": "الملف الشخصي",
 "My Profile": "ملفي الشخصي",
 "Review your full account details alongside how other GoRent members' profiles appear based on their privacy settings.": "راجع تفاصيل حسابك الكاملة، وشاهد كيف تظهر ملفات أعضاء GoRent الآخرين بحسب إعدادات الخصوصية لديهم.",
 "Authenticated account · All personal details are visible to you": "حساب موثّق · جميع بياناتك الشخصية ظاهرة لك",
 "Privacy Settings": "إعدادات الخصوصية",
 "Phone Number": "رقم الجوال",
 "Date of Birth": "تاريخ الميلاد",
 "Verification Status": "حالة التوثيق",
 "Verified": "موثّق",
 "Joined": "تاريخ الانضمام",
 "Other Users' Profiles": "ملفات المستخدمين الآخرين",
 "Displays only fields allowed by the profile owner's privacy settings": "تعرض فقط الحقول التي يسمح بها صاحب الملف في إعدادات الخصوصية",
 "Select User": "اختر مستخدماً",
 "Full name hidden by privacy settings": "الاسم الكامل مخفي بحسب إعدادات الخصوصية",
 "Hidden by privacy settings": "مخفي بحسب إعدادات الخصوصية",
 "This is how you appear to others. Hidden items are marked; change them in Settings.": "هكذا تظهر للآخرين. العناصر المخفية معلَّمة، ويمكنك تغييرها من الإعدادات.",
 "6-digit code sent to the new email": "رمز من 6 أرقام أُرسل إلى البريد الجديد",
 "8 to 64 characters with a lowercase letter, an uppercase letter, a digit and a symbol.": "من 8 إلى 64 حرفاً، تتضمن حرفاً صغيراً وحرفاً كبيراً ورقماً ورمزاً.",
 "Your account is scheduled for deletion. Log in again before it is removed to cancel. Vehicles that are currently rented must be returned first.": "حسابك مجدول للحذف. سجّل الدخول مرة أخرى قبل حذفه لإلغاء الحذف. يجب إرجاع المركبات المؤجرة حالياً أولاً.",
 "(at least one, up to 10. For example Seats = 5, Transmission = Automatic)": "(واحدة على الأقل وحتى 10. مثال: المقاعد = 5، ناقل الحركة = أوتوماتيك)",
 "Choose photos": "اختر الصور",
 "JPEG, PNG, GIF or WebP. 1 to 5 photos, up to 5 MB each. The first one is the cover photo. Use Remove under a photo to take it out; you can pick more files to add to the list.": "JPEG أو PNG أو GIF أو WebP. من صورة إلى 5 صور، بحجم 5 ميغابايت لكل صورة. الصورة الأولى هي صورة الغلاف. استخدم حذف تحت الصورة لإزالتها، ويمكنك اختيار ملفات أخرى لإضافتها إلى القائمة.",
 "Leave this off to keep the vehicle hidden from renters until you turn it on from the vehicle page.": "اترك هذا الخيار متوقفاً لإبقاء المركبة مخفية عن المستأجرين حتى تفعّله من صفحة المركبة.",
 "Tell renters about your vehicle. You can add up to 5 photos (5 MB each).": "عرّف المستأجرين بمركبتك. يمكنك إضافة حتى 5 صور (5 ميغابايت لكل صورة).",
 "The vehicle": "المركبة",
 "Where is it?": "أين توجد؟",
 "Renters will see your account's city,": "سيرى المستأجرون مدينة حسابك،",
 ", on this vehicle. To change it, update your city in": "، على هذه المركبة. لتغييرها، حدّث مدينتك في",
 "Main": "الرئيسية",
 "Main navigation": "التنقل الرئيسي",
 "GoRent Home": "الصفحة الرئيسية لـ GoRent",
 "Menu": "القائمة",
 "Switch language": "تغيير اللغة",
 "Toggle Theme": "تبديل المظهر",
 "Light mode": "الوضع الفاتح",
 "Switch to light mode": "التبديل إلى الوضع الفاتح",
 "Vehicle photos": "صور المركبة",
 "Previous photo": "الصورة السابقة",
 "Next photo": "الصورة التالية",
 "Show photo 1": "عرض الصورة 1",
 "Show photo 2": "عرض الصورة 2",
 "Pagination": "ترقيم الصفحات",
 "My vehicles": "مركباتي",
 "Number of vehicles": "عدد المركبات",
 "Rented vehicles": "المركبات المؤجرة",
 "Rentable vehicles": "المركبات المتاحة للإيجار",
 "Unavailable vehicles": "المركبات غير المتاحة",
 "Vehicles on the map": "المركبات على الخريطة",
 "Filter by category": "التصفية حسب الفئة",
 "Map of available vehicles": "خريطة المركبات المتاحة",
 "Settings sections": "أقسام الإعدادات",
 "Table of contents": "جدول المحتويات",
 "Registration Steps": "خطوات التسجيل",
 "Sign In Steps": "خطوات تسجيل الدخول",
 "GoRent walkthrough video": "فيديو جولة GoRent",
 "Example rental duration in days": "مثال لمدة الإيجار بالأيام",
 "Show password": "إظهار كلمة المرور"
});
    var STREET_NAMES = {"King Fahd": "الملك فهد", "King Abdulaziz": "الملك عبدالعزيز", "King Abdullah": "الملك عبدالله", "King Khalid": "الملك خالد", "King Saud": "الملك سعود", "Prince Sultan": "الأمير سلطان", "Prince Turki": "الأمير تركي", "Prince Mishaal": "الأمير مشعل", "Prince Faisal Bin Fahd": "الأمير فيصل بن فهد", "Prince Mohammed Bin Fahd": "الأمير محمد بن فهد", "Prince Fahd Bin Sultan": "الأمير فهد بن سلطان", "Olaya": "العليا", "Tahlia": "التحلية", "Palestine": "فلسطين", "Corniche": "الكورنيش", "Airport": "المطار", "Dhahran": "الظهران", "Aja": "أجا", "Al Hofuf": "الهفوف", "Al Huwailat": "الحويلات", "Al Nakheel": "النخيل", "Al Quds": "القدس", "Al Soudah": "السودة", "Art": "الفن", "Ibrahim Al Khalil": "إبراهيم الخليل", "Jalmudah": "جلمودة", "Quba": "قباء", "Shubra": "شبرا", "Tarout": "تاروت", "Umm Al Qura": "أم القرى"};
    Object.assign(PHRASES_AR, {
        "This vehicle is currently rented. Its details and photos cannot be changed until it is returned.": "هذه المركبة مؤجرة حالياً. لا يمكن تغيير تفاصيلها أو صورها حتى تُرجَع."
    });
    Object.assign(PHRASES_AR, {
        "You have not added a vehicle yet.": "لم تضف أي مركبة بعد."
    });
    Object.assign(PHRASES_AR, {
 "How GoRent protects your personal data and your privacy rights.": "كيف تحمي GoRent بياناتك الشخصية وحقوقك في الخصوصية.",
 "Privacy and data protection": "الخصوصية وحماية البيانات",
 "Privacy Policy": "سياسة الخصوصية",
 "and Personal Data Protection": "وحماية البيانات الشخصية",
 "Learn what data we use to run GoRent, why we collect it, how it is shared, and your rights to access, correct and delete your information.": "تعرّف على البيانات التي نستخدمها لتشغيل GoRent، وأسباب جمعها، وطريقة مشاركتها، وحقوقك في الوصول إلى معلوماتك وتصحيحها وحذفها.",
 "Service area: Kingdom of Saudi Arabia": "نطاق الخدمة: المملكة العربية السعودية",
 "Effective date:": "تاريخ السريان:",
 "[Approval date]": "[تاريخ الاعتماد]",
 "Contact:": "التواصل:",
 "[Privacy email]": "[بريد الخصوصية]",
 "Print policy / Save as PDF": "طباعة السياسة / حفظ PDF",
 "Request a copy of your data": "طلب نسخة من البيانات",
 "From account settings after you log in": "من إعدادات الحساب بعد تسجيل الدخول",
 "Update account details": "تحديث بيانات الحساب",
 "Manage the personal information available": "إدارة المعلومات الشخصية المتاحة",
 "Request account deletion": "طلب حذف الحساب",
 "According to the deletion and record-keeping rules": "وفق شروط الحذف والاحتفاظ بالسجلات",
 "Privacy policy contents": "فهرس سياسة الخصوصية",
 "Privacy policy sections": "أقسام سياسة الخصوصية",
 "Introduction and scope of the privacy policy": "مقدمة ونطاق سياسة الخصوصية",
 "Data we collect": "البيانات التي نجمعها",
 "Why do we use this data?": "لماذا نستخدم هذه البيانات؟",
 "Sharing data with others": "مشاركة البيانات مع الآخرين",
 "Data storage and retention": "حفظ البيانات ومدة الاحتفاظ",
 "Your rights over your personal data": "حقوقك في بياناتك الشخصية",
 "Account and data protection": "حماية الحساب والبيانات",
 "Cookies": "ملفات تعريف الارتباط",
 "Contact about privacy": "التواصل بشأن الخصوصية",
 "Your privacy matters": "خصوصيتك مهمة",
 "This policy explains account and rental data, and how you can manage your rights over your personal information.": "توضح هذه السياسة بيانات الحساب وطلبات التأجير، وكيف يمكنك إدارة حقوقك في المعلومات الشخصية.",
 "This policy explains how GoRent uses account, vehicle, rental and return data. It covers the data you provide when you register or while you use the platform's services.": "توضح هذه السياسة كيفية استخدام GoRent لبيانات الحساب والمركبات وطلبات التأجير والإرجاع. وتشمل البيانات التي تقدمها عند التسجيل أو أثناء استخدام خدمات المنصة.",
 "Clear information": "المعلومات الواضحة",
 "We explain what kind of data we use, why we process it, and how you can manage your account.": "نوضح لك نوع البيانات التي نستخدمها وأغراض معالجتها وطرق إدارة حسابك.",
 "Separate consent": "موافقة منفصلة",
 "Agreement to the terms of use, the privacy policy and cookie choices is given separately.": "تتم الموافقة على شروط الاستخدام وسياسة الخصوصية وخيارات ملفات الارتباط بصورة منفصلة.",
 "Policy effective date: [privacy policy approval date].": "تاريخ سريان السياسة: [تاريخ اعتماد سياسة الخصوصية].",
 "We need some data to create your account, manage vehicles, and carry out rental and return requests.": "نحتاج إلى بعض البيانات لإنشاء الحساب، وإدارة المركبات، وتنفيذ طلبات التأجير والإرجاع.",
 "Account data": "بيانات الحساب",
 "Username, email, password (stored only as a hash), name, date of birth, phone number, and your region and city. The phone number is optional.": "اسم المستخدم والبريد الإلكتروني وكلمة المرور (تُخزن مجزأة فقط) والاسم وتاريخ الميلاد ورقم الجوال والمنطقة والمدينة. رقم الجوال اختياري.",
 "Vehicle data": "بيانات المركبة",
 "Make, model, category, year, attributes, daily price, description and vehicle photos.": "العلامة التجارية والموديل والفئة والسنة والخصائص والسعر اليومي والوصف وصور المركبة.",
 "Rental data": "بيانات التأجير",
 "Requests and their statuses, the agreed cost, duration and terms, rental and return dates, and the pickup and return points when provided.": "الطلبات وحالاتها، والتكلفة والمدة والشروط المتفق عليها، وتواريخ التأجير والإرجاع وموقع الاستلام عند توفره.",
 "Usage and security data": "بيانات الاستخدام والحماية",
 "Account settings, consents and security logs needed to protect the platform and manage operations.": "إعدادات الحساب والموافقات وسجلات الأمان اللازمة لحماية المنصة وإدارة العمليات.",
 "Using location data does not mean the platform tracks the vehicle live by GPS.": "لا يعني استخدام بيانات الموقع أن المنصة تتبع المركبة مباشرة عبر GPS.",
 "We use your information to provide GoRent services, manage your account and the actions you perform through the platform.": "نستخدم معلوماتك لتقديم خدمات GoRent وإدارة حسابك والعمليات التي تنفذها من خلال المنصة.",
 "Signing in": "تسجيل الدخول",
 "Creating the account, verifying sign-in, managing sessions and protecting the account.": "إنشاء الحساب، والتحقق من تسجيل الدخول وإدارة الجلسات وحماية الحساب.",
 "Showing vehicles": "عرض المركبات",
 "Showing the vehicle data that may be published, and letting users search and browse it.": "عرض بيانات السيارات المسموح بنشرها وتمكين المستخدمين من البحث والاطلاع عليها.",
 "Managing rental requests": "إدارة طلبات التأجير",
 "Sending and reviewing requests, and recording the agreed terms that both parties accept.": "إرسال الطلبات، ومراجعتها، وتسجيل شروط الاتفاق التي يوافق عليها الطرفان.",
 "Returns and user rights": "الإرجاع وحقوق المستخدم",
 "Following return or extension requests, and allowing data requests, corrections and account deletion.": "متابعة طلبات الإرجاع أو التمديد وإتاحة طلب البيانات وتصحيحها وحذف الحساب.",
 "Data is not used for any additional purpose that is not described here unless the policy is approved and users are notified when necessary.": "لا تُستخدم البيانات لأغراض إضافية غير موضحة إلا بعد اعتماد السياسة والإبلاغ عنها عند الحاجة.",
 "Some information may be shared between the vehicle owner and the renter at the stages that require contact and agreement on the rental terms.": "قد تُشارك بعض المعلومات بين مالك المركبة والمستأجر في المراحل التي تتطلب التواصل والاتفاق على شروط التأجير.",
 "Between owner and renter": "بين المالك والمستأجر",
 "When the owner provisionally accepts a rental request, the available contact details, such as the email and the phone number if added, may be shown to make the agreement easier.": "عندما يقبل المالك طلب التأجير مبدئيًا، قد تُعرض بيانات التواصل المتاحة، مثل البريد الإلكتروني ورقم الهاتف إن أُضيف، لتسهيل الاتفاق.",
 "Public information": "المعلومات العامة",
 "The vehicle details that the platform allows to be shown are visible; sensitive account data is not shown to all visitors.": "تظهر تفاصيل المركبة التي تسمح المنصة بعرضها؛ ولا تُعرض بيانات الحساب الحساسة لجميع الزوار.",
 "Third-party service providers": "مقدمو الخدمات الخارجيون",
 "[Names of the parties that process data on behalf of GoRent and the purposes of sharing, if any].": "[أسماء الجهات التي تعالج البيانات نيابة عن GoRent وأغراض المشاركة، إن وجدت].",
 "Any additional sharing or transfer of data to another party: [approved data sharing policy].": "أي مشاركة إضافية للبيانات أو نقلها إلى جهة أخرى: [سياسة مشاركة البيانات المعتمدة].",
 "The platform's personal data is stored inside the Kingdom of Saudi Arabia. Retention periods differ by the type of data and its purpose.": "تُخزن البيانات الشخصية الخاصة بالمنصة داخل المملكة العربية السعودية. تختلف مدة الاحتفاظ باختلاف نوع البيانات والغرض منها.",
 "Keeping data while the account is in use, and the period after it is closed: [account data retention period].": "الاحتفاظ بالبيانات أثناء استخدام الحساب، والمدة بعد إغلاقه: [مدة الاحتفاظ ببيانات الحساب].",
 "Rental records": "سجلات التأجير",
 "Records of requests, agreements and returns: [record retention period].": "سجلات الطلبات والاتفاقيات والإرجاع: [مدة الاحتفاظ بالسجلات].",
 "Archiving some data": "أرشفة بعض البيانات",
 "Certain information may be kept in an archived record after deletion to follow up on transactions: [archive retention period].": "قد تُحفظ معلومات محددة في سجل مؤرشف بعد الحذف لأغراض متابعة المعاملات: [مدة الاحتفاظ بالأرشيف].",
 "Policy for deleting backups and security logs: [retention periods and destruction procedures].": "سياسة حذف النسخ الاحتياطية وسجلات الأمان: [مدد الاحتفاظ وإجراءات الإتلاف].",
 "You can ask to see your data and get a copy of it, to have it corrected, and to request deletion of your account according to the applicable procedures.": "يمكنك طلب الاطلاع على بياناتك والحصول على نسخة منها، وتصحيحها، وطلب حذف حسابك وفق الإجراءات المطبقة.",
 "Access and data copy": "الوصول ونسخة البيانات",
 "You can request a copy of your account data, addresses, settings and transactions related to you.": "يمكنك طلب نسخة من بيانات الحساب والعناوين والإعدادات والمعاملات المتعلقة بك.",
 "Correction and update": "التصحيح والتحديث",
 "You can update the information available in account settings or ask for inaccurate data to be corrected.": "يمكنك تحديث المعلومات المتاحة في إعدادات الحساب أو طلب تصحيح بيانات غير دقيقة.",
 "Account deletion": "حذف الحساب",
 "You can request deletion of your account. Deletion may not be possible while a rental is active or a vehicle is rented, and archived records may remain under the retention policy.": "يمكنك طلب حذف حسابك. قد يتعذر الحذف أثناء وجود تأجير نشط أو مركبة مؤجرة، وقد تبقى سجلات مؤرشفة وفق سياسة الاحتفاظ.",
 "Inquiries and complaints": "الاستفسار والشكوى",
 "For a privacy inquiry or complaint: [privacy contact email].": "للاستفسار أو تقديم شكوى عن الخصوصية: [بريد التواصل بشأن الخصوصية].",
 "Channels for submitting requests and response times: [details of user rights procedures].": "قنوات تقديم الطلبات ومدة الرد عليها: [تفاصيل إجراءات حقوق المستخدم].",
 "Data protection relies on measures such as encrypted connections, sign-in session management, and protecting passwords from being stored as plain text.": "تعتمد حماية البيانات على تقنيات مثل تشفير الاتصال وإدارة جلسات الدخول وحماية كلمات المرور من التخزين كنص صريح.",
 "Passwords": "كلمات المرور",
 "Passwords are stored as hashes instead of being kept in readable text.": "تُخزن كلمات المرور باستخدام التجزئة بدل الاحتفاظ بها كنص قابل للقراءة.",
 "Secure connection": "الاتصال الآمن",
 "The encrypted HTTPS connection is used to transfer data between the browser and the server.": "يُخصص الاتصال المشفر HTTPS لنقل البيانات بين المتصفح والخادم.",
 "User sessions": "جلسات المستخدم",
 "Sign-in sessions rely on cookies that are protected from direct access through JavaScript.": "تعتمد جلسات تسجيل الدخول على ملفات ارتباط محمية من الوصول المباشر عبر JavaScript.",
 "Do not share your password or verification codes with others, and avoid using public devices without signing out.": "لا تشارك كلمة مرورك أو رموز التحقق مع الآخرين، وتجنب استخدام أجهزة عامة دون تسجيل الخروج.",
 "Necessary cookies are used to keep sign-in sessions and secure them. Separate consent must be obtained for optional cookies if they are used.": "تُستخدم ملفات الارتباط الضرورية للحفاظ على جلسات تسجيل الدخول وتأمينها. ويجب الحصول على موافقة مستقلة على الملفات الاختيارية إن تقرر استخدامها.",
 "Necessary cookies": "ملفات ضرورية",
 "These include account session cookies and the basic functions the site needs to work.": "تشمل ملفات جلسة الحساب والوظائف الأساسية التي يتطلبها عمل الموقع.",
 "Optional cookies": "ملفات اختيارية",
 "[Types and purposes of optional cookies, if added].": "[أنواع ملفات الارتباط الاختيارية وأغراضها، إن أُضيفت].",
 "Controlling your choices": "التحكم في الخيارات",
 "You can change your choice from \"Cookie Settings\" at the bottom of the page.": "يمكنك تعديل اختيارك من «إعدادات ملفات الارتباط» في أسفل الصفحة.",
 "The current trial version uses browser settings to remember your preference, and this choice is not sent to the server before it is connected to the backend.": "تستخدم النسخة التجريبية الحالية إعدادات المتصفح لتذكر تفضيلك، ولا يُرسل هذا الاختيار إلى الخادم قبل الربط بالواجهة الخلفية.",
 "If you want to ask about this policy or make a request about your data, use the approved privacy contact channel.": "إذا كنت ترغب في الاستفسار عن هذه السياسة أو تقديم طلب متعلق ببياناتك، استخدم قناة التواصل المعتمدة للخصوصية.",
 "Privacy email": "بريد الخصوصية",
 "[Privacy email address].": "[البريد الإلكتروني للخصوصية].",
 "Postal address": "العنوان البريدي",
 "[Approved contact address].": "[عنوان التواصل المعتمد].",
 "Report a problem": "الإبلاغ عن مشكلة",
 "[Way to submit a privacy complaint or request].": "[وسيلة تقديم شكوى أو طلب متعلق بالخصوصية].",
 "Last updated: [date of last update].": "آخر تحديث لهذه السياسة: [تاريخ آخر تحديث].",
 "Do you have a question about your privacy?": "هل لديك استفسار يتعلق بخصوصيتك؟",
 "Contact email:": "بريد التواصل:",
 "[Privacy email address]": "[البريد الإلكتروني للخصوصية]",
 "Read the terms of use": "قراءة شروط الاستخدام"
});
    Object.assign(PHRASES_AR, { "Semi-automatic": "نصف أوتوماتيك", "Chain": "سلسلة", "Belt": "سير", "Shaft": "عمود", "Payload": "الحمولة", "Bus": "حافلة", "Bicycle": "دراجة هوائية", "E-scooter": "سكوتر كهربائي", "Other": "أخرى", "Bike type": "نوع الدراجة", "Frame size": "حجم الإطار", "Gears": "التروس", "Helmet included": "الخوذة متوفرة", "Max speed": "السرعة القصوى", "Range": "المدى", "Weight limit": "الحد الأقصى للوزن", "Driver": "السائق", "Vehicle type": "نوع المركبة", "Licence required": "رخصة مطلوبة", "Not included": "غير مشمول", "Included": "مشمول", "None (pedal)": "لا يوجد (دواسة)", "City": "مدينة", "Mountain": "جبلية", "Road": "طرق", "Folding": "قابلة للطي", "Kids": "أطفال", "Other motorised or pedal vehicles. Describe it and any licence it needs.": "مركبات أخرى بمحرك أو بدواسات. صف المركبة وأي رخصة تحتاجها.", "Buses and minibuses for groups and long trips.": "حافلات وحافلات صغيرة للمجموعات والرحلات الطويلة.", "Bicycles for short trips and leisure.": "دراجات هوائية للرحلات القصيرة والترفيه.", "Electric scooters for short city trips.": "سكوترات كهربائية لرحلات المدينة القصيرة." });
    Object.assign(PHRASES_AR, {
        "A vehicle you asked to rent is no longer available because its owner deleted their account.": "لم تعد المركبة التي طلبت استئجارها متاحة لأن مالكها حذف حسابه.",
        "just now": "الآن",
        "1 star": "نجمة واحدة", "2 stars": "نجمتان", "3 stars": "3 نجوم", "4 stars": "4 نجوم", "5 stars": "5 نجوم",
        "CONFIRMED": "مؤكد", "CANCELLED": "ملغى", "EXPIRED": "منتهي الصلاحية", "NEGOTIATING": "قيد التفاوض", "RETURN PENDING": "بانتظار الإرجاع",
        "The map could not be loaded. Check your internet connection.": "تعذّر تحميل الخريطة. تحقق من اتصالك بالإنترنت.",
        "Rentals": "الإيجارات", "Rent": "استئجار", "Renter:": "المستأجر:", "Owner:": "المالك:",
        "This rental cannot be returned or extended from here right now.": "لا يمكن إرجاع هذا الإيجار أو تمديده من هنا حالياً.",
        "Choose your dates and a pickup point. The owner will review your request.": "اختر التواريخ ونقطة الاستلام. سيراجع المالك طلبك.",
        "Tell the owner about your trip": "أخبر المالك عن رحلتك",
        "You asked to return this vehicle. Waiting for the owner to confirm.": "طلبت إرجاع هذه المركبة. بانتظار تأكيد المالك.",
        "How was the vehicle and the owner?": "كيف كانت المركبة والمالك؟",
        "Your rental ends on": "ينتهي إيجارك في",
        ". Choose to keep the vehicle longer, or to hand it back.": ". اختر الاحتفاظ بالمركبة لفترة أطول أو إعادتها.",
        "Ask the owner to let you keep the vehicle for more days. The owner accepts or declines.": "اطلب من المالك السماح لك بالاحتفاظ بالمركبة أياماً إضافية. يقبل المالك الطلب أو يرفضه.",
        "None (forgiven)": "لا يوجد (تم العفو)",
        "For example: the car is booked for family use that week": "مثال: السيارة محجوزة لاستخدام عائلي في ذلك الأسبوع",
        "You have not sent any rent requests yet.": "لم ترسل أي طلبات إيجار بعد.",
        "No rentals yet.": "لا توجد إيجارات بعد.",
        "Nobody has asked to rent your vehicles yet.": "لم يطلب أحد استئجار مركباتك بعد.",
        "The end date must be on or after the start date.": "يجب أن يكون تاريخ النهاية في نفس يوم البداية أو بعده.",
        "Accept this extension request?": "قبول طلب التمديد هذا؟",
        "Accept this request? The vehicle will be marked as rented.": "قبول هذا الطلب؟ ستُعلَّم المركبة كمؤجرة.",
        "Cancel this request?": "إلغاء هذا الطلب؟",
        "Cancel your extension request?": "إلغاء طلب التمديد؟",
        "Choose the new end date.": "اختر تاريخ النهاية الجديد.",
        "Click the map to choose the new pickup point.": "انقر على الخريطة لاختيار نقطة الاستلام الجديدة.",
        "Confirm that the vehicle has been returned to you?": "تأكيد أن المركبة أُعيدت إليك؟",
        "Decline this extension request?": "رفض طلب التمديد هذا؟",
        "Decline this request?": "رفض هذا الطلب؟",
        "Pick a date after the current end date.": "اختر تاريخاً بعد تاريخ النهاية الحالي.",
        "Reason for declining (optional). Press Cancel to keep the request.": "سبب الرفض (اختياري). اضغط إلغاء للاحتفاظ بالطلب.",
        "Delete this comment?": "حذف هذا التعليق؟",
        "Without a phone number people cannot contact you about a vehicle. Delete it?": "بدون رقم هاتف لا يستطيع الآخرون التواصل معك بشأن مركبة. هل تريد حذفه؟",
        "Delete your account? Within about a minute your account, your vehicles, your requests and your photos are permanently removed. You will be logged out now.": "حذف حسابك؟ خلال دقيقة تقريباً سيتم حذف حسابك ومركباتك وطلباتك وصورك نهائياً. سيتم تسجيل خروجك الآن."
    });
    Object.assign(PHRASES_AR, { "Share": "مشاركة", "Link copied": "تم نسخ الرابط", "Copy failed": "تعذر النسخ" });
    var ATTR_NAMES = { 'Seats': 'المقاعد', 'Transmission': 'ناقل الحركة', 'Fuel': 'الوقود', 'Fuel type': 'نوع الوقود', 'Color': 'اللون', 'Mileage': 'المسافة المقطوعة', 'Doors': 'الأبواب', 'Engine': 'المحرك', 'Drive': 'الدفع', 'Capacity': 'السعة', 'Horsepower': 'القوة الحصانية', 'Payload': 'الحمولة', 'Bike type': 'نوع الدراجة', 'Frame size': 'حجم الإطار', 'Gears': 'التروس', 'Helmet included': 'الخوذة متوفرة', 'Max speed': 'السرعة القصوى', 'Range': 'المدى', 'Weight limit': 'الحد الأقصى للوزن', 'Driver': 'السائق', 'Vehicle type': 'نوع المركبة', 'Licence required': 'رخصة مطلوبة' };
    var ATTR_VALUES = { 'Automatic': 'أوتوماتيك', 'Manual': 'يدوي', 'Petrol': 'بنزين', 'Diesel': 'ديزل', 'Electric': 'كهرباء', 'Hybrid': 'هجين', 'Semi-automatic': 'نصف أوتوماتيك', 'Not included': 'غير مشمول', 'Included': 'مشمول', 'None (pedal)': 'لا يوجد (دواسة)', 'Kids': 'أطفال', 'City': 'مدينة', 'Mountain': 'جبلية', 'Road': 'طرق', 'Folding': 'قابلة للطي', 'Chain': 'سلسلة', 'Belt': 'سير', 'Shaft': 'عمود', 'Yes': 'نعم', 'No': 'لا' };
    var ATTR_COLORS = { 'Beige': 'بيج', 'Black': 'أسود', 'Blue': 'أزرق', 'Brown': 'بني', 'Gold': 'ذهبي', 'Gray': 'رمادي', 'Grey': 'رمادي', 'Green': 'أخضر', 'Orange': 'برتقالي', 'Red': 'أحمر', 'Silver': 'فضي', 'White': 'أبيض', 'Yellow': 'أصفر' };
    function valAr(v) {
        var m;
        if (ATTR_VALUES.hasOwnProperty(v)) return ATTR_VALUES[v];
        if (ATTR_COLORS.hasOwnProperty(v)) return ATTR_COLORS[v];
        if ((m = v.match(/^([\d.,]+) (km|hp|L|cc|kg|km\/h)$/))) return m[1] + ' ' + (m[2] === 'km' ? 'كم' : m[2] === 'hp' ? 'حصان' : m[2] === 'L' ? 'لتر' : m[2] === 'kg' ? 'كجم' : m[2] === 'km/h' ? 'كم/س' : 'سي سي');
        return v;
    }
    function partAr(part) {
        var m;
        if (PHRASES_AR.hasOwnProperty(part)) return PHRASES_AR[part];
        if ((m = part.match(/^SAR ([\d.,]+)(?: \/ day)?$/))) return m[1] + (/\/ day$/.test(part) ? ' ريال / اليوم' : ' ريال');
        if ((m = part.match(/^Owner: (.+)$/))) return 'المالك: ' + m[1];
        if ((m = part.match(/^(\d{4}-\d\d-\d\d) to (\d{4}-\d\d-\d\d)$/))) return m[1] + ' إلى ' + m[2];
        return null;
    }
    function patternAr(key) {
        var m;
        if ((m = key.match(/^(\d+) stars?$/))) return m[1] === '1' ? 'نجمة واحدة' : m[1] + ' نجوم';
        if ((m = key.match(/^(\d+) days? × SAR ([\d.,]+) =$/))) return m[1] + (m[1] === '1' ? ' يوم' : ' أيام') + ' × ' + m[2] + ' ريال =';
        if ((m = key.match(/^Rent the (.+)$/))) return 'استئجار ' + m[1];
        if ((m = key.match(/^· (.+)$/))) return '· ' + (PHRASES_AR.hasOwnProperty(m[1]) ? PHRASES_AR[m[1]] : m[1]);
        if ((m = key.match(/^(\d{1,2} \w{3} \d{4}) → (\d{1,2} \w{3} \d{4})( ·)?$/))) return (patternAr(m[1]) || m[1]) + ' ← ' + (patternAr(m[2]) || m[2]) + (m[3] || '');
        if ((m = key.match(/^(Early return|Late return|Return on time) on (.+)$/))) return ({ 'Early return': 'إرجاع مبكر', 'Late return': 'إرجاع متأخر', 'Return on time': 'إرجاع في الوقت' })[m[1]] + ' في ' + (patternAr(m[2]) || m[2]);
        if ((m = key.match(/^You are returning (\d+) days? before the end date\. The owner may set an early-return fee, or forgive it\.$/))) return 'ستعيد المركبة قبل تاريخ النهاية بـ ' + m[1] + (m[1] === '1' ? ' يوم' : ' أيام') + '. يمكن للمالك تحديد رسوم إرجاع مبكر أو العفو عنها.';
        if ((m = key.match(/^You are (\d+) days? past the end date\. The owner may set a late fee, or forgive it\.$/))) return 'تجاوزت تاريخ النهاية بـ ' + m[1] + (m[1] === '1' ? ' يوم' : ' أيام') + '. يمكن للمالك تحديد رسوم تأخير أو العفو عنها.';
        if ((m = key.match(/^(.+) is returning (\d+) days? early\. The rental cost will be reduced to the days actually used\. You can also add an early-return fee, or leave it at 0 to forgive it\.$/))) return m[1] + ' يعيد المركبة قبل الموعد بـ ' + m[2] + (m[2] === '1' ? ' يوم' : ' أيام') + '. ستُخفَّض تكلفة الإيجار إلى الأيام المستخدمة فعلياً. يمكنك أيضاً إضافة رسوم إرجاع مبكر، أو اتركها 0 للعفو عنها.';
        if ((m = key.match(/^(.+) is returning (\d+) days? late \(daily price SAR ([\d.,]+)\)\. You can charge a late fee, or leave it at 0 to forgive it\.$/))) return m[1] + ' يعيد المركبة متأخراً ' + m[2] + (m[2] === '1' ? ' يوم' : ' أيام') + ' (السعر اليومي ' + m[3] + ' ريال). يمكنك فرض رسوم تأخير، أو اتركها 0 للعفو عنها.';
        if ((m = key.match(/^New rent request from (\S+) for your (.+) \((\d{4}-\d\d-\d\d) to (\d{4}-\d\d-\d\d)\)$/))) return 'طلب إيجار جديد من ' + m[1] + ' لمركبتك ' + m[2] + ' (' + m[3] + ' إلى ' + m[4] + ')';
        if ((m = key.match(/^(\S+) changed the pickup point for your (.+)\.$/))) return m[1] + ' غيّر نقطة الاستلام لمركبتك ' + m[2] + '.';
        if ((m = key.match(/^(\S+) changed the return point for your (.+)\.$/))) return m[1] + ' غيّر نقطة الإرجاع لمركبتك ' + m[2] + '.';
        if ((m = key.match(/^Your request for the (.+) was declined \(it was rented to someone else\)$/))) return 'تم رفض طلبك لمركبة ' + m[1] + ' (تم تأجيرها لشخص آخر)';
        if ((m = key.match(/^Your request for the (.+) was accepted\. The vehicle is yours for the agreed dates\.$/))) return 'تم قبول طلبك لمركبة ' + m[1] + '. المركبة لك خلال التواريخ المتفق عليها.';
        if ((m = key.match(/^Your request for the (.+?) was declined(?: \(reason: (.+)\))?\. You can ask again in (\d+) minutes\.$/))) return 'تم رفض طلبك لمركبة ' + m[1] + (m[2] ? ' (السبب: ' + m[2] + ')' : '') + '. يمكنك الطلب مجدداً بعد ' + m[3] + ' دقيقة.';
        if ((m = key.match(/^(\S+) asked for (an early return|a late return|a return) of your (.+)\. Confirm it and set any fee\.$/))) return m[1] + ' طلب ' + ({ 'an early return': 'إرجاعاً مبكراً', 'a late return': 'إرجاعاً متأخراً', 'a return': 'إرجاع' })[m[2]] + ' لمركبتك ' + m[3] + '. أكّد الإرجاع وحدد أي رسوم.';
        if ((m = key.match(/^(\S+) asked to extend the rental of your (.+) until (\d{4}-\d\d-\d\d) \(\+(\d+) days?\)\.$/))) return m[1] + ' طلب تمديد إيجار مركبتك ' + m[2] + ' حتى ' + m[3] + ' (+' + m[4] + (m[4] === '1' ? ' يوم' : ' أيام') + ').';
        if ((m = key.match(/^Your extension request for the (.+) was accepted\. New end date: (\d{4}-\d\d-\d\d)$/))) return 'تم قبول طلب التمديد لمركبة ' + m[1] + '. تاريخ النهاية الجديد: ' + m[2];
        if ((m = key.match(/^Your extension request for the (.+) was declined\.$/))) return 'تم رفض طلب التمديد لمركبة ' + m[1] + '.';
        if ((m = key.match(/^The owner confirmed the return of the (.+?)\.(?: Fee set by the owner: SAR ([\d.,]+)\.| No extra fee\.)$/))) return 'أكّد المالك إرجاع مركبة ' + m[1] + '.' + (m[2] ? ' الرسوم التي حددها المالك: ' + m[2] + ' ريال.' : ' لا توجد رسوم إضافية.');
        if ((m = key.match(/^Current email: (.+)$/))) return 'البريد الحالي: ' + m[1];
        if ((m = key.match(/^📍 (.+)$/))) return '📍 ' + (PHRASES_AR.hasOwnProperty(m[1]) ? PHRASES_AR[m[1]] : (patternAr(m[1]) || m[1]));
        if ((m = key.match(/^(\d+) vehicles?( match your search| available)?$/))) {
            var one = m[1] === '1', tail = m[2] ? (m[2].indexOf('match') >= 0 ? (one ? ' مطابقة لبحثك' : ' مطابقة لبحثك') : ' متاحة') : '';
            var n = Number(m[1]);
            return (one ? 'مركبة واحدة' : n === 2 ? 'مركبتان' : n >= 3 && n <= 10 ? m[1] + ' مركبات' : m[1] + ' مركبة') + tail;
        }
        if ((m = key.match(/^SAR ([\d.,]+)(?: \/ day)?$/))) return m[1] + (/\/ day$/.test(key) ? ' ريال / اليوم' : ' ريال');
        if ((m = key.match(/^([\d.,]+) km$/))) return m[1] + ' كم';
        if ((m = key.match(/^(\d{1,2}) (Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec) (\d{4})$/))) {
            var mons = { Jan: 'يناير', Feb: 'فبراير', Mar: 'مارس', Apr: 'أبريل', May: 'مايو', Jun: 'يونيو', Jul: 'يوليو', Aug: 'أغسطس', Sep: 'سبتمبر', Oct: 'أكتوبر', Nov: 'نوفمبر', Dec: 'ديسمبر' };
            return m[1] + ' ' + mons[m[2]] + ' ' + m[3];
        }
        if ((m = key.match(/^(.+) (Road|Street)$/)) && STREET_NAMES.hasOwnProperty(m[1])) return (m[2] === 'Road' ? 'طريق ' : 'شارع ') + STREET_NAMES[m[1]];
        if (key.indexOf(', ') > 0 && key.length < 80) {
            var cp = key.split(', '), cc = false;
            var co = cp.map(function (x) { if (PHRASES_AR.hasOwnProperty(x)) { cc = true; return PHRASES_AR[x]; } return x; });
            if (cc) return co.join('، ');
        }
        if ((m = key.match(/^Comments \((\d+)\)$/))) return 'التعليقات (' + m[1] + ')';
        if ((m = key.match(/^(\d{1,2}) (Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec) (\d{4}), (\d{2}:\d{2})$/))) {
            var mon = { Jan: 'يناير', Feb: 'فبراير', Mar: 'مارس', Apr: 'أبريل', May: 'مايو', Jun: 'يونيو', Jul: 'يوليو', Aug: 'أغسطس', Sep: 'سبتمبر', Oct: 'أكتوبر', Nov: 'نوفمبر', Dec: 'ديسمبر' };
            return m[1] + ' ' + mon[m[2]] + ' ' + m[3] + '، ' + m[4];
        }
        if ((m = key.match(/^(\d+) days? left(?: \(ends (.+)\))?$/)))
            return 'باقي ' + m[1] + (m[1] === '1' ? ' يوم' : ' أيام') + (m[2] ? ' (ينتهي ' + m[2] + ')' : '');
        if ((m = key.match(/^Overdue by (\d+) days?(?: \(ends (.+)\))?$/)))
            return 'متأخرة ' + m[1] + (m[1] === '1' ? ' يوم' : ' أيام') + (m[2] ? ' (ينتهي ' + m[2] + ')' : '');
        if ((m = key.match(/^Extension requested until (.+)$/))) return 'تم طلب التمديد حتى ' + m[1];
        if ((m = key.match(/^([A-Za-z ]+): (.+)$/)) && ATTR_NAMES.hasOwnProperty(m[1]))
            return ATTR_NAMES[m[1]] + ': ' + valAr(m[2]);
        if (key.indexOf(' · ') > 0) {
            var parts = key.split(' · '), changed = false;
            var out = parts.map(function (x) { var t = partAr(x); if (t !== null) { changed = true; return t; } return x; });
            if (changed) return out.join(' · ');
        }
        return null;
    }
    // For browser pop-up dialogs (confirm / prompt / alert), which the page translator cannot reach.
    window.GoRentTr = function (text) {
        try {
            if (savedLanguage() !== 'ar') return text;
            var k = String(text).trim().replace(/\s+/g, ' ');
            if (PHRASES_AR.hasOwnProperty(k)) return PHRASES_AR[k];
            var p = patternAr(k);
            return p !== null && p !== undefined ? p : text;
        } catch (e) { return text; }
    };
    var TEXT_ORIG = new WeakMap();
    var ATTR_ORIG = new WeakMap();
    var translating = false;
    function padded(orig, t) { var m = orig.match(/^(\s*)([\s\S]*?)(\s*)$/); return m[1] + t + m[3]; }
    function phraseNode(node, lang) {
        var orig = TEXT_ORIG.has(node) ? TEXT_ORIG.get(node) : node.nodeValue;
        var key = orig.trim().replace(/\s+/g, ' '); // text that wraps over several lines in the HTML still matches
        var tr = null;
        if (lang === 'ar') tr = PHRASES_AR.hasOwnProperty(key) ? PHRASES_AR[key] : (key ? patternAr(key) : null);
        if (tr !== null) {
            if (!TEXT_ORIG.has(node)) TEXT_ORIG.set(node, orig);
            node.nodeValue = padded(orig, tr);
        } else if (lang === 'en' && TEXT_ORIG.has(node)) {
            node.nodeValue = TEXT_ORIG.get(node); TEXT_ORIG.delete(node);
        }
    }
    function phraseTree(root, lang) {
        if (!root) return;
        translating = true;
        try {
            if (root.nodeType === 3) { phraseNode(root, lang); return; }
            var walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, {
                acceptNode: function (n) {
                    var p = n.parentNode && n.parentNode.nodeName;
                    return (p === 'SCRIPT' || p === 'STYLE' || p === 'TEXTAREA') ? NodeFilter.FILTER_REJECT : NodeFilter.FILTER_ACCEPT;
                }
            });
            var n; while ((n = walker.nextNode())) phraseNode(n, lang);
            if (root.querySelectorAll) {
                root.querySelectorAll('[placeholder],[title],[aria-label]').forEach(function (el) {
                    ['placeholder', 'title', 'aria-label'].forEach(function (a) {
                        if (!el.hasAttribute(a) || el.hasAttribute('data-i18n-' + a)) return;
                        var store = ATTR_ORIG.get(el) || {}; var orig = store[a] !== undefined ? store[a] : el.getAttribute(a);
                        if (lang === 'ar' && PHRASES_AR.hasOwnProperty(orig.trim())) { store[a] = orig; ATTR_ORIG.set(el, store); el.setAttribute(a, PHRASES_AR[orig.trim()]); }
                        else if (lang === 'en' && store[a] !== undefined) { el.setAttribute(a, store[a]); delete store[a]; }
                    });
                });
            }
        } finally { translating = false; if (phraseObserver) phraseObserver.takeRecords(); }
    }
    function phraseAll(lang) { phraseTree(document.body, lang); }
    var observerStarted = false;
    var phraseObserver = null;
    function startObserver() {
        if (observerStarted || !window.MutationObserver) return;
        observerStarted = true;
        phraseObserver = new MutationObserver(function (muts) {
            if (translating || current !== 'ar') return;
            muts.forEach(function (m) {
                if (m.type === 'characterData') { TEXT_ORIG.delete(m.target); phraseTree(m.target, 'ar'); }
                else m.addedNodes.forEach(function (n) { phraseTree(n, 'ar'); });
            });
        });
        phraseObserver.observe(document.body, { childList: true, subtree: true, characterData: true });
    }

    var current = savedLanguage();
    applyToDocument(current); // runs right away, so the direction is correct before the page paints

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () { applyToPage(current); phraseAll(current); startObserver(); });
    } else {
        applyToPage(current); phraseAll(current); startObserver();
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
        phraseAll(current);
    });
})();
