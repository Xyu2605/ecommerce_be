package com.ecommerce_be.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce_be.dto.OrderDto;
import com.ecommerce_be.enums.PaymentMethod;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.request.CreateOrderFromCartRequest;
import com.ecommerce_be.request.CreateOrderNowRequest;
import com.ecommerce_be.response.ApiResponse;
import com.ecommerce_be.response.OrderCheckoutResponse;
import com.ecommerce_be.response.VNPayResponse;
import com.ecommerce_be.service.order.IOrderService;
import com.ecommerce_be.service.payment.IPaymentService;
import com.ecommerce_be.service.user.IUserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final IOrderService orderService;
    private final IPaymentService paymentService;
    private final IUserService userService;

    private Long getAuthenticatedUserId() {
        return userService.getAuthenticatedUser().getId();
    }

    @PostMapping("/from-cart")
    public ResponseEntity<ApiResponse> createOrderFromCart(
            @Valid @RequestBody CreateOrderFromCartRequest request,
            HttpServletRequest httpRequest) {
        try {
            OrderDto order = orderService.createOrderFromCart(getAuthenticatedUserId(), request);
            return ResponseEntity.ok(new ApiResponse(
                    "Create order success",
                    buildCheckoutResponse(order, request.paymentMethod(), httpRequest)));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (InsufficientInventoryException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/now")
    public ResponseEntity<ApiResponse> createOrderNow(
            @Valid @RequestBody CreateOrderNowRequest request,
            HttpServletRequest httpRequest) {
        try {
            OrderDto order = orderService.createOrderNow(getAuthenticatedUserId(), request);
            return ResponseEntity.ok(new ApiResponse(
                    "Create order success",
                    buildCheckoutResponse(order, request.paymentMethod(), httpRequest)));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (InsufficientInventoryException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    private OrderCheckoutResponse buildCheckoutResponse(
            OrderDto order,
            PaymentMethod paymentMethod,
            HttpServletRequest request) {
        if (paymentMethod == PaymentMethod.VNPAY) {
            VNPayResponse vnPayResponse = paymentService.generateVnPayUrl(order.id(), request);
            return new OrderCheckoutResponse(order, vnPayResponse.paymentUrl());
        }

        return new OrderCheckoutResponse(order, null);
    }
}
