package com.zakat.app.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * PaymentRequest is the DTO for recording a Zakat payment.
 * 
 * Fields:
 * - amountPaid: Amount paid in INR
 * - paymentDate: Date payment was made
 * - paymentMethod: Method (e.g., "Bank Transfer", "Cash", "Online")
 * - reference: Reference/note (e.g., "Islamic Relief Canada")
 * - notes: Optional notes
 * - calculationId: Optional - link to specific Zakat calculation (for tracking)
 */
@Data
public class PaymentRequest {

    @NotNull(message = "Amount paid is required")
    private BigDecimal amountPaid;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    private String paymentMethod;
    private String reference;
    private String notes;

    private Long calculationId;
}
