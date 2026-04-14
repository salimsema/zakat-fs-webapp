package com.zakat.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Payment represents a Zakat payment made by a user.
 * Each payment is linked to a specific ZakatCalculation (optional).
 * 
 * Payments can be recorded against a specific calculation year, or independently.
 * When a payment is made, the related calculation's status may be updated to PAID.
 * 
 * Fields:
 * - id: Primary key
 * - user: User who made the payment
 * - calculation: Optional link to the Zakat calculation this payment applies to
 * - amountPaid: Amount paid in INR
 * - paymentDate: Date the payment was made
 * - paymentMethod: How payment was made (e.g., "Bank Transfer", "Cash")
 * - reference: Reference number or organization (e.g., "Islamic Relief Canada")
 * - notes: Optional notes
 * - createdAt: Timestamp when payment was recorded
 */
@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calculation_id")
    private ZakatCalculation calculation;

    @Column(name = "amount_paid", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountPaid;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payment_method")
    private String paymentMethod;

    private String reference;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
