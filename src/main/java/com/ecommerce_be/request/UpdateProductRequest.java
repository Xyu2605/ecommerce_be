package com.ecommerce_be.request;

import java.math.BigDecimal;

import com.ecommerce_be.entities.Category;
import com.ecommerce_be.entities.Image;

import lombok.Data;

@Data
public class UpdateProductRequest {
    private String name;
    private String brand;
    private String description;
    private Category category;
    private BigDecimal price;
    private Image image;
    private int inventory;
}
