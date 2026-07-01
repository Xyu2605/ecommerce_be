package com.ecommerce_be.service.payment;

import java.util.Map;

import com.ecommerce_be.dto.PaymentDto;
import com.ecommerce_be.entities.Order;
import com.ecommerce_be.entities.Payment;
import com.ecommerce_be.enums.PaymentMethod;
import com.ecommerce_be.response.VNPayResponse;

import jakarta.servlet.http.HttpServletRequest;

public interface IPaymentService {

    Payment createPayment(Order order, PaymentMethod method);
    VNPayResponse generateVnPayUrl(Long orderId, HttpServletRequest request);
    PaymentDto handleVNPayCallback(Map<String, String> params);
    PaymentDto getPaymentByOrderId(Long orderId);
    PaymentDto refundPayment(Long orderId);
    Payment getPaymentEntityByOrderId(Long orderId);
}
