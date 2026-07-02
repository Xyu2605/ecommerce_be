package com.ecommerce_be.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce_be.enums.OrderStatus;

public record OrderDto(
    Long id,
    LocalDateTime orderDate,
    BigDecimal totalAmount,
    BigDecimal shippingFee,
    BigDecimal discount,
    BigDecimal finalAmount,
    OrderStatus orderStatus,

    String receiverName,
    String phoneNumber,
    String shippingAddress,
    String note,

    List<OrderItemDto> items,
    UserDto user,
    PaymentDto payment
) {}