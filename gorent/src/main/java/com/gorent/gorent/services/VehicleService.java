package com.gorent.gorent.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.VehicleModificationRequest;
import com.gorent.gorent.DTOs.VehicleSubmissionRequest;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleSummary;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.repository.VehicleCategoryRepository;
import com.gorent.gorent.repository.VehicleRepository;

@Service 
public class VehicleService {
    private final VehicleRepository vehicleRepo;
    private final UserRepository userRepo;
    private final VehicleCategoryRepository vehicleCategoryRepo;

    public VehicleService(VehicleRepository vehicleRepo, UserRepository userRepo, VehicleCategoryRepository vehicleCategoryRepo) {
        this.vehicleRepo = vehicleRepo;
        this.userRepo = userRepo;
        this.vehicleCategoryRepo = vehicleCategoryRepo;
    }

    public VehicleDetails getVehicle(Long id){
        VehicleDetails vehicleInfo = vehicleRepo.findDetailsById(id)
                            .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public VehicleSummary getVehicleSummary(Long id){
        VehicleSummary vehicleInfo = vehicleRepo.findSummaryById(id)
                            .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public Page<VehicleSummary> getVehicleSummaries(int page){
        return vehicleRepo.findSummaries(PageRequest.of(page, 30, Sort.by("id")));
    }

    public List<VehicleSummary> getUserVehicles(Long userId){
        vehicleRepo.findSummariesByOwnerId(userId);
        return null;
    }

    @Transactional 
    public Long createVehicle(Long userId, VehicleSubmissionRequest req){
        User user = userRepo.getReferenceById(userId);
        if (user == null)
            throw new ResourceNotFoundException("User", userId);
        Vehicle vehicle = new Vehicle(
            user,
            vehicleCategoryRepo.getReferenceById(req.getCategory()),
            req.getModel(),
            req.getMake(),
            req.getOwnershipYear(), 
            req.getBaseDailyPrice(),
            req.getDescription());
        
        return vehicleRepo.save(vehicle).getId();
    }

    public boolean userOwnsVehicle(Long userId, Long vehicleId){
        return vehicleRepo.existsByOwnerIdAndId(userId, vehicleId);
    }

    @Transactional 
    public void deleteVehicle(Long vehicleId){
        vehicleRepo.deleteById(vehicleId);
    }

    @Transactional
    public void modifyVehicle(Long vehicleId, VehicleModificationRequest vmr){
        Vehicle vehicle = vehicleRepo.findById(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        
        if(vmr.getCategory() != null)
            vehicle.setCategory(vehicleCategoryRepo.getReferenceById(vmr.getCategory()));
        if(vmr.getOwnershipYear() != null)
            vehicle.setOwnershipYear(vmr.getOwnershipYear());
        if(vmr.getVehicleStatus() != null)
            vehicle.setVehicleStatus(vmr.getVehicleStatus());
        if(vmr.getDescription() != null)
            if(vmr.getDescription().isBlank())
                vehicle.setDescription(null);
            else
                vehicle.setDescription(vmr.getDescription());
        if(vmr.getMake() != null)
            vehicle.setMake(vmr.getMake());
        if(vmr.getModel() != null)
            vehicle.setModel(vmr.getModel());
        if(vmr.getBaseDailyPrice() != null)
            if (vmr.getBaseDailyPrice().equals(new BigDecimal("0.00")))
                vehicle.setBaseDailyPrice(null);
            else
                vehicle.setBaseDailyPrice(vmr.getBaseDailyPrice());

        vehicleRepo.save(vehicle);

    }
}
