package com.ecommerce_be.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.Role;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.request.CreateUserRequest;

@Component
public class UserMapper {
    public User toUser(CreateUserRequest dto){
        var user = new User();
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(dto.email());
        user.setPhoneNumber(dto.phoneNumber());
        user.setPassword(dto.password());

        return user;
    }
    
    public UserDto toDto(User user) {
        return new UserDto(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getPhoneNumber(),
            user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList())
        );
    }
}
