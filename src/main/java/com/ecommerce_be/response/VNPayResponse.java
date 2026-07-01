package com.ecommerce_be.response;

public record VNPayResponse(
    String code,
    String message,
    String paymentUrl
) {
    
}
