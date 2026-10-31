package com.gorent.gorent.controller;

import com.gorent.gorent.dto.CreateReturnRequest;
import com.gorent.gorent.model.ReturnRequest;
import com.gorent.gorent.service.ReturnService;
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
 * HTTP endpoints for the returning flow — initiating, confirming, delaying and
 * manually settling returns — backed by {@link ReturnService} (SRS §3.1.5.3).
 *
 * <p>The acting user is passed as a request parameter for now; the service
 * verifies they are a party to the rental.</p>
 */
@RestController
@RequestMapping("/api/return-requests")
public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    /** Renter initiates a return (on time, early or extension) on an active rental. */
    @PostMapping
    public ResponseEntity<ReturnRequest> initiateReturn(@RequestBody CreateReturnRequest request) {
        ReturnRequest created = returnService.initiateReturn(
                request.renterId(), request.rentalId(), request.type());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Record the caller's confirmation of a return. */
    @PostMapping("/{returnRequestId}/confirm")
    public ResponseEntity<ReturnRequest> confirm(
            @PathVariable Long returnRequestId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(returnService.confirmReturn(userId, returnRequestId));
    }

    /** Owner delays/declines a return request. */
    @PostMapping("/{returnRequestId}/delay")
    public ResponseEntity<ReturnRequest> delay(
            @PathVariable Long returnRequestId,
            @RequestParam Long ownerId) {
        return ResponseEntity.ok(returnService.delayReturn(ownerId, returnRequestId));
    }

    /** Owner manually marks a vehicle as returned to reconcile an out-of-app handover. */
    @PostMapping("/{returnRequestId}/mark-returned")
    public ResponseEntity<ReturnRequest> markReturned(
            @PathVariable Long returnRequestId,
            @RequestParam Long ownerId) {
        return ResponseEntity.ok(returnService.markReturned(ownerId, returnRequestId));
    }

    /** List the return requests relevant to a user (as renter and as owner). */
    @GetMapping
    public ResponseEntity<List<ReturnRequest>> forUser(@RequestParam Long userId) {
        return ResponseEntity.ok(returnService.getReturnRequestsForUser(userId));
    }
}
