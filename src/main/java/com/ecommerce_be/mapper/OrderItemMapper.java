package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.OrderItemDto;
import com.ecommerce_be.entities.OrderItem;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class OrderItemMapper {

    private final ProductMapper productMapper;

    public OrderItemDto toDto(OrderItem orderItem){
        return new OrderItemDto(
            orderItem.getId(),
            orderItem.getQuantity(),
            orderItem.getPrice(),
            productMapper.toDto(orderItem.getProduct())
        );
    }
}
