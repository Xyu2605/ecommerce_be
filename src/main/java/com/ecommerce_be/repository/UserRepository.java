package com.ecommerce_be.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.User;

public interface UserRepository extends JpaRepository<User, Long>{
    boolean existsByEmail(String email);
    User findByEmail(String email);
}
