package com.gorent.gorent.controllers.REST_API;

import java.time.Instant;

import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.VehicleSubmissionRequest;
import com.gorent.gorent.entity.VehicleDetails;
import com.gorent.gorent.entity.VehicleSummary;
import com.gorent.gorent.services.VehicleService;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;

@RestController 
@RequestMapping("/api/vehicle")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<VehicleDetails> getVehicle(@PathVariable ("id") @PositiveOrZero Long vehicleId){
        return ResponseEntity.ok(vehicleService.getVehicle(vehicleId));
    }

    @GetMapping("/get-short/{id}")
    public ResponseEntity<VehicleSummary> getVehicleShort(@PathVariable ("id") @PositiveOrZero  Long vehicleId){
        return ResponseEntity.ok(vehicleService.getVehicleSummary(vehicleId));
    }

    @GetMapping ("/get")
    public PagedModel<VehicleSummary> getVehicles(@RequestParam(defaultValue = "0") @PositiveOrZero int page){
        return new PagedModel<>(vehicleService.getVehicleSummaries(page));
    }

    @PostMapping ("add")
    public ResponseEntity<Void> addVehicle(@Valid @RequestBody VehicleSubmissionRequest subReq, Authentication auth, HttpServletRequest req, HttpServletResponse res){
        var session = req.getSession(false);
        Boolean isVerified = session.getAttribute("VERIFIED") instanceof Boolean b? b : false;
        Boolean expired = session.getAttribute("VERIFIED_EXPIRE") instanceof Instant i? i.isBefore(Instant.now()): null;

        // remove later
        isVerified = true;
        expired = false;

        if (isVerified){
            if (expired == null || expired){
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }else{

                vehicleService.createVehicle(Long.parseLong(auth.getName()), subReq);
            }
            return 
                ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
