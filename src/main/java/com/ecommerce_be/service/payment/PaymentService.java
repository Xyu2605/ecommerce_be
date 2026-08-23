package com.ecommerce_be.service.payment;

import com.ecommerce_be.repository.OrderRepository;
import com.ecommerce_be.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ecommerce_be.dto.PaymentDto;
import com.ecommerce_be.entities.Order;
import com.ecommerce_be.entities.OrderItem;
import com.ecommerce_be.entities.Payment;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.enums.OrderStatus;
import com.ecommerce_be.enums.PaymentMethod;
import com.ecommerce_be.enums.PaymentStatus;
import com.ecommerce_be.exception.IllegalStateException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.PaymentMapper;
import com.ecommerce_be.repository.PaymentRepository;
import com.ecommerce_be.response.VNPayResponse;
import com.ecommerce_be.service.payment.vnpay.VNPayService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService implements IPaymentService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final VNPayService vnPayService;

    @Override
    @Transactional
    public Payment createPayment(Order order, PaymentMethod method) {
        if (order == null) {
            throw new IllegalArgumentException("Order must not be null");
        }
        if (method == null) {
            throw new IllegalArgumentException("Payment method must not be null");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(method);
        payment.setPaymentStatus(PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);
        order.setPayment(savedPayment);
        orderRepository.save(order);
        
        return savedPayment;
    }

    @Override
    public VNPayResponse generateVnPayUrl(Long orderId, HttpServletRequest request){
        Order order = getOrderEntityById(orderId);
        if(order.getPayment().getPaymentStatus() != PaymentStatus.PENDING){
            throw new IllegalStateException("Order has already been paid!");
        }

        return vnPayService.createPaymentUrl(order, request);
    }

    @Override
    @Transactional
    public PaymentDto handleVNPayCallback(Map<String, String> params){
        if(!vnPayService.verifySignature(params)){
            throw new IllegalArgumentException("Invalid VNPay signature!");
        }
        String txnRef = params.get("vnp_TxnRef");
        String responseCode = params.get("vnp_ResponseCode");
        String transactionId = params.get("vnp_TransactionNo");
        String bankCode = params.get("vnp_BankCode");

        Order order = getOrderEntityById(Long.parseLong(txnRef));
        Payment payment = order.getPayment();
        payment.setTransactionId(transactionId);
        payment.setResponseCode(responseCode);
        payment.setBankCode(bankCode);
        payment.setPaidAt(LocalDateTime.now());
        if ("00".equals(responseCode)) {
            payment.setPaidAt(LocalDateTime.now());
            handleSuccess(payment, order);
        } else {
            handleFailed(payment, order);
        }
                
        return paymentMapper.toDto(payment);
    }

    private void handleSuccess(Payment payment, Order order){
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        order.setOrderStatus(OrderStatus.PROCESSING);
        orderRepository.save(order);
        paymentRepository.save(payment);
    }

    private void handleFailed(Payment payment, Order order){
        payment.setPaymentStatus(PaymentStatus.FAILED);
        order.setOrderStatus(OrderStatus.CANCELLED);
        restoreInventory(order.getOrderItems());
        paymentRepository.save(payment);
        orderRepository.save(order);
    }

    private void restoreInventory(Set<OrderItem> orderItems){
        orderItems.forEach(item -> {
            Product product = item.getProduct();
            product.setInventory(product.getInventory() + item.getQuantity());
            productRepository.save(product);
        });
    }

    @Override
    @CacheEvict(value = "payments", key = "#orderId")
    public Payment getPaymentEntityByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                            .orElseThrow(()-> new ResourceNotFoundException("Payment not found!"));
        
        return payment;
    }

    public PaymentDto getPaymentByOrderId(Long orderId){
        return paymentMapper.toDto(getPaymentEntityByOrderId(orderId));
    }

    private Order getOrderEntityById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found!"));
    }

    @Override
    @Transactional
    public PaymentDto refundPayment(Long orderId){  

        Payment payment = getPaymentEntityByOrderId(orderId);

        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Only successful payments can be refunded!");
        }

        if (payment.getPaymentMethod() == PaymentMethod.COD) {
            throw new IllegalStateException("COD payments cannot be refunded online!");
        }
        
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        return paymentMapper.toDto(paymentRepository.save(payment));        
    }
    
}