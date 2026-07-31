package com.ecommerce_be.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.AlreadyExistsException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.request.ChangePasswordRequest;
import com.ecommerce_be.request.RegisterRequest;
import com.ecommerce_be.request.LoginRequest;
import com.ecommerce_be.request.ResetPasswordRequest;
import com.ecommerce_be.request.UpdateUserRequest;
import com.ecommerce_be.response.ApiResponse;
import com.ecommerce_be.response.LoginResponse;
import com.ecommerce_be.response.RegisterResponse;
import com.ecommerce_be.service.auth.IAuthService;
import com.ecommerce_be.service.user.IUserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final IAuthService authService; 

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response) {
        try {
            RegisterResponse registerResponse = authService.register(request, response);
            return ResponseEntity.ok(new ApiResponse("Register success!", registerResponse));
        } catch (AlreadyExistsException e) {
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
                LoginResponse loginResponse = authService.login(request, response);
                return ResponseEntity.ok(new ApiResponse("Success!", loginResponse));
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

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        try {
            authService.changePassword(request);
            return ResponseEntity.ok(new ApiResponse("Password changed successfully!", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(@RequestParam @Email String email) {
        try {
            authService.forgotPassword(email);
            return ResponseEntity.ok(new ApiResponse(
                    "OTP sent to " + email + ". Valid for 5 minutes.", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        try {
            authService.resetPassword(request);
            return ResponseEntity.ok(new ApiResponse("Password reset successfully!", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse> verifyOtp(
            @RequestParam @Email String email,
            @RequestParam String otp) {
        try {
            authService.verifyOtp(email, otp);
            return ResponseEntity.ok(new ApiResponse("OTP verified!", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getMe() {
        try {
            UserDto user = authService.getMe();
            return ResponseEntity.ok(new ApiResponse("Success", user));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse> updateMe(
            @Valid @RequestBody UpdateUserRequest request) {
        try {
            UserDto user = authService.updateMe(request);
            return ResponseEntity.ok(new ApiResponse("Update success!", user));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
