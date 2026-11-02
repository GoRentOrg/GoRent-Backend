package com.gorent.gorent.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page controller — serves an HTML page, not JSON.
 *
 * <p>A {@code @Controller} method returns a <em>view name</em>: Spring looks up
 * the matching Thymeleaf template under {@code src/main/resources/templates}
 * (here {@code templates/home.html}), renders it to HTML, and sends that to the
 * browser. Values passed via {@link Model} are available in the template.</p>
 *
 * <p>GET {@code /}</p>
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "GoRent");
        return "home"; // -> templates/home.html
    }
}
