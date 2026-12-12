package com.gorent.gorent.controllers.REST_API;

import com.gorent.gorent.services.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment")
public class CommentController {
    private final CommentService service;

    public CommentController(CommentService service) {
        this.service = service;
    }

    public record AddBody(Long vehicleId, String text, Long parentId) {}
    public record DeleteBody(Long id) {}

    @PostMapping("/add")
    public ResponseEntity<Void> add(@RequestBody AddBody b, Authentication auth) {
        service.add(Long.parseLong(auth.getName()), b.vehicleId(), b.text(), b.parentId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/delete")
    public ResponseEntity<Void> delete(@RequestBody DeleteBody b, Authentication auth) {
        service.delete(Long.parseLong(auth.getName()), b.id());
        return ResponseEntity.noContent().build();
    }
}
