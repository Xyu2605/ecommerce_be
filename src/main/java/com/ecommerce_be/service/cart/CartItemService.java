package com.ecommerce_be.service.cart;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.CartItemDto;
import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.CartItem;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.CartItemMapper;
import com.ecommerce_be.repository.CartItemRepository;
import com.ecommerce_be.repository.CartRepository;
import com.ecommerce_be.service.product.ProductService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartItemService implements ICartItemService {

}