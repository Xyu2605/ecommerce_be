package com.ecommerce_be.service.cart;

import com.ecommerce_be.entities.CartItem;

public interface ICartItemService {
    
    void addItemToCart(Long cartId, Long productId, int quantity);
    void removeItemFromCart(Long cartId, Long productId);
    void updateItemQuantity(Long cartId, Long productId, int quantity);

    CartItem getCartItem(Long cartId, Long productId);   
}
