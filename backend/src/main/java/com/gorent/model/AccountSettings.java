package com.gorent.model;

/**
 * Per-user account settings that affect experience, privacy and security
 * rather than identity information (SRS 3.1.2.2).
 *
 * <p>Skeleton entity. TODO: JPA mapping and accessors.</p>
 */
public class AccountSettings {

    private Long id;

    /** Two-factor authentication — on by default (SRS 3.1.2.2). */
    private boolean twoFactorEnabled = true;

    /** Site theme — dark or light (SRS 3.1.2.2). */
    private SiteTheme theme = SiteTheme.LIGHT;

    /** Show location to others — off by default. */
    private boolean showLocation = false;

    /** Show email to others — on by default. */
    private boolean showEmail = true;

    /** Show phone number to others — off by default. */
    private boolean showPhoneNumber = false;

    /** Whether the user accepted optional cookies. */
    private boolean cookiesAccepted = false;

    // TODO: JPA annotations, accessors.
}
