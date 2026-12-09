package com.gorent.gorent.repository;

import com.gorent.gorent.entity.UserAccount;
import com.gorent.gorent.entity.UserDetails;
import com.gorent.gorent.entity.UserMinimal;
import com.gorent.gorent.entity.UserSettingsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Modifying;
import com.gorent.gorent.entity.UserAccount.AccountStatus;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserAccount, Long> {

    // ---------- entity (flows needing guards/writes) ----------

    // login page has ONE field: username or email (SRS 3.1.1.2)
    @Query("SELECT u FROM UserAccount u " +
            "WHERE u.username = :identifier OR u.email = :identifier")
    Optional<UserAccount> findByUsernameOrEmail(@Param("identifier") String identifier);

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    // ---------- UserMinimal ----------

    @Query("SELECT new com.gorent.gorent.entity.UserMinimal(" +
            "u.userId, u.username, u.email, u.passwordHash) " +
            "FROM UserAccount u " +
            "WHERE u.username = :identifier OR u.email = :identifier")
    Optional<UserMinimal> findMinimalByUsernameOrEmail(@Param("identifier") String identifier);

    @Query("SELECT new com.gorent.gorent.entity.UserMinimal(" +
            "u.userId, u.username, u.email, u.passwordHash) " +
            "FROM UserAccount u WHERE u.userId = :userId")
    Optional<UserMinimal> findMinimalByUserId(@Param("userId") Long userId);

    // ---------- UserSettingsRecord ----------

    @Query("SELECT new com.gorent.gorent.entity.UserSettingsRecord(" +
            "u.userId, u.username, u.email, u.twoFactorEnabled, u.showRealName, " +
            "u.showLocation, u.showEmail, u.showPhone, u.autoRentOnReturn) " +
            "FROM UserAccount u WHERE u.userId = :userId")
    Optional<UserSettingsRecord> findSettingsByUserId(@Param("userId") Long userId);

    @Query("SELECT new com.gorent.gorent.entity.UserSettingsRecord(" +
            "u.userId, u.username, u.email, u.twoFactorEnabled, u.showRealName, " +
            "u.showLocation, u.showEmail, u.showPhone, u.autoRentOnReturn) " +
            "FROM UserAccount u WHERE u.username = :username")
    Optional<UserSettingsRecord> findSettingsByUsername(@Param("username") String username);

    // ---------- UserDetails ----------

    @Query("SELECT new com.gorent.gorent.entity.UserDetails(" +
            "u.userId, u.username, u.email, u.nickname, u.firstName, u.lastName, " +
            "u.dob, u.phone, " +
            "CAST(u.accountStatus AS string), CAST(u.userRole AS string), " +
            "s.streetName, s.streetId, c.cityName, c.cityId, " +
            "u.twoFactorEnabled, u.showRealName, u.showLocation, " +
            "u.showEmail, u.showPhone, u.autoRentOnReturn, u.createdAt) " +
            "FROM UserAccount u " +
            "JOIN u.street s JOIN s.city c " +
            "WHERE u.userId = :userId")
    Optional<UserDetails> findDetailsByUserId(@Param("userId") Long userId);

    @Query("SELECT new com.gorent.gorent.entity.UserDetails(" +
            "u.userId, u.username, u.email, u.nickname, u.firstName, u.lastName, " +
            "u.dob, u.phone, " +
            "CAST(u.accountStatus AS string), CAST(u.userRole AS string), " +
            "s.streetName, s.streetId, c.cityName, c.cityId, " +
            "u.twoFactorEnabled, u.showRealName, u.showLocation, " +
            "u.showEmail, u.showPhone, u.autoRentOnReturn, u.createdAt) " +
            "FROM UserAccount u " +
            "JOIN u.street s JOIN s.city c " +
            "WHERE u.username = :username")
    Optional<UserDetails> findDetailsByUsername(@Param("username") String username);

    // all owners of a given vehicle list / moderator listing
    @Query("SELECT new com.gorent.gorent.entity.UserDetails(" +
            "u.userId, u.username, u.email, u.nickname, u.firstName, u.lastName, " +
            "u.dob, u.phone, " +
            "CAST(u.accountStatus AS string), CAST(u.userRole AS string), " +
            "s.streetName, s.streetId, c.cityName, c.cityId, " +
            "u.twoFactorEnabled, u.showRealName, u.showLocation, " +
            "u.showEmail, u.showPhone, u.autoRentOnReturn, u.createdAt) " +
            "FROM UserAccount u " +
            "JOIN u.street s JOIN s.city c " +
            "WHERE u.userId IN :userIds")
    List<UserDetails> findDetailsByUserIds(@Param("userIds") List<Long> userIds);


    // Scheduled sweep for registrations that never verified.
// Call from a @Transactional method. OTP rows go with them (ON DELETE CASCADE).
    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM UserAccount u WHERE u.accountStatus = :status AND u.createdAt < :before")
    int deleteUnverifiedBefore(@Param("status") AccountStatus status,
                               @Param("before") LocalDateTime before);





}