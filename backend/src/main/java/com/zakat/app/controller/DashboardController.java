package com.zakat.app.controller;

import com.zakat.app.dto.response.DashboardResponse;
import com.zakat.app.dto.response.PaymentResponse;
import com.zakat.app.entity.Asset;
import com.zakat.app.entity.User;
import com.zakat.app.entity.ZakatCalculation;
import com.zakat.app.exception.ResourceNotFoundException;
import com.zakat.app.repository.PaymentRepository;
import com.zakat.app.repository.ZakatCalculationRepository;
import com.zakat.app.service.AssetService;
import com.zakat.app.service.AuthService;
import com.zakat.app.service.NisabService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final AuthService authService;
    private final AssetService assetService;
    private final ZakatCalculationRepository zakatCalculationRepository;
    private final PaymentRepository paymentRepository;
    private final NisabService nisabService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());

        List<Asset> assets = assetService.getAllAssetsWithCategory(user);
        BigDecimal totalWealth = assets.stream()
                .map(Asset::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal goldPricePerGram = nisabService.getDefaultGoldPricePerGram();
        BigDecimal nisabThreshold = nisabService.calculateNisab(goldPricePerGram);
        boolean aboveNisab = totalWealth.compareTo(nisabThreshold) >= 0;
        BigDecimal currentZakatOwed = aboveNisab ? totalWealth.multiply(new BigDecimal("0.025")) : BigDecimal.ZERO;

        Map<String, BigDecimal> wealthByCategory = assets.stream()
                .collect(Collectors.groupingBy(
                        asset -> asset.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Asset::getAmount, BigDecimal::add)
                ));

        List<PaymentResponse> recentPayments = paymentRepository.findByUserOrderByPaymentDateDesc(user).stream()
                .limit(5)
                .map(p -> PaymentResponse.builder()
                        .id(p.getId())
                        .amountPaid(p.getAmountPaid())
                        .paymentDate(p.getPaymentDate())
                        .paymentMethod(p.getPaymentMethod())
                        .reference(p.getReference())
                        .build())
                .toList();

        ZakatCalculation latestCalc = zakatCalculationRepository.findTopByUserOrderByHijriYearDesc(user).orElse(null);

        BigDecimal totalPaidAllTime = BigDecimal.ZERO;
        BigDecimal totalPendingAllTime = BigDecimal.ZERO;

        if (latestCalc != null) {
            List<ZakatCalculation> allCalcs = zakatCalculationRepository.findByUserOrderByHijriYearDesc(user);
            for (ZakatCalculation calc : allCalcs) {
                BigDecimal paid = paymentRepository.sumAmountPaidByCalculation(calc);
                BigDecimal p = paid != null ? paid : BigDecimal.ZERO;
                totalPaidAllTime = totalPaidAllTime.add(p);
                BigDecimal remaining = calc.getGrandTotalDue().subtract(p);
                if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                    totalPendingAllTime = totalPendingAllTime.add(remaining);
                }
            }
        }

        DashboardResponse response = DashboardResponse.builder()
                .totalZakatableWealth(totalWealth)
                .nisabThreshold(nisabThreshold)
                .aboveNisab(aboveNisab)
                .currentZakatOwed(currentZakatOwed)
                .totalPaidAllTime(totalPaidAllTime)
                .totalPendingAllTime(totalPendingAllTime)
                .wealthByCategory(wealthByCategory)
                .recentPayments(recentPayments)
                .build();

        return ResponseEntity.ok(response);
    }
}
