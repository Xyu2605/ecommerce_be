package com.ecommerce_be.request;

import java.math.BigDecimal;

public record UpdateProductRequest(
    String name,
    String brand,
    String description,
    Long categoryId,
    BigDecimal price,
    Long inventory
) {

}
