package com.gorent.gorent.repository;

import com.gorent.gorent.entity.ModerationAction;
import com.gorent.gorent.entity.ModerationAction.ModerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModerationActionRepository extends JpaRepository<ModerationAction, Long> {

    // moderator queue
    Page<ModerationAction> findByStatus(ModerationStatus status, Pageable pageable);

    // everything done to one target (e.g. "VEHICLE", 42)
    List<ModerationAction> findByTargetTypeAndTargetId(String targetType, Long targetId);

    Page<ModerationAction> findByModerator_UserId(Long moderatorId, Pageable pageable);
}