package com.ecommerce_be.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddProductRequest(

    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Brand is required")
    String brand,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Price must be greater than 0")
    BigDecimal price,

    @Min(value = 0, message = "Inventory must be greater than or equal to 0")
    int inventory,

    String description,

    @NotNull(message = "Category is required")
    Long categoryId

) {}