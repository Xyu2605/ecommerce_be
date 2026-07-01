package com.ecommerce_be.service.payment.vnpay;

import java.util.Map;

import com.ecommerce_be.dto.PaymentDto;
import com.ecommerce_be.entities.Order;
import com.ecommerce_be.response.VNPayResponse;

import jakarta.servlet.http.HttpServletRequest;

public interface IVnPayService {
    VNPayResponse createPaymentUrl(Order order, HttpServletRequest request);
    boolean verifySignature(Map<String, String> params);
}
