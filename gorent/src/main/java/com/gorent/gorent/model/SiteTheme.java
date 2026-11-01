package com.gorent.gorent.model;

/**
 * The visual theme a user prefers for the site, stored on their
 * {@link AccountSettings}. It is a pure presentation preference — it carries no
 * security or business meaning — and the frontend reads it to decide which
 * stylesheet to render.
 *
 * <p>New accounts default to {@link #LIGHT}. See {@link AccountSettings#theme}.</p>
 *
 * <p>Reference: SRS §3.1.2.2 (account settings).</p>
 */
public enum SiteTheme {

    /** Light colour scheme (default for new accounts). */
    LIGHT,

    /** Dark colour scheme. */
    DARK
}
