package com.ecommerce_be.service.cart;


import com.ecommerce_be.dto.CartDto;
import com.ecommerce_be.entities.Cart;

public interface ICartService {

    CartDto getCartByUserId(Long userId);

    Cart getCartEntityByUserId(Long userId);

    CartDto addItemToCart(Long userId, Long productId, int quantity);

    CartDto updateItemQuantity(Long userId, Long productId, int quantity);

    CartDto removeItem(Long userId, Long productId);

    void clearCart(Long userId);
}

