package com.gorent.gorent.entity;

/** Smallest user shape: identity + credentials (auth/session lookups). */
public record UserMinimal(
        Long userId,
        String username,
        String email,
        String passwordHash
) {
    public static UserMinimal from(UserAccount u) {
        return new UserMinimal(u.getUserId(), u.getUsername(),
                u.getEmail(), u.getPasswordHash());
    }
}