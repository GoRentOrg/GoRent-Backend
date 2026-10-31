package com.gorent.service;

import com.gorent.model.AccountSettings;
import com.gorent.model.User;

import java.util.Map;

/**
 * Account management: changing account information, settings, deletion and data
 * requests, plus viewing public user profiles (SRS 3.1.2, 3.1.2.3, 3.1.4.3).
 *
 * <p>Skeleton: abstract methods only. Only modified fields are sent/updated
 * (SRS 3.1.2.1). Changing the email re-triggers verification.</p>
 */
public interface AccountService {

    /**
     * Update changeable account information (nickname, password, email, phone,
     * location). Only the provided (changed) fields are applied (SRS 3.1.2.1).
     */
    User updateAccountInformation(Long userId, Map<String, String> changedFields);

    /** Update experience/privacy/security settings (SRS 3.1.2.2). */
    AccountSettings updateSettings(Long userId, AccountSettings settings);

    /**
     * Delete the account after password re-confirmation and username
     * confirmation. Creates an archive record and blocks the username from
     * re-login (SRS 3.1.2.2).
     */
    void deleteAccount(Long userId, String rawPassword, String usernameConfirmation);

    /** Produce a file of all data collected about the user (Right of Access, SRS 3.1.2.2). */
    byte[] requestOwnData(Long userId);

    /**
     * Fetch another user's public profile, honouring show-email / show-phone
     * toggles of that user (SRS 3.1.2.3, 3.1.4.3).
     */
    User viewPublicProfile(String username);
}
