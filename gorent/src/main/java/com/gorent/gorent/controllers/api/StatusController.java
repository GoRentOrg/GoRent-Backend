package com.gorent.gorent.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * REST controller — returns JSON data, not a web page.
 *
 * <p>{@code @RestController} means every method's return value is serialized
 * straight to the HTTP response body (as JSON here), rather than naming an HTML
 * view. This endpoint simply reports that the server is up.</p>
 *
 * <p>GET {@code /api/status}</p>
 */
@RestController
@RequestMapping("/api")
public class StatusController {

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "status", "UP",
                "service", "gorent",
                "time", Instant.now().toString()
        );
    }
}
