package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.CartItemDto;
import com.ecommerce_be.entities.CartItem;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CartItemMapper {

    private final ProductMapper productMapper;

    public CartItemDto toDto(CartItem item) {
        if (item == null) {
            return null;
        }

        return new CartItemDto(
            item.getId(),
            item.getQuantity(),
            item.getUnitPrice(),
            item.getTotalPrice(),
            productMapper.toDto(item.getProduct())
        );
    }
}