package com.zakat.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * CategoryRequest is the DTO for creating/updating an asset category.
 * 
 * Fields:
 * - name: Category name (e.g., "Real Estate", "Cryptocurrency")
 * - description: Optional description
 * - zakatable: Whether assets in this category are subject to Zakat
 */
@Data
public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;

    @NotNull(message = "Zakatable flag is required")
    private Boolean zakatable;
}
