package com.gorent.service;

import com.gorent.model.User;

/**
 * Account registration, log-in and two-factor authentication
 * (SRS 3.1.1.1, 3.1.1.2).
 *
 * <p>Skeleton: abstract methods only. Implementations must hash passwords with
 * Argon2id via Spring Security (SRS 2.5.4) and never persist plaintext.</p>
 */
public interface AuthService {

    /**
     * Register a new user. Validates name, email format and uniqueness, password
     * strength, and that the location is within Saudi Arabia (SRS 3.1.1.1).
     * Sends an email verification before the account becomes usable.
     *
     * @return the newly created (unverified) user
     */
    User register(String name, String email, String rawPassword, String city, String street);

    /** Confirm the email verification sent during registration (SRS 3.1.1.1 step 6). */
    void verifyEmail(String email, String verificationToken);

    /**
     * Begin log-in by validating credentials. If two-factor authentication is
     * enabled (default), an OTP is sent to the user's email (SRS 3.1.1.2).
     *
     * @return a transient challenge id used to complete OTP verification
     */
    String login(String usernameOrEmail, String rawPassword);

    /** Complete log-in by verifying the one-time passcode (SRS 3.1.1.2 step 3-4). */
    void verifyOtp(String challengeId, String otp);

    /** End the current user session. */
    void logout(Long userId);
}
