package com.gorent.gorent.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the registration page (SRS §3.1.1.1, §4.1).
 *
 * <p>GET {@code /register} → view {@code register}. Public — no login required.
 * See {@code docs/api-contract.md} §5.</p>
 *
 * <p>The page only displays the form. The registration itself goes through the REST API
 * ({@code POST /api/register}, {@code /api/register/verify}, … — see {@code Register_REST_Controller}),
 * called by the page's JavaScript.</p>
 *
 * <p><b>Note:</b> until the frontend adds {@code templates/register.html}, this URL returns an
 * error page. This is expected and does not affect the rest of the server.</p>
 */
@Controller
public class Register_Page_Controller {

    @GetMapping("/register")
    public String register() {
        return "register";
    }
}
