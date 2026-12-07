package com.gorent.gorent.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Full user snapshot, all references flattened to ids/names. */
public record UserDetails(
        Long userId,
        String username,
        String email,
        String nickname,
        String firstName,
        String lastName,
        LocalDate dob,
        String phone,
        String accountStatus,      // enum name as String
        String userRole,           // enum name as String
        String streetName,         // flattened from Street entity
        Long streetId,
        String cityName,           // flattened through Street -> City
        Long cityId,
        boolean twoFactorEnabled,
        boolean showRealName,
        boolean showLocation,
        boolean showEmail,
        boolean showPhone,
        boolean autoRentOnReturn,
        LocalDateTime createdAt
) {
    public static UserDetails from(UserAccount u) {
        return new UserDetails(
                u.getUserId(), u.getUsername(), u.getEmail(),
                u.getNickname(), u.getFirstName(), u.getLastName(),
                u.getDob(), u.getPhone(),
                u.getAccountStatus().name(),
                u.getUserRole().name(),
                u.getStreet().getStreetName(),
                u.getStreet().getStreetId(),
                u.getStreet().getCity().getCityName(),
                u.getStreet().getCity().getCityId(),
                u.getTwoFactorEnabled(), u.getShowRealName(),
                u.getShowLocation(), u.getShowEmail(), u.getShowPhone(),
                u.getAutoRentOnReturn(),
                u.getCreatedAt());
    }
}