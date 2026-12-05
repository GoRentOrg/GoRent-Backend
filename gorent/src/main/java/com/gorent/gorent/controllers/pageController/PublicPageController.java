package com.gorent.gorent.controllers.pageController;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.gorent.gorent.services.LocationService;

@Controller
public class PublicPageController {
    private final LocationService locationService;

    public PublicPageController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/register")
    public String registerPage(Model model){
        model.addAttribute("cities", locationService.getCities());
        model.addAttribute("streets", locationService.getStreets());
        return "register";
    }

    @GetMapping ("/login")
    public String loginPage(){
        return "login";
    }
}
