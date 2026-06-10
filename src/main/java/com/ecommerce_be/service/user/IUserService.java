package com.ecommerce_be.service.user;

import org.springframework.security.core.userdetails.UserDetails;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.request.UpdateUserRequest;

public interface IUserService {

    UserDto getUserById(Long userId);
    UserDto createUser(CreateUserRequest request);
    UserDto updateUser(UpdateUserRequest request, Long userId);
    void deleteUser(Long userId);

    // dùng cho JWT authentication
    User getAuthenticatedUser();

    // dùng cho Spring Security load user khi validate token
    UserDetails loadUserByEmail(String email);
}
