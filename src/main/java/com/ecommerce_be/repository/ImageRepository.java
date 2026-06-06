package com.ecommerce_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.Image;

public interface ImageRepository extends JpaRepository<Image, Long>{
    List<Image> findByProductId(Long id);
}
