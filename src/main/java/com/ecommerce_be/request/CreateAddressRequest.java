package com.ecommerce_be.request;

public record CreateAddressRequest(
    String addressShipping,
    String phoneNumber,
    String receiverName
) {}
