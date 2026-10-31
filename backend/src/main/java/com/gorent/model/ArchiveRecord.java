package com.gorent.model;

import java.time.Instant;

/**
 * Immutable archive record kept for legal and transaction-logging reasons when
 * an account or a vehicle is deleted (SRS 3.1.2.2 step 6, SRS 3.1.3.4).
 *
 * <p>For deleted accounts it stores the username, email, location and the
 * user's transactions. For deleted vehicles it preserves the vehicle record so
 * it can no longer be interacted with.</p>
 *
 * <p>Skeleton entity. TODO: JPA mapping and accessors.</p>
 */
public class ArchiveRecord {

    /** What kind of entity was archived. */
    public enum SubjectType { ACCOUNT, VEHICLE }

    private Long id;

    private SubjectType subjectType;

    /** Id of the archived account or vehicle. */
    private Long subjectId;

    /** Serialized snapshot of the archived data (JSON). */
    private String payload;

    private Instant archivedAt;

    // TODO: JPA annotations, accessors.
}
