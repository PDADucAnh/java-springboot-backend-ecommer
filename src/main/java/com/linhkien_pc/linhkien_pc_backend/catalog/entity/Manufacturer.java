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
@Table(name = "manufacturers")
public class Manufacturer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(unique = true)
    private String slug;

    private String logoUrl; // Đường dẫn tới ảnh logo

    // --- SỬA LỖI 500 SWAGGER TẠI ĐÂY ---
    // Quan hệ một-nhiều với Product
    @OneToMany(mappedBy = "manufacturer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore // <--- PHÁ VỠ VÒNG LẶP Manufacturer -> Product
    private Set<Product> products;
}