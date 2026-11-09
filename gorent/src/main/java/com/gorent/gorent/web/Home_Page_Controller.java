package com.gorent.gorent.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the public landing page (SRS §4.1 "base page").
 *
 * <p>GET {@code /} → view {@code home} ({@code templates/home.html}, provided by the frontend).
 * Public — no login required. See {@code docs/api-contract.md} §5.</p>
 */
@Controller
public class Home_Page_Controller {

    @GetMapping("/")
    public String home() {
        return "home";
    }
}
