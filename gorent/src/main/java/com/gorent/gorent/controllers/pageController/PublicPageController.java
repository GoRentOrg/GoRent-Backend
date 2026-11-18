package com.gorent.gorent.controllers.pageController;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class PublicPageController {

    public PublicPageController(){

    }
    @GetMapping 
    public String basePage(){
        return "forward:/basePage/index.html";
    }
}
