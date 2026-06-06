package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.entities.User;
import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.response.CreateUserResponse;

@Component
public class UserMapper {
    public User toUser(CreateUserRequest dto){
        var user = new User();
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(dto.email());
        user.setPassword(dto.password());

        return user;
    }
    
    public CreateUserResponse toUserResponse(User user){
        return new CreateUserResponse(user.getEmail());
    }
}
