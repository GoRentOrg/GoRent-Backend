package com.gorent.gorent.repository;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.RentRequest.RequestStatus;
import com.gorent.gorent.entity.RentRequest.RentalStatus;
import com.gorent.gorent.entity.RentRequestDetails;
import com.gorent.gorent.entity.RentalDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import com.gorent.gorent.entity.RentalTerms;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * The rental lifecycle lives here: a confirmed request IS the rental.
 * RentalRepository is gone (the rentals table is a database view).
 */
@Repository
public interface RentRequestRepository extends JpaRepository<RentRequest, Long> {

    @Query("SELECT r FROM RentRequest r " +
            "WHERE r.renter.userId = :renterId AND r.requestStatus IN :statuses")
    List<RentRequest> findByRenter(@Param("renterId") Long renterId,
                                   @Param("statuses") List<RequestStatus> statuses);

    // ---------- RentRequestDetails (paged) ----------

    @Query(value = "SELECT new com.gorent.gorent.entity.RentRequestDetails(" +
            "r.requestId, r.vehicle.vehicleId, r.renter.userId, " +
            "CAST(r.requestStatus AS string), CAST(r.rentalStatus AS string), " +
            "r.createdAt, r.expiresAt) " +
            "FROM RentRequest r " +
            "WHERE r.renter.userId = :renterId AND r.requestStatus IN :statuses",
            countQuery = "SELECT COUNT(r) FROM RentRequest r " +
                    "WHERE r.renter.userId = :renterId AND r.requestStatus IN :statuses")
    Page<RentRequestDetails> findDetailsByRenter(@Param("renterId") Long renterId,
                                                 @Param("statuses") List<RequestStatus> statuses,
                                                 Pageable pageable);

    @Query("SELECT COUNT(r) > 0 FROM RentRequest r " +
            "WHERE r.renter.userId = :renterId " +
            "AND r.vehicle.vehicleId = :vehicleId " +
            "AND r.requestStatus IN :openStatuses")
    boolean existsOpenFor(@Param("renterId") Long renterId,
                          @Param("vehicleId") Long vehicleId,
                          @Param("openStatuses") List<RequestStatus> openStatuses);

    // --- rental queries (old RentalRepository's job) ---

    @Query("SELECT r FROM RentRequest r WHERE r.renter.userId = :renterId " +
            "AND r.rentalStatus IS NOT NULL")
    List<RentRequest> findRentalsByRenter(@Param("renterId") Long renterId);

    @Query("SELECT r FROM RentRequest r WHERE r.vehicle.owner.userId = :ownerId " +
            "AND r.rentalStatus IN :statuses")
    List<RentRequest> findRentalsByOwner(@Param("ownerId") Long ownerId,
                                         @Param("statuses") List<RentalStatus> statuses);

    // ---------- RentalDetails (request + terms) ----------
    // Inner join: only requests that have a terms row are returned.

    @Query("SELECT new com.gorent.gorent.entity.RentalDetails(" +
            "r.requestId, r.vehicle.vehicleId, r.renter.userId, " +
            "CAST(r.requestStatus AS string), CAST(r.rentalStatus AS string), " +
            "r.createdAt, r.expiresAt, " +
            "t.termId, t.startDate, t.endDate, t.agreedCost, " +
            "t.pickupLat, t.pickupLon, t.maintenanceTerms, " +
            "t.ownerAcceptAt, t.renterAcceptAt) " +
            "FROM RentalTerms t JOIN t.request r " +
            "WHERE r.requestId = :requestId")
    Optional<RentalDetails> findRentalDetailsByRequestId(@Param("requestId") Long requestId);

    @Query(value = "SELECT new com.gorent.gorent.entity.RentalDetails(" +
            "r.requestId, r.vehicle.vehicleId, r.renter.userId, " +
            "CAST(r.requestStatus AS string), CAST(r.rentalStatus AS string), " +
            "r.createdAt, r.expiresAt, " +
            "t.termId, t.startDate, t.endDate, t.agreedCost, " +
            "t.pickupLat, t.pickupLon, t.maintenanceTerms, " +
            "t.ownerAcceptAt, t.renterAcceptAt) " +
            "FROM RentalTerms t JOIN t.request r " +
            "WHERE r.renter.userId = :renterId AND r.rentalStatus IS NOT NULL",
            countQuery = "SELECT COUNT(t) FROM RentalTerms t JOIN t.request r " +
                    "WHERE r.renter.userId = :renterId AND r.rentalStatus IS NOT NULL")
    Page<RentalDetails> findRentalDetailsByRenter(@Param("renterId") Long renterId,
                                                  Pageable pageable);

    @Query(value = "SELECT new com.gorent.gorent.entity.RentalDetails(" +
            "r.requestId, r.vehicle.vehicleId, r.renter.userId, " +
            "CAST(r.requestStatus AS string), CAST(r.rentalStatus AS string), " +
            "r.createdAt, r.expiresAt, " +
            "t.termId, t.startDate, t.endDate, t.agreedCost, " +
            "t.pickupLat, t.pickupLon, t.maintenanceTerms, " +
            "t.ownerAcceptAt, t.renterAcceptAt) " +
            "FROM RentalTerms t JOIN t.request r " +
            "WHERE r.vehicle.owner.userId = :ownerId AND r.rentalStatus IN :statuses",
            countQuery = "SELECT COUNT(t) FROM RentalTerms t JOIN t.request r " +
                    "WHERE r.vehicle.owner.userId = :ownerId AND r.rentalStatus IN :statuses")
    Page<RentalDetails> findRentalDetailsByOwner(@Param("ownerId") Long ownerId,
                                                 @Param("statuses") List<RentalStatus> statuses,
                                                 Pageable pageable);

    /**
     * Double-booking guard (SRS 3.1.5.1): rental dates live in the
     * request's single terms row. Run inside the vehicle row-lock
     * transaction before activating/extension.
     */
    @Query("SELECT t.request FROM RentalTerms t " +
            "WHERE t.request.vehicle.vehicleId = :vehicleId " +
            "AND t.request.rentalStatus IN :activeStatuses " +
            "AND t.startDate <= :endDate AND t.endDate >= :startDate")
    List<RentRequest> findConflictingRentals(@Param("vehicleId") Long vehicleId,
                                             @Param("activeStatuses")
                                             List<RentalStatus> activeStatuses,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);


    // Extension-safe conflict check: ignores the rental being extended.
    @Query("SELECT t.request FROM RentalTerms t " +
            "WHERE t.request.vehicle.vehicleId = :vehicleId " +
            "AND t.request.requestId <> :excludeRequestId " +
            "AND t.request.rentalStatus IN :activeStatuses " +
            "AND t.startDate <= :endDate AND t.endDate >= :startDate")
    List<RentRequest> findConflictingRentalsExcluding(
            @Param("vehicleId") Long vehicleId,
            @Param("excludeRequestId") Long excludeRequestId,
            @Param("activeStatuses") List<RentalStatus> activeStatuses,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Expiry sweep: pass PENDING and NEGOTIATING as statuses.
    @Query("SELECT r FROM RentRequest r " +
            "WHERE r.requestStatus IN :statuses AND r.expiresAt < :now")
    List<RentRequest> findExpired(@Param("statuses") List<RequestStatus> statuses,
                                  @Param("now") LocalDateTime now);

    // Owner's incoming requests on their vehicles (paged).
    @Query(value = "SELECT new com.gorent.gorent.entity.RentRequestDetails(" +
            "r.requestId, r.vehicle.vehicleId, r.renter.userId, " +
            "CAST(r.requestStatus AS string), CAST(r.rentalStatus AS string), " +
            "r.createdAt, r.expiresAt) " +
            "FROM RentRequest r " +
            "WHERE r.vehicle.owner.userId = :ownerId AND r.requestStatus IN :statuses",
            countQuery = "SELECT COUNT(r) FROM RentRequest r " +
                    "WHERE r.vehicle.owner.userId = :ownerId AND r.requestStatus IN :statuses")
    Page<RentRequestDetails> findIncomingByOwner(@Param("ownerId") Long ownerId,
                                                 @Param("statuses") List<RequestStatus> statuses,
                                                 Pageable pageable);


}