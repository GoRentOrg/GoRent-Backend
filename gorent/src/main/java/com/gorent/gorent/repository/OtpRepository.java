package com.gorent.gorent.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.gorent.gorent.entity.Otp;
import com.gorent.gorent.entity.OtpDetails;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
    Optional<Otp> findById(Long id);

    @Query ("""
        SELECT new com.gorent.gorent.entity.OtpDetails(
        o.id, o.user.id, o.purpose, o.codeHash, o.expiresAt, o.attempts)
        FROM Otp o
        WHERE o.id = :id
        """)
    Optional<OtpDetails> findDetailsById(Long id);
}