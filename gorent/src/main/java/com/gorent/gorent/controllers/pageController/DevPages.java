package com.gorent.gorent.controllers.pageController;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller 
@Profile ("dev")
@RequestMapping ("/dev")
public class DevPages {

    @GetMapping ("/login")
    public String devBasedLogin(){
        return "dev-login";
    }
}
