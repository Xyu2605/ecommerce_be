package com.ecommerce_be.service.user;

import com.ecommerce_be.entities.User;
import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.response.CreateUserResponse;

public interface IUserService {
    User getUserById(Long id);
    CreateUserResponse createUser(CreateUserRequest dto);
    User updateUser();
    void deleteUserById(Long id);
}
