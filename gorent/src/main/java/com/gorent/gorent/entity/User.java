package com.gorent.gorent.entity;

import com.gorent.gorent.configurations.Constants;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    public enum AccountStatus {
        PENDING_VERIFICATION, ACTIVE, SUSPENDED, DELETION_PENDING
    }

    public enum UserRole {
        USER, MODERATOR
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username", length = 30, nullable = false, unique = true)
    private String username;

    @Column(name = "email", length = 254, nullable = false, unique = true)
    private String email;

    @Column(name = "nickname", length = 50)
    private String nickname;

    @Column(name = "first_name", length = 50, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 50, nullable = false)
    private String lastName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "password_hash", length = 255, nullable = false)
    private String passwordHash;

    @Column(name = "failed_login_count", nullable = false)
    private Integer failedLoginCount = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 32)
    private AccountStatus accountStatus = Constants.Session.Roles.Registration.DEFAULT_ACCOUNT_STATUS;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false, length = 20)
    private UserRole userRole = UserRole.USER;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "streetID", nullable = false)
    private Street street;
    
    @Column(name = "two_factor_enabled", nullable = false)
    private Boolean twoFactorEnabled = true;

    @Column(name = "show_location", nullable = false)
    private Boolean showLocation = false;

    @Column(name = "show_email", nullable = false)
    private Boolean showEmail = true;

    @Column(name = "show_phone", nullable = false)
    private Boolean showPhone = false;

    @Column(name = "show_real_name", nullable = false)
    private Boolean showRealName = false;

    @Column(name = "show_dob", nullable = false)
    private Boolean showDob = true;

    public Boolean getShowDob() {
        return showDob;
    }

    public void setShowDob(Boolean showDob) {
        this.showDob = showDob;
    }

    @Column(name = "auto_rent_on_return", nullable = false)
    private Boolean autoRentOnReturn = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "dob", nullable = false)
    private LocalDate dob;

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public User(String username, String email, String firstName, String lastName, String passwordHash, Street street,
            LocalDate dob) {
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.passwordHash = passwordHash;
        this.street = street;
        this.dob = dob;
    }

    public User() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null)
            this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long userId) {
        this.id = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Integer getFailedLoginCount() {
        return failedLoginCount;
    }

    public void setFailedLoginCount(Integer c) {
        this.failedLoginCount = c;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus s) {
        this.accountStatus = s;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole r) {
        this.userRole = r;
    }

    public Street getStreet() {
        return street;
    }

    public void setStreet(Street street) {
        this.street = street;
    }

    public Boolean getTwoFactorEnabled() {
        return twoFactorEnabled;
    }

    public void setTwoFactorEnabled(Boolean b) {
        this.twoFactorEnabled = b;
    }

    public Boolean getShowLocation() {
        return showLocation;
    }

    public void setShowLocation(Boolean b) {
        this.showLocation = b;
    }

    public Boolean getShowEmail() {
        return showEmail;
    }

    public void setShowEmail(Boolean b) {
        this.showEmail = b;
    }

    public Boolean getShowPhone() {
        return showPhone;
    }

    public void setShowPhone(Boolean b) {
        this.showPhone = b;
    }

    public Boolean getShowRealName() {
        return showRealName;
    }

    public void setShowRealName(Boolean b) {
        this.showRealName = b;
    }

    public Boolean getAutoRentOnReturn() {
        return autoRentOnReturn;
    }

    public void setAutoRentOnReturn(Boolean b) {
        this.autoRentOnReturn = b;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}