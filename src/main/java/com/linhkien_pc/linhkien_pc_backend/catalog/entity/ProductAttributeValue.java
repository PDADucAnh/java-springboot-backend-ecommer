package com.linhkien_pc.linhkien_pc_backend.catalog.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
@Table(name = "product_attribute_values")
public class ProductAttributeValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Giá trị cụ thể, ví dụ: "Intel Z790", "DDR5", "RTX 4070"
    @Column(nullable = false)
    private String value; 

    // --- Mối quan hệ (Relationships) ---

    // Liên kết với sản phẩm
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore
    private Product product;

    // --- SỬA LỖI 500 SWAGGER TẠI ĐÂY ---
    // Liên kết với tên thuộc tính
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id", nullable = false)
    @JsonIgnore // <--- THÊM VÀO ĐÂY
    private ProductAttribute attribute;
}