package com.zakat.app.repository;

import com.zakat.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * UserRepository provides database operations for User entity.
 * 
 * Methods:
 * - findByEmail: Find user by email (for login)
 * - existsByEmail: Check if email is already registered
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
