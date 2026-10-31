package com.gorent.gorent.controller;

import com.gorent.gorent.dto.DeleteAccountRequest;
import com.gorent.gorent.model.AccountSettings;
import com.gorent.gorent.model.User;
import com.gorent.gorent.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * HTTP endpoints for managing the signed-in user's own account — information,
 * settings, deletion and a data export — backed by {@link AccountService}
 * (SRS §3.1.2).
 *
 * <p>The {@code userId} path variable stands in for the authenticated user until
 * Spring Security is wired up, at which point it should come from the principal.</p>
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /** Partially update changeable account information (only the sent fields). */
    @PatchMapping("/{userId}")
    public ResponseEntity<User> updateAccountInformation(
            @PathVariable Long userId,
            @RequestBody Map<String, String> changedFields) {
        return ResponseEntity.ok(accountService.updateAccountInformation(userId, changedFields));
    }

    /** Replace the user's experience/privacy/security settings. */
    @PutMapping("/{userId}/settings")
    public ResponseEntity<AccountSettings> updateSettings(
            @PathVariable Long userId,
            @RequestBody AccountSettings settings) {
        return ResponseEntity.ok(accountService.updateSettings(userId, settings));
    }

    /** Delete the account after re-authentication (password + username confirmation). */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteAccount(
            @PathVariable Long userId,
            @RequestBody DeleteAccountRequest request) {
        accountService.deleteAccount(userId, request.password(), request.usernameConfirmation());
        return ResponseEntity.noContent().build();
    }

    /** Export everything the system holds about the user (Right of Access). */
    @GetMapping("/{userId}/data")
    public ResponseEntity<byte[]> requestOwnData(@PathVariable Long userId) {
        byte[] data = accountService.requestOwnData(userId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"gorent-user-" + userId + "-data.json\"")
                .body(data);
    }
}
