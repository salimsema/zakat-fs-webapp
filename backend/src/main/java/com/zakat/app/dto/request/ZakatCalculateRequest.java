package com.zakat.app.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * ZakatCalculateRequest is the DTO for initiating a Zakat calculation.
 * 
 * User provides current market rates for:
 * - goldPricePerGram: Current gold price in INR (for nisab calculation)
 * - exchangeRates: Map of currency to INR rate (e.g., {"CAD": 62.50, "USD": 83.00})
 * 
 * The advancePaymentOnNewWealth flag allows optional payment on wealth 
 * that hasn't completed a full lunar year yet (voluntary).
 */
@Data
public class ZakatCalculateRequest {

    @NotNull(message = "Gold price per gram is required")
    private BigDecimal goldPricePerGram;

    @NotNull(message = "Exchange rates are required")
    private Map<String, BigDecimal> exchangeRates;

    private Boolean advancePaymentOnNewWealth;
}
