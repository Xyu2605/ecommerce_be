package com.ecommerce_be.request;

import com.ecommerce_be.dto.AddressDto;
import com.ecommerce_be.enums.PaymentMethod;

public record CreateOrderNowRequest(

    Long productId,

    Integer quantity,

    AddressDto address,

    PaymentMethod paymentMethod,

    String note
) {}
