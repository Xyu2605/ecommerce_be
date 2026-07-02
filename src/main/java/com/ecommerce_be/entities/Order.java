package com.ecommerce_be.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.ecommerce_be.enums.OrderStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Table;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Thời điểm đặt hàng
    private LocalDateTime orderDate;

    // Tổng tiền sản phẩm
    private BigDecimal totalAmount;

    // Phí vận chuyển
    private BigDecimal shippingFee;

    // Giảm giá
    private BigDecimal discount;

    // Thành tiền cuối cùng
    private BigDecimal finalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    // Người nhận
    private String receiverName;

    // SĐT người nhận
    private String phoneNumber;

    // Địa chỉ giao hàng
    private String shippingAddress;

    // Ghi chú
    private String note;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OrderItem> orderItems = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;
}
