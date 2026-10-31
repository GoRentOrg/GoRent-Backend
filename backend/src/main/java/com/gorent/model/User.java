package com.gorent.model;

import java.time.Instant;
import java.util.List;

/**
 * A GoRent user. The system does not distinguish between a renter and a vehicle
 * owner — the same account can do both (SRS 2.3).
 *
 * <p>Skeleton entity: fields capture the data design (SRS 3.1.1, 3.1.2).
 * TODO: add JPA annotations (@Entity, @Id, ...), accessors, and persistence
 * mapping. No business logic belongs here.</p>
 */
public class User {

    private Long id;

    /** Public display name (SRS 3.1.2.3). */
    private String nickname;

    /** Unique login/identity handle shown on profiles and rent pages. */
    private String username;

    /** Checked for uniqueness; used for login and OTP delivery (SRS 3.1.1). */
    private String email;

    /** Argon2id hash only — never the plaintext password (SRS 2.5.4). */
    private String passwordHash;

    private String phoneNumber;

    /** Must be within Saudi Arabia; contains city and street (SRS 3.1.1.1). */
    private String city;
    private String street;

    private AccountSettings settings;

    /** Vehicles owned by this user (SRS 3.1.3). */
    private List<Vehicle> ownedVehicles;

    private Instant createdAt;

    // TODO: JPA annotations, accessors, equals/hashCode.
}
