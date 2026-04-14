package com.zakat.app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * NisabService handles the Nisab threshold calculation.
 * 
 * Nisab is the minimum wealth threshold at which Zakat becomes obligatory.
 * It is calculated as the value of 85 grams of gold.
 * 
 * If total Zakatable wealth >= Nisab, then Zakat (2.5%) is due.
 * If below Nisab, no Zakat is due for that year.
 * 
 * Methods:
 * - calculateNisab: Calculates nisab threshold (85g × gold price)
 * - getDefaultGoldPricePerGram: Returns default from config
 * - isAboveNisab: Checks if wealth exceeds nisab
 * - calculateZakat: Calculates 2.5% Zakat (returns 0 if below nisab)
 */
@Service
public class NisabService {

    /** 85 grams of gold is the standard nisab threshold */
    private static final BigDecimal GOLD_NISAB_GRAMS = new BigDecimal("85");

    @Value("${app.nisab.gold-price-per-gram}")
    private BigDecimal goldPricePerGram;

    /**
     * Calculate nisab threshold: 85g × gold price per gram
     * @param goldPricePerGram Current gold price in INR
     * @return Nisab threshold value
     */
    public BigDecimal calculateNisab(BigDecimal goldPricePerGram) {
        return goldPricePerGram.multiply(GOLD_NISAB_GRAMS);
    }

    /**
     * Get default gold price from application properties
     */
    public BigDecimal getDefaultGoldPricePerGram() {
        return goldPricePerGram;
    }

    /**
     * Check if total wealth exceeds nisab threshold
     */
    public boolean isAboveNisab(BigDecimal totalWealth, BigDecimal goldPricePerGram) {
        BigDecimal nisab = calculateNisab(goldPricePerGram);
        return totalWealth.compareTo(nisab) >= 0;
    }

    /**
     * Calculate Zakat: 2.5% of wealth if above nisab, else 0
     */
    public BigDecimal calculateZakat(BigDecimal totalZakatableWealth, BigDecimal goldPricePerGram) {
        if (!isAboveNisab(totalZakatableWealth, goldPricePerGram)) {
            return BigDecimal.ZERO;
        }
        return totalZakatableWealth.multiply(new BigDecimal("0.025"));
    }
}
