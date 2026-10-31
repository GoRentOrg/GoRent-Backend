package com.gorent.gorent.repository;

import com.gorent.gorent.model.Vehicle;
import com.gorent.gorent.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access for {@link Vehicle}. Spring Data derives the implementation from
 * the method names at runtime.
 *
 * <p>The finders here serve two needs: the owner/dashboard views, which list a
 * user's vehicles (optionally by status), and the public browse, which lists
 * vehicles by status. Attribute-level search (over the advanced attributes) is
 * richer than derived queries allow, so an implementation will likely add a
 * {@code @Query} or Specification for {@code SearchService.search}.</p>
 */
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    /** All vehicles owned by a user (dashboard, owner views). */
    List<Vehicle> findByOwnerId(Long ownerId);

    /** A user's vehicles in a particular status (dashboard buckets). */
    List<Vehicle> findByOwnerIdAndStatus(Long ownerId, VehicleStatus status);

    /** All vehicles in a status, e.g. {@code RENTABLE} for browse. */
    List<Vehicle> findByStatus(VehicleStatus status);
}
