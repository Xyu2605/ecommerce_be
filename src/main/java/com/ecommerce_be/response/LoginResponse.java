package com.ecommerce_be.response;

import com.ecommerce_be.dto.UserDto;

public record LoginResponse(
    String accessToken,
    UserDto user
) {
    
}
