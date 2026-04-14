package com.zakat.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * User entity represents a registered user of the Zakat application.
 * Each user has their own set of assets, categories, and Zakat calculations.
 * 
 * Fields:
 * - id: Primary key (auto-generated)
 * - email: Unique login identifier
 * - passwordHash: BCrypt-encoded password
 * - fullName: User's display name
 * - createdAt: Account creation timestamp (auto-set by Hibernate)
 * - updatedAt: Last modification timestamp (auto-set by Hibernate)
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
