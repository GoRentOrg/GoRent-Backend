package com.gorent.gorent.services;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorent.gorent.DTOs.VehicleModificationRequest;
import com.gorent.gorent.DTOs.VehicleSearchCondition;
import com.gorent.gorent.DTOs.VehicleSubmissionRequest;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleAttribute;
import com.gorent.gorent.entity.VehicleAttributeDetails;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleSummary;
import com.gorent.gorent.entity.Vehicle.VehicleStatus;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.repository.UserRepository;
import com.gorent.gorent.repository.VehicleAttributeRepository;
import com.gorent.gorent.repository.VehicleCategoryRepository;
import com.gorent.gorent.repository.VehicleRepository;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepo;
    private final UserRepository userRepo;
    private final VehicleCategoryRepository vehicleCategoryRepo;
    private final VehicleAttributeRepository vehicleAttrRepo;

    public VehicleService(VehicleRepository vehicleRepo, UserRepository userRepo,
            VehicleCategoryRepository vehicleCategoryRepo, VehicleAttributeRepository vehicleAttrRepo) {
        this.vehicleRepo = vehicleRepo;
        this.userRepo = userRepo;
        this.vehicleCategoryRepo = vehicleCategoryRepo;
        this.vehicleAttrRepo = vehicleAttrRepo;
    }

    public VehicleDetails getVehicle(Long id) {
        VehicleDetails vehicleInfo = vehicleRepo.findDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public VehicleSummary getVehicleSummary(Long id) {
        VehicleSummary vehicleInfo = vehicleRepo.findSummaryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public Page<VehicleSummary> getVehicleSummaries(Integer page, Collection<Vehicle.VehicleStatus> vehicleStatuses) {
        return vehicleRepo.findSummaries(vehicleStatuses, PageRequest.of(page - 1, 20, Sort.by("id")));
    }

    public Page<VehicleSummary> searchVehicles(Integer page, VehicleSearchCondition vsc) {
        return vehicleRepo.search(vsc, PageRequest.of(page - 1, 20, Sort.by("id")));
    }

    public List<VehicleSummary> getUserVehicles(Long userId, Collection<Vehicle.VehicleStatus> statuses) {
        return vehicleRepo.findSummariesByOwnerIdAndVehicleStatusIn(userId, statuses);
    }

    @Transactional
    public Long createVehicle(Long userId, VehicleSubmissionRequest req) {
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

    public boolean userOwnsVehicle(Long userId, Long vehicleId) {
        return vehicleRepo.existsByOwnerIdAndId(userId, vehicleId);
    }

    @Transactional
    public void deleteVehicle(Long vehicleId) {
        vehicleRepo.deleteById(vehicleId);
    }

    @Transactional
    public void modifyVehicle(VehicleModificationRequest vmr, Vehicle.VehicleStatus vehicleStatus) {
        Vehicle vehicle = vehicleRepo.findById(vmr.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", vmr.getId()));
        boolean modified = false;
        if (vmr != null) {
            if (vmr.getCategory() != null) {
                vehicle.setCategory(vehicleCategoryRepo.getReferenceById(vmr.getCategory()));
                modified = true;
            }
            if (vmr.getOwnershipYear() != null) {
                vehicle.setOwnershipYear(vmr.getOwnershipYear());
                modified = true;
            }
            if (vmr.getDescription() != null) {
                if (vmr.getDescription().isBlank())
                    vehicle.setDescription(null);
                else
                    vehicle.setDescription(vmr.getDescription());
                modified = true;
            }
            if (vmr.getMake() != null) {
                vehicle.setMake(vmr.getMake());
                modified = true;
            }
            if (vmr.getModel() != null) {
                vehicle.setModel(vmr.getModel());
                modified = true;
            }
            if (vmr.getBaseDailyPrice() != null) {
                if (vmr.getBaseDailyPrice().equals(new BigDecimal("0.00")))
                    vehicle.setBaseDailyPrice(null);
                else
                    vehicle.setBaseDailyPrice(vmr.getBaseDailyPrice());
                modified = true;
            }
        }
        if (vehicleStatus != null) {
            vehicle.setVehicleStatus(vehicleStatus);
            modified = true;
        }
        if (modified)
            vehicleRepo.save(vehicle);

    }

    public List<VehicleAttributeDetails> getVehicleAttributes(Long vehicleId){
        return vehicleAttrRepo.findVehicleAttributeDetailsByVehicleId(vehicleId);
    }

    public List<VehicleAttributeDetails> getVehicleAttribute(Long vehicleId, String attributeName){
        return vehicleAttrRepo.findVehicleAttributeDetailsByVehicleIdAndAttributeName(vehicleId, attributeName);
    }

    public Long amountOfRentedVehicleOfUser(Long userId){
        return vehicleRepo.countByOwnerIdAndVehicleStatus(userId, VehicleStatus.RENTED);
    }
}
