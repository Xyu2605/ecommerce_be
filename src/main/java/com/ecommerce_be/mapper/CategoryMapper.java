package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.CategoryDto;
import com.ecommerce_be.entities.Category;

@Component
public class CategoryMapper {
    
    public CategoryDto toDto(Category category){
        if(category == null){
            return null;
        }

        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());

        return dto;
    }

    public Category toEntity(CategoryDto dto){
        if(dto == null){
            return null;
        }

        Category category = new Category();
        category.setId(dto.getId());
        category.setName(dto.getName());

        return category;
    }
}
