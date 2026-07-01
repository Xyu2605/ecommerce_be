package com.ecommerce_be.service.payment.vnpay;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ecommerce_be.config.VNPayConfig;
import com.ecommerce_be.dto.PaymentDto;
import com.ecommerce_be.entities.Order;
import com.ecommerce_be.enums.PaymentMethod;
import com.ecommerce_be.enums.PaymentStatus;
import com.ecommerce_be.response.VNPayResponse;
import com.ecommerce_be.utils.VNPayUtil;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VNPayService implements IVnPayService {
    private final VNPayConfig vnPayConfig;

    @Override
    public VNPayResponse createPaymentUrl(Order order, HttpServletRequest request){

        Map<String, String> vnpParamsMap = vnPayConfig.getVNPayConfig(order.getId(), order.getTotalAmount());
        String bankCode = request.getParameter("bankCode");
        if(bankCode != null && !bankCode.isEmpty()){
            vnpParamsMap.put("vnp_BankCode", bankCode);
        }
        vnpParamsMap.put("vnp_IpAddr", VNPayUtil.getIpAddress(request));
        String queryString = VNPayUtil.getPaymentURL(vnpParamsMap, false);
        String signature = VNPayUtil.hmacSHA512(vnPayConfig.getSecretKey(), queryString);
        String encodedQueryString = VNPayUtil.getPaymentURL(vnpParamsMap, true);

        encodedQueryString += "&vnp_SecureHash=" + signature;
        String paymentUrl = vnPayConfig.getVnp_PayUrl() + "?" + encodedQueryString;

        return new VNPayResponse("ok","success", paymentUrl);
        
    }

    // để xác minh callback từ VNPay có hợp lệ không — tránh bị giả mạo
    @Override
    public boolean verifySignature(Map<String, String> params) {

        // 1. Lấy chữ ký VNPay gửi về
        String receivedHash = params.get("vnp_SecureHash");

        // 2. Lọc bỏ vnp_SecureHash ra khỏi params
        // (vì khi VNPay tạo chữ ký cũng không include vnp_SecureHash)
        Map<String, String> filteredParams = params.entrySet().stream()
                .filter(e -> !e.getKey().equals("vnp_SecureHash")
                        && !e.getKey().equals("vnp_SecureHashType"))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // 3. Tạo lại queryString từ params còn lại
        String queryString = VNPayUtil.getPaymentURL(filteredParams, false);

        // 4. Tạo lại chữ ký bằng secretKey của mình
        String expectedHash = VNPayUtil.hmacSHA512(vnPayConfig.getSecretKey(), queryString);

        // 5. So sánh chữ ký mình tạo với chữ ký VNPay gửi về
        return expectedHash.equals(receivedHash);
    }

}
