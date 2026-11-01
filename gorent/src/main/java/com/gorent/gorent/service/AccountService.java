package com.gorent.gorent.service;

import com.gorent.gorent.model.AccountSettings;
import com.gorent.gorent.model.User;

import java.util.Map;

/**
 * Managing an existing account: changing its information and settings, deleting
 * it, exporting the data held about it, and viewing other users' public
 * profiles.
 *
 * <p>This is the "after you're logged in" counterpart to {@link AuthService}.
 * A few behaviours are worth calling out for implementers:</p>
 * <ul>
 *   <li><b>Partial updates.</b> {@link #updateAccountInformation} receives only
 *       the fields the user actually changed, to keep requests small and avoid
 *       clobbering untouched data (SRS §3.1.2.1). Treat a missing key as
 *       "leave as-is".</li>
 *   <li><b>Sensitive changes re-verify.</b> Changing the email must re-trigger
 *       email verification; changing the password must re-hash with Argon2id.</li>
 *   <li><b>Deletion is guarded and archived.</b> {@link #deleteAccount} requires
 *       the password again <em>and</em> the user re-typing their username, then
 *       writes an {@link com.gorent.gorent.model.ArchiveRecord} and blocks the username
 *       from future log-in (SRS §3.1.2.2).</li>
 *   <li><b>Privacy on profiles.</b> {@link #viewPublicProfile} must honour the
 *       target user's show-email / show-phone / show-location toggles and never
 *       leak hidden fields (SRS §3.1.2.3).</li>
 * </ul>
 *
 * <p>Contract only (abstract methods, no logic). Provide a Spring
 * {@code @Service} implementation. Reference: SRS §3.1.2, §3.1.4.3.</p>
 */
public interface AccountService {

    /**
     * Apply a partial update to the caller's changeable account information
     * (nickname, password, email, phone, location). Only the keys present in
     * {@code changedFields} are updated; sensitive changes (email, password)
     * trigger their respective verification/hashing side effects.
     *
     * @param userId        the account to update
     * @param changedFields map of field name to new value, changed fields only
     * @return the updated {@link User}
     */
    User updateAccountInformation(Long userId, Map<String, String> changedFields);

    /**
     * Replace the user's experience/privacy/security preferences.
     *
     * @param userId   the account to update
     * @param settings the new settings to store
     * @return the persisted {@link AccountSettings}
     */
    AccountSettings updateSettings(Long userId, AccountSettings settings);

    /**
     * Permanently delete the account after re-authentication. The caller must
     * supply the current password and re-type their username as confirmation.
     * Implementations archive the account first, then remove it and block the
     * username from logging in again (SRS §3.1.2.2).
     *
     * @param userId               the account to delete
     * @param rawPassword          the current password, re-entered
     * @param usernameConfirmation the username, re-typed to confirm intent
     */
    void deleteAccount(Long userId, String rawPassword, String usernameConfirmation);

    /**
     * Produce an export of everything the system holds about the user — profile,
     * settings and transaction history — to satisfy a data-access request
     * (Right of Access, SRS §3.1.2.2).
     *
     * @param userId the requesting account
     * @return the export as a downloadable file (e.g. JSON) in bytes
     */
    byte[] requestOwnData(Long userId);

    /**
     * Look up another user's <em>public</em> profile by username. The returned
     * view includes email/phone/location only where that user has opted to show
     * them; hidden fields must be omitted (SRS §3.1.2.3, §3.1.4.3).
     *
     * @param username the profile to view
     * @return a {@link User} populated with public fields only
     */
    User viewPublicProfile(String username);
}
