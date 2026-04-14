package com.zakat.app.service;

import com.zakat.app.dto.request.PaymentRequest;
import com.zakat.app.dto.response.PaymentResponse;
import com.zakat.app.entity.Payment;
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
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ZakatCalculationRepository zakatCalculationRepository;

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments(User user) {
        log.info("Fetching all payments for user: {} (email: {})", user.getId(), user.getEmail());
        List<Payment> payments = paymentRepository.findByUserOrderByPaymentDateDesc(user);
        List<PaymentResponse> responses = payments.stream()
                .map(this::toResponse)
                .toList();
        log.info("Returning {} payments for user {}", responses.size(), user.getId());
        return responses;
    }

    @Transactional
    public PaymentResponse createPayment(User user, PaymentRequest request) {
        ZakatCalculation calculation = null;
        if (request.getCalculationId() != null) {
            calculation = zakatCalculationRepository.findById(request.getCalculationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Calculation not found with id: " + request.getCalculationId()));
            if (!calculation.getUser().getId().equals(user.getId())) {
                throw new BadRequestException("You do not have access to this calculation");
            }
        }

        Payment payment = Payment.builder()
                .user(user)
                .calculation(calculation)
                .amountPaid(request.getAmountPaid())
                .paymentDate(request.getPaymentDate())
                .paymentMethod(request.getPaymentMethod())
                .reference(request.getReference())
                .notes(request.getNotes())
                .build();

        paymentRepository.save(payment);

        if (calculation != null) {
            BigDecimal totalPaid = paymentRepository.sumAmountPaidByCalculation(calculation);
            calculation.setTotalPaid(totalPaid != null ? totalPaid : BigDecimal.ZERO);

            if (calculation.getTotalPaid().compareTo(calculation.getGrandTotalDue()) >= 0) {
                calculation.setStatus("PAID");
            }

            zakatCalculationRepository.save(calculation);
        }

        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .calculationId(payment.getCalculation() != null ? payment.getCalculation().getId() : null)
                .amountPaid(payment.getAmountPaid())
                .paymentDate(payment.getPaymentDate())
                .paymentMethod(payment.getPaymentMethod())
                .reference(payment.getReference())
                .notes(payment.getNotes())
                .build();
    }
}
