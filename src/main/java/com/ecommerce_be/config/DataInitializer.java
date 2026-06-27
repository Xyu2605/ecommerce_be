package com.ecommerce_be.config;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ecommerce_be.entities.Role;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.repository.RoleRepository;
import com.ecommerce_be.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String adminEmail;
    @Value("${admin.password")
    private String adminPassword;

    // Seed roles
    @Override
    public void run(ApplicationArguments agrs){
        List<String> defaultRoles = List.of("ROLE_USER", "ROLE_ADMIN");
        defaultRoles.forEach(roleName -> {
            if(!roleRepository.existsByName(roleName)){
                roleRepository.save(new Role(roleName));
            }
        });

        if(!userRepository.existsByEmail(adminEmail)){
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").get();

            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("System");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRoles(Set.of(adminRole));
            
            userRepository.save(admin);
        }
    } 

}
