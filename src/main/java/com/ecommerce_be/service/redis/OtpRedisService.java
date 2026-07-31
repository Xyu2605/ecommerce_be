package com.ecommerce_be.service.redis;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.ecommerce_be.config.redis.RedisKey;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpRedisService {
    private final RedisTemplate<String, String> redisTemplate;

    private static final long OTP_TTL_MINUTES = 5;
    private static final long OTP_VERIFIED_TTL_MINUTES = 10;  // thời gian để reset password

    // Lưu OTP
    public void saveOtp(String email, String otp) {
        redisTemplate.opsForValue().set(
            RedisKey.OTP_PREFIX + email,
            otp,
            OTP_TTL_MINUTES,
            TimeUnit.MINUTES
        );
    }

    // Verify OTP — không xóa ngay, chỉ đánh dấu đã verify
    public boolean verifyOtp(String email, String otp) {
        String savedOtp = redisTemplate.opsForValue()
                .get(RedisKey.OTP_PREFIX + email);

        if (savedOtp != null && savedOtp.equals(otp)) {
            // Xóa OTP cũ
            redisTemplate.delete(RedisKey.OTP_PREFIX + email);
            // Đánh dấu đã verify — dùng để reset password
            markOtpVerified(email);
            return true;
        }
        return false;
    }

    // Đánh dấu OTP đã verify
    public void markOtpVerified(String email) {
        redisTemplate.opsForValue().set(
            RedisKey.OTP_VERIFIED_PREFIX + email,
            "verified",
            OTP_VERIFIED_TTL_MINUTES,
            TimeUnit.MINUTES
        );
    }

    // Check OTP đã được verify chưa (dùng ở reset password)
    public boolean isOtpVerified(String email) {
        return Boolean.TRUE.equals(
            redisTemplate.hasKey(RedisKey.OTP_VERIFIED_PREFIX + email)
        );
    }

    //  Xóa verified flag sau khi reset password xong
    public void deleteVerifiedOtp(String email) {
        redisTemplate.delete(RedisKey.OTP_VERIFIED_PREFIX + email);
    }
}