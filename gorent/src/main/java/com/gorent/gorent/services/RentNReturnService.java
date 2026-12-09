package com.gorent.gorent.services;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.gorent.gorent.entity.RentRequest;
import com.gorent.gorent.entity.ReturnRequest;
import com.gorent.gorent.repository.RentRequestRepository;
import com.gorent.gorent.repository.ReturnRequestRepository;
import com.gorent.gorent.repository.UserRepository;

@Service 
public class RentNReturnService {
    private final RentRequestRepository rentRequestRepo;
    private final ReturnRequestRepository returnRequestRepo;
    private final VehicleService vehicleService;
    private final UserRepository userRepo;
    
    public RentNReturnService(RentRequestRepository rentRequestRepo, ReturnRequestRepository returnRequestRepo, VehicleService vehicleService, UserRepository userRepo) {
        this.rentRequestRepo = rentRequestRepo;
        this.returnRequestRepo = returnRequestRepo;
        this.vehicleService = vehicleService;
        this.userRepo = userRepo;
    }

    public Long createRentRequest(){
        throw new UnsupportedOperationException();
    }

    public void deleteRentRequest(){
        throw new UnsupportedOperationException();
    }

    public void modifyRentRequest(){
        throw new UnsupportedOperationException();
    }

    public RentRequest getRentRequest(){
        throw new UnsupportedOperationException();
    }

    public Page<RentRequest> getUsersRentRequests(){
        throw new UnsupportedOperationException();
    }

    public boolean bothAgreeToRent(){
        throw new UnsupportedOperationException();
    }

    public Long createRentalTerms(){
        throw new UnsupportedOperationException();
    }

    public void deleteRentalTerms(){
        throw new UnsupportedOperationException();
    }

    public void modifyRentalTerms(){
        throw new UnsupportedOperationException();
    }

    public Long createReturnRequest(){
        throw new UnsupportedOperationException();
    }

    public void deleteReturnRequest(){
        throw new UnsupportedOperationException();
    }

    public void modifyReturnRequest(){
        throw new UnsupportedOperationException();
    }

    public ReturnRequest getReturnRequest(){
        throw new UnsupportedOperationException();
    }

    public Page<ReturnRequest> getUsersReturnRequest(){
        throw new UnsupportedOperationException();
    }

    public boolean finishedReturningVehicle(){
        throw new UnsupportedOperationException();
    }

}
