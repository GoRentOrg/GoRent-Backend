package com.gorent.gorent.entity;

/** Settings-page payload: identity + all toggles, nothing else. */
public record UserSettingsRecord(
        Long userId,
        String username,
        String email,
        boolean twoFactorEnabled,
        boolean showRealName,
        boolean showLocation,
        boolean showEmail,
        boolean showPhone,
        boolean autoRentOnReturn
) { }