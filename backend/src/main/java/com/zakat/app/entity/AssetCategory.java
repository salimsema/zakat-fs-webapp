package com.zakat.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * AssetCategory represents a category for grouping assets.
 * Each user can have their own set of categories (e.g., Cash & Bank, Gold & Silver).
 * 
 * Categories can be either Zakatable or non-Zakatable.
 * Default categories are seeded on user registration.
 * 
 * Fields:
 * - id: Primary key
 * - user: Owner of this category (many-to-one relationship)
 * - name: Category name (e.g., "Gold & Silver")
 * - description: Optional description
 * - zakatable: Whether assets in this category are subject to Zakat
 * - createdAt: Creation timestamp
 */
@Entity
@Table(name = "asset_categories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Boolean zakatable;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
