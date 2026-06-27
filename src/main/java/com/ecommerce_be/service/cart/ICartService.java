package com.ecommerce_be.service.cart;


import com.ecommerce_be.dto.CartDto;

public interface ICartService {

    CartDto getCartByUserId(Long userId);
    CartDto addItemToCart(Long userId, Long productId, int quantity);
    CartDto updateItemQuantity(Long userId, Long productId, int quantity);
    CartDto removeItemFromCart(Long userId, Long productId);
    void clearCart(Long userId);
}
