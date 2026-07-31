package com.ecommerce_be.service.auth;

import java.util.Random;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.exception.TokenValidationException;
import com.ecommerce_be.mapper.UserMapper;
import com.ecommerce_be.repository.UserRepository;
import com.ecommerce_be.request.ChangePasswordRequest;
import com.ecommerce_be.request.LoginRequest;
import com.ecommerce_be.request.RegisterRequest;
import com.ecommerce_be.request.ResetPasswordRequest;
import com.ecommerce_be.request.UpdateUserRequest;
import com.ecommerce_be.response.LoginResponse;
import com.ecommerce_be.response.RegisterResponse;
import com.ecommerce_be.security.user.CustomUserDetailsService;
import com.ecommerce_be.service.email.EmailService;
import com.ecommerce_be.service.jwt.JwtService;
import com.ecommerce_be.service.redis.JwtRedisService;
import com.ecommerce_be.service.redis.OtpRedisService;
import com.ecommerce_be.service.user.UserService;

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
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final OtpRedisService otpRedisService;
    private final EmailService emailService;
    private final UserMapper userMapper;
    
    @Override
    public LoginResponse login(LoginRequest request, HttpServletResponse response){
        // validate email + password
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // load user
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        UserDto user = userService.findByEmail(request.email());
        // generate token
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateResfreshToken(userDetails);
        // Lưu refresh token vào http only cookie
        setRefreshTokenCookie(response, refreshToken);
        
        return new LoginResponse(accessToken,user);

    }

    @Override
    public RegisterResponse register(RegisterRequest request , HttpServletResponse response){
       
        UserDto user =  userService.createUser(request);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.email());
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateResfreshToken(userDetails);    
        setRefreshTokenCookie(response, refreshToken);

        return new RegisterResponse(accessToken, user);
    }

    @Override
    public void changePassword(ChangePasswordRequest request){
        // 1. Lấy user đang login
        User user = userService.getAuthenticatedUser();
        // 2. Check password cũ đúng không
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect!");
        }
        // 3. Check password mới khớp confirm không
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match!");
        }
        // 4. Check password mới không trùng password cũ
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from old password!");
        }
        // 5. Cập nhật password
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

    }

    @Override
    public void forgotPassword(String email) {
        
        UserDto user = userService.findByEmail(email);

        String otp = String.format("%06d", new Random().nextInt(999999));
        otpRedisService.saveOtp(user.email(), otp);
        emailService.sendOtpEmail(user.email(), otp);
    }   

    //  Reset password bằng OTP
    @Override
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match!");
        }

        // Check OTP đã verify chưa thay vì verify lại
        if (!otpRedisService.isOtpVerified(request.email())) {
            throw new IllegalArgumentException("OTP not verified or expired!");
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        // Xóa verified flag sau khi reset xong
        otpRedisService.deleteVerifiedOtp(request.email());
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

    @Override
    public void verifyOtp(String email, String otp) {
        if (!otpRedisService.verifyOtp(email, otp)) {
            throw new IllegalArgumentException("Invalid or expired OTP!");
        }
        // ưu lại OTP đã verify để dùng ở reset password
        // Không xóa OTP ở đây mà chỉ đánh dấu đã verify
        otpRedisService.markOtpVerified(email);
    }

    @Override
    public UserDto getMe() {
        User user = userService.getAuthenticatedUser();
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateMe(UpdateUserRequest request) {
        User user = userService.getAuthenticatedUser();

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        return userMapper.toDto(userRepository.save(user));
    }
}
