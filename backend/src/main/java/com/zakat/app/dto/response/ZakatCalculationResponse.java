package com.zakat.app.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
public class ZakatCalculationResponse {
    private Long id;
    private Integer hijriYear;
    private LocalDate calculationDate;
    private BigDecimal totalZakatableWealth;
    private BigDecimal nisabThreshold;
    private BigDecimal zakatOwed;
    private BigDecimal previousPending;
    private BigDecimal grandTotalDue;
    private String status;
    private BigDecimal goldPricePerGram;
    private Map<String, BigDecimal> categoryBreakdown;
    private Map<String, BigDecimal> benchmarkComparison;
    private Boolean advancePaymentOnNewWealth;
    private BigDecimal advancePaymentAmount;
    private BigDecimal totalPaid;
}
