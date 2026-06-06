package com.ecommerce_be.service.user;

import org.springframework.stereotype.Service;

import com.ecommerce_be.mapper.UserMapper;
import com.ecommerce_be.repository.UserRepository;
import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.response.CreateUserResponse;

@Service
public class UserService implements IUserService{
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public CreateUserResponse createUser(CreateUserRequest dto){
        var user = userMapper.toUser(dto);
        var savedUser = userRepository.save(user);
        return userMapper.toUserResponse(savedUser);
    }

    @Override
    public void deleteUserById(Long id){
        userRepository.deleteById(id);
        System.out.println("Delete userId:" + "id");
    }

    @Override
    public com.ecommerce_be.entities.User getUserById(Long id){
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public com.ecommerce_be.entities.User updateUser(){
        return null;
    }
}
