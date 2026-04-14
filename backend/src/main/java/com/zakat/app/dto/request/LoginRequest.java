package com.zakat.app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * LoginRequest is the DTO used for user authentication.
 * Users submit their email and password to receive a JWT token.
 * 
 * Validation:
 * - email: Required, must be valid email format
 * - password: Required, no length check (validation happens at auth)
 */
@Data
public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
