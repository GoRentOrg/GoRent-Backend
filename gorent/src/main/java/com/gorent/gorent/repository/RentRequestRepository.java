package com.gorent.gorent.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.RentRequest.RentalStatus;
import com.gorent.gorent.entity.RentRequest.RequestStatus;

@Repository
public interface RentRequestRepository extends JpaRepository<RentRequest, Long> {

    @Query("""
        SELECT r 
        FROM RentRequest r 
        WHERE r.renter.id = :renterId 
                AND r.requestStatus IN :statuses
        """)
    Page<RentRequest> findByRenter(@Param("renterId") Long renterId,
                                   @Param("statuses") List<RequestStatus> statuses,
                                        Pageable pageable);

    Page<RentRequest> findByVehicleOwnerId(Long ownerId, Pageable pageable);

    @Query("SELECT COUNT(r) > 0 FROM RentRequest r " +
            "WHERE r.renter.id = :renterId " +
            "AND r.vehicle.id = :id " +
            "AND r.requestStatus IN :openStatuses")
    boolean existsOpenFor(@Param("renterId") Long renterId,
                          @Param("id") Long id,
                          @Param("openStatuses") List<RequestStatus> openStatuses);

    boolean existsByRenterIdAndRentalStatusIn(Long renterId, Collection<RentalStatus> statuses);

    // --- rental queries (old RentalRepository's job) ---

    @Query("SELECT r FROM RentRequest r WHERE r.renter.id = :renterId " +
            "AND r.rentalStatus IS NOT NULL")
    List<RentRequest> findRentalsByRenter(@Param("renterId") Long renterId);

    @Query("SELECT r FROM RentRequest r WHERE r.vehicle.owner.id = :ownerId " +
            "AND r.rentalStatus IN :statuses")
    List<RentRequest> findRentalsByOwner(@Param("ownerId") Long ownerId,
                                         @Param("statuses") List<RentalStatus> statuses);

    @Query("SELECT t.request FROM RentalTerms t " +
            "WHERE t.request.vehicle.id = :id " +
            "AND t.request.rentalStatus IN :activeStatuses " +
            "AND t.startDate <= :endDate AND t.endDate >= :startDate")
    List<RentRequest> findConflictingRentals(@Param("id") Long id,
                                             @Param("activeStatuses")
                                             List<RentalStatus> activeStatuses,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    boolean existsByRequestIdAndRenterId(Long requestId, Long renterId);

    Optional<RentRequest> findFirstByRenterIdAndVehicleIdOrderByCreatedAtDesc(Long renterId, Long vehicleId);

    boolean existsByVehicleIdAndRenterIdAndRentalStatusIn(Long vehicleId, Long renterId, Collection<RentalStatus> statuses);

    boolean existsByVehicleOwnerIdAndRequestId(Long vehicleOwnerId, Long requestId);
    boolean existsByRequestIdAndRentalStatusIn(Long requestId, Collection<String> statuses);

    Optional<RentRequest> findByVehicleIdAndRentalStatusIn(Long vehicleId, Collection<RentalStatus> statuses);
    boolean existsByVehicleIdAndRentalStatusIn(Long vehicleId, Collection<RentalStatus> statuses);
}