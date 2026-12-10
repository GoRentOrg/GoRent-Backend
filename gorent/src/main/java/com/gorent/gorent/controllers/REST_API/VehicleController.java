package com.gorent.gorent.controllers.REST_API;

import java.time.Instant;
import java.util.List;

import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.VehicleModificationRequest;
import com.gorent.gorent.DTOs.VehicleSearchConditionApi;
import com.gorent.gorent.DTOs.VehicleSubmissionRequest;
import com.gorent.gorent.configurations.Constants;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.entity.VehicleAttribute;
import com.gorent.gorent.entity.VehicleAttributeDetails;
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
    public ResponseEntity<VehicleDetails> getVehicle(@Valid @PathVariable ("id") @PositiveOrZero Long vehicleId){
        return ResponseEntity.ok(vehicleService.getVehicle(vehicleId));
    }

    @GetMapping("/get-short/{id}")
    public ResponseEntity<VehicleSummary> getVehicleShort(@Valid @PathVariable ("id") @PositiveOrZero  Long vehicleId){
        return ResponseEntity.ok(vehicleService.getVehicleSummary(vehicleId));
    }

    @GetMapping ("/get-attributes/{id}")
    public ResponseEntity<List<VehicleAttributeDetails>> getVehicleAttributes(@Valid @PathVariable ("id") Long vehicleId){
        return ResponseEntity.ok(vehicleService.getVehicleAttributes(vehicleId));
    } 

    @GetMapping ("/browse")
    public PagedModel<VehicleSummary> browseVehicles(@Valid @RequestParam(defaultValue = "1") @PositiveOrZero Integer page){
        return new PagedModel<>(vehicleService.getVehicleSummaries(page, List.of(Vehicle.VehicleStatus.RENTABLE)));
    }

    @GetMapping ("/search")
    public PagedModel<VehicleSummary> searchVehicles(@Valid  @RequestBody VehicleSearchConditionApi vehicleSearchCondition){
        return new PagedModel<>(vehicleService.searchVehicles(vehicleSearchCondition.getPage(), vehicleSearchCondition));
    }

    @PostMapping ("/add")
    public ResponseEntity<Void> addVehicle(@Valid @RequestBody VehicleSubmissionRequest subReq, Authentication auth, HttpServletRequest req, HttpServletResponse res){
        var session = req.getSession(false);
        Boolean isVerified = session.getAttribute(Constants.Session.Attributes.VERIFIED) instanceof Boolean b? b : false;
        Boolean expired = session.getAttribute(Constants.Session.Attributes.VERIFIED_EXPIRE) instanceof Instant i? i.isBefore(Instant.now()): null;

        if (isVerified){
            if (expired == null || expired){
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }else{
                session.removeAttribute(Constants.Session.Attributes.VERIFIED_EXPIRE);
                vehicleService.createVehicle(Long.parseLong(auth.getName()), subReq);
            }
            session.removeAttribute(Constants.Session.Attributes.VERIFIED);
            return 
                ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping ("/delete")
    public ResponseEntity<Void> deleteVehicle(@Valid @RequestBody @PositiveOrZero Long vehicleId, Authentication auth){
        if (vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), vehicleId)){
            vehicleService.deleteVehicle(vehicleId);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
    
    @PostMapping ("/modify")
    public ResponseEntity<Void> modifyVehicle(@Valid @RequestBody VehicleModificationRequest vehicleModificationRequest, Authentication auth){
        if (vehicleService.userOwnsVehicle(Long.parseLong(auth.getName()), vehicleModificationRequest.getId())){
            vehicleService.modifyVehicle(vehicleModificationRequest, null);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
