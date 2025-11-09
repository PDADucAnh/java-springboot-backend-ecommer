package com.linhkien_pc.linhkien_pc_backend.payment.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.linhkien_pc.linhkien_pc_backend.order.entity.Order;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Liên kết 1:1 với Order
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @JsonIgnore
    private Order order;

    // Mã giao dịch từ cổng thanh toán (VNPAY, Momo...)
    private String transactionCode;

    @Column(nullable = false)
    private String paymentMethod; // "COD", "VNPAY", "MOMO"

    @Column(nullable = false)
    private String paymentStatus; // "PENDING", "SUCCESS", "FAILED", "REFUNDED"

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount; // Số tiền thanh toán

    private ZonedDateTime paidAt; // Thời điểm thanh toán thành công
    private ZonedDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = ZonedDateTime.now();
    }
}