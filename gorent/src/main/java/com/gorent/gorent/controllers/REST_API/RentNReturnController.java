package com.gorent.gorent.controllers.REST_API;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.DTOs.IdRequest;
import com.gorent.gorent.DTOs.RentRequestSubmission;
import com.gorent.gorent.entity.RentRequestView;
import com.gorent.gorent.services.RentNReturnService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rent-and-return")
public class RentNReturnController {

    private final RentNReturnService service;

    public RentNReturnController(RentNReturnService service) {
        this.service = service;
    }

    private static Long me(Authentication auth) {
        return Long.parseLong(auth.getName());
    }

    // ---- rent requests

    @PostMapping("/rent-request/send")
    public ResponseEntity<Map<String, Long>> sendRentRequest(@Valid @RequestBody RentRequestSubmission body,
            Authentication auth) {
        Long id = service.sendRequest(me(auth), body);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @PostMapping("/rent-request/accept")
    public ResponseEntity<Void> acceptRentRequest(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.acceptRequest(me(auth), body.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rent-request/decline")
    public ResponseEntity<Void> declineRentRequest(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.declineRequest(me(auth), body.getId(), body.getReason());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rent-request/pickup")
    public ResponseEntity<Void> changePickup(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.changePickup(me(auth), body.getId(), body.getPickupLat(), body.getPickupLon());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rent-request/cancel")
    public ResponseEntity<Void> cancelRentRequest(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.cancelRequest(me(auth), body.getId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/rent-requests")
    public List<RentRequestView> rentRequests(@RequestParam(defaultValue = "renter") String role, Authentication auth) {
        return service.list(me(auth), role, false);
    }

    @GetMapping("/rentals")
    public List<RentRequestView> rentals(@RequestParam(defaultValue = "renter") String role, Authentication auth) {
        return service.list(me(auth), role, true);
    }

    @GetMapping("/rent-request/{id}")
    public RentRequestView rentRequest(@PathVariable Long id, Authentication auth) {
        return service.getView(me(auth), id);
    }

    // ---- returns (id = the rent request / rental)

    @PostMapping("/return-request/point")
    public ResponseEntity<Void> changeReturnPoint(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.changeReturnPoint(me(auth), body.getId(), body.getPickupLat(), body.getPickupLon());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/return-request/send")
    public ResponseEntity<Map<String, Long>> sendReturnRequest(@Valid @RequestBody IdRequest body, Authentication auth) {
        Long id = service.sendReturn(me(auth), body.getId(), body.getPickupLat(), body.getPickupLon());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @PostMapping({ "/return-request/returned", "/return-request/accept" })
    public ResponseEntity<Void> confirmReturn(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.confirmReturn(me(auth), body.getId(), body.getFee());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/return-request/extend")
    public ResponseEntity<Map<String, Long>> extend(@Valid @RequestBody IdRequest body, Authentication auth) {
        Long id = service.requestExtension(me(auth), body.getId(), body.getNewEndDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @PostMapping("/return-request/extension/accept")
    public ResponseEntity<Void> acceptExtension(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.respondExtension(me(auth), body.getId(), true);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/return-request/extension/decline")
    public ResponseEntity<Void> declineExtension(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.respondExtension(me(auth), body.getId(), false);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/return-request/extension/cancel")
    public ResponseEntity<Void> cancelExtension(@Valid @RequestBody IdRequest body, Authentication auth) {
        service.cancelExtension(me(auth), body.getId());
        return ResponseEntity.ok().build();
    }
}
