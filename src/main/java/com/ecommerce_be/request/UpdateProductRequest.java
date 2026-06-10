package com.ecommerce_be.request;

import java.math.BigDecimal;

import com.ecommerce_be.entities.Category;

public record UpdateProductRequest(
    String name,
    String brand,
    String description,
    Category category,
    BigDecimal price,
    int inventory
) {

}
