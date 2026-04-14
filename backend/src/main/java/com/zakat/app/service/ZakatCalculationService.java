package com.zakat.app.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zakat.app.dto.request.ZakatCalculateRequest;
import com.zakat.app.dto.response.ZakatCalculationResponse;
import com.zakat.app.dto.response.ZakatSummaryResponse;
import com.zakat.app.entity.Asset;
import com.zakat.app.entity.User;
import com.zakat.app.entity.ZakatCalculation;
import com.zakat.app.exception.BadRequestException;
import com.zakat.app.exception.ResourceNotFoundException;
import com.zakat.app.repository.PaymentRepository;
import com.zakat.app.repository.ZakatCalculationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ZakatCalculationService {

    private static final BigDecimal ZAKAT_RATE = new BigDecimal("0.025");
    private static final int CURRENT_HIJRI_YEAR = 1447;

    private final ZakatCalculationRepository ZakatCalculationRepository;
    private final PaymentRepository paymentRepository;
    private final AssetService assetService;
    private final NisabService nisabService;
    private final ObjectMapper objectMapper;

    @Transactional
    public ZakatCalculationResponse calculateZakat(User user, ZakatCalculateRequest request) {
        log.info("Starting Zakat calculation for user: {} (email: {})", user.getId(), user.getEmail());

        List<ZakatCalculation> allCalculations = ZakatCalculationRepository.findByUserOrderByHijriYearDesc(user);
        boolean isFirstYear = allCalculations.isEmpty();
        log.info("Is first year calculation: {}", isFirstYear);

        List<Asset> assets = assetService.getAllAssetsEntities(user);
        log.info("Retrieved {} assets for user", assets.size());

        Map<String, BigDecimal> exchangeRates = request.getExchangeRates();
        BigDecimal goldPricePerGram = request.getGoldPricePerGram();
        log.info("Using gold price per gram: {} and exchange rates: {}", goldPricePerGram, exchangeRates);

        Map<String, BigDecimal> currentCategoryTotals = convertAssetsByCategory(assets, exchangeRates);
        log.info("Current category totals (INR): {}", currentCategoryTotals);

        Map<String, BigDecimal> previousBenchmark = null;
        if (!isFirstYear) {
            ZakatCalculation latest = allCalculations.get(0);
            if (latest.getBenchmarkJson() != null) {
                previousBenchmark = parseJsonMap(latest.getBenchmarkJson());
                log.info("Previous benchmark retrieved: {}", previousBenchmark);
            } else {
                log.warn("No benchmark found in latest calculation");
            }
        } else {
            log.info("No previous calculations found - this is first year");
        }

        Map<String, BigDecimal> zakatableByCategory = new LinkedHashMap<>();
        Map<String, BigDecimal> benchmarkComparison = new LinkedHashMap<>();

        BigDecimal totalZakatableWealth = BigDecimal.ZERO;

        for (Map.Entry<String, BigDecimal> entry : currentCategoryTotals.entrySet()) {
            String category = entry.getKey();
            BigDecimal currentTotal = entry.getValue();
            BigDecimal zakatable = currentTotal;

            if (previousBenchmark != null && previousBenchmark.containsKey(category)) {
                BigDecimal benchmark = previousBenchmark.get(category);
                zakatable = currentTotal.min(benchmark);
                benchmarkComparison.put(category, benchmark);
                log.debug("Category {}: current={}, benchmark={}, zakatable=min={}",
                        category, currentTotal, benchmark, zakatable);
            } else {
                benchmarkComparison.put(category, BigDecimal.ZERO);
                log.debug("Category {}: no previous benchmark, zakatable=current={}",
                        category, currentTotal);
            }

            zakatableByCategory.put(category, zakatable);
            totalZakatableWealth = totalZakatableWealth.add(zakatable);
        }

        log.info("Total zakatable wealth (after benchmark): {}", totalZakatableWealth);

        BigDecimal nisabThreshold = nisabService.calculateNisab(goldPricePerGram);
        boolean aboveNisab = totalZakatableWealth.compareTo(nisabThreshold) >= 0;
        log.info("Nisab threshold: {}, above nisab: {}", nisabThreshold, aboveNisab);

        BigDecimal zakatableOwed;
        String status;

        if (isFirstYear) {
            zakatableOwed = BigDecimal.ZERO;
            status = "SETUP";
            log.info("First year calculation: SETUP status, no zakatable due");
        } else {
            zakatableOwed = aboveNisab ? totalZakatableWealth.multiply(ZAKAT_RATE).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            status = aboveNisab ? "PENDING" : "PENDING";
            log.info("zakatable owed (2.5% of {}): {}, status: {}",
                    totalZakatableWealth, zakatableOwed, status);
        }

        BigDecimal previousPending = calculatePreviousPending(user);
        log.info("Previous pending zakatable: {}", previousPending);

        Boolean advancePayment = request.getAdvancePaymentOnNewWealth() != null && request.getAdvancePaymentOnNewWealth();
        BigDecimal advancePaymentAmount = BigDecimal.ZERO;

        if (advancePayment && !isFirstYear) {
            BigDecimal newWealthTotal = BigDecimal.ZERO;
            for (Map.Entry<String, BigDecimal> entry : currentCategoryTotals.entrySet()) {
                BigDecimal current = entry.getValue();
                BigDecimal benchmark = previousBenchmark != null ? previousBenchmark.getOrDefault(entry.getKey(), BigDecimal.ZERO) : BigDecimal.ZERO;
                if (current.compareTo(benchmark) > 0) {
                    newWealthTotal = newWealthTotal.add(current.subtract(benchmark));
                }
            }
            advancePaymentAmount = aboveNisab ? newWealthTotal.multiply(ZAKAT_RATE).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            zakatableOwed = zakatableOwed.add(advancePaymentAmount);
            log.info("Advance payment on new wealth: new wealth total={}, advance amount={}",
                    newWealthTotal, advancePaymentAmount);
        }

        BigDecimal grandTotalDue = zakatableOwed.add(previousPending);
        log.info("Grand total due (zakatable owed + previous pending): {}", grandTotalDue);

        ZakatCalculation calculation = ZakatCalculation.builder()
                .user(user)
                .totalZakatableWealth(totalZakatableWealth)
                .nisabThreshold(nisabThreshold)
                .zakatOwed(zakatableOwed)
                .previousPending(previousPending)
                .grandTotalDue(grandTotalDue)
                .hijriYear(CURRENT_HIJRI_YEAR)
                .calculationDate(LocalDate.now())
                .status(status)
                .benchmarkJson(toJson(currentCategoryTotals))
                .goldPricePerGram(goldPricePerGram)
                .exchangeRateJson(toJson(exchangeRates))
                .advancePaymentOnNewWealth(advancePayment)
                .advancePaymentAmount(advancePaymentAmount)
                .totalPaid(BigDecimal.ZERO)
                .build();

        log.info("Saving calculation with ID: {}", calculation.getId());
        ZakatCalculation saved = ZakatCalculationRepository.save(calculation);
        log.info("Calculation saved successfully");

        ZakatCalculationResponse response = toResponse(saved, zakatableByCategory, benchmarkComparison);
        log.info("Returning calculation response: {}", response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<ZakatCalculationResponse> getHistory(User user) {
        return ZakatCalculationRepository.findByUserOrderByHijriYearDesc(user).stream()
                .map(this::toResponseSimple)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ZakatCalculationResponse getLatest(User user) {
        ZakatCalculation calc = ZakatCalculationRepository.findTopByUserOrderByHijriYearDesc(user)
                .orElseThrow(() -> new ResourceNotFoundException("No Zakat calculations found"));
        return toResponseSimple(calc);
    }

    @Transactional(readOnly = true)
    public ZakatSummaryResponse getSummary(User user) {
        List<ZakatCalculation> calculations = ZakatCalculationRepository.findByUserOrderByHijriYearDesc(user);

        BigDecimal totalPaidAllTime = BigDecimal.ZERO;
        BigDecimal totalPendingAllTime = BigDecimal.ZERO;

        for (ZakatCalculation calc : calculations) {
            BigDecimal paid = paymentRepository.sumAmountPaidByCalculation(calc);
            if (paid != null) {
                totalPaidAllTime = totalPaidAllTime.add(paid);
            }
            BigDecimal remaining = calc.getGrandTotalDue().subtract(paid != null ? paid : BigDecimal.ZERO);
            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                totalPendingAllTime = totalPendingAllTime.add(remaining);
            }
        }

        List<Asset> assets = assetService.getAllAssetsEntities(user);
        Map<String, BigDecimal> currentCategoryTotals = convertAssetsByCategory(assets, Map.of("CAD", BigDecimal.ONE, "INR", BigDecimal.ONE));

        return ZakatSummaryResponse.builder()
                .calculations(calculations.stream().map(this::toResponseSimple).collect(Collectors.toList()))
                .totalPaidAllTime(totalPaidAllTime)
                .totalPendingAllTime(totalPendingAllTime)
                .currentHijriYear(CURRENT_HIJRI_YEAR)
                .currentCategoryTotals(currentCategoryTotals)
                .build();
    }

    private BigDecimal calculatePreviousPending(User user) {
        List<ZakatCalculation> all = ZakatCalculationRepository.findByUserOrderByHijriYearDesc(user);
        if (all.isEmpty()) return BigDecimal.ZERO;

        BigDecimal totalPending = BigDecimal.ZERO;
        for (ZakatCalculation calc : all) {
            BigDecimal paid = paymentRepository.sumAmountPaidByCalculation(calc);
            BigDecimal remaining = calc.getGrandTotalDue().subtract(paid != null ? paid : BigDecimal.ZERO);
            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                totalPending = totalPending.add(remaining);
            }
        }
        return totalPending;
    }

    private Map<String, BigDecimal> convertAssetsByCategory(List<Asset> assets, Map<String, BigDecimal> exchangeRates) {
        return assets.stream()
                .collect(Collectors.groupingBy(
                        asset -> asset.getCategory().getName(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                asset -> {
                                    BigDecimal rate = exchangeRates.getOrDefault(asset.getCurrency(), BigDecimal.ONE);
                                    return asset.getAmount().multiply(rate);
                                },
                                BigDecimal::add
                        )
                ));
    }

    private ZakatCalculationResponse toResponse(ZakatCalculation calc, Map<String, BigDecimal> categoryBreakdown, Map<String, BigDecimal> benchmarkComparison) {
        return ZakatCalculationResponse.builder()
                .id(calc.getId())
                .hijriYear(calc.getHijriYear())
                .calculationDate(calc.getCalculationDate())
                .totalZakatableWealth(calc.getTotalZakatableWealth())
                .nisabThreshold(calc.getNisabThreshold())
                .zakatOwed(calc.getZakatOwed())
                .previousPending(calc.getPreviousPending())
                .grandTotalDue(calc.getGrandTotalDue())
                .status(calc.getStatus())
                .goldPricePerGram(calc.getGoldPricePerGram())
                .categoryBreakdown(categoryBreakdown)
                .benchmarkComparison(benchmarkComparison)
                .advancePaymentOnNewWealth(calc.getAdvancePaymentOnNewWealth())
                .advancePaymentAmount(calc.getAdvancePaymentAmount())
                .totalPaid(calc.getTotalPaid())
                .build();
    }

    private ZakatCalculationResponse toResponseSimple(ZakatCalculation calc) {
        Map<String, BigDecimal> categoryBreakdown = parseJsonMapSafe(calc.getBenchmarkJson());
        return ZakatCalculationResponse.builder()
                .id(calc.getId())
                .hijriYear(calc.getHijriYear())
                .calculationDate(calc.getCalculationDate())
                .totalZakatableWealth(calc.getTotalZakatableWealth())
                .nisabThreshold(calc.getNisabThreshold())
                .zakatOwed(calc.getZakatOwed())
                .previousPending(calc.getPreviousPending())
                .grandTotalDue(calc.getGrandTotalDue())
                .status(calc.getStatus())
                .goldPricePerGram(calc.getGoldPricePerGram())
                .categoryBreakdown(categoryBreakdown)
                .advancePaymentOnNewWealth(calc.getAdvancePaymentOnNewWealth())
                .advancePaymentAmount(calc.getAdvancePaymentAmount())
                .totalPaid(calc.getTotalPaid())
                .build();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Failed to serialize data");
        }
    }

    private Map<String, BigDecimal> parseJsonMap(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, BigDecimal>>() {});
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Failed to parse benchmark data");
        }
    }

    private Map<String, BigDecimal> parseJsonMapSafe(String json) {
        if (json == null) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, BigDecimal>>() {});
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }
}