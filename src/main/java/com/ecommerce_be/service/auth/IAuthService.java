package com.ecommerce_be.service.auth;

import com.ecommerce_be.request.ChangePasswordRequest;
import com.ecommerce_be.request.LoginRequest;
import com.ecommerce_be.request.ResetPasswordRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IAuthService {
    public String login(LoginRequest request, HttpServletResponse response);
    public String getNewAccessToken(String refreshToken);
    public void logout( HttpServletRequest request, HttpServletResponse response);
    public void changePassword(ChangePasswordRequest request);
    public void forgotPassword(String email);
    public void resetPassword(ResetPasswordRequest request);
}
