package com.ecommerce_be.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce_be.entities.Address;
import com.ecommerce_be.entities.User;

import java.util.List;


public interface AddressRepository extends JpaRepository<Address, Long>{
    Optional<Address> findById(Long id);

    boolean existsByUser(User user);

    List<Address> findByUserId(Long userId);
}
