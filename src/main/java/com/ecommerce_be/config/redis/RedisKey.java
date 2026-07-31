package com.ecommerce_be.config.redis;

public final class RedisKey {

    private RedisKey(){}

    public static final String PRODUCT = "PRODUCT:";
    public static final String STOCK = "STOCK:";
    public static final String CART = "CART:";
    public static final String OTP = "OTP:";
    public static final String PAYMENT = "PAYMENT:";
    public static final String BLACKLIST_PREFIX = "JWT:BLACKLIST:";
    public static final String OTP_PREFIX = "OTP:RESET:";
    public static final String OTP_VERIFIED_PREFIX = "OTP:VERIFIED:"; 
}    
