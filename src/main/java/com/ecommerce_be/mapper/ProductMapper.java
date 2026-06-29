package com.ecommerce_be.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.ProductDto;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.request.AddProductRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductMapper {
    
    private final ImageMapper imageMapper;

    public ProductDto toDto(Product product) {
        return new ProductDto(
            product.getId(),
            product.getName(),
            product.getBrand(),
            product.getPrice(),
            product.getInventory(),
            product.getDescription(),
            product.getCategory() != null ? product.getCategory().getName() : null,
            product.getImages() != null
                ? product.getImages()
                    .stream()
                    .map(imageMapper::toImageDto)
                    .collect(Collectors.toList())
                : List.of()
        );
    }

    public Product toEntity(AddProductRequest request) {
        Product product = new Product();

        product.setName(request.name());
        product.setBrand(request.brand());
        product.setPrice(request.price());
        product.setInventory(request.inventory());
        product.setDescription(request.description());

        return product;
    }
    
}
