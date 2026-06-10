package com.ecommerce_be.service.cart;

import java.math.BigDecimal;
import java.util.List;

import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.User;

public interface ICartService {
    Cart getCart(Long id);
    void clearCart(Long id);
    BigDecimal getTotalPrice(Long id);

    Cart initializeNewCart(User user);

    Cart getCartByUserId(Long userId);
}
