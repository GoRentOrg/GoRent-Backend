package com.gorent.gorent.repository;

import com.gorent.gorent.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    // append-only (PDPL): save is the only operation
}