package com.linhkien_pc.linhkien_pc_backend.catalog.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryDTO {
    @NotBlank(message = "Tên danh mục không được để trống")
    private String name;
    private Long parentId; // ID của danh mục cha (nếu có)
}