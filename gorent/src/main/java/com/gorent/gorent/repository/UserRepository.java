package com.gorent.gorent.repository;

import com.gorent.gorent.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Data-access for {@link User}.
 *
 * <p>Extends Spring Data's {@link JpaRepository}, so the CRUD methods (save,
 * findById, delete, …) come for free; Spring generates the implementation at
 * runtime from the method names below — there is nothing to implement by hand.</p>
 *
 * <p>The lookups here back the auth and account flows: {@code findByUsername} /
 * {@code findByEmail} resolve a login identifier to an account, and the
 * {@code existsBy…} checks enforce the uniqueness rules during registration and
 * email changes.</p>
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Resolve a login/display handle to its account. */
    Optional<User> findByUsername(String username);

    /** Resolve an email to its account (used for login and verification). */
    Optional<User> findByEmail(String email);

    /** Uniqueness guard for registration / email change. */
    boolean existsByEmail(String email);

    /** Uniqueness guard for username selection. */
    boolean existsByUsername(String username);
}
