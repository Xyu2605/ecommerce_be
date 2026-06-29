package com.ecommerce_be.service.cart;

import com.ecommerce_be.dto.CartItemDto;
import com.ecommerce_be.entities.CartItem;

public interface ICartItemService {
    
    CartItemDto addItemToCart(Long cartId, Long productId, int quantity);
    CartItemDto updateItemQuantity(Long cartId, Long productId, int quantity);
    CartItemDto getCartItem(Long cartId, Long productId);
    void removeItemFromCart(Long cartId, Long productId);
}
