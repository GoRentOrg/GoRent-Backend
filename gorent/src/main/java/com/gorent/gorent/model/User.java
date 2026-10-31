package com.gorent.gorent.model;

import java.time.Instant;
import java.util.List;

/**
 * A registered GoRent user.
 *
 * <p>GoRent does <strong>not</strong> separate "renters" and "owners" into
 * different account types — any user can both rent vehicles from others and list
 * their own vehicles for rent. Whether someone is acting as a renter or an owner
 * is decided per interaction (who sent the rent request, who owns the vehicle),
 * not by a role on this class.</p>
 *
 * <p>The account holds three groups of data:</p>
 * <ul>
 *   <li><b>Identity</b> — username/email used to log in and to address requests.</li>
 *   <li><b>Contact &amp; location</b> — phone and a Saudi-Arabia address, shown
 *       to a rental counterpart only if the user's privacy toggles allow it.</li>
 *   <li><b>Settings</b> — experience/privacy/security preferences
 *       ({@link AccountSettings}).</li>
 * </ul>
 *
 * <p><b>Security:</b> the plaintext password is never stored or kept on this
 * object — only {@link #passwordHash}, an Argon2id hash produced by Spring
 * Security. Any code that needs to check a password must hash-and-compare, never
 * read a raw value.</p>
 *
 * <p><b>Skeleton note:</b> this is a plain data class capturing the fields the
 * design needs (SRS §3.1.1 registration, §3.1.2 account management). Persistence
 * is not wired yet — add JPA annotations ({@code @Entity}, {@code @Id}, relation
 * mappings), accessors and {@code equals}/{@code hashCode} when implementing.
 * Keep it free of business logic.</p>
 */
public class User {

    /** Database identity, assigned on first save. */
    private Long id;

    /** Public display name shown on the user's profile (SRS §3.1.2.3). */
    private String nickname;

    /**
     * Unique handle used to log in and to reference the user elsewhere (e.g. on
     * the vehicle rent page and in the profile URL {@code /user/{username}}).
     */
    private String username;

    /**
     * Unique email. Used for log-in, for the one-time passcode during two-factor
     * authentication, and for verification mails. Changing it re-triggers
     * verification (SRS §3.1.1, §3.1.2.1).
     */
    private String email;

    /**
     * Argon2id hash of the password — never the plaintext (SRS §2.5.4).
     * Populated and verified through Spring Security's password encoder.
     */
    private String passwordHash;

    /** Contact number; visible to others only if the user opts in. */
    private String phoneNumber;

    /** City component of the address; must be within Saudi Arabia (SRS §3.1.1.1). */
    private String city;

    /** Street component of the address. */
    private String street;

    /** Experience, privacy and security preferences for this account. */
    private AccountSettings settings;

    /** Vehicles this user owns and may list for rent (SRS §3.1.3). */
    private List<Vehicle> ownedVehicles;

    /** When the account was created; useful for the data-access export. */
    private Instant createdAt;

    // TODO: JPA annotations, accessors, equals/hashCode.
}
