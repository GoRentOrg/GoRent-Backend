package com.gorent.gorent.controllers.REST_API;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.services.RentNReturnService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/rent-and-return") 
public class RentNReturnController {
    private final RentNReturnService rentNReturnService;

    public RentNReturnController(RentNReturnService rentNReturnService) {
        this.rentNReturnService = rentNReturnService;
    }
    
    @PostMapping("/rent-request/send")
    public ResponseEntity<Void> sendRentRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        Long userId = Long.parseLong(auth.getName());
        rentNReturnService.createRentRequest(userId, null, null);
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/rent-request/accept")
    public ResponseEntity<Void> acceptRentRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/rent-request/cancel")
    public ResponseEntity<Void> cancelRentRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/rent-terms/accept")
    public ResponseEntity<Void> acceptRentTerms(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/rent-terms/cancel")
    public ResponseEntity<Void> cancelRentTerms(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/rent-terms/modify")
    public ResponseEntity<Void> modifyRentTerms(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/return-request/send")
    public ResponseEntity<Void> sendReturnRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/return-request/accept")
    public ResponseEntity<Void> acceptReturnRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/return-request/returned")
    public ResponseEntity<Void> returnedReturnRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }

    @PostMapping ("/return-request/modify")
    public ResponseEntity<Void> modifyReturnRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        return ResponseEntity.ok().build();
    }
}
