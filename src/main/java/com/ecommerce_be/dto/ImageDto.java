package com.ecommerce_be.dto;

import lombok.Data;


public record ImageDto(
    Long imageId,
    String imageName,
    String dowmloadUrl
) {

}
