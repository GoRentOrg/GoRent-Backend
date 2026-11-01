package com.gorent.gorent.dto;

/**
 * Request body for deleting an account. Re-authentication is required: the
 * current password plus the username re-typed as confirmation (SRS §3.1.2.2).
 *
 * @param password             the current password, re-entered
 * @param usernameConfirmation the username, re-typed to confirm intent
 */
public record DeleteAccountRequest(String password, String usernameConfirmation) {
}
