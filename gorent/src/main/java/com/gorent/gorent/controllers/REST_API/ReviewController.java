package com.gorent.gorent.controllers.REST_API;

import com.gorent.gorent.services.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/review")
public class ReviewController {
    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    public record ReviewBody(Long requestId, Integer rating, String comment) {}

    @PostMapping
    public ResponseEntity<Void> submit(@RequestBody ReviewBody body, Authentication auth) {
        service.submit(Long.parseLong(auth.getName()), body.requestId(), body.rating(), body.comment());
        return ResponseEntity.noContent().build();
    }
}
