package com.gorent.gorent.repository;

import com.gorent.gorent.entity.Rental;
import com.gorent.gorent.entity.Rental.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    @Query("SELECT r FROM Rental r " +
            "WHERE r.vehicle.vehicleId = :vehicleId AND r.rentalStatus IN :statuses")
    Optional<Rental> findActiveByVehicle(@Param("vehicleId") Long vehicleId,
                                         @Param("statuses") List<RentalStatus> statuses);

    @Query("SELECT r FROM Rental r WHERE r.renter.userId = :renterId")
    List<Rental> findByRenter(@Param("renterId") Long renterId);
}