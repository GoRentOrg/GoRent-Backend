

import {
  apiRequest,
  setCurrentSession,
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
    'doc.title': 'GoRent - Driver Sign In',
    'login.heading': 'Sign In to GoRent',
    'login.subtitle': 'Access your vehicles, digital Bluetooth car keys, and rental trip receipts.',
    'login.step1.title': 'Credentials',
    'login.step2.title': '2FA Verification',
    'login.username.label': 'Username',
    'login.username.placeholder': 'Enter your username',
    'login.password.label': 'Password',
    'login.password.placeholder': 'Enter your password',
    'login.forgot': 'Forgot password?',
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
    'login.modal.title': 'Reset Your Password',
    'login.modal.desc': 'Enter your registered GoRent email address to request password assistance.',
    'login.modal.emailLabel': 'Account Email',
    'login.modal.emailPlaceholder': 'name@example.com',
    'login.modal.submit': 'Submit Request',
    'login.err.username': 'Please enter your username.',
    'login.err.password': 'Please enter your password.',
    'login.err.credentials': 'Invalid username or password.',
    'login.err.otpFormat': 'Please enter a valid 6-digit verification code.',
    'login.err.otpInvalid': 'Invalid or expired verification code. Please try again.',
    'login.err.resend': 'Unable to resend OTP right now.',
    'login.err.cancel': 'Unable to cancel login cleanly.',
    'login.err.email': 'Please enter a valid email address.',
    'login.msg.2fa': 'Two-factor authentication is enabled. Enter the 6-digit OTP code.',
    'login.msg.success': 'Login successful! Redirecting...',
    'login.msg.verified': 'Verification successful! Redirecting...',
    'login.msg.toastSuccess': 'Signed in successfully!',
    'login.msg.resent': 'A new 6-digit OTP has been sent.',
    'login.msg.resetInfo': 'Password reset requires backend email reset support. Please contact support or try signing in.',
    'login.loading.login': 'Logging in...',
    'login.loading.verify': 'Verifying...',
    'login.loading.resend': 'Resending...',
    'login.loading.cancel': 'Cancelling...',
    'login.resendCountdown': 'Resend ({sec}s)',
  },
  ar: {
    'doc.title': 'جو رينت - تسجيل الدخول',
    'login.heading': 'تسجيل الدخول إلى جو رينت',
    'login.subtitle': 'الوصول إلى سياراتك، مفاتيح البلوتوث الرقمية، وفواتير رحلاتك.',
    'login.step1.title': 'بيانات الدخول',
    'login.step2.title': 'التحقق الثنائي (OTP)',
    'login.username.label': 'اسم المستخدم',
    'login.username.placeholder': 'أدخل اسم المستخدم',
    'login.password.label': 'كلمة المرور',
    'login.password.placeholder': 'أدخل كلمة المرور',
    'login.forgot': 'نسيت كلمة المرور؟',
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
    'login.modal.title': 'إعادة تعيين كلمة المرور',
    'login.modal.desc': 'أدخل بريدك الإلكتروني المسجل في جو رينت لطلب المساعدة في إعادة تعيين كلمة المرور.',
    'login.modal.emailLabel': 'البريد الإلكتروني للحساب',
    'login.modal.emailPlaceholder': 'name@example.com',
    'login.modal.submit': 'إرسال الطلب',
    'login.err.username': 'يرجى إدخال اسم المستخدم.',
    'login.err.password': 'يرجى إدخال كلمة المرور.',
    'login.err.credentials': 'اسم المستخدم أو كلمة المرور غير صحيحة.',
    'login.err.otpFormat': 'يرجى إدخال رمز تحقق صحيح مكون من 6 أرقام.',
    'login.err.otpInvalid': 'رمز التحقق غير صحيح أو منتهي الصلاحية. يرجى المحاولة مرة أخرى.',
    'login.err.resend': 'تعذر إعادة إرسال الرمز حالياً.',
    'login.err.cancel': 'تعذر إلغاء تسجيل الدخول.',
    'login.err.email': 'يرجى إدخال بريد إلكتروني صحيح.',
    'login.msg.2fa': 'التحقق بخطوتين مفعل. أدخل رمز التحقق المكون من 6 أرقام.',
    'login.msg.success': 'تم تسجيل الدخول بنجاح! جاري التحويل...',
    'login.msg.verified': 'تم التحقق بنجاح! جاري التحويل...',
    'login.msg.toastSuccess': 'تم تسجيل الدخول بنجاح!',
    'login.msg.resent': 'تم إرسال رمز تحقق جديد مكون من 6 أرقام.',
    'login.msg.resetInfo': 'إعادة تعيين كلمة المرور تتطلب دعم الخادم للبريد الإلكتروني. يرجى التواصل مع الدعم أو المحاولة لاحقاً.',
    'login.loading.login': 'جاري تسجيل الدخول...',
    'login.loading.verify': 'جاري التحقق...',
    'login.loading.resend': 'جاري الإرسال...',
    'login.loading.cancel': 'جاري الإلغاء...',
    'login.resendCountdown': 'إعادة الإرسال ({sec}ث)',
  },
});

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
  let currentStep = 1;
  let isSubmitting = false;
  let pendingUsername = '';
  let resendTimerId = null;
  let resendRemaining = 0;

  // DOM Elements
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

  // Forgot Password Modal Elements
  const forgotBtn = document.getElementById('forgot-btn');
  const forgotModal = document.getElementById('forgot-modal');
  const closeForgotModal = document.getElementById('close-forgot-modal');
  const forgotForm = document.getElementById('forgot-form');
  const resetEmailInput = document.getElementById('reset-email');
  const resetAlert = document.getElementById('reset-alert');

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

  document.addEventListener('gorent:langchange', () => {
    updateResendButtonText();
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
      togglePasswordBtn.setAttribute('aria-label', isPassword ? 'Hide password' : 'Show password');
    });
  }

  // =========================================================================
  // STEP 1: Username & Password -> POST /api/account/login
  // =========================================================================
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

  // =========================================================================
  // STEP 2: 2FA Verification -> Verify, Resend, Cancel
  // =========================================================================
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
      } catch (err) {
        showAlert(alertContainer, err.message || t('login.err.cancel'), 'error');
      } finally {
        stopResendCooldown();
        pendingUsername = '';
        if (otpCodeInput) {
          otpCodeInput.value = '';
          clearFieldError(otpCodeInput);
        }
        showStep(1);
        isSubmitting = false;
        setButtonLoading(cancelOtpBtn, false);
      }
    });
  }

  // Forgot Password Modal
  if (forgotBtn && forgotModal) {
    forgotBtn.addEventListener('click', () => {
      forgotModal.style.display = 'flex';
      if (resetAlert) resetAlert.innerHTML = '';
      if (resetEmailInput && usernameInput && usernameInput.value.includes('@')) {
        resetEmailInput.value = usernameInput.value.trim();
      }
    });
  }

  if (closeForgotModal && forgotModal) {
    closeForgotModal.addEventListener('click', () => {
      forgotModal.style.display = 'none';
    });
  }

  if (forgotForm) {
    forgotForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const targetEmail = resetEmailInput ? resetEmailInput.value.trim() : '';
      if (!targetEmail || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(targetEmail)) {
        showAlert(resetAlert, t('login.err.email'), 'error');
        return;
      }
      showAlert(resetAlert, t('login.msg.resetInfo'), 'info');
    });
  }
});
