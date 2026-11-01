package com.gorent.gorent.service;

import com.gorent.gorent.model.User;

/**
 * Everything to do with getting a user securely into the system: registering a
 * new account, verifying their email, logging in, and the two-factor (OTP) step.
 *
 * <p>This is the security-critical contract of the backend, so implementations
 * must hold the line on a few rules that the rest of the app relies on:</p>
 * <ul>
 *   <li>Passwords are hashed with <b>Argon2id</b> via Spring Security's
 *       {@code PasswordEncoder}; the plaintext is used only transiently and
 *       never stored (SRS §2.5.4).</li>
 *   <li>Registration validates input on the server, not just the client —
 *       email format and uniqueness, password strength, and a location inside
 *       Saudi Arabia (SRS §3.1.1.1).</li>
 *   <li>An account is not usable until its email is verified, and two-factor
 *       authentication is <b>on by default</b> for new accounts (SRS §3.1.1.2).</li>
 * </ul>
 *
 * <p><b>Intended flow:</b></p>
 * <pre>
 *   register(...)            -> creates an unverified account, emails a token
 *   verifyEmail(...)         -> activates the account
 *   login(...)               -> checks credentials, emails an OTP, returns a challengeId
 *   verifyOtp(challengeId..) -> completes log-in and starts the session
 * </pre>
 * <p>If a user has two-factor disabled, an implementation may complete log-in in
 * {@link #login} directly; callers should still be written against the two-step
 * flow above.</p>
 *
 * <p>This interface defines the contract only (abstract methods, no logic).
 * Provide a Spring {@code @Service} implementation. Reference: SRS §3.1.1.</p>
 */
public interface AuthService {

    /**
     * Register a new user.
     *
     * <p>Validates the inputs, creates the account in an unverified state, hashes
     * the password with Argon2id, and sends an email-verification message. The
     * account cannot be used until {@link #verifyEmail} succeeds.</p>
     *
     * @param name        desired display/name value (length and content checked)
     * @param email       unique email, validated for format and uniqueness
     * @param rawPassword plaintext password; hashed immediately, never stored
     * @param city        city within Saudi Arabia
     * @param street      street within the city
     * @return the newly created, still-unverified {@link User}
     */
    User register(String name, String email, String rawPassword, String city, String street);

    /**
     * Confirm the email-verification token sent during {@link #register} and
     * activate the account so it can log in (SRS §3.1.1.1 step 6).
     *
     * @param email             the account's email
     * @param verificationToken the token delivered by email
     */
    void verifyEmail(String email, String verificationToken);

    /**
     * Begin log-in by validating credentials. On success, if two-factor is
     * enabled (the default), send a one-time passcode to the user's email and
     * return a short-lived challenge id to carry into {@link #verifyOtp}.
     *
     * @param usernameOrEmail either identifier may be used to log in
     * @param rawPassword     plaintext password, hash-compared against the stored hash
     * @return an opaque challenge id for the OTP step
     */
    String login(String usernameOrEmail, String rawPassword);

    /**
     * Complete a two-factor log-in by checking the one-time passcode against the
     * pending challenge, then start the authenticated session
     * (SRS §3.1.1.2 steps 3–4).
     *
     * @param challengeId the id returned by {@link #login}
     * @param otp         the code the user received by email
     */
    void verifyOtp(String challengeId, String otp);

    /**
     * End the given user's authenticated session.
     *
     * @param userId the user to log out
     */
    void logout(Long userId);
}
