package com.ecommerce_be.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ecommerce_be.enums.PaymentMethod;
import com.ecommerce_be.enums.PaymentStatus;

public record PaymentDto(

    Long id,

    BigDecimal amount,

    PaymentMethod paymentMethod,

    PaymentStatus paymentStatus,

    String transactionId,
    
    String responseCode,

    String bankCode,

    LocalDateTime paidAt,

    Long orderId

) {}