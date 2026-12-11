package com.gorent.gorent.repository;

import com.gorent.gorent.DTOs.UserData;
import com.gorent.gorent.entity.User;
import com.gorent.gorent.entity.UserDetails;
import com.gorent.gorent.entity.UserSimple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("""
            SELECT u FROM User u
            WHERE u.username = :identifier OR u.email = :identifier
            """)
    Optional<User> findByUsernameOrEmail(@Param("identifier") String identifier);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("""
            SELECT new com.gorent.gorent.entity.UserSimple(
                    u.id, u.username, u.email, u.passwordHash)
            FROM User u
            WHERE u.username = :identifier OR u.email = :identifier
            """)
    Optional<UserSimple> findSimpleByUsernameOrEmail(@Param("identifier") String identifier);
    @Query("""
            SELECT new com.gorent.gorent.entity.UserSimple(
                    u.id, u.username, u.email, u.passwordHash)
            FROM User u
            WHERE u.id = :id
            """)
    Optional<UserSimple> findSimpleById(@Param("id") Long id);

    @Query("""
            SELECT new com.gorent.gorent.entity.UserDetails(
                u.id, u.username, u.email, u.firstName, u.lastName, u.phone,
                c.name, s.name, u.dob,
                u.twoFactorEnabled, u.showLocation, u.showEmail, u.showPhone,
                u.showRealName, u.autoRentOnReturn)
            FROM User u
            JOIN u.street s
            JOIN s.city c
            WHERE u.id = :id
            """)
    Optional<UserDetails> findDetailsById(@Param("id") Long id);

    @Query("""
            SELECT new com.gorent.gorent.entity.UserDetails(
                u.id, u.username, u.email, u.firstName, u.lastName, u.phone,
                c.name, s.name, u.dob,
                u.twoFactorEnabled, u.showLocation, u.showEmail, u.showPhone,
                u.showRealName, u.autoRentOnReturn)
            FROM User u
            JOIN u.street s
            JOIN s.city c
            WHERE u.username = :username
            """)
    Optional<UserDetails> findDetailsByUsername(@Param("username") String username);

    @Query("""
            SELECT new com.gorent.gorent.entity.UserDetails(
                u.id, u.username, u.email, u.firstName, u.lastName, u.phone,
                c.name, s.name, u.dob,
                u.twoFactorEnabled, u.showLocation, u.showEmail, u.showPhone,
                u.showRealName, u.autoRentOnReturn)
            FROM User u
            JOIN u.street s
            JOIN s.city c
            WHERE u.email = :email
            """)
    Optional<UserDetails> findDetailsByEmail(@Param("email") String email);

    User getReferenceByUsername(String username);

    boolean existsByIdAndAccountStatus(Long id, User.AccountStatus accountStatus);

    @Query("""
            SELECT new com.gorent.gorent.DTOs.UserData(
                u.id,
                u.username,
                u.email,
                u.nickname,
                u.firstName,
                u.lastName,
                u.phone,
                u.failedLoginCount,
                u.accountStatus,
                u.userRole,
                c.name,
                s.name,
                u.twoFactorEnabled,
                u.showLocation,
                u.showEmail,
                u.showPhone,
                u.showRealName,
                u.showDob,
                CAST((SELECT COUNT(v) FROM Vehicle v WHERE v.owner = u) AS integer)
            )
            FROM User u
            LEFT JOIN u.street s
            LEFT JOIN s.city c
            WHERE u.id = :userId
            """)
    Optional<UserData> findUserDataById(@Param("userId") Long userId);
}