package com.gorent.gorent.controllers.pageController;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.gorent.gorent.services.UserService;

@Controller 
public class UserPageController {
    private final UserService userService;

    public UserPageController(UserService userService) {
        this.userService = userService;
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
    public String getDashboardPage(Model model){
        return "dashboard";
    }
}
