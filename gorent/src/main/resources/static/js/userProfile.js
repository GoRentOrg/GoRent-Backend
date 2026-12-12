/**
 * GoRent User Profile Page Script
 * - Renders "My Profile" (authenticated owner, unrestricted) and "Other Users' Profiles" (strictly privacy-filtered).
 * - In Spring Boot Thymeleaf runtime, preserves server-rendered values and delegates user switches via ?user= or API.
 * - In Static/Vite preview, loads live data from server-side /api/profile/* endpoints where private fields are stripped before sending.
 * - Full EN (LTR) / AR (RTL) localization and Light/Dark theme synchronization via appShared.js.
 */

import {
  apiRequest,
  getCurrentLanguage,
  isStaticTemplatePreview,
  registerTranslations,
  t,
} from './appShared.js';

registerTranslations({
  en: {
    'doc.title': 'GoRent - User Profile',
    'userProfile.heading': 'User Profile',
    'userProfile.subtitle':
      "Review your full account details alongside how other GoRent members' profiles appear based on their privacy settings.",
    'userProfile.myTitle': 'My Profile',
    'userProfile.myCaption': 'Authenticated account · All personal details are visible to you',
    'userProfile.managePrivacy': 'Privacy Settings',
    'userProfile.otherTitle': "Other Users' Profiles",
    'userProfile.otherCaption': "Displays only fields allowed by the profile owner's privacy settings",
    'userProfile.selectUser': 'Select User',
    'userProfile.selfPreviewLabel': 'Public view of my profile (as others see it)',
    'userProfile.namePrivate': 'Full name hidden by privacy settings',
    'userProfile.privateField': 'Hidden by privacy settings',
    'userProfile.field.email': 'Email',
    'userProfile.field.phone': 'Phone Number',
    'userProfile.field.dob': 'Date of Birth',
    'userProfile.field.verification': 'Verification Status',
    'userProfile.field.joined': 'Joined',
    'userProfile.field.location': 'Location',
    'userProfile.status.verified': 'Verified',
    'userProfile.status.pending': 'Pending Verification',
    'userProfile.status.unverified': 'Unverified',
    'userProfile.loadError': 'Unable to load profile data right now. Please try again.',
  },
  ar: {
    'doc.title': 'جو رينت - الملف الشخصي للمستخدم',
    'userProfile.heading': 'الملف الشخصي للمستخدم',
    'userProfile.subtitle':
      'استعرض جميع بيانات حسابك الشخصية إلى جانب كيفية ظهور ملفات المستخدمين الآخرين وفق إعدادات الخصوصية الخاصة بهم.',
    'userProfile.myTitle': 'ملفي الشخصي',
    'userProfile.myCaption': 'الحساب المسجل · تظهر جميع بياناتك الشخصية لك دون قيود',
    'userProfile.managePrivacy': 'إعدادات الخصوصية',
    'userProfile.otherTitle': 'ملفات المستخدمين الآخرين',
    'userProfile.otherCaption': 'يعرض فقط الحقول المسموح بها حسب إعدادات خصوصية صاحب الملف',
    'userProfile.selectUser': 'اختر مستخدماً',
    'userProfile.selfPreviewLabel': 'معاينة ملفي للآخرين (حسب إعدادات الخصوصية)',
    'userProfile.namePrivate': 'الاسم الكامل مخفي حسب إعدادات الخصوصية',
    'userProfile.privateField': 'مخفي حسب إعدادات الخصوصية',
    'userProfile.field.email': 'البريد الإلكتروني',
    'userProfile.field.phone': 'رقم الجوال',
    'userProfile.field.dob': 'تاريخ الميلاد',
    'userProfile.field.verification': 'حالة التوثيق',
    'userProfile.field.joined': 'تاريخ الانضمام',
    'userProfile.field.location': 'الموقع',
    'userProfile.status.verified': 'موثق',
    'userProfile.status.pending': 'قيد المراجعة',
    'userProfile.status.unverified': 'غير موثق',
    'userProfile.loadError': 'تعذر تحميل بيانات الملف الشخصي حالياً. يرجى المحاولة مرة أخرى.',
  },
});

function formatStatusLabel(status) {
  const normalized = String(status || '').toUpperCase();
  if (normalized === 'VERIFIED') return { text: t('userProfile.status.verified'), cls: 'status-verified' };
  if (normalized === 'PENDING') return { text: t('userProfile.status.pending'), cls: 'status-pending' };
  return { text: t('userProfile.status.unverified'), cls: 'status-unverified' };
}

function formatDisplayDate(isoDate) {
  if (!isoDate) return '';
  const parsed = new Date(`${isoDate}T00:00:00`);
  if (Number.isNaN(parsed.getTime())) return isoDate;
  const lang = getCurrentLanguage();
  try {
    return new Intl.DateTimeFormat(lang === 'ar' ? 'ar-SA-u-nu-latn' : 'en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    }).format(parsed);
  } catch {
    return isoDate;
  }
}

function computeInitials(primary, fallback) {
  const source = (primary || fallback || 'GR').trim();
  const parts = source.split(/\s+/).filter(Boolean);
  if (parts.length > 1) {
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }
  return source.slice(0, 2).toUpperCase();
}

function renderStatusCell(cellEl, status) {
  if (!cellEl) return;
  cellEl.textContent = '';
  const { text, cls } = formatStatusLabel(status);
  const span = document.createElement('span');
  span.className = `status-text ${cls}`;
  span.textContent = text;
  cellEl.appendChild(span);
}

function renderPrivacyCell(cellEl, value, options = {}) {
  if (!cellEl) return;
  const { ltr = false, tabular = false } = options;
  cellEl.textContent = '';

  const span = document.createElement('span');
  if (value !== undefined && value !== null && String(value).trim() !== '') {
    if (ltr) {
      span.setAttribute('dir', 'ltr');
      span.classList.add('bidi-ltr');
    }
    if (tabular) {
      span.classList.add('tabular-value');
    }
    span.textContent = String(value);
  } else {
    span.className = 'privacy-hidden-text';
    span.textContent = t('userProfile.privateField');
  }
  cellEl.appendChild(span);
}

document.addEventListener('DOMContentLoaded', async () => {
  const staticMode = isStaticTemplatePreview();

  const otherUserSelect = document.getElementById('other-user-select');
  const otherErrorBanner = document.getElementById('other-profile-error');

  // My Profile elements
  const myAvatarEl = document.getElementById('my-avatar');
  const myFullnameEl = document.getElementById('my-fullname');
  const myNicknameEl = document.getElementById('my-nickname');
  const myUsernameEl = document.getElementById('my-username');
  const myEmailCell = document.getElementById('my-email-cell');
  const myPhoneCell = document.getElementById('my-phone-cell');
  const myDobCell = document.getElementById('my-dob-cell');
  const myVerificationCell = document.getElementById('my-verification-cell');
  const myJoinedCell = document.getElementById('my-joined-cell');
  const myLocationCell = document.getElementById('my-location-cell');

  // Other Users' Profile elements
  const otherAvatarEl = document.getElementById('other-avatar');
  const otherIdentityMeta = document.getElementById('other-identity-meta');
  const otherEmailCell = document.getElementById('other-email-cell');
  const otherPhoneCell = document.getElementById('other-phone-cell');
  const otherDobCell = document.getElementById('other-dob-cell');
  const otherVerificationCell = document.getElementById('other-verification-cell');
  const otherJoinedCell = document.getElementById('other-joined-cell');
  const otherLocationCell = document.getElementById('other-location-cell');

  let cachedMyProfile = null;
  let cachedOtherUsers = [];
  let cachedOtherProfile = null;
  let selectedTargetUsername = new URLSearchParams(window.location.search).get('user') || '';

  function renderMyProfile(profile) {
    if (!profile) return;
    const fullName = profile.fullName || [profile.fname, profile.lname].filter(Boolean).join(' ').trim();
    if (myAvatarEl) myAvatarEl.textContent = computeInitials(fullName, profile.nickname || profile.username);
    if (myFullnameEl) myFullnameEl.textContent = fullName;
    if (myNicknameEl) myNicknameEl.textContent = profile.nickname || '';
    if (myUsernameEl) myUsernameEl.textContent = profile.username ? `@${profile.username}` : '';
    if (myEmailCell) myEmailCell.textContent = profile.email || '';
    if (myPhoneCell) myPhoneCell.textContent = profile.phoneNumber || '';
    if (myDobCell) myDobCell.textContent = formatDisplayDate(profile.dob);
    renderStatusCell(myVerificationCell, profile.verificationStatus);
    if (myJoinedCell) myJoinedCell.textContent = formatDisplayDate(profile.joinedDate);
    if (myLocationCell) {
      myLocationCell.textContent = [profile.street, profile.city].filter(Boolean).join(', ');
    }
  }

  function renderOtherUsersSelect(users, currentTarget) {
    if (!otherUserSelect) return;
    otherUserSelect.innerHTML = '';
    users.forEach((u) => {
      const opt = document.createElement('option');
      opt.value = u.username;
      opt.textContent = u.isSelf
        ? t('userProfile.selfPreviewLabel')
        : `${u.nickname} (@${u.username})`;
      if (u.username === currentTarget) opt.selected = true;
      otherUserSelect.appendChild(opt);
    });
  }

  function renderOtherProfile(profile) {
    if (!profile) return;
    const hasVisibleFullName = Boolean(profile.visibility && profile.visibility.fullName && profile.fullName);

    if (otherAvatarEl) {
      otherAvatarEl.textContent = computeInitials(
        hasVisibleFullName ? profile.fullName : null,
        profile.nickname || profile.username
      );
    }

    if (otherIdentityMeta) {
      otherIdentityMeta.innerHTML = '';

      if (hasVisibleFullName) {
        const h3 = document.createElement('h3');
        h3.id = 'other-fullname';
        h3.className = 'profile-fullname';
        h3.textContent = profile.fullName;
        otherIdentityMeta.appendChild(h3);
      } else {
        const hiddenNote = document.createElement('p');
        hiddenNote.id = 'other-fullname-private';
        hiddenNote.className = 'privacy-hidden-note';
        hiddenNote.textContent = t('userProfile.namePrivate');
        otherIdentityMeta.appendChild(hiddenNote);
      }

      const nickDiv = document.createElement('div');
      nickDiv.id = 'other-nickname';
      nickDiv.className = 'profile-nickname';
      nickDiv.textContent = profile.nickname || '';
      otherIdentityMeta.appendChild(nickDiv);

      const userDiv = document.createElement('div');
      userDiv.id = 'other-username';
      userDiv.className = 'profile-username bidi-ltr';
      userDiv.setAttribute('dir', 'ltr');
      userDiv.textContent = profile.username ? `@${profile.username}` : '';
      otherIdentityMeta.appendChild(userDiv);
    }

    const vis = profile.visibility || {};
    renderPrivacyCell(otherEmailCell, vis.email ? profile.email : null, { ltr: true });
    renderPrivacyCell(otherPhoneCell, vis.phoneNumber ? profile.phoneNumber : null, { ltr: true, tabular: true });
    renderPrivacyCell(otherDobCell, vis.dob ? formatDisplayDate(profile.dob) : null, { tabular: true });
    renderStatusCell(otherVerificationCell, profile.verificationStatus);
    if (otherJoinedCell) otherJoinedCell.textContent = formatDisplayDate(profile.joinedDate);

    const locationText =
      vis.location && (profile.street || profile.city)
        ? [profile.street, profile.city].filter(Boolean).join(', ')
        : null;
    renderPrivacyCell(otherLocationCell, locationText);
  }

  async function loadOtherUserProfile(username) {
    if (!username) return;
    if (otherErrorBanner) {
      otherErrorBanner.style.display = 'none';
      otherErrorBanner.textContent = '';
    }
    try {
      const suffix = cachedMyProfile && username === cachedMyProfile.username ? '?asPublic=1' : '';
      const { data } = await apiRequest(`/api/profile/view/${encodeURIComponent(username)}${suffix}`, {
        method: 'GET',
      });
      cachedOtherProfile = data.profile;
      renderOtherProfile(cachedOtherProfile);
    } catch (err) {
      if (otherErrorBanner) {
        otherErrorBanner.textContent = (err && err.message) || t('userProfile.loadError');
        otherErrorBanner.style.display = 'flex';
      }
    }
  }

  if (!staticMode) {
    // Spring Boot Thymeleaf runtime: clean navigation when selecting another user's profile
    if (otherUserSelect) {
      otherUserSelect.addEventListener('change', () => {
        const chosen = otherUserSelect.value;
        if (!chosen) return;
        const url = new URL(window.location.href);
        url.searchParams.set('user', chosen);
        window.location.href = `${url.pathname}${url.search}`;
      });
    }
    return;
  }

  // Static / Vite Dev Preview mode: fetch strictly projected data from /api/profile/*
  try {
    const [meRes, usersRes] = await Promise.all([
      apiRequest('/api/profile/me', { method: 'GET' }),
      apiRequest('/api/profile/users', { method: 'GET' }),
    ]);

    cachedMyProfile = meRes.data.profile;
    cachedOtherUsers = usersRes.data.users || [];

    renderMyProfile(cachedMyProfile);

    const firstNonSelf = cachedOtherUsers.find((u) => !u.isSelf);
    if (!selectedTargetUsername || !cachedOtherUsers.some((u) => u.username === selectedTargetUsername)) {
      selectedTargetUsername = firstNonSelf ? firstNonSelf.username : (cachedMyProfile && cachedMyProfile.username) || '';
    }

    renderOtherUsersSelect(cachedOtherUsers, selectedTargetUsername);
    if (selectedTargetUsername) {
      await loadOtherUserProfile(selectedTargetUsername);
    }
  } catch (err) {
    if (otherErrorBanner) {
      otherErrorBanner.textContent = (err && err.message) || t('userProfile.loadError');
      otherErrorBanner.style.display = 'flex';
    }
  }

  if (otherUserSelect) {
    otherUserSelect.addEventListener('change', () => {
      selectedTargetUsername = otherUserSelect.value;
      const url = new URL(window.location.href);
      if (selectedTargetUsername) {
        url.searchParams.set('user', selectedTargetUsername);
      } else {
        url.searchParams.delete('user');
      }
      window.history.replaceState({}, '', `${url.pathname}${url.search}`);
      void loadOtherUserProfile(selectedTargetUsername);
    });
  }

  document.addEventListener('gorent:langchange', () => {
    if (cachedMyProfile) renderMyProfile(cachedMyProfile);
    if (cachedOtherUsers.length > 0) renderOtherUsersSelect(cachedOtherUsers, selectedTargetUsername);
    if (cachedOtherProfile) renderOtherProfile(cachedOtherProfile);
  });
});
