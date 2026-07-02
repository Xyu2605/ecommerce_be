package com.ecommerce_be.response;

public record AddressResponse(
    Long id,
    String receiverName,
    String addressShipping,
    String phoneNumber,
    Boolean isDefault
) {}