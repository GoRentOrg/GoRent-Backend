package com.gorent.gorent.repository;

import com.gorent.gorent.entity.UserAccount;
import com.gorent.gorent.entity.UserSimple;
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

    // returns the lightweight identity/credential view (UserSimple)
    @Query("SELECT new com.gorent.gorent.entity.UserSimple(" +
            "u.userId, u.username, u.email, u.passwordHash) " +
            "FROM UserAccount u " +
            "WHERE u.username = :identifier OR u.email = :identifier")
    Optional<UserSimple> findSimpleByUsernameOrEmail(@Param("identifier") String identifier);
}
//make user repository be able to grab from user simple
//make a method inside user repository that can take user simple
//make a controller that take from database to test it

//login need more field than simple
//Don't issue OTPs to unverified/deleted accounts need 	accountStatus
//5-failure lockout	 need failedLoginCount, lockedUntil