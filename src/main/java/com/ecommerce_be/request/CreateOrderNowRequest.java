package com.ecommerce_be.request;

import com.ecommerce_be.enums.PaymentMethod;

public record CreateOrderNowRequest(

    Long productId,

    Integer quantity,

    Long addressId,
    
    String couponCode,

    PaymentMethod paymentMethod,

    String note
) {}
