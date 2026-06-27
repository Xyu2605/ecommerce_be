package com.ecommerce_be.service.cart;

import com.ecommerce_be.dto.CartItemDto;

public interface ICartItemService {
    
    CartItemDto addItemToCart(Long cartId, Long productId, int quantity);
    void removeItemFromCart(Long cartId, Long productId);
    CartItemDto updateItemQuantity(Long cartId, Long productId, int quantity);

    CartItemDto getCartItem(Long cartId, Long productId);   
}
