package com.zakat.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * AssetRequest is the DTO for creating/updating an asset.
 * 
 * Fields:
 * - categoryId: ID of the asset category (must belong to user)
 * - amount: Monetary value (must be > 0)
 * - currency: 3-letter ISO code (CAD, INR, USD, etc.)
 * - valuationDate: Date when asset value was recorded
 * - notes: Optional description
 */
@Data
public class AssetRequest {

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
    private String currency;

    @NotNull(message = "Valuation date is required")
    private LocalDate valuationDate;

    private String notes;
}
