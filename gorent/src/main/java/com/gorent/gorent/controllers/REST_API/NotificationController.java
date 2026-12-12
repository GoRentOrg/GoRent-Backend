package com.gorent.gorent.controllers.REST_API;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorent.gorent.services.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public NotificationService.Summary mine(Authentication auth) {
        return service.summary(Long.parseLong(auth.getName()));
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> readAll(Authentication auth) {
        service.markAllRead(Long.parseLong(auth.getName()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> read(@PathVariable Long id, Authentication auth) {
        service.markRead(Long.parseLong(auth.getName()), id);
        return ResponseEntity.noContent().build();
    }
}
