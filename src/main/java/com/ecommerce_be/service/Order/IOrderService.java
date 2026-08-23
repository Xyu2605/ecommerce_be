package com.ecommerce_be.service.order;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ecommerce_be.dto.OrderDto;
import com.ecommerce_be.entities.Order;
import com.ecommerce_be.enums.OrderStatus;
import com.ecommerce_be.request.CreateOrderFromCartRequest;
import com.ecommerce_be.request.CreateOrderNowRequest;

public interface IOrderService {

    // User
    OrderDto createOrderFromCart(Long userId, CreateOrderFromCartRequest request);
    
    OrderDto createOrderNow(Long userId, CreateOrderNowRequest request);

    Order getOrderEntityById(Long orderId);

    OrderDto getOrderById(Long userId, Long orderId);

    List<OrderDto> getOrdersByUser(Long userId);

    OrderDto cancelOrder(Long userId, Long orderId);

    // Admin
    Page<OrderDto> getAllOrders(Pageable pageable);

    OrderDto updateOrderStatus(Long orderId, OrderStatus status);

    void deleteOrder(Long orderId);
}