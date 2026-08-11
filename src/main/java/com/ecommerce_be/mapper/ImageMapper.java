package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.ImageDto;
import com.ecommerce_be.entities.Image;

@Component
public class ImageMapper {
    public ImageDto toImageDto(Image image){
        return new ImageDto(image.getId(), image.getFileName(), image.getDownloadUrl());
    }

}
