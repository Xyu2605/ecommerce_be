package com.ecommerce_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.Category;
import java.util.List;
import java.util.Optional;


public interface CategoryRepository extends JpaRepository<Category,Long>{

    Category findByName(String name);
    Optional<Category> findById(Long id);
    boolean existsByName(String name);
    
}
