package com.ecommerce_be.dto;

import java.math.BigDecimal;

public record OrderItemDto(
    Long id,
    int quantity,
    BigDecimal totalPrice,
    ProductDto product
) {
    
}
