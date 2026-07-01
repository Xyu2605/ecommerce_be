package com.ecommerce_be.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.ecommerce_be.enums.OrderStatus;

public record OrderDto(
    Long id,
    LocalDate orderDate,
    BigDecimal totalAmount,
    OrderStatus orderStatus,
    List<OrderItemDto> items,
    UserDto user,
    PaymentDto payment
){}