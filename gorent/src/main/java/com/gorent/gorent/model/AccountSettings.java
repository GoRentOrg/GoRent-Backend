package com.gorent.gorent.model;

/**
 * The preferences attached to a {@link User} that shape their experience,
 * privacy and security — as opposed to their identity data (name, email, …),
 * which lives on {@link User} itself.
 *
 * <p>These are the toggles a user finds in their settings page. The field
 * defaults below are the system defaults for a brand-new account, chosen to be
 * privacy-preserving (contact details hidden) while keeping the account secure
 * (two-factor on).</p>
 *
 * <p><b>How it's used:</b> the privacy toggles are read when another user views
 * this user's public profile — e.g. the email is only included in the profile
 * response when {@link #showEmail} is {@code true}. {@link #twoFactorEnabled}
 * is checked during log-in to decide whether an OTP step is required.</p>
 *
 * <p>Reference: SRS §3.1.2.2 (account settings). Skeleton — add JPA mapping and
 * accessors when implementing.</p>
 */
public class AccountSettings {

    private Long id;

    /**
     * Whether log-in requires a one-time passcode. On by default; turning it off
     * is a deliberate security downgrade the user chooses.
     */
    private boolean twoFactorEnabled = true;

    /** Preferred UI theme. Defaults to light. */
    private SiteTheme theme = SiteTheme.LIGHT;

    /** Expose the user's location on their public profile. Off by default. */
    private boolean showLocation = false;

    /** Expose the user's email on their public profile. On by default. */
    private boolean showEmail = true;

    /** Expose the user's phone number on their public profile. Off by default. */
    private boolean showPhoneNumber = false;

    /**
     * Whether the user accepted optional (non-essential) cookies. Consent must be
     * recorded separately from the terms/privacy acceptance (SRS §2.5.2).
     */
    private boolean cookiesAccepted = false;

    // TODO: JPA annotations, accessors.
}
