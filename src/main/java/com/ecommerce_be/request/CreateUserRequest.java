package com.ecommerce_be.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotBlank(message = "First name is required")
    String firstName,

    @NotBlank(message = "Last name is required")
    String lastName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")  // ✅ validate email format
    String email,

    String phoneNumber,

    @NotBlank(message = "Password is required")  // ✅ thêm NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters!")
    String password
) {}
