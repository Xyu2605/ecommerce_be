package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.PaymentDto;
import com.ecommerce_be.entities.Payment;

@Component
public class PaymentMapper {
    public PaymentDto toDto(Payment payment){
        return new PaymentDto(
            payment.getId(),
            payment.getAmount(),
            payment.getPaymentMethod(),
            payment.getPaymentStatus(),
            payment.getTransactionId(),
            payment.getResponseCode(),
            payment.getBankCode(),
            payment.getPaidAt(),
            payment.getOrder() != null ? payment.getOrder().getId() : null
        );
    }
}
