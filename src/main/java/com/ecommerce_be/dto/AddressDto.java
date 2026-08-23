package com.ecommerce_be.dto;

public record AddressDto(
    Long id,
    String receiverName,
    String addressShipping,
    String phoneNumber,
    Boolean isDefault
) {
    
}
