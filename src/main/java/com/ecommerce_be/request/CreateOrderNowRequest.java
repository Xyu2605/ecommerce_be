package com.ecommerce_be.request;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderNowRequest(

    Long productId,

    Integer quantity,

    @NotBlank
    String shippingAddress,

    @NotBlank
    String paymentMethod,

    String note
) {}
