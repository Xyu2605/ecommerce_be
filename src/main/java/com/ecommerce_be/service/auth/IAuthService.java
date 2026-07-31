package com.ecommerce_be.service.auth;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.request.ChangePasswordRequest;
import com.ecommerce_be.request.LoginRequest;
import com.ecommerce_be.request.RegisterRequest;
import com.ecommerce_be.request.ResetPasswordRequest;
import com.ecommerce_be.request.UpdateUserRequest;
import com.ecommerce_be.response.LoginResponse;
import com.ecommerce_be.response.RegisterResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IAuthService {
    public LoginResponse login(LoginRequest request, HttpServletResponse response);
    public RegisterResponse register(RegisterRequest request, HttpServletResponse response);
    public String getNewAccessToken(String refreshToken);
    public void logout( HttpServletRequest request, HttpServletResponse response);
    public void changePassword(ChangePasswordRequest request);
    public void forgotPassword(String email);
    public void resetPassword(ResetPasswordRequest request);
    public void verifyOtp(String email, String otp);
    public UserDto getMe();
    public UserDto updateMe(UpdateUserRequest request);
}
