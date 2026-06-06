package com.ecommerce_be.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductDto(
    Long id,
    String name,
    String brand,
    BigDecimal price,
    int inventory,
    String description,
    String categoryName,
    List<ImageDto> images
) {
    
}
