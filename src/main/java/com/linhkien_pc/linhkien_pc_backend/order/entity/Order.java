package com.linhkien_pc.linhkien_pc_backend.order.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.linhkien_pc.linhkien_pc_backend.payment.entity.Payment;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Set;
// --- THÊM IMPORT NÀY ---

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String orderCode; // Mã tra cứu đơn hàng (VD: "ORD123456")

    // (Giữ lại User, vì chúng ta đã 'orders' trong User.java)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id") // Có thể null nếu là khách vãng lai
    @JsonBackReference // <--- DÙNG CÁI NÀY: Bỏ qua trường user khi serialize Order
    private User user;

    @Column(nullable = false)
    private String orderStatus; // (VD: PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELED)

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount; // Tổng tiền cuối cùng

    // --- SỬA LỖI 500 SWAGGER TẠI ĐÂY ---

    // Chi tiết đơn hàng
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // <--- DÙNG CÁI NÀY: Cho phép Serialize danh sách OrderItems
    private Set<OrderItem> items;

    // Thông tin giao hàng (snapshot)
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "shipping_address_id", referencedColumnName = "id")
    private ShippingAddress shippingAddress;

    // Thông tin thanh toán
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;

    // --- Kết thúc sửa lỗi ---

    // --- Metadata ---
    private ZonedDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = ZonedDateTime.now();
    }
}