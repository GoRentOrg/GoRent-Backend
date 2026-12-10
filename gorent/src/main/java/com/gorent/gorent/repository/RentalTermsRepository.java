package com.gorent.gorent.repository;

import com.gorent.gorent.entity.RentalTerms;
import com.gorent.gorent.entity.RentalTermsDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RentalTermsRepository extends JpaRepository<RentalTerms, Long> {

    // ---------- entity (edit / freeze / reset accept timestamps) ----------

    Optional<RentalTerms> findByRequest_RequestId(Long requestId);

    boolean existsByRequest_RequestId(Long requestId);

    // ---------- RentalTermsDetails ----------

    @Query("SELECT new com.gorent.gorent.entity.RentalTermsDetails(" +
            "t.termId, r.requestId, t.startDate, t.endDate, t.agreedCost, " +
            "t.pickupLat, t.pickupLon, t.maintenanceTerms, " +
            "t.ownerAcceptAt, t.renterAcceptAt) " +
            "FROM RentalTerms t JOIN t.request r " +
            "WHERE t.termId = :termId")
    Optional<RentalTermsDetails> findDetailsByTermId(@Param("termId") Long termId);

    @Query("SELECT new com.gorent.gorent.entity.RentalTermsDetails(" +
            "t.termId, r.requestId, t.startDate, t.endDate, t.agreedCost, " +
            "t.pickupLat, t.pickupLon, t.maintenanceTerms, " +
            "t.ownerAcceptAt, t.renterAcceptAt) " +
            "FROM RentalTerms t JOIN t.request r " +
            "WHERE r.requestId = :requestId")
    Optional<RentalTermsDetails> findDetailsByRequestId(@Param("requestId") Long requestId);
}
