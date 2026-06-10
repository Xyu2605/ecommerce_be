package com.ecommerce_be.request;

public record UpdateUserRequest(
    String firstName,
    String lastName,
    String phoneNumber
) {
    
}
