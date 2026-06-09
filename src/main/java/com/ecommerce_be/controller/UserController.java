package com.ecommerce_be.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.response.CreateUserResponse;
import com.ecommerce_be.service.user.UserService;

@RestController
public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/add")
    public CreateUserResponse createUser(@Valid @RequestBody CreateUserRequest request){
        return userService.createUser(request);
    }
}
