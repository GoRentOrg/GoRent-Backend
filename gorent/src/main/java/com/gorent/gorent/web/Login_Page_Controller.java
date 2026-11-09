package com.gorent.gorent.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the log-in page (SRS §3.1.1.2, §4.1).
 *
 * <p>GET {@code /login} → view {@code login}. Public — no login required.
 * See {@code docs/api-contract.md} §5.</p>
 *
 * <p>The page only displays the form. Logging in goes through the REST API:
 * {@code POST /api/login} (see {@code Login_REST_Controller}), then, if two-factor
 * authentication is on, {@code POST /api/login/verify} (see {@code OTP_REST_Controller}).</p>
 *
 * <p>This is also where visitors are sent when a page needs login or their session has
 * expired (contract §8).</p>
 *
 * <p><b>Note:</b> until the frontend adds {@code templates/login.html}, this URL returns an
 * error page. This is expected and does not affect the rest of the server.</p>
 */
@Controller
public class Login_Page_Controller {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
