package com.ecommerce_be.service.product;

import java.util.List;


import com.ecommerce_be.dto.ProductDto;
import com.ecommerce_be.dto.ProductSectionDto;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.request.AddProductRequest;
import com.ecommerce_be.request.UpdateProductRequest;

public interface IProductService {
    ProductDto addProduct(AddProductRequest request);
    ProductDto getProductById(Long productId);
    Product getProductEntityById(Long productId);
    void deleteProductById(Long productId);
    ProductDto updateProduct(UpdateProductRequest request, Long productId);
    List<ProductDto> getAllProducts();
    List<ProductDto> getProductsByCategory(String category);
    List<ProductDto> getProductsByCategoryIdLimit(Long categoryId, int limit);
    List<ProductDto> getProductsByCategoryId(Long category);
    List<ProductDto> getProductsByBrand(String brand);
    List<ProductDto> getProductsByName(String name);
    List<ProductDto> getProductsByCategoryAndBrand(String category, String brand);
    List<ProductDto> getProductsByBrandAndName(String brand, String name);
    List<ProductSectionDto> getSectionProductByCategory();
    Long countProductsByBrandAndName(String brand, String name);
}
