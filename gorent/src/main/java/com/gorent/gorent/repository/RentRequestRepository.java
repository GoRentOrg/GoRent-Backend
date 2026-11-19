package com.gorent.gorent.repository;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.RentRequest.RequestStatus;
import com.gorent.gorent.entity.RentRequest.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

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
}