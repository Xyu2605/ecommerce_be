package com.ecommerce_be.controller;

import java.security.DrbgParameters.Reseed;
import java.util.Map;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce_be.dto.PaymentDto;
import com.ecommerce_be.exception.IllegalStateException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.response.ApiResponse;
import com.ecommerce_be.response.VNPayResponse;
import com.ecommerce_be.service.payment.IPaymentService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final IPaymentService paymentService;

    // User xem thông tin payment của order
    @GetMapping("/payment/by/{orderId}")
    public ResponseEntity<ApiResponse> getPaymentByOrderId(@PathVariable Long orderId){
        try{
            PaymentDto payment = paymentService.getPaymentByOrderId(orderId);
            return ResponseEntity.ok(new ApiResponse("Success", payment));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/payment/vnpay/generate-url/{orderId}")
    public ResponseEntity<ApiResponse> generateVnPayUrl(
        @PathVariable Long orderId,
        HttpServletRequest request
    ){
        try{
            VNPayResponse response = paymentService.generateVnPayUrl(orderId, request);
            return ResponseEntity.ok(new ApiResponse("Success", response));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(),null));
        } catch(IllegalStateException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(),null));
        }
    }

    @GetMapping("/payment/vnpay-callback")
    public ResponseEntity<ApiResponse> vnPayCallback(@RequestParam Map<String, String> params){
        try{
            PaymentDto payment = paymentService.handleVNPayCallback(params);
            return ResponseEntity.ok(new ApiResponse("Success", payment));
        } catch(IllegalStateException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(),null));
        } catch (Exception e){
               return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/order/{orderId}/refund")
    public ResponseEntity<ApiResponse> refundPayment(@PathVariable Long orderId) {
        try {
            PaymentDto payment = paymentService.refundPayment(orderId);
            return ResponseEntity.ok(new ApiResponse("Refund success!", payment));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
    
}
