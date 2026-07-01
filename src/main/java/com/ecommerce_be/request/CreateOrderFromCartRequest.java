package com.ecommerce_be.request;

import com.ecommerce_be.enums.PaymentMethod;

public record CreateOrderFromCartRequest(

    Long addressId,

    PaymentMethod paymentMethod,

    String couponCode,

    String note

) {}
