package com.ecommerce_be.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.Order;

public interface CartRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId();
}
