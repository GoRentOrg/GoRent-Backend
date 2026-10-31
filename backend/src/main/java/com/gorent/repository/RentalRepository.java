package com.gorent.repository;

import com.gorent.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence for {@link Rental}. Skeleton: declarations only.
 */
public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByRenterIdAndActiveTrue(Long renterId);

    List<Rental> findByOwnerIdAndActiveTrue(Long ownerId);
}
