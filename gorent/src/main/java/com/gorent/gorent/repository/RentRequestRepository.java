package com.gorent.gorent.repository;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.RentRequest.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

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
}