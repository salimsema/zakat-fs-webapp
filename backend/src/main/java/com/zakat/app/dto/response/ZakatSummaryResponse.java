package com.zakat.app.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class ZakatSummaryResponse {
    private List<ZakatCalculationResponse> calculations;
    private BigDecimal totalPaidAllTime;
    private BigDecimal totalPendingAllTime;
    private Integer currentHijriYear;
    private Map<String, BigDecimal> currentCategoryTotals;
}
