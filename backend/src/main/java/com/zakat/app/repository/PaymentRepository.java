package com.zakat.app.repository;

import com.zakat.app.entity.Payment;
import com.zakat.app.entity.User;
import com.zakat.app.entity.ZakatCalculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

/**
 * PaymentRepository provides database operations for Payment entity.
 * 
 * Methods:
 * - findByUserOrderByPaymentDateDesc: Get all payments for user (newest first)
 * - findByCalculationOrderByPaymentDateDesc: Get payments for a specific calculation
 * - sumAmountPaidByCalculation: Custom query to sum payments for a calculation
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUserOrderByPaymentDateDesc(User user);
    List<Payment> findByCalculationOrderByPaymentDateDesc(ZakatCalculation calculation);

    // Custom JPQL query to sum all payments for a given calculation
    @Query("SELECT COALESCE(SUM(p.amountPaid), 0) FROM Payment p WHERE p.calculation = :calculation")
    BigDecimal sumAmountPaidByCalculation(@Param("calculation") ZakatCalculation calculation);
}
