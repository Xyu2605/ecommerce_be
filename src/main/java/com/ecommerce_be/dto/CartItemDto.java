package com.ecommerce_be.dto;

import java.math.BigDecimal;

public record CartItemDto(
    Long itemId,
    Integer quantity,
    BigDecimal initPrice,
    ProductDto dto
) {
    
}
