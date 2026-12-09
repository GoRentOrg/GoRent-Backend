

import {
  apiRequest,
  showAlert,
  clearAlert,
  showFieldError,
  clearFieldError,
  setButtonLoading,
  showToast,
  registerTranslations,
  t,
} from '/js/shared.js';

registerTranslations({
  en: {
    'doc.title': 'GoRent - Driver Registration',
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
    'reg.step3.desc': 'Provide your personal details, city and street, and account password.',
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
    'reg.heading': 'إنشاء حساب سائق',
    'reg.subtitle': 'أكمل خطوات التحقق الثلاث أدناه لتفعيل حسابك في جو رينت.',
    'reg.step1.caption': 'الخطوة 1',
    'reg.step1.shortTitle': 'بيانات الحساب',
    'reg.step2.caption': 'الخطوة 2',
    'reg.step2.shortTitle': 'رمز التحقق',
    'reg.step3.caption': 'الخطوة 3',
    'reg.step3.shortTitle': 'تفاصيل الملف',
    'reg.step1.heading': '1. اختر اسم المستخدم والبريد الإلكتروني',
    'reg.step1.desc': 'سنرسل رمز تحقق مكون من 6 أرقام (OTP) إلى بريدك الإلكتروني.',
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
    'reg.step3.desc': 'أدخل بياناتك الشخصية، المدينة والشارع، وكلمة المرور.',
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
});

document.addEventListener('DOMContentLoaded', () => {
  // Sequential step guards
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

  // DOM Elements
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
  const citySelect = document.getElementById('city');
  const streetSelect = document.getElementById('street');
  const passwordInput = document.getElementById('password');
  const togglePasswordBtn = document.getElementById('toggle-password');
  const strengthBars = document.querySelectorAll('.strength-bar');
  const strengthText = document.getElementById('strength-text');
  const step3SubmitBtn = document.getElementById('step-3-submit-btn');
  const cancelStep3Btn = document.getElementById('cancel-step-3-btn');

  const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

const headers = { "Content-Type": "application/json" };
if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

  if (dobInput) {
    dobInput.max = new Date().toISOString().split('T')[0];
  }

  // Extract Thymeleaf-rendered cities & streets (supports both th:each DOM options and th:inline="javascript")
  const allStreets = [];

  function initThymeleafCityStreet() {
    if (citySelect) {
      Array.from(citySelect.options).forEach((opt) => {
        if (opt.hasAttribute('th:each')) {
          opt.remove();
        }
      });

      const hasRenderedCities = Array.from(citySelect.options).some((opt) => opt.value !== '');
      if (!hasRenderedCities && Array.isArray(window.__THYMELEAF_CITIES__)) {
        window.__THYMELEAF_CITIES__.forEach((city) => {
          if (city && city.id !== undefined && city.name !== undefined) {
            const opt = document.createElement('option');
            opt.value = String(city.id);
            opt.textContent = String(city.name);
            citySelect.appendChild(opt);
          }
        });
      }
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

      if (allStreets.length === 0 && Array.isArray(window.__THYMELEAF_STREETS__)) {
        window.__THYMELEAF_STREETS__.forEach((street) => {
          if (street && street.id !== undefined && street.name !== undefined && street.cityId !== undefined) {
            allStreets.push({
              id: String(street.id),
              name: String(street.name),
              cityId: String(street.cityId),
            });
          }
        });
      }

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

  document.addEventListener('gorent:langchange', () => {
    updateResendButtonText();
    updatePasswordStrength();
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
        headers
      });
    } catch (err) {
      showAlert(alertContainer, err.message || t('reg.err.cancel'), 'error');
    } finally {
      stopResendCooldown();
      step1Completed = false;
      otpVerified = false;
      state.username = '';
      state.email = '';

      if (otpCodeInput) {
        otpCodeInput.value = '';
        clearFieldError(otpCodeInput);
      }
      if (step3Form) {
        step3Form.reset();
        populateStreetsForCity('');
        updatePasswordStrength();
      }
      goToStep(1);
      isSubmitting = false;
      setButtonLoading(triggerButton, false);
    }
  }

  [usernameInput, emailInput, otpCodeInput, fnameInput, lnameInput, dobInput, citySelect, streetSelect, passwordInput]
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
      togglePasswordBtn.setAttribute('aria-label', isPassword ? 'Hide password' : 'Show password');
    });
  }

  if (passwordInput) {
    passwordInput.addEventListener('input', updatePasswordStrength);
  }

  // =========================================================================
  // STEP 1: Start Registration -> POST /api/account/register/start
  // =========================================================================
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
          headers,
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

  // =========================================================================
  // STEP 2: 6-Digit Email OTP -> Verify, Resend, Cancel
  // =========================================================================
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
          headers,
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
          headers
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

  // =========================================================================
  // STEP 3: Finish Registration -> POST /api/account/register/finish, Cancel
  // =========================================================================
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
      const cityId = citySelect ? citySelect.value.trim() : '';
      const streetId = streetSelect ? streetSelect.value.trim() : '';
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

      if (!cityId) {
        showFieldError(citySelect, t('reg.err.city'));
        valid = false;
      }

      const parsedStreetId = Number(streetId);
      if (!streetId || !Number.isInteger(parsedStreetId) || parsedStreetId <= 0) {
        showFieldError(streetSelect, t('reg.err.street'));
        valid = false;
      }

      if (!password || password.length < 8) {
        showFieldError(passwordInput, t('reg.err.password'));
        valid = false;
      }

      if (!valid) return;

      isSubmitting = true;
      setButtonLoading(step3SubmitBtn, true, t('reg.loading.finish'));

      // Only the street ID (Long) is sent back as `location`; `city` acts as the UI filter.
      const payload = {
        fname,
        lname,
        password,
        location: parsedStreetId,
        dob,
      };

      try {
        const { data } = await apiRequest('/api/account/register/finish', {
          method: 'POST',
          headers,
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
