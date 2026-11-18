package com.gorent.gorent.repository;

import com.gorent.gorent.entity.ReturnRequest;
import com.gorent.gorent.entity.ReturnRequest.ReturnRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    @Query("SELECT rr FROM ReturnRequest rr " +
            "WHERE rr.rental.rentalId = :rentalId AND rr.requestStatus IN :statuses")
    List<ReturnRequest> findOpenByRental(@Param("rentalId") Long rentalId,
                                         @Param("statuses") List<ReturnRequestStatus> statuses);

    // overdue = PENDING with one party's confirmation still missing
    @Query("SELECT rr FROM ReturnRequest rr " +
            "WHERE rr.requestStatus = :status " +
            "AND (rr.ownerConfirmAt IS NULL OR rr.renterConfirmAt IS NULL)")
    List<ReturnRequest> findOverdue(@Param("status") ReturnRequestStatus status);
}