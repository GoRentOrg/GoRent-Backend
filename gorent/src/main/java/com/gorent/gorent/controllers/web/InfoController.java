package com.gorent.gorent.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page controller — serves the info page.
 *
 * <p>GET {@code /info} renders {@code templates/info.html}.</p>
 */
@Controller
public class InfoController {

    @GetMapping("/info")
    public String info(Model model) {
        model.addAttribute("title", "GoRent · Info");
        return "info"; // -> templates/info.html
    }
}
