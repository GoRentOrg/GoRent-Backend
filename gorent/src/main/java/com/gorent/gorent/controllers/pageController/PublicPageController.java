package com.gorent.gorent.controllers.pageController;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicPageController {

    public PublicPageController(){

    }
    @GetMapping("/")
    public String basePage(){
        return "forward:/basePage/index.html";
    }
}
