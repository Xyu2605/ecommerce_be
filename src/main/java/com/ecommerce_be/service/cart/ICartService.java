package com.ecommerce_be.service.cart;


import com.ecommerce_be.dto.CartDto;
import com.ecommerce_be.entities.Cart;

public interface ICartService {

    Cart getCartEntityByUserId(Long userId);
    CartDto getCartByUserId(Long userId);
    CartDto addItemToCart(Long userId, Long productId, int quantity);
    CartDto updateItemQuantity(Long userId, Long productId, int quantity);
    CartDto removeItemFromCart(Long userId, Long productId);
    Cart findById(Long cartId);
    void clearCart(Long userId);
}
