package com.ecommerce_be.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce_be.dto.CategoryDto;
import com.ecommerce_be.entities.Category;
import com.ecommerce_be.exception.AlreadyExistsException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.request.AddCategoryRequest;
import com.ecommerce_be.request.UpdateCategoryRequest;
import com.ecommerce_be.response.ApiResponse;
import com.ecommerce_be.service.category.ICategoryService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final ICategoryService categoryService;

    @PostMapping("/category/add")
    public ResponseEntity<ApiResponse> addCategory(@RequestBody AddCategoryRequest request) {
        try{
            categoryService.addCategory(request);
            return ResponseEntity.ok(new ApiResponse("Success", request.categoryName()));
        } catch (AlreadyExistsException e){
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse("Upload failed: " + e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllCategories(){
        try{
            List<Category> categories = categoryService.getAllCategories();
            return ResponseEntity.ok(new ApiResponse("Found: ", categories));
        } catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Error: ", e.getMessage()));
        }
    }

    @GetMapping("/category/{id}/category")
    public ResponseEntity<ApiResponse> getCategoryById(@PathVariable Long id){
        try{
            CategoryDto category = categoryService.getCategoryById(id);
            return ResponseEntity.ok(new ApiResponse("Found category with id: " + id, category));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Error: " + e.getMessage(), null));
        }
    }

    @GetMapping("/category/{name}/category")
    public ResponseEntity<ApiResponse> getCategoryByName(@PathVariable String name){
        try{
            CategoryDto category = categoryService.getCategoryByName(name);
            return ResponseEntity.ok(new ApiResponse("Found category with name: " + name, category));
        } catch(Exception e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Error: " + e.getMessage(), null));
        }
    }

    @GetMapping("/category/{id}/update")
    public ResponseEntity<ApiResponse> updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request){
        try{
            CategoryDto updatedCategory = categoryService.updateCategory(id, request);
            return ResponseEntity.ok(new ApiResponse("Update success!: ", updatedCategory));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Error: " + e.getMessage(), null));
        }
    }

    @DeleteMapping("category/{id}/delete")
    public ResponseEntity<ApiResponse> deleteCategory(@PathVariable Long id){
        try{
            categoryService.deleteCategoryById(id);
            return ResponseEntity.ok(new ApiResponse("Category id: " + id + "has been deleted", null));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Error: " + e.getMessage(), null));
        }
    }
}
