package com.ecommerce_be.service.Order;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.CartDto;
import com.ecommerce_be.dto.OrderDto;
import com.ecommerce_be.dto.UserDto;
import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.CartItem;
import com.ecommerce_be.entities.Order;
import com.ecommerce_be.entities.OrderItem;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.enums.OrderStatus;
import com.ecommerce_be.exception.IllegalStateException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.OrderMapper;
import com.ecommerce_be.repository.CartRepository;
import com.ecommerce_be.repository.OrderRepository;
import com.ecommerce_be.repository.UserRepository;
import com.ecommerce_be.request.CreateOrderFromCartRequest;
import com.ecommerce_be.service.cart.CartService;
import com.ecommerce_be.service.product.ProductService;
import com.ecommerce_be.service.user.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class OderService implements IOrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final UserService userService;

    @Override
    @Transactional
    public OrderDto createOrderFromCart(Long userId, CreateOrderFromCartRequest request){
        User user = userService.getUserEntityById(userId);
        Cart cart = cartService.getCartEntityByUserId(userId);
        validateCart(cart);






    }

    private List<OrderItem> createOrderItemsFromCart(Order order, Set<CartItem> cartItems){
        
    }



    private Order createOrderFormCart(User user, CreateOrderFromCartRequest request){
        
        Order order = new Order();
        order.setUser(user);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDate.now());
        return order;
    }   

    private void validateCart(Cart cart) {

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
    }

    @Override
    public OrderDto getOrderById(Long orderId){
        return null;
    }

    @Override
    public OrderDto updateOrderStatus(Long orderId, OrderStatus status){
        return null;
    }

    @Override
    public List<OrderDto> getOrdersByUser(Long userId){
        return null;
    }

    public OrderDto cancelOrder(Long orderId){
        return null;
    }
    public void deleteOrder(Long orderId){}

}
