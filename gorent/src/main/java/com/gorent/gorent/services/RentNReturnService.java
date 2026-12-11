package com.gorent.gorent.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.data.autoconfigure.web.DataWebProperties.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.support.PageableUtils;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.data.web.PageableArgumentResolver;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.RentalTerms;
import com.gorent.gorent.entity.ReturnRequest;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.repository.RentRequestRepository;
import com.gorent.gorent.repository.RentalTermsRepository;
import com.gorent.gorent.repository.ReturnRequestRepository;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.repository.VehicleRepository;

@Service
public class RentNReturnService {
    private final RentRequestRepository rentRequestRepo;
    private final ReturnRequestRepository returnRequestRepo;
    private final VehicleRepository vehicleRepo;
    private final VehicleService vehicleService;
    private final UserRepository userRepo;
    private final RentalTermsRepository rentalTermsRepository;

    public RentNReturnService(RentRequestRepository rentRequestRepo, ReturnRequestRepository returnRequestRepo,
            VehicleService vehicleService, UserRepository userRepo, VehicleRepository vehicleRepo,
            RentalTermsRepository rentalTermsRepository) {
        this.rentRequestRepo = rentRequestRepo;
        this.returnRequestRepo = returnRequestRepo;
        this.vehicleRepo = vehicleRepo;
        this.vehicleService = vehicleService;
        this.userRepo = userRepo;
        this.rentalTermsRepository = rentalTermsRepository;
    }

    @Transactional
    public Long createRentRequest(Long renterId, Long vehicleId, String context) {
        RentRequest rentReq = new RentRequest(
                vehicleRepo.getReferenceById(vehicleId),
                userRepo.getReferenceById(renterId),
                LocalDateTime.now().plusDays(7), context);

        return rentRequestRepo.save(rentReq).getRequestId();
    }

    @Transactional
    public void deleteRentRequest(Long rentRequestId) {
        rentRequestRepo.deleteById(rentRequestId);
    }

    @Transactional
    public void modifyRentRequest(Long rentRequestId, RentRequest.RequestStatus reqStatus,
            RentRequest.RentalStatus rentStatus, LocalDateTime expireDate) {
        RentRequest rentReq = rentRequestRepo.findById(rentRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Rent Request", rentRequestId));

        if (reqStatus != null)
            rentReq.setRequestStatus(reqStatus);
        if (rentStatus != null)
            rentReq.setRentalStatus(rentStatus);
        if (expireDate != null && expireDate.isAfter(LocalDateTime.now()))
            rentReq.setExpiresAt(expireDate);

        rentRequestRepo.save(rentReq);
    }

    // change what is returned
    public RentRequest getRentRequest(Long rentRequestId) {
        return rentRequestRepo.findById(rentRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Rent Request", rentRequestId));
    }

    // change the type of what is returned
    public PagedModel<RentRequest> getUsersRentRequests(Long userId, int page) {
        return new PagedModel<>(
                rentRequestRepo.findByRenter(
                        userId,
                        List.of(RentRequest.RequestStatus.CONFIRMED,
                                RentRequest.RequestStatus.NEGOTIATING,
                                RentRequest.RequestStatus.PENDING),
                        PageRequest.of(page, 10, Sort.by("createdAt"))));
    }

    // change the type of what is returned
    public PagedModel<RentRequest> getRentRequestsToUser(Long userId, int page) {
        return new PagedModel<>(
                rentRequestRepo.findByVehicleOwnerId(
                        userId,
                        PageRequest.of(page, 10, Sort.by("createdAt"))));
    }

    public boolean isTheRenter(Long userid, Long rentReqId) {
        return rentRequestRepo.existsByRequestIdAndRenterId(rentReqId, userid);
    }

    public boolean isTheOwner(Long userId, Long rentRequestId) {
        return rentRequestRepo.existsByVehicleOwnerIdAndRequestId(userId, rentRequestId);
    }

    public boolean isRented(Long rentRequestId) {
        return rentRequestId != null &&
                rentRequestRepo.existsByRequestIdAndRentalStatusIn(rentRequestId,
                        List.of("CONFIRMED", "ACTIVE", "RETURN_PENDING", "COMPLETED"));
    }

    public boolean isVehicleRented(Long vehicleId) {
        return vehicleId != null &&
                rentRequestRepo.existsByVehicleIdAndRentalStatusIn(
                        vehicleId,
                        List.of(
                                RentRequest.RentalStatus.ACTIVE,
                                RentRequest.RentalStatus.RETURN_PENDING));
    }

    public Long createRentalTerms(Long requestId) {
        RentRequest rentReq = rentRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Rent Request", requestId));

        RentalTerms rt = new RentalTerms(rentReq, LocalDate.now(), LocalDate.now().plusDays(7),
                rentReq.getVehicle().getBaseDailyPrice(), new BigDecimal("0.0"), new BigDecimal("0.0"));
        throw new UnsupportedOperationException();
    }

    public void deleteRentalTerms() {
        throw new UnsupportedOperationException();
    }

    public void modifyRentalTerms() {
        throw new UnsupportedOperationException();
    }

    public Long createReturnRequest() {
        throw new UnsupportedOperationException();
    }

    public void deleteReturnRequest() {
        throw new UnsupportedOperationException();
    }

    public void modifyReturnRequest() {
        throw new UnsupportedOperationException();
    }

    public ReturnRequest getReturnRequest() {
        throw new UnsupportedOperationException();
    }

    public Page<ReturnRequest> getUsersReturnRequest() {
        throw new UnsupportedOperationException();
    }

    public boolean finishedReturningVehicle() {
        throw new UnsupportedOperationException();
    }

}
