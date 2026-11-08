package com.gorent.gorent.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the public legal pages (SRS §4.1, §2.5.2).
 *
 * <p>Public — no login required. Templates are provided by the frontend.
 * See {@code docs/api-contract.md} §5.</p>
 * <ul>
 *   <li>GET {@code /terms-of-service} → view {@code terms-of-service}</li>
 *   <li>GET {@code /privacy-policy} → view {@code privacy-policy}</li>
 * </ul>
 *
 * <p><b>Note:</b> until the frontend adds {@code templates/terms-of-service.html} and
 * {@code templates/privacy-policy.html}, these URLs return an error page. This is expected
 * and does not affect the rest of the server.</p>
 */
@Controller
public class PoliciesAndTerms_Page_Controller {

    @GetMapping("/terms-of-service")
    public String termsOfService() {
        return "terms-of-service";
    }

    @GetMapping("/privacy-policy")
    public String privacyPolicy() {
        return "privacy-policy";
    }
}
