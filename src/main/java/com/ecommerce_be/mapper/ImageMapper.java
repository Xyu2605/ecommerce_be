package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.ImageDto;
import com.ecommerce_be.entities.Image;

@Component
public class ImageMapper {
    public ImageDto toImageDto(Image image){
        ImageDto dto = new ImageDto();
        dto.setImageId(image.getId());
        dto.setImageName(image.getFileName());
        dto.setDowmloadUrl(image.getDownloadUrl());

        return dto;
    }

}
