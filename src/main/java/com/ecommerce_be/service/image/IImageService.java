package com.ecommerce_be.service.image;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ecommerce_be.dto.ImageDto;
import com.ecommerce_be.entities.Image;

public interface IImageService {
    Image getEntityImageById(Long imageId);
    ImageDto getImageById(Long imageId);
    void deleteImageById(Long imageId);
    List<ImageDto> saveImages(List<MultipartFile> files, Long productId);
    void updateImage(MultipartFile file, Long imageId);
}
