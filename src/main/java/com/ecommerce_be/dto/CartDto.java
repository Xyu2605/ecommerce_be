package com.ecommerce_be.dto;

import java.math.BigDecimal;
import java.util.Set;

public record CartDto(
    Long cartId,
    Long userId,
    Set<CartItemDto> items,
    BigDecimal totalAmount
) {
    
}
