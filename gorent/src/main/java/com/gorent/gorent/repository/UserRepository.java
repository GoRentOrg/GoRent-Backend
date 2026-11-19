package com.gorent.gorent.repository;

import com.gorent.gorent.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserAccount, Long> {

    // login page has ONE field: username or email (SRS 3.1.1.2)
    @Query("SELECT u FROM UserAccount u " +
            "WHERE u.username = :identifier OR u.email = :identifier")
    Optional<UserAccount> findByUsernameOrEmail(@Param("identifier") String identifier);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}