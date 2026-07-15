package com.ecommerce_be.service.user;

import java.util.Set;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.Role;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.AlreadyExistsException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.UserMapper;
import com.ecommerce_be.repository.RoleRepository;
import com.ecommerce_be.repository.UserRepository;
import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.request.UpdateUserRequest;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class UserService implements IUserService{
    
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public UserDto getUserById(Long userId){
        return userMapper.toDto(getUserEntityById(userId));
    }

    @Override
    @Cacheable(value = "users", key = "#userId")
    public User getUserEntityById(Long userId){
        return userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found!"));
    }

    @Override
    @Cacheable(value = "users", key = "#email")
    public UserDto findByEmail(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with email : " + email));
        return userMapper.toDto(user);
    }

    @Override
    @CacheEvict(value = "users", allEntries = true)
    public UserDto createUser(CreateUserRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new AlreadyExistsException("Email already exist!");
        }
        
        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseThrow(() -> new ResourceNotFoundException("Role not found!"));
        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRoles(Set.of(userRole));
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);

    }

    @Override
    @CacheEvict(value = "users", key = "#userId")
    public UserDto updateUser(UpdateUserRequest request, Long userId){
        return userRepository.findById(userId)
                .map(existingUser -> {
                    existingUser.setFirstName(request.firstName());
                    existingUser.setLastName(request.lastName());
                    return userRepository.save(existingUser);
                })
                .map(userMapper :: toDto)
                .orElseThrow(()-> new ResourceNotFoundException("User not found. Update failed!"));
    }

    @Override
    @CacheEvict(value = "users", key = "#userId")
    public void deleteUser(Long userId){
        userRepository.findById(userId)
                .ifPresentOrElse(userRepository :: delete,() -> {
                    throw new ResourceNotFoundException("User not found!");
                });
    }

    @Override
    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found!"));
    }

}
