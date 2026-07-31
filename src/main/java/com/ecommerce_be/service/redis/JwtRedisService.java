package com.ecommerce_be.service.redis;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.ecommerce_be.config.redis.RedisKey;
import com.ecommerce_be.service.jwt.JwtService;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtRedisService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final JwtService jwtService;

    // Thêm token vào blacklist khi logout
    public void blacklistToken(String token){
        Date expiration = jwtService.extractClaim(token,Claims :: getExpiration);
        long ttl = expiration.getTime() - System.currentTimeMillis();

        if(ttl > 0){
            redisTemplate.opsForValue().set(
                RedisKey.BLACKLIST_PREFIX + token,
                "blacklisted",
                ttl,
                TimeUnit.MILLISECONDS
            );
        }
    }

    // Check token có bị blacklist không
    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(
            redisTemplate.hasKey(RedisKey.BLACKLIST_PREFIX + token)
        );
    }
}
