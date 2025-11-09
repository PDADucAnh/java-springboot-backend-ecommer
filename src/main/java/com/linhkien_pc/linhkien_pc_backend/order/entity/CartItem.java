package com.linhkien_pc.linhkien_pc_backend.order.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // (Đã chính xác)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private ShoppingCart shoppingCart;

    // --- SỬA LỖI 500 (Vòng lặp 2) ---
    // Phải @JsonIgnore trường này
    // vì nó trỏ đến Product (Entity cha gây ra vòng lặp)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonBackReference
    private Product product;

    private int quantity;
}