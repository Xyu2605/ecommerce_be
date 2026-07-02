package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.OrderDto;
import com.ecommerce_be.entities.Order;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class OrderMapper {
    
    private final UserMapper userMapper;
    private final OrderItemMapper orderItemMapper;
    private final PaymentMapper paymentMapper;

    public OrderDto toDto(Order order) {
        return new OrderDto(
                order.getId(),
                order.getOrderDate(),
                order.getTotalAmount(),
                order.getShippingFee(),
                order.getDiscount(),
                order.getFinalAmount(),
                order.getOrderStatus(),
                order.getReceiverName(),
                order.getPhoneNumber(),
                order.getShippingAddress(),
                order.getNote(),
                order.getOrderItems()
                        .stream()
                        .map(orderItemMapper::toDto)
                        .toList(),
                userMapper.toDto(order.getUser()),
                paymentMapper.toDto(order.getPayment())
        );
    }
}
