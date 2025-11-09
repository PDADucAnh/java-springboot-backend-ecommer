package com.linhkien_pc.linhkien_pc_backend.catalog.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_attributes")
public class ProductAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên của thuộc tính, ví dụ: "Chipset", "Dòng VGA", "Màu sắc"
    @Column(nullable = false, unique = true)
    private String name; 

    // Quan hệ một-nhiều với các giá trị của nó
    @OneToMany(mappedBy = "attribute", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<ProductAttributeValue> values;
}