package com.linhkien_pc.linhkien_pc_backend.order.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // (Đã chính xác)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonBackReference // <--- DÙNG CÁI NÀY: Bỏ qua trường order khi serialize OrderItem
    private Order order;

    // --- SỬA LỖI 500 SWAGGER TẠI ĐÂY ---
    // Liên kết với sản phẩm
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id") // Có thể null nếu sản phẩm bị xóa
    @JsonBackReference // <--- THÊM VÀO ĐÂY (Phá vỡ vòng lặp OrderItem -> Product)
    private Product product;
    // --- Kết thúc sửa lỗi ---

    // --- Snapshot Data ---
    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceAtPurchase; // Giá tại thời điểm mua
}