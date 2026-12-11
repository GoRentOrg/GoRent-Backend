package com.gorent.gorent.DTOs;

import com.gorent.gorent.entity.User.AccountStatus;
import com.gorent.gorent.entity.User.UserRole;

public record UserData(
    Long userId,
    String username,
    String email,
    String nickname,
    String firstName,
    String lastName,
    String phone,
    Integer failedLoginCount,
    AccountStatus accountStatus,
    UserRole userRole,
    String city,
    String street,
    Boolean twoFactorEnabled,
    Boolean showLocation,
    Boolean showEmail,
    Boolean showPhone,
    Boolean showRealName,
    Boolean showDob,
    Integer vehicleCount
) {

}
