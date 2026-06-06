package com.ecommerce_be.dto;

import lombok.Data;

@Data
public class ImageDto {
    private Long imageId;
    private String imageName;
    private String dowmloadUrl;
}
