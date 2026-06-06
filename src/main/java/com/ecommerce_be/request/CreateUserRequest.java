package com.ecommerce_be.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotBlank
    String firstName,
    @NotBlank
    String lastName,
    @NotBlank
    String email,
    @Size(min = 8, message = "Password must be at least 8 characters!")
    String password

) {
}