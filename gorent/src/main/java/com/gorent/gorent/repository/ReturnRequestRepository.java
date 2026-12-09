package com.gorent.gorent.repository;

import com.gorent.gorent.entity.ReturnRequest;
import com.gorent.gorent.entity.ReturnRequest.ReturnRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import com.gorent.gorent.entity.RentalTerms;

import java.util.List;

@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    // return requests hang off the rental REQUEST now (no rentals table)
    @Query("SELECT rr FROM ReturnRequest rr " +
            "WHERE rr.request.requestId = :requestId AND rr.requestStatus IN :statuses")
    List<ReturnRequest> findOpenByRequest(@Param("requestId") Long requestId,
                                          @Param("statuses")
                                          List<ReturnRequestStatus> statuses);

    // overdue = PENDING with one party's confirmation still missing
    @Query("SELECT rr FROM ReturnRequest rr " +
            "WHERE rr.requestStatus = :status " +
            "AND (rr.ownerConfirmAt IS NULL OR rr.renterConfirmAt IS NULL)")
    List<ReturnRequest> findOverdue(@Param("status") ReturnRequestStatus status);

    // Truly overdue: still waiting on a confirmation AND the rental end date has passed.
    @Query("SELECT rr FROM ReturnRequest rr JOIN RentalTerms t ON t.request = rr.request " +
            "WHERE rr.requestStatus = :status AND t.endDate < :today " +
            "AND (rr.ownerConfirmAt IS NULL OR rr.renterConfirmAt IS NULL)")
    List<ReturnRequest> findOverdueAsOf(@Param("status") ReturnRequestStatus status,
                                        @Param("today") LocalDate today);




}