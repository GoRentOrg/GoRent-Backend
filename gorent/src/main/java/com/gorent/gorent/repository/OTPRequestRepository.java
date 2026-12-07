package com.gorent.gorent.repository;

import com.gorent.gorent.entity.OTPRequest;
import com.gorent.gorent.entity.OTPRequest.OtpType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OTPRequestRepository extends JpaRepository<OTPRequest, Long> {

    // latest outstanding OTP for a user (rows are no longer one-per-user,
    // so ordering matters; service invalidates older ones on issue)
    Optional<OTPRequest> findFirstByUser_UserIdAndOtpTypeOrderByTtlDesc(
            Long userId, OtpType otpType);

    @Query("SELECT o FROM OTPRequest o WHERE o.user.userId = :userId " +
            "AND o.otpType = :type AND o.ttl > :now")
    List<OTPRequest> findValidForUser(@Param("userId") Long userId,
                                      @Param("type") OtpType type,
                                      @Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM OTPRequest o WHERE o.user.userId = :userId")
    void deleteAllForUser(@Param("userId") Long userId);

    // scheduled sweep: expired codes
    @Modifying
    @Query("DELETE FROM OTPRequest o WHERE o.ttl < :now")
    int deleteExpired(@Param("now") LocalDateTime now);
}