package com.ecommerce_be.service.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.ProductDto;
import com.ecommerce_be.dto.ProductSectionDto;
import com.ecommerce_be.entities.Category;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.CategoryMapper;
import com.ecommerce_be.mapper.ProductMapper;
import com.ecommerce_be.repository.CategoryRepository;
import com.ecommerce_be.repository.ProductRepository;
import com.ecommerce_be.request.AddProductRequest;
import com.ecommerce_be.request.UpdateProductRequest;
import com.ecommerce_be.service.category.CategoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;
    
    @Override
    @CacheEvict(value = {"products", "productSections"}, allEntries = true)
    public ProductDto addProduct(AddProductRequest request){

        Category category = categoryRepository.findById(request.categoryId())
                            .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));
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
        return productMapper.toDto(getProductEntityById(productId));
    }

    @Override
    public Product getProductEntityById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found!"));
    }

    @Override
    @CacheEvict(value = {"products", "productSections"}, allEntries = true)
    public void deleteProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found with id: " + productId)
                );

        productRepository.delete(product);
    }

    @Override
    @CacheEvict(value = {"products", "productSections"}, allEntries = true)
    public ProductDto updateProduct(UpdateProductRequest request, Long productId){
    
        Product updatedProduct =  productRepository.findById(productId)
                    .map(existingProduct -> updateExistingProduct(existingProduct, request))
                    .map(productRepository :: save)
                    .orElseThrow(()-> new ResourceNotFoundException("Product not found!"));
        return productMapper.toDto(updatedProduct);

    }

    private Product updateExistingProduct(Product existingProduct, UpdateProductRequest request) {

        if (request.name() != null) {
            existingProduct.setName(request.name());
        }

        if (request.brand() != null) {
            existingProduct.setBrand(request.brand());
        }

        if (request.price() != null) {
            existingProduct.setPrice(request.price());
        }

        if (request.inventory() != null) {
            int inventoryUpdate = request.inventory().intValue();
            existingProduct.setInventory(inventoryUpdate);
        }

        if (request.description() != null) {
            existingProduct.setDescription(request.description());
        }

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found!"));
            existingProduct.setCategory(category);
        }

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
    public List<ProductDto> getProductsByCategoryIdLimit(Long categoryId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<Product> page = productRepository.findByCategoryId(categoryId, pageable);
        return page.getContent()
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Override
    @Cacheable(value = "productsByCategory", key = "#categoryId")
    public List<ProductDto> getProductsByCategoryId(Long categoryId) {
        return productRepository.findByCategoryId(categoryId)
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

    @Override
    // @Cacheable(value = "productSections", key = "'all'")
    public List<ProductSectionDto> getSectionProductByCategory(){
        List<Category> categories = categoryService.getAllCategories();
        if (categories.isEmpty()) {
            return List.of();
        }

        List<Long> categoryIds = categories.stream().map(Category::getId).toList();
        Map<Long, List<ProductDto>> productsByCategory = productRepository.findByCategoryIdIn(categoryIds)
                .stream()
                .collect(Collectors.groupingBy(
                        product -> product.getCategory() != null ? product.getCategory().getId() : null,
                        Collectors.mapping(productMapper::toDto, Collectors.toList())
                ));

        return categories.stream()
                .map(category -> {
                    List<ProductDto> products = productsByCategory.getOrDefault(category.getId(), List.of());
                    if (products.size() > 8) {
                        products = new ArrayList<>(products.subList(0, 8));
                    }
                    return new ProductSectionDto(categoryMapper.toDto(category), products);
                })
                .toList();
    }
}
