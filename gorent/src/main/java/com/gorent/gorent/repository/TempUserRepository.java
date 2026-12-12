package com.gorent.gorent.repository;

import com.gorent.gorent.entity.TempUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TempUserRepository extends JpaRepository<TempUser, Long> {

    Optional<TempUser> findByEmail(String email);

    // registration must also reject identifiers held by PENDING registrations
    boolean existsByUsername(String username);

    boolean existsByEmailAndVerified(String email, Boolean verified);

    boolean existsByEmail(String email);

    // scheduled sweep: registrations that were never verified
    @Modifying
    @Query("DELETE FROM TempUser t WHERE t.expireAt < :now")
    int deleteExpired(@Param("now") java.time.Instant now);
}