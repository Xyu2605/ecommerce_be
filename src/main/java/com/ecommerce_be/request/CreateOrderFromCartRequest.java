package com.ecommerce_be.request;

import jakarta.validation.constraints.NotEmpty;

public record CreateOrderFromCartRequest(

    @NotEmpty(message = "Address must be required")
    String shippingAddress,
    String paymentMethod,
    String note
) {
    
}
