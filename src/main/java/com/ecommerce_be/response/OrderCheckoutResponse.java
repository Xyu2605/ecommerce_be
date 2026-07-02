package com.ecommerce_be.response;

import com.ecommerce_be.dto.OrderDto;

public record OrderCheckoutResponse(
    OrderDto order,
    String paymentUrl
) {
}
