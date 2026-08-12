package com.ecommerce_be.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Long>{
    @EntityGraph(attributePaths = {"category", "images"})
    @Override
    Optional<Product> findById(Long aLong);

    @EntityGraph(attributePaths = {"category", "images"})
    @Override
    List<Product> findAll();

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByCategoryName(String category);

    @EntityGraph(attributePaths = {"category", "images"})
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByCategoryId(Long categoryId);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByCategoryIdIn(List<Long> categoryIds);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByBrand(String brandName);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByBrandIgnoreCase(String brandName);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByName(String productName);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByNameIgnoreCase(String productName);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByBrandAndName(String brand, String name);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByNameAndBrand(String category, String brand);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByCategoryNameAndBrand(String category, String brand);

    @EntityGraph(attributePaths = {"category", "images"})
    List<Product> findByBrandAndCategoryName(String brand, String category);

    Long countByBrandAndName(String brand, String name);
}
