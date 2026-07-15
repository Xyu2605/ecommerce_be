package com.ecommerce_be.service.user;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.request.UpdateUserRequest;

public interface IUserService {

    User getUserEntityById(Long userId);
    UserDto getUserById(Long userId);
    UserDto createUser(CreateUserRequest request);
    UserDto updateUser(UpdateUserRequest request, Long userId);
    void deleteUser(Long userId);
    UserDto findByEmail(String email);

    // dùng cho JWT authentication
    User getAuthenticatedUser();

}
