package com.linhkien_pc.linhkien_pc_backend.catalog.entity;

import com.linhkien_pc.linhkien_pc_backend.review.entity.Review;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
// --- THÊM IMPORT NÀY ---
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String slug;

    @Column(length = 1000)
    private String shortDescription;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String longDescription;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(precision = 10, scale = 2)
    private BigDecimal discountedPrice;

    @Column(unique = true)
    private String sku;

    private String status;

    // --- Thông tin Đánh giá ---
    private double averageRating;
    private int reviewCount;

    // --- Mối quan hệ (Relationships) ---

    // (Các mối quan hệ ManyToOne (cha) thường được giữ lại)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_id", nullable = false)
    @JsonIgnore
    private Manufacturer manufacturer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonIgnore
    private Category category;

    // --- SỬA LỖI 500 SWAGGER TẠI ĐÂY ---
    // (Các mối quan hệ OneToMany/OneToOne (con) PHẢI bị @JsonIgnore)
    //

    // Liên kết với Thuộc tính (Mô hình EAV)
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // <--- DÙNG CÁI NÀY: Cho phép Serialize danh sách OrderItems
    private Set<ProductAttributeValue> attributes;

    // Liên kết với Tồn kho (1:1)
    @OneToOne(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Inventory inventory;

    // Liên kết với Đánh giá (1:N)
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference // <--- DÙNG CÁI NÀY: Cho phép Serialize danh sách OrderItems
    private Set<Review> reviews;

    // (Vòng lặp tương tự với OrderItem)
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference // <--- DÙNG CÁI NÀY: Cho phép Serialize danh sách OrderItems
    private Set<com.linhkien_pc.linhkien_pc_backend.order.entity.OrderItem> orderItems;

    // --- Metadata ---
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = ZonedDateTime.now();
        updatedAt = ZonedDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = ZonedDateTime.now();
    }
}