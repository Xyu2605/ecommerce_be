package com.ecommerce_be.service.user;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.AlreadyExistsException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.UserMapper;
import com.ecommerce_be.repository.UserRepository;
import com.ecommerce_be.request.CreateUserRequest;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class UserService implements IUserService{
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Cacheable(value = "users", key = "#userId")
    public UserDto getUserById(Long userId){
        User user = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found!"));\
        return userMapper.toDto(user);
    }

    public UserDto createUser(CreateUserRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new AlreadyExistsException("Email already exist!");
        }
        
        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);

    }
}
