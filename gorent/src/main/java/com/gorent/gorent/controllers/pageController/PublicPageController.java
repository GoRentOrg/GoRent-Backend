package com.gorent.gorent.controllers.pageController;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicPageController {

    @GetMapping("/register")
    public String registerPage(){
        return "register";
    }

    @GetMapping ("/login")
    public String loginPage(){
        return "login";
    }
}
