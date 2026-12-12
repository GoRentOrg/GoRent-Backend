package com.gorent.gorent.controllers.REST_API;

import com.gorent.gorent.services.AvatarService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@RestController
public class AvatarController {
    private final AvatarService avatars;

    public AvatarController(AvatarService avatars) {
        this.avatars = avatars;
    }

    @GetMapping("/avatar/{userId}")
    public ResponseEntity<Resource> get(@PathVariable Long userId) {
        Path p = avatars.path(userId);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic())
                .body(new FileSystemResource(p));
    }

    @PostMapping("/api/account/avatar")
    public ResponseEntity<Void> upload(@RequestParam("file") MultipartFile file, Authentication auth) {
        avatars.save(Long.parseLong(auth.getName()), file);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/account/avatar/delete")
    public ResponseEntity<Void> remove(Authentication auth) {
        avatars.delete(Long.parseLong(auth.getName()));
        return ResponseEntity.noContent().build();
    }
}
