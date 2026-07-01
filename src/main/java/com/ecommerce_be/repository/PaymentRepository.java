package com.ecommerce_be.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long>{

    Optional<Payment> findByOrderId(Long orderId);
    
}
