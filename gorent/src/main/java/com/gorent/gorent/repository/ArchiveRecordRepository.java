package com.gorent.gorent.repository;

import com.gorent.gorent.model.ArchiveRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access for {@link ArchiveRecord}, the legal/transaction archive written
 * when an account or vehicle is deleted. Spring Data derives the implementation
 * from the method names at runtime.
 *
 * <p>Records are write-once; this repository is used to create them during
 * deletion and to look them back up (e.g. for a dispute) by what they describe.
 * Callers should never update an existing archive row.</p>
 */
public interface ArchiveRecordRepository extends JpaRepository<ArchiveRecord, Long> {

    /** Archive records for a given deleted account or vehicle. */
    List<ArchiveRecord> findBySubjectTypeAndSubjectId(ArchiveRecord.SubjectType subjectType, Long subjectId);
}
