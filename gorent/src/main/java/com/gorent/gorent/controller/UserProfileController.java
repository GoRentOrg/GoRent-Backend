package com.gorent.gorent.controller;

import com.gorent.gorent.model.User;
import com.gorent.gorent.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP endpoint for viewing another user's public profile by username
 * (SRS §3.1.2.3, §3.1.4.3). The response includes contact fields only where that
 * user's privacy toggles allow it — enforced by {@link AccountService}.
 */
@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final AccountService accountService;

    public UserProfileController(AccountService accountService) {
        this.accountService = accountService;
    }

    /** Fetch a user's public profile by username. */
    @GetMapping("/{username}")
    public ResponseEntity<User> viewPublicProfile(@PathVariable String username) {
        return ResponseEntity.ok(accountService.viewPublicProfile(username));
    }
}
