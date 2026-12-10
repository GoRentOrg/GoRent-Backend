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
    
    @PostMapping("/send-rent-request")
    public ResponseEntity<Void> sendRentRequest(Authentication auth, HttpServletRequest req, HttpServletResponse res){
        Long userId = Long.parseLong(auth.getName());
        rentNReturnService.createRentRequest(userId, null);
        return ResponseEntity.ok().build();
    }
}
