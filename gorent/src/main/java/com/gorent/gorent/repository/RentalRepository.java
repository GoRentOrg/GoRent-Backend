package com.gorent.gorent.repository;

import com.gorent.gorent.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access for {@link Rental}. Spring Data derives the implementation from
 * the method names at runtime.
 *
 * <p>The finders power the dashboard's "currently rented" lists from both sides —
 * what the user rents from others, and what the user's own vehicles are rented
 * out as — filtering to active rentals so finished ones stay out of the live
 * view while remaining on record.</p>
 */
public interface RentalRepository extends JpaRepository<Rental, Long> {

    /** Active rentals where the user is the renter. */
    List<Rental> findByRenterIdAndActiveTrue(Long renterId);

    /** Active rentals where the user is the owner. */
    List<Rental> findByOwnerIdAndActiveTrue(Long ownerId);
}
