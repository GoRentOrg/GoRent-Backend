package com.gorent.gorent.repository;

import com.gorent.gorent.entity.User;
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
}