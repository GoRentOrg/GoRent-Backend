package com.gorent.repository;

import com.gorent.model.ArchiveRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence for {@link ArchiveRecord} (legal/transaction archive).
 * Skeleton: declarations only.
 */
public interface ArchiveRecordRepository extends JpaRepository<ArchiveRecord, Long> {

    List<ArchiveRecord> findBySubjectTypeAndSubjectId(ArchiveRecord.SubjectType subjectType, Long subjectId);
}
