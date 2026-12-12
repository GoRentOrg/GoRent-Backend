package com.gorent.gorent.entity;

import java.time.LocalDate;

/** What the profile page shows. */
public final class ProfileViews {
    private ProfileViews() {}

    public record MyProfile(String fullName, String fname, String lname, String nickname, String username,
            String email, String phoneNumber, LocalDate dob, String verificationStatus, String joinedDate,
            String street, String city) {}

    public record OtherProfile(String fullName, boolean fullNameVisible, String nickname, String username,
            String email, boolean emailVisible, String phoneNumber, boolean phoneVisible,
            LocalDate dob, boolean dobVisible, String street, String city, boolean locationVisible,
            String verificationStatus, String joinedDate) {}

    public record UserOption(String username, String nickname) {}
}
