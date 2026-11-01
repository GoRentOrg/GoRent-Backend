package com.gorent.gorent.controller;

import com.gorent.gorent.dto.CreateRentRequest;
import com.gorent.gorent.model.RentRequest;
import com.gorent.gorent.service.RentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP endpoints for the renting negotiation — sending, accepting, denying,
 * cancelling and agreeing on rent requests — backed by {@link RentService}
 * (SRS §3.1.5.1).
 *
 * <p>The acting user ({@code ownerId}/{@code userId}) is passed as a request
 * parameter for now; the service verifies they are a party to the request.</p>
 */
@RestController
@RequestMapping("/api/rent-requests")
public class RentController {

    private final RentService rentService;

    public RentController(RentService rentService) {
        this.rentService = rentService;
    }

    /** Renter opens a rent request on a rentable vehicle. */
    @PostMapping
    public ResponseEntity<RentRequest> sendRentRequest(@RequestBody CreateRentRequest request) {
        RentRequest created = rentService.sendRentRequest(request.renterId(), request.vehicleId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Owner accepts a request and sets/revises its terms. */
    @PostMapping("/{requestId}/accept")
    public ResponseEntity<RentRequest> accept(
            @PathVariable Long requestId,
            @RequestParam Long ownerId,
            @RequestBody RentRequest terms) {
        return ResponseEntity.ok(rentService.acceptRentRequest(ownerId, requestId, terms));
    }

    /** Owner denies a request. */
    @PostMapping("/{requestId}/deny")
    public ResponseEntity<RentRequest> deny(
            @PathVariable Long requestId,
            @RequestParam Long ownerId) {
        return ResponseEntity.ok(rentService.denyRentRequest(ownerId, requestId));
    }

    /** Either party cancels a request before it is finalized. */
    @PostMapping("/{requestId}/cancel")
    public ResponseEntity<RentRequest> cancel(
            @PathVariable Long requestId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(rentService.cancelRentRequest(userId, requestId));
    }

    /** Record the calling party's agreement to the current terms. */
    @PostMapping("/{requestId}/agree")
    public ResponseEntity<RentRequest> agree(
            @PathVariable Long requestId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(rentService.agreeToTerms(userId, requestId));
    }

    /** List the rent requests relevant to a user (as renter and as owner). */
    @GetMapping
    public ResponseEntity<List<RentRequest>> forUser(@RequestParam Long userId) {
        return ResponseEntity.ok(rentService.getRequestsForUser(userId));
    }
}
