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
import com.gorent.gorent.services.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class PublicPageController {
    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.repository.RegionRepository regionRepository;

    private final LocationService locationService;
    private final AuthService authService;
    private final SessionService sessionService;
    private final CityConstants cityConstants;
    private final StreetConstants streetConstants;
    private final UserService userService;

    public PublicPageController(LocationService locationService, AuthService authService, SessionService sessionService, CityConstants cityConstants, StreetConstants streetConstants, UserService userService) {
        this.locationService = locationService;
        this.authService = authService;
        this.sessionService = sessionService;
        this.cityConstants = cityConstants;
        this.streetConstants = streetConstants;
        this.userService = userService;
    }

    @org.springframework.beans.factory.annotation.Autowired
    private com.gorent.gorent.services.VehicleFinder vehicleFinder;

    @GetMapping ("/")
    public String basePage(Model model){
        if (sessionService.hasRole(Constants.Session.Roles.BASIC_USER))
            return "redirect:/dashboard"; // already logged in
        try { // the newest rentable vehicles, shown to visitors in place of sample cards
            var page = vehicleFinder.find(new com.gorent.gorent.services.VehicleFinder.Filter(null, null, null, null, null, null, "newest"), 1);
            model.addAttribute("featured", page.getContent().stream().limit(3).toList());
        } catch (RuntimeException e) {
            model.addAttribute("featured", java.util.List.of());
        }
        return "index";
    }

    @GetMapping("/register")
    public String registerPage(Model model, Authentication auth, HttpServletRequest request, HttpServletResponse res){
        if (sessionService.hasRole(Constants.Session.Roles.BASIC_USER))
            return "redirect:/dashboard";
        if(sessionService.hasRole(Constants.Session.Roles.Registration.STARTED)){
            userService.deleteTempUser(Long.valueOf(auth.getName()));
            sessionService.endSession(request, res);
        }
        model.addAttribute("cities", cityConstants.all());
        model.addAttribute("streets", streetConstants.all());
        model.addAttribute("regions", regionRepository.findAllByOrderByNameAsc());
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

    @GetMapping ("/video-guide")
    public String videoGuidePage() {
        return "video-guide";
    }

    @GetMapping ("/about")
    public String aboutPage(Model model){
        return "about";
    }
}
