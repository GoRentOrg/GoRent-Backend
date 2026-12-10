package com.gorent.gorent.entity;

import java.time.LocalDate;

public record UserDetails(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        String phone,
        String city,
        String street,
        LocalDate dob,
        Boolean twoFactorEnabled,
        Boolean showLocation,
        Boolean showEmail,
        Boolean showPhone,
        Boolean showRealName,
        Boolean autoRentOnReturn) {
}