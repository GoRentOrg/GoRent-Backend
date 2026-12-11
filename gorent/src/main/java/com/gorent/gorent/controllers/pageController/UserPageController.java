package com.gorent.gorent.controllers.pageController;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.gorent.gorent.entity.UserDetails;
import com.gorent.gorent.entity.Vehicle;
import com.gorent.gorent.services.SessionService;
import com.gorent.gorent.services.UserService;
import com.gorent.gorent.services.VehicleService;

@Controller 
public class UserPageController {
    private final UserService userService;
    private final SessionService sessionService;
    private final VehicleService vehicleService;

    public UserPageController(UserService userService, SessionService sessionService, VehicleService vehicleService) {
        this.userService = userService;
        this.sessionService = sessionService;
        this.vehicleService = vehicleService;
    }

    @GetMapping ("/user/{id}")
    public String getUserProfile(@PathVariable ("id") Long id, Model model){
        model.addAttribute("user", userService.getUserDetails(id));
        return "profile";
    }

    @GetMapping ("/my-profile")
    public String getUsersProfile(Model model, Authentication auth){
        return "profile";
    }

    @GetMapping ("/settings")
    public String getSettingsPage(Model model){
        return "settings";
    }

    @GetMapping ("/dashboard")
    public String getDashboardPage(Model model, Authentication auth){
        Long userId = Long.parseLong(auth.getName());
        UserDetails user = userService.getUserDetails(userId);
        model.addAttribute("displayName", user.firstName() + " " + user.lastName());
        model.addAttribute("username", user.username());
        model.addAttribute("rentable", vehicleService.getUserVehicles(userId, List.of(Vehicle.VehicleStatus.RENTABLE)));
        model.addAttribute("rented", vehicleService.getUserVehicles(userId, List.of(Vehicle.VehicleStatus.RENTED)));
        model.addAttribute("not_rentable", vehicleService.getUserVehicles(userId, List.of(Vehicle.VehicleStatus.NOT_RENTABLE)));
        return "dashboard";
    }
}
