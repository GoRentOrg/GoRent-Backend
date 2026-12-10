package com.gorent.gorent.controllers.pageController;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.gorent.gorent.configurations.CityConstants;
import com.gorent.gorent.configurations.Constants;
import com.gorent.gorent.configurations.StreetConstants;
import com.gorent.gorent.services.AuthService;
import com.gorent.gorent.services.LocationService;
import com.gorent.gorent.services.SessionService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class PublicPageController {
    private final LocationService locationService;
    private final AuthService authService;
    private final SessionService sessionService;
    private final CityConstants cityConstants;
    private final StreetConstants streetConstants;

    public PublicPageController(LocationService locationService, AuthService authService, SessionService sessionService, CityConstants cityConstants, StreetConstants streetConstants) {
        this.locationService = locationService;
        this.authService = authService;
        this.sessionService = sessionService;
        this.cityConstants = cityConstants;
        this.streetConstants = streetConstants;
    }

    @GetMapping ("/")
    public String basePage(){
        return "index";
    }

    @GetMapping("/register")
    public String registerPage(Model model, Authentication auth, HttpServletRequest request){
        if (sessionService.hasRole(Constants.Session.Roles.BASIC_USER))
            return "redirect:/dashboard";
        model.addAttribute("cities", cityConstants.all());
        model.addAttribute("streets", streetConstants.all());
        return "registration";
    }

    @GetMapping ("/login")
    public String loginPage(Authentication auth, Model model){
        if (sessionService.hasRole(Constants.Session.Roles.BASIC_USER))
            return "redirect:/dashboard";
        return "login";
    }

    @GetMapping ({"/pp", "/privacy-policy"})
    public String privacyPolicyPage(Model model){
        return "privacy";
    }

    @GetMapping ({"/terms-of-service", "/terms"})
    public String termsOfServicePage(Model model){
        return "terms";
    }

    @GetMapping ("/about")
    public String aboutPage(Model model){
        return "about";
    }
}
