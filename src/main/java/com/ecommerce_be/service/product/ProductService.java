package com.ecommerce_be.service.product;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.ProductDto;
import com.ecommerce_be.entities.Category;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.ProductMapper;
import com.ecommerce_be.repository.CategoryRepository;
import com.ecommerce_be.repository.ProductRepository;
import com.ecommerce_be.request.AddProductRequest;
import com.ecommerce_be.request.UpdateProductRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    
    @Override
    // xóa cache khi thêm mới
    @CacheEvict(value = "products", key = "'all'")
    public ProductDto addProduct(AddProductRequest request){
        // check if the category is found in the db
        // if yes set it as the new product category
        // if no the save it as a new category
        // the set as the new product category

        Category category = Optional.ofNullable(categoryRepository.findByName(request.categoryName()))
            .orElseGet(()-> {
                Category newCategory = new Category(request.categoryName());
                return categoryRepository.save(newCategory);
            } );
        
        Product savedProduct = productRepository.save(createProduct(request, category));

        return productMapper.toDto(savedProduct);
    }

    private Product createProduct(AddProductRequest request, Category category) {
        Product product = new Product();
        product.setName(request.name());
        product.setBrand(request.brand());
        product.setPrice(request.price());
        product.setInventory(request.inventory());
        product.setDescription(request.description());
        product.setCategory(category);
        return product;
    }
    
    @Override
    @Cacheable(value = "products", key = "#productId")
    public ProductDto getProductById(Long productId){
        Product product =  productRepository.findById(productId)
                .orElseThrow(()-> new ResourceNotFoundException("Product not found!"));
        return productMapper.toDto(product);
    }

    @Override
    // xóa cache khi xóa
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProductById(Long productId){
        productRepository.findById(productId).ifPresentOrElse(productRepository::delete,
                                                        ()-> new ResourceNotFoundException("Product not foound"));
    }

    @Override
    // xóa cache khi update
    @CacheEvict(value = "products", allEntries = true)
    public ProductDto updateProduct(UpdateProductRequest request, Long productId){
        
        Product updatedProduct =  productRepository.findById(productId)
                    .map(existingProduct -> updateExistingProduct(existingProduct, request))
                    .map(productRepository :: save)
                    .orElseThrow(()-> new ResourceNotFoundException("Product not found!"));
        return productMapper.toDto(updatedProduct);

    }

    private Product updateExistingProduct(Product existingProduct, UpdateProductRequest request){
        
        // ✅ check category tồn tại chưa, nếu chưa thì tạo mới
        Category checkCategory = Optional.ofNullable(categoryRepository.findByName(request.getCategory().getName()))
                .orElseGet(() -> {
                    Category newCategory = new Category(request.getCategory().getName());
                    return categoryRepository.save(newCategory);
                });
        existingProduct.setName(request.getName());
        existingProduct.setBrand(request.getBrand());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setInventory(request.getInventory());
        existingProduct.setDescription(request.getDescription());
        Category category = categoryRepository.findByName(request.getCategory().getName());
        existingProduct.setCategory(category);

        return existingProduct;
    }

    @Override
    @Cacheable(value = "products", key = "'all'")
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "'category:' + #categoryName")
    public List<ProductDto> getProductsByCategory(String categoryName) {
        return productRepository.findByCategoryName(categoryName)
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "'brand:' + #brand")
    public List<ProductDto> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand)
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "'name:' + #name")
    public List<ProductDto> getProductsByName(String name) {
        return productRepository.findByName(name)
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "'category:' + #category + ':brand:' + #brand")
    public List<ProductDto> getProductsByCategoryAndBrand(String category, String brand) {
        return productRepository.findByCategoryNameAndBrand(category, brand)
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "'brand:' + #brand + ':name:' + #name")
    public List<ProductDto> getProductsByBrandAndName(String brand, String name) {
        return productRepository.findByBrandAndName(brand, name)
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "products", key = "'count produts by:' + #brand + #name")
    public Long countProductsByBrandAndName(String brand, String name){
        return productRepository.countByBrandAndName(brand, name);
    }
}
