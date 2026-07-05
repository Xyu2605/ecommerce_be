package com.ecommerce_be.service.auth;

import com.ecommerce_be.request.LoginRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IAuthService {
    public String login(LoginRequest request, HttpServletResponse response);
    public String getNewAccessToken(String refreshToken);
    public void logout( HttpServletRequest request, HttpServletResponse response);
}
