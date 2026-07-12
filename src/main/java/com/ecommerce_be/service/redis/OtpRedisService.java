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

    public void saveOtp(String email, String otp){
        redisTemplate.opsForValue().set(
            RedisKey.OTP_PREFIX + email,
            otp,
            OTP_TTL_MINUTES,
            TimeUnit.MINUTES
        );
    }

    public boolean verifyOtp(String email, String otp){
        String savedOtp = (String) redisTemplate.opsForValue()
                            .get(RedisKey.OTP_PREFIX + email);
        if(savedOtp != null && savedOtp.equals(otp)){
            // Xóa sau khi verify
            redisTemplate.delete(RedisKey.OTP_PREFIX + email);
            return true;
        }
        return false;
    }
}
