package com.gorent.gorent.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_settings")
public class UserSettings {

    public enum Theme {
        LIGHT, DARK, SYSTEM
    }

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @Column(name = "two_factor_enabled", nullable = false)
    private Boolean twoFactorEnabled = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "theme", nullable = false, length = 10)
    private Theme theme = Theme.SYSTEM;

    @Column(name = "show_location", nullable = false)
    private Boolean showLocation = false;

    @Column(name = "show_email", nullable = false)
    private Boolean showEmail = true;

    @Column(name = "show_phone", nullable = false)
    private Boolean showPhone = false;

    @Column(name = "cookies_allowed", nullable = false)
    private Boolean cookiesAllowed = false;

    @Column(name = "consent_at")
    private LocalDateTime consentAt;

    @Column(name = "auto_rent_on_return", nullable = false)
    private Boolean autoRentOnReturn = false;

    public UserSettings() {
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }

    public Boolean getTwoFactorEnabled() { return twoFactorEnabled; }
    public void setTwoFactorEnabled(Boolean twoFactorEnabled) { this.twoFactorEnabled = twoFactorEnabled; }

    public Theme getTheme() { return theme; }
    public void setTheme(Theme theme) { this.theme = theme; }

    public Boolean getShowLocation() { return showLocation; }
    public void setShowLocation(Boolean showLocation) { this.showLocation = showLocation; }

    public Boolean getShowEmail() { return showEmail; }
    public void setShowEmail(Boolean showEmail) { this.showEmail = showEmail; }

    public Boolean getShowPhone() { return showPhone; }
    public void setShowPhone(Boolean showPhone) { this.showPhone = showPhone; }

    public Boolean getCookiesAllowed() { return cookiesAllowed; }
    public void setCookiesAllowed(Boolean cookiesAllowed) { this.cookiesAllowed = cookiesAllowed; }

    public LocalDateTime getConsentAt() { return consentAt; }
    public void setConsentAt(LocalDateTime consentAt) { this.consentAt = consentAt; }

    public Boolean getAutoRentOnReturn() { return autoRentOnReturn; }
    public void setAutoRentOnReturn(Boolean autoRentOnReturn) { this.autoRentOnReturn = autoRentOnReturn; }
}