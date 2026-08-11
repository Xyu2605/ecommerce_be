package com.ecommerce_be.dto;

import java.util.List;

public record ProductSectionDto(
    CategoryDto category,
    List<ProductDto> products
) {
    
}
