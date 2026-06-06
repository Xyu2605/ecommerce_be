package com.ecommerce_be.service.category;

import java.util.List;

import com.ecommerce_be.dto.CategoryDto;
import com.ecommerce_be.entities.Category;
import com.ecommerce_be.request.UpdateCategoryRequest;


public interface ICategoryService {
    CategoryDto getCategoryById(Long id);
    CategoryDto getCategoryByName(String name);
    Category addCategory(Category category);
    CategoryDto updateCategory(Long id, UpdateCategoryRequest request);
    List<Category> getAllCategories();
    void deleteCategoryById(Long id);
}
