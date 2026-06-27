package com.ecommerce_be.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.CartDto;
import com.ecommerce_be.entities.Cart;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CartMapper {

    private final CartItemMapper cartItemMapper;

    public CartDto toDto(Cart cart){
        if(cart == null){
            return null;
        }

        return new CartDto(
            cart.getId(),
            cart.getUser().getId(),
            cart.getItems()
                .stream()
                .map(cartItemMapper :: toDto)
                .collect(Collectors.toSet()),
            cart.getTotalAmount()
        );
    }
    
}
