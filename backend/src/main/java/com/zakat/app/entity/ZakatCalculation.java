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
 * ZakatCalculation represents a single Zakat calculation for a user in a Hijri year.
 * This is the core entity that tracks the benchmark-based Zakat calculation.
 * 
 * CALCULATION METHOD (Benchmark):
 * - First year: SETUP status - no Zakat due, establishes benchmark
 * - Subsequent years: Zakatable = min(current wealth, previous benchmark) per category
 * - New wealth becomes Zakatable in the following year when it rolls into benchmark
 * 
 * STATUS VALUES:
 * - SETUP: First year calculation (benchmark established, no Zakat due)
 * - PENDING: Zakat calculated but not fully paid
 * - PAID: Zakat fully paid
 * 
 * Fields:
 * - id: Primary key
 * - user: Owner of this calculation
 * - totalZakatableWealth: Sum of Zakatable assets (after benchmark comparison)
 * - nisabThreshold: 85g gold value at time of calculation
 * - zakatOwed: 2.5% of Zakatable wealth (if above nisab)
 * - previousPending: Unpaid Zakat from previous years
 * - grandTotalDue: Total amount due (zakatOwed + previousPending)
 * - hijriYear: The Hijri year (e.g., 1447)
 * - calculationDate: Gregorian date of calculation
 * - status: SETUP, PENDING, or PAID
 * - benchmarkJson: JSON snapshot of wealth per category (for next year's comparison)
 * - goldPricePerGram: Gold price used for nisab calculation
 * - exchangeRateJson: Exchange rates used to convert all currencies to INR
 * - advancePaymentOnNewWealth: Whether user opted to pay on new wealth too
 * - advancePaymentAmount: Extra amount paid on new wealth
 * - totalPaid: Sum of all payments for this calculation
 */
@Entity
@Table(name = "zakat_calculations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZakatCalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "total_zakatable_wealth", precision = 15, scale = 2)
    private BigDecimal totalZakatableWealth;

    @Column(name = "nisab_threshold", precision = 15, scale = 2)
    private BigDecimal nisabThreshold;

    @Column(name = "zakat_owed", precision = 15, scale = 2)
    private BigDecimal zakatOwed;

    @Column(name = "previous_pending", precision = 15, scale = 2)
    private BigDecimal previousPending;

    @Column(name = "grand_total_due", precision = 15, scale = 2)
    private BigDecimal grandTotalDue;

    @Column(name = "hijri_year")
    private Integer hijriYear;

    @Column(name = "calculation_date", nullable = false)
    private LocalDate calculationDate;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "benchmark_json", columnDefinition = "JSON")
    private String benchmarkJson;

    @Column(name = "gold_price_per_gram", precision = 10, scale = 2)
    private BigDecimal goldPricePerGram;

    @Column(name = "exchange_rate_json", columnDefinition = "JSON")
    private String exchangeRateJson;

    @Column(name = "advance_payment_on_new_wealth")
    private Boolean advancePaymentOnNewWealth;

    @Column(name = "advance_payment_amount", precision = 15, scale = 2)
    private BigDecimal advancePaymentAmount;

    @Column(name = "total_paid", precision = 15, scale = 2)
    private BigDecimal totalPaid;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
