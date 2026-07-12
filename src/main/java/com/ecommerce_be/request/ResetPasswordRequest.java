package com.ecommerce_be.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
    @NotBlank
    String oldPassword,

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters!")
    String newPassword,

    @NotBlank
    String confirmPassword    
) {
    
}
