package com.gorent.gorent.controllers.pageController;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller 
public class OtherPagesController {

    @GetMapping("/success")
    public String successPage(){
        return "success";
    }
}
