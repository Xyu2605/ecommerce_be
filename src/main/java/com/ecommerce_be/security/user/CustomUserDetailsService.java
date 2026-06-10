package com.ecommerce_be.security.user;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email){
        User user = userRepository.findByEmail(email)
                        .orElseThrow(()-> new ResourceNotFoundException("User not found!"));
        return CustomUserDetails.buildUserDetails(user);
    }
}
