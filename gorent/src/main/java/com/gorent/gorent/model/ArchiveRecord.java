package com.gorent.gorent.model;

import java.time.Instant;

/**
 * An immutable snapshot kept for legal and transaction-logging reasons when an
 * account or a vehicle is deleted.
 *
 * <p>Deletion in GoRent is not a hard "forget everything". When a user deletes
 * their account, or an owner removes a vehicle, the system first writes one of
 * these records so there is a durable trail of who/what existed and the
 * transactions involved — required for dispute handling and compliance
 * (SRS §3.1.2.2, §3.1.3.4). After the record is stored, the live row is removed
 * and, for accounts, the username is blocked from logging in again.</p>
 *
 * <p><b>What goes in {@link #payload}:</b> a serialized (JSON) snapshot of the
 * subject at deletion time. For an account that is the username, email, location
 * and transaction history (rentals, returns). For a vehicle it is the vehicle
 * record. It must <em>not</em> include secrets such as password hashes.</p>
 *
 * <p><b>How it's used:</b> write-once and read-only thereafter. Nothing in the
 * app should mutate an existing archive record; it exists purely as evidence.</p>
 *
 * <p>Skeleton — add JPA mapping and accessors when implementing.</p>
 */
public class ArchiveRecord {

    /** Which kind of entity this record preserves. */
    public enum SubjectType {
        /** A deleted user account. */
        ACCOUNT,
        /** A deleted vehicle listing. */
        VEHICLE
    }

    private Long id;

    /** Whether this archives an account or a vehicle. */
    private SubjectType subjectType;

    /** Id the archived account or vehicle had before deletion. */
    private Long subjectId;

    /** JSON snapshot of the archived data (no secrets). */
    private String payload;

    /** When the archive record was created. */
    private Instant archivedAt;

    // TODO: JPA annotations, accessors.
}
