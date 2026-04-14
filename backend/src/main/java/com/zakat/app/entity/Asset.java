package com.zakat.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Asset represents a single asset/wealth item owned by a user.
 * Each asset belongs to a category and has a specific amount in a currency.
 * 
 * Assets are used to calculate Zakatable wealth. Only assets in Zakatable 
 * categories count towards Zakat calculation.
 * 
 * Fields:
 * - id: Primary key
 * - user: Owner of the asset
 * - category: The category this asset belongs to (e.g., "Cash & Bank")
 * - amount: The monetary value (stored with 2 decimal places)
 * - currency: ISO currency code (e.g., CAD, INR, USD)
 * - valuationDate: When the asset value was last updated
 * - notes: Optional notes about the asset
 * - createdAt/updatedAt: Timestamps managed by Hibernate
 */
@Entity
@Table(name = "assets")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private AssetCategory category;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "valuation_date", nullable = false)
    private LocalDate valuationDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
