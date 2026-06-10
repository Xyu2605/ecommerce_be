package com.ecommerce_be.dto;

import java.util.Collection;

public record UserDto(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phoneNumber,
    Collection<String> roles  // chỉ trả tên role, không trả cả Role entity
) {}
