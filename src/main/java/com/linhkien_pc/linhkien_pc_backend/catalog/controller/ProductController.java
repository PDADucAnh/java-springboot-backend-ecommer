package com.linhkien_pc.linhkien_pc_backend.catalog.controller;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.ProductCreateRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.ProductSearchCriteria;
import com.linhkien_pc.linhkien_pc_backend.catalog.service.ProductService;
import com.linhkien_pc.linhkien_pc_backend.common.config.AppConstants;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * API CÔNG KHAI (Public): Lọc và tìm kiếm sản phẩm (dùng cho trang cửa hàng).
     * Nhận các tiêu chí lọc từ ProductSearchCriteria.
     */
    @PostMapping("/search") // Dùng POST để nhận body JSON phức tạp cho việc lọc
    public ResponseEntity<Page<Product>> searchProducts(
            @RequestBody ProductSearchCriteria criteria,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size) {
        
        Page<Product> productPage = productService.searchProducts(criteria, page, size);
        return ResponseEntity.ok(productPage);
    }

    /**
     * API CÔNG KHAI (Public): Lấy chi tiết một sản phẩm bằng slug.
     */
    @GetMapping("/{slug}")
    public ResponseEntity<Product> getProductBySlug(@PathVariable String slug) {
        Product product = productService.getProductBySlug(slug);
        return ResponseEntity.ok(product);
    }

    // --- CÁC API QUẢN TRỊ (ADMIN) ---

    /**
     * API ADMIN: Tạo sản phẩm mới.
     * Yêu cầu quyền ADMIN hoặc MANAGER.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductCreateRequestDTO createRequest) {
        Product createdProduct = productService.createProduct(createRequest);
        return ResponseEntity.status(201).body(createdProduct);
    }

    /**
     * API ADMIN: Cập nhật sản phẩm.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductCreateRequestDTO updateRequest) {
        
        Product updatedProduct = productService.updateProduct(id, updateRequest);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * API ADMIN: Xóa sản phẩm.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build(); // Trả về 204 No Content
    }
}