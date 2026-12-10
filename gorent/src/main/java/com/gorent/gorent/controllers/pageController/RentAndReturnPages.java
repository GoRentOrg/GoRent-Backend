package com.gorent.gorent.controllers.pageController;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.gorent.gorent.configurations.CityConstants;
import com.gorent.gorent.configurations.Constants;
import com.gorent.gorent.configurations.StreetConstants;
import com.gorent.gorent.services.AuthService;
import com.gorent.gorent.services.LocationService;
import com.gorent.gorent.services.SessionService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class RentAndReturnPages {

    @GetMapping ("/rent/{id}")
    public String rentPage(@PathVariable ("id") Long vehicleId, Model model){
        return "rent";
    }

    @GetMapping ("/return/{id}")
    public String returnPage(@PathVariable ("id") Long rentRequestId, Model model){
        return "return";
    }

    @GetMapping ("/rent-request")
    public String rentRequestsPage(Model model){
        return "rent-requests";
    }

    @GetMapping ("/rent-request/{id}")
    public String rentRequestPage(@PathVariable ("id") Long rentRequestId, Model model){
        return "rent-request";
    }

    @GetMapping ("/return-request")
    public String returnRequestsPage(Model model){
        return "return-requests";
    }

    @GetMapping ("/return-request/{id}")
    public String returnRequestPage(@PathVariable ("id") Long rentRequestId, Model model){
        return "return-request";
    }
}
