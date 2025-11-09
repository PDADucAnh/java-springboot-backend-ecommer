package com.linhkien_pc.linhkien_pc_backend.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Set;
// --- THÊM IMPORT NÀY ---
import com.fasterxml.jackson.annotation.JsonIgnore; 

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(unique = true)
    private String slug; // Dùng cho URL thân thiện

    // (Giữ lại trường parent, vì nó chỉ trỏ đến 1 Category khác)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore
    private Category parent;

    // --- SỬA LỖI 500 SWAGGER TẠI ĐÂY ---
    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    @JsonIgnore // <--- THÊM VÀO ĐÂY (Phá vỡ vòng lặp đệ quy)
    private Set<Category> children;

    // (Đã chính xác từ trước)
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore 
    private Set<Product> products;
}