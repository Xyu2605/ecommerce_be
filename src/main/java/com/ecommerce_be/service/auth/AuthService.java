package com.ecommerce_be.service.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.ecommerce_be.exception.TokenValidationException;
import com.ecommerce_be.request.LoginRequest;
import com.ecommerce_be.security.user.CustomUserDetailsService;
import com.ecommerce_be.service.jwt.JwtService;
import com.ecommerce_be.service.redis.JwtRedisService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AuthService implements IAuthService{
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final JwtRedisService jwtRedisService;
    
    @Override
    public String login(LoginRequest request, HttpServletResponse response){
        // validate email + password
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // load user
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());

        // generate token
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateResfreshToken(userDetails);
        // Lưu refresh token vào http only cookie
        setRefreshTokenCookie(response, refreshToken);
        
        return accessToken;
    }
    
    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
        response.addCookie(cookie);
    }

    private void clearRefreshTokenCookie(HttpServletResponse response){
        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    public void logout(HttpServletRequest request,
                    HttpServletResponse response) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            jwtRedisService.blacklistToken(token);
        }

        clearRefreshTokenCookie(response);
        SecurityContextHolder.clearContext();
    }

    @Override
    public String getNewAccessToken(String refreshToken) {
        String email = jwtService.extractUsername(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        if(!jwtService.isTokenValid(refreshToken, userDetails)){
            throw new TokenValidationException("Invalid refresh token!");
        }
        return jwtService.generateAccessToken(userDetails);
    }
}
