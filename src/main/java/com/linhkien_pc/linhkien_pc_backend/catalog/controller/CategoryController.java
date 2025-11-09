package com.linhkien_pc.linhkien_pc_backend.catalog.controller;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Category;
// Import Service và DTO
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.CategoryDTO;
import com.linhkien_pc.linhkien_pc_backend.catalog.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    // --- ĐÃ SỬA LỖI ---
    // Inject Service thay vì Repository
    private final CategoryService categoryService;

    /**
     * API CÔNG KHAI (Public): Lấy tất cả danh mục.
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        // Gọi Service
        List<Category> categories = categoryService.getAllCategories(); 
        return ResponseEntity.ok(categories);
    }

    /**
     * API ADMIN: Tạo danh mục mới.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Category> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        // Truyền DTO cho Service xử lý
        Category savedCategory = categoryService.createCategory(categoryDTO);
        return ResponseEntity.status(201).body(savedCategory);
    }
}