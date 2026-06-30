package com.ecommerce_be.service.category;


import java.util.List;
import java.util.Optional;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.exception.AlreadyExistsException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.CategoryMapper;
import com.ecommerce_be.dto.CategoryDto;
import com.ecommerce_be.entities.Category;
import com.ecommerce_be.repository.CategoryRepository;
import com.ecommerce_be.request.AddCategoryRequest;
import com.ecommerce_be.request.UpdateCategoryRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryService{

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Cacheable(value = "categories", key = "'id: ' + #id")
    public CategoryDto getCategoryById(Long id){
        Category category = categoryRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Category not found!"));

        return categoryMapper.toDto(category);
    }

    @Override
    @Cacheable(value = "categories", key = "'name: ' + #name")
    public CategoryDto getCategoryByName(String name){
        Category category = Optional.ofNullable(categoryRepository.findByName(name))
                .orElseThrow(()-> new ResourceNotFoundException("Category not found"));

        return categoryMapper.toDto(category);
    }    

    @Override
    @CacheEvict(value = "categories", key = "'all'")
    public CategoryDto addCategory(AddCategoryRequest request){
        if(categoryRepository.existsByName(request.categoryName())){
            throw new AlreadyExistsException(request.categoryName() + "already exists");
        }
        Category category = new Category(request.categoryName());
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toDto(savedCategory);
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryDto updateCategory(Long id, UpdateCategoryRequest request){
        Category existingCategory = categoryRepository.findById(id)
                                .map(category ->{
                                    category.setName(request.name());
                                    return categoryRepository.save(category);
                                })
                                .orElseThrow(()-> new ResourceNotFoundException("Category not found!"));

        return categoryMapper.toDto(existingCategory);
    }
    
    @Override
    @Cacheable(value = "categories", key ="'all'")
    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public void deleteCategoryById(Long id){
        categoryRepository.findById(id)
                .ifPresentOrElse(categoryRepository :: delete, () -> {
                    throw new ResourceNotFoundException("Category not found!");
                });
    }

}
