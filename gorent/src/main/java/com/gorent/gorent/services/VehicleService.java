package com.gorent.gorent.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleSummary;
import com.gorent.gorent.exceptions.ResourceNotFoundException;
import com.gorent.gorent.repository.VehicleRepository;

@Service 
public class VehicleService {
    private final VehicleRepository vehicleRepo;

    public VehicleService(VehicleRepository vehicleRepo) {
        this.vehicleRepo = vehicleRepo;
    }

    public VehicleDetails getVehicle(Long id){
        VehicleDetails vehicleInfo = vehicleRepo.findDetailById(id)
                            .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public VehicleSummary getVehicleSummary(Long id){
        VehicleSummary vehicleInfo = vehicleRepo.findSummaryById(id)
                            .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        return vehicleInfo;
    }

    public Page<VehicleSummary> getVehicleSummaries(int page){
        return vehicleRepo.findSummariesBy(PageRequest.of(page, 30, Sort.by("id")));
    }

}
