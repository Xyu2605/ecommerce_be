package com.ecommerce_be.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.exception.AlreadyExistsException;
import com.ecommerce_be.request.CreateUserRequest;
import com.ecommerce_be.request.LoginRequest;
import com.ecommerce_be.response.ApiResponse;
import com.ecommerce_be.service.auth.IAuthService;
import com.ecommerce_be.service.user.IUserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final IAuthService authService; 
    private final IUserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(
        @Valid @RequestBody CreateUserRequest request
    ){
        try{
            UserDto user = userService.createUser(request);
            return ResponseEntity.ok(new ApiResponse("Success!", user));
        } catch(AlreadyExistsException e){
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletResponse response
        ){
            try{
                String accessToken = authService.login(request, response);
                return ResponseEntity.ok(new ApiResponse("Success!", accessToken));
            } catch(BadCredentialsException e){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse("Invalid email or password", null));
            }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse> refreshToken(
        @CookieValue(name = "refreshToken") String refreshToken
    ){
        try{
            String newAccessToken = authService.getNewAccessToken(refreshToken);
            return ResponseEntity.ok(new ApiResponse("Success!", newAccessToken));
        } catch(Exception e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(e.getMessage(),null));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletRequest request ,HttpServletResponse response){
        authService.logout(request, response);
        return ResponseEntity.ok(new ApiResponse("Logout sucess", null));
    }
    
}
