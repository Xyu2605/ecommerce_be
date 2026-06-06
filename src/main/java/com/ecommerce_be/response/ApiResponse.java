package com.ecommerce_be.response;

public record ApiResponse(
    String message,
    Object data
) {
    
}
