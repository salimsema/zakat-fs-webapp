package com.zakat.app.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardResponse {
    private BigDecimal totalZakatableWealth;
    private BigDecimal nisabThreshold;
    private Boolean aboveNisab;
    private BigDecimal currentZakatOwed;
    private BigDecimal totalPaidAllTime;
    private BigDecimal totalPendingAllTime;
    private Map<String, BigDecimal> wealthByCategory;
    private List<PaymentResponse> recentPayments;
    private ZakatCalculationResponse latestCalculation;
}
