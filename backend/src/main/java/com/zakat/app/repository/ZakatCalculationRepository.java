package com.zakat.app.repository;

import com.zakat.app.entity.ZakatCalculation;
import com.zakat.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * ZakatCalculationRepository provides database operations for ZakatCalculation entity.
 * 
 * Methods:
 * - findByUserOrderByHijriYearDesc: Get all calculations for user (newest first)
 * - findTopByUserOrderByHijriYearDesc: Get most recent calculation
 * - findByUserAndHijriYear: Get calculation for specific Hijri year
 * - findByUserAndStatus: Get calculations filtered by status (SETUP, PENDING, PAID)
 */
public interface ZakatCalculationRepository extends JpaRepository<ZakatCalculation, Long> {
    List<ZakatCalculation> findByUserOrderByHijriYearDesc(User user);
    Optional<ZakatCalculation> findTopByUserOrderByHijriYearDesc(User user);
    Optional<ZakatCalculation> findByUserAndHijriYear(User user, Integer hijriYear);
    List<ZakatCalculation> findByUserAndStatus(User user, String status);
}
