package com.ecommerce_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Long>{
    List<Product> findByCategoryName(String category);
    List<Product> findByBrand(String brandName);
    List<Product> findByBrandIgnoreCase(String brandName);
    List<Product> findByName(String productName);
    List<Product> findByNameIgnoreCase(String productName);
    List<Product> findByBrandAndName(String brand, String name);
    List<Product> findByNameAndBrand(String category, String brand);
    List<Product> findByCategoryNameAndBrand(String category, String brand);
    List<Product> findByBrandAndCategoryName(String brand, String category);
    Long countByBrandAndName(String brand, String name);

}
