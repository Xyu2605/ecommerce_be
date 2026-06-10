package com.ecommerce_be.service.user;

import org.springframework.stereotype.Service;

import com.ecommerce_be.mapper.UserMapper;
import com.ecommerce_be.repository.UserRepository;
import com.ecommerce_be.request.CreateUserRequest;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class UserService implements IUserService{
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;


    @Override
    public void deleteUser(Long id){
        userRepository.deleteById(id);
        System.out.println("Delete userId:" + "id");
    }

}
