package com.gorent.gorent.api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller — demonstrates the full round trip: the browser sends data to
 * the server, the server processes it, and returns a result.
 *
 * <p>{@code @RequestBody} binds the incoming JSON body to a Java object (a
 * {@link Map} here). The method reads it, derives a small result, and returns
 * JSON back to the caller.</p>
 *
 * <p>POST {@code /api/echo} with a JSON body, e.g. {@code {"name":"Sara"}}</p>
 */
@RestController
@RequestMapping("/api")
public class EchoController {

    @PostMapping("/echo")
    public Map<String, Object> echo(@RequestBody Map<String, Object> body) {
        return Map.of(
                "received", body,
                "fieldCount", body.size()
        );
    }
}
