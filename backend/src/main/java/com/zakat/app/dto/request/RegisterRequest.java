package com.zakat.app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * RegisterRequest is the DTO for creating a new user account.
 * On successful registration, 7 default asset categories are seeded.
 * 
 * Validation:
 * - fullName: Required
 * - email: Required, must be valid email, must be unique
 * - password: Required, minimum 6 characters
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}
