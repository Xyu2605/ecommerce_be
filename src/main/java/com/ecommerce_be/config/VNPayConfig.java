package com.ecommerce_be.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Configuration
@Getter
public class VNPayConfig {

    @Value("${payment.vnPay.url}")
    private String vnpPayUrl;

    @Value("${payment.vnPay.returnUrl}")
    private String vnpReturnUrl;

    @Value("${payment.vnPay.tmnCode}")
    private String vnpTmnCode;

    @Value("${payment.vnPay.secretKey}")
    private String secretKey;

    @Value("${payment.vnPay.version}")
    private String vnpVersion;

    @Value("${payment.vnPay.command}")
    private String vnpCommand;

    @Value("${payment.vnPay.orderType}")
    private String orderType;

    public Map<String, String> getVNPayConfig(
            Long orderId,
            BigDecimal amount
    ) {

        Map<String, String> params = new HashMap<>();

        params.put("vnp_Version", vnpVersion);
        params.put("vnp_Command", vnpCommand);
        params.put("vnp_TmnCode", vnpTmnCode);

        // VNPay yêu cầu amount * 100
        long vnpAmount = amount
                .multiply(BigDecimal.valueOf(100))
                .longValueExact();

        params.put("vnp_Amount", String.valueOf(vnpAmount));

        params.put("vnp_CurrCode", "VND");

        params.put(
                "vnp_TxnRef",
                String.valueOf(orderId)
        );

        params.put(
                "vnp_OrderInfo",
                "Thanh toan don hang " + orderId
        );

        params.put("vnp_OrderType", orderType);
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", vnpReturnUrl);

        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");

        ZonedDateTime now = ZonedDateTime.now(zoneId);

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

        params.put(
                "vnp_CreateDate",
                now.format(formatter)
        );

        params.put(
                "vnp_ExpireDate",
                now.plusMinutes(15).format(formatter)
        );      

        System.out.println("CreateDate: " + now.format(formatter));
        System.out.println("ExpireDate: " + now.plusMinutes(15).format(formatter));
        System.out.println("Current UTC: " + ZonedDateTime.now(ZoneId.of("UTC")));

        return params;
    }
}