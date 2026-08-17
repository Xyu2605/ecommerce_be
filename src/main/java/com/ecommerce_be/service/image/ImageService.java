package com.ecommerce_be.service.image;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce_be.dto.ImageDto;
import com.ecommerce_be.entities.Image;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.ImageMapper;
import com.ecommerce_be.repository.ImageRepository;
import com.ecommerce_be.repository.ProductRepository;
import com.ecommerce_be.service.minio.MinioService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImageService implements IImageService {

    private final ImageRepository imageRepository;
    private final ProductRepository productRepository;
    private final MinioService minioService;
    private final ImageMapper imageMapper;
    
    @Value("${minio.url}")
    private String minioUrl;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Override
    public ImageDto getImageById(Long imageId){
        return imageMapper.toDto(getEntityImageById(imageId));
    }

    @Override
    @Cacheable(value = "images" , key = "#imageId")
    public Image getEntityImageById(Long imageId){
        Image image = imageRepository.findById(imageId)
            .orElseThrow(()-> new ResourceNotFoundException("Image not found with id: " + imageId));
        return image;
    }

    
    @Override
    @CacheEvict(value = "images", key = "#imageId")
    public void deleteImageById(Long imageId){
        imageRepository.findById(imageId).ifPresentOrElse(image -> {
            String oldFileName = image.getDownloadUrl()
                    .replace(minioUrl + "/" + bucketName + "/", "");
            minioService.deleteFile(oldFileName);

            imageRepository.delete(image);
        }, ()-> {
            throw new ResourceNotFoundException("No image found with id: " + imageId);
        });
    }

    @Override
    public List<ImageDto> saveImages(List<MultipartFile> files, Long productId){
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        List<ImageDto> savedImageDto = new ArrayList<>();
        for(MultipartFile file : files){
            try {
                // Upload lên Minio, nhận về storedFileName
                String storedFileName = minioService.uploadFile(file);
                
                // Lưu metadata và DB
                Image image = new Image();
                image.setFileName(file.getOriginalFilename());
                image.setFileType(file.getContentType());
                image.setProduct(product);
                image.setDownloadUrl(minioUrl + "/" + bucketName + "/" + storedFileName);

                Image savedImage = imageRepository.save(image);
                
                ImageDto imageDto = imageMapper.toDto(savedImage);
                savedImageDto.add(imageDto);

            } catch (Exception e) {
                throw new RuntimeException("Error saving image: " + e.getMessage());
            }
        }
        return savedImageDto;
    }

    @Override
    @CacheEvict(value = "images", key = "#imageId")
    public void updateImage(MultipartFile file, Long imageId) {
        Image image = getEntityImageById(imageId);

        try {
            // Xóa file cũ trên MinIO
            String oldFileName = image.getDownloadUrl()
                    .replace(minioUrl + "/" + bucketName + "/", "");
            minioService.deleteFile(oldFileName);

            // Upload file mới lên MinIO
            String newFileName = minioService.uploadFile(file);

            // Update metadata
            image.setFileName(file.getOriginalFilename());
            image.setFileType(file.getContentType());
            image.setDownloadUrl(minioUrl + "/" + bucketName + "/" + newFileName);

            imageRepository.save(image);

        } catch (Exception e) {
            throw new RuntimeException("Error updating image: " + e.getMessage());
        }
    }

}
