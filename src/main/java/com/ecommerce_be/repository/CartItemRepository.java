package com.ecommerce_be.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem,Long>{
    void deleteALLByCartId(Long id);
    Optional<CartItem> findByCartIdAndProductId(Long id, Long productId);
}
