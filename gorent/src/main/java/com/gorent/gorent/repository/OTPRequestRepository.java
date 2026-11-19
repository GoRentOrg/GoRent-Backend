package com.gorent.gorent.repository;

import com.gorent.gorent.entity.OTPRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OTPRequestRepository extends JpaRepository<OTPRequest, Long> {

    // PK is user_id: findById(userId) inherited = "the user's outstanding OTP"
    // issuing a new OTP = save() (overwrites the old row), one row per user

    @Modifying
    @Query("DELETE FROM OTPRequest o WHERE o.user.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}