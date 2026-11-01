package com.gorent.gorent.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page controller — serves the API demo page.
 *
 * <p>GET {@code /demo} renders {@code templates/demo.html}, a page whose
 * JavaScript ({@code /js/app.js}) calls the REST controllers in the browser, so
 * you can see the page layer and the REST layer working together.</p>
 */
@Controller
public class DemoController {

    @GetMapping("/demo")
    public String demo(Model model) {
        model.addAttribute("title", "GoRent · API Demo");
        return "demo"; // -> templates/demo.html
    }
}
