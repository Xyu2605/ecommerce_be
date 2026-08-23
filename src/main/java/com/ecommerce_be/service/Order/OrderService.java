package com.ecommerce_be.service.order;

import com.ecommerce_be.repository.ProductRepository;

import java.math.BigDecimal;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ecommerce_be.dto.OrderDto;
import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.CartItem;
import com.ecommerce_be.entities.Order;
import com.ecommerce_be.entities.OrderItem;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.enums.OrderStatus;
import com.ecommerce_be.exception.IllegalStateException;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.OrderMapper;
import com.ecommerce_be.repository.OrderRepository;
import com.ecommerce_be.request.CreateOrderFromCartRequest;
import com.ecommerce_be.request.CreateOrderNowRequest;
import com.ecommerce_be.response.AddressResponse;
import com.ecommerce_be.service.address.AdressService;
import com.ecommerce_be.service.cart.CartService;
import com.ecommerce_be.service.payment.PaymentService;
import com.ecommerce_be.service.product.ProductService;
import com.ecommerce_be.service.user.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class OrderService implements IOrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final UserService userService;
    private final AdressService adressService;
    private final PaymentService paymentService;
    private final ProductService productService;

    // Mua từ Cart
    @Override
    @Transactional
    public OrderDto createOrderFromCart(Long userId, CreateOrderFromCartRequest request){
        User user = userService.getUserEntityById(userId);
        Cart cart = cartService.getCartEntityByUserId(userId);
        validateCart(cart);
        AddressResponse address = adressService.getAddressById(request.addressId());

        Order order = buildOrder(user, address, request.note());

        Set<OrderItem> orderItems = new HashSet<>();
        for( CartItem item : cart.getItems()){
            Product product = item.getProduct();
            validateInventory(product, item.getQuantity());
            orderItems.add(buildOrderItem(order, product, item.getQuantity()));
        }

        order.setOrderItems(orderItems);    
        calculateAmounts(order, request.couponCode());
        Order savedOrder = orderRepository.save(order);
        reduceInventory(orderItems);

        paymentService.createPayment(savedOrder, request.paymentMethod());
        cartService.clearCart(userId);

        return orderMapper.toDto(savedOrder);
    } 

    @Override
    @Transactional
    public OrderDto createOrderNow(Long userId, CreateOrderNowRequest request) {
        User user = userService.getUserEntityById(userId);
        AddressResponse address = adressService.getAddressById(request.addressId());
        Product product = productService.getProductEntityById(request.productId());

        validateInventory(product, request.quantity());

        Order order = buildOrder(user, address, request.note());
        Set<OrderItem> orderItems = new HashSet<>();
        orderItems.add(buildOrderItem(order, product, request.quantity()));
        order.setOrderItems(orderItems);

        calculateAmounts(order, request.couponCode());
        reduceInventory(orderItems);

        Order savedOrder = orderRepository.save(order);
        paymentService.createPayment(savedOrder, request.paymentMethod());

        return orderMapper.toDto(savedOrder);
    }


    // Khởi tạo order
    private Order buildOrder(User user, AddressResponse address, String note){
        
        Order order = new Order();
        order.setUser(user);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        order.setNote(note);
        order.setReceiverName(address.receiverName());
        order.setShippingAddress(address.addressShipping());
        order.setPhoneNumber(address.phoneNumber());

        return order;
    }

    // Khởi tạo order item
    private OrderItem buildOrderItem(Order order, Product product, int quantity){

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());

        return item;
    }

    private void calculateAmounts(Order order, String coupon){
        
        BigDecimal totalAmount = order.getOrderItems()
                                        .stream()
                                        .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                                        .reduce(BigDecimal.ZERO, BigDecimal :: add);
        BigDecimal shippingFee;

        if(totalAmount.compareTo(BigDecimal.valueOf(500000)) >= 0) {
            shippingFee = BigDecimal.ZERO;
        } else{
            shippingFee = BigDecimal.valueOf(30000);
        }
        BigDecimal discount = applyCoupon(coupon, totalAmount);
        BigDecimal finalAmount = totalAmount.add(shippingFee).subtract(discount);

        order.setTotalAmount(totalAmount);
        order.setShippingFee(shippingFee);
        order.setDiscount(discount);
        order.setFinalAmount(finalAmount);

    }

    private BigDecimal applyCoupon(String couponCode, BigDecimal totalAmount){
        if (couponCode == null || couponCode.isBlank()) {
            return BigDecimal.ZERO;
        } 

        return BigDecimal.ZERO;
    }


    @Override
    public Order getOrderEntityById(Long orderId){
        return orderRepository.findById(orderId)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found!"));
    }

    @Override
    @Cacheable(value = "orders", key = "'user:' + #userId")
    public OrderDto getOrderById(Long userId, Long orderId){
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found!"));
        return orderMapper.toDto(order);
    }


    @Override
    @Cacheable(value = "orders", key = "'user:' + #userId")
    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderDto updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = getOrderEntityById(orderId);
        validateStatusTransition(order.getOrderStatus(), status);
        order.setOrderStatus(status);
        return orderMapper.toDto(orderRepository.save(order));
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderDto cancelOrder(Long userId, Long orderId) {
        Order order = getOrderEntityById(orderId);

        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a delivered order!");
        }

        restoreInventory(order.getOrderItems());

        order.setOrderStatus(OrderStatus.CANCELLED);
        return orderMapper.toDto(orderRepository.save(order));
    }

    @Override
    @CacheEvict(value = "orders", key = "#orderId")
    public void deleteOrder(Long orderId) {
        orderRepository.findById(orderId)
                .ifPresentOrElse(orderRepository::delete, () -> {
                    throw new ResourceNotFoundException("Order not found!");
                });
    }

    @Override
    public Page<OrderDto> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(orderMapper::toDto);
    }

    private void validateCart(Cart cart) {

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
    }

    private void validateInventory(Product product, int quantity) {
        if (product.getInventory() < quantity) {
            throw new InsufficientInventoryException(
                    "Only " + product.getInventory() + " items available for "
                    + product.getName());
        }
    }

    private void reduceInventory(Set<OrderItem> orderItems){
        orderItems.forEach(item -> {
            Product product = item.getProduct();
            product.setInventory(product.getInventory() - item.getQuantity());
            productRepository.save(product);
        });
    }

    private void restoreInventory(Set<OrderItem> orderItems){
        orderItems.forEach(item -> {
            Product product = item.getProduct();
            product.setInventory(product.getInventory() + item.getQuantity());
            productRepository.save(product);
        });
    }

    private void validateStatusTransition(OrderStatus current, OrderStatus next){
        if(current == OrderStatus.DELIVERED || current == OrderStatus.CANCELLED){
            throw new IllegalStateException("Cannot change status of " + current + " order!");
        }
    }
}
