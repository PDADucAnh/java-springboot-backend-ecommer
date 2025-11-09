package com.linhkien_pc.linhkien_pc_backend.catalog.service;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.ProductCreateRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.ProductSearchCriteria;
import com.linhkien_pc.linhkien_pc_backend.catalog.repository.ProductRepository;
import com.linhkien_pc.linhkien_pc_backend.catalog.service.specification.ProductSpecification;
import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import org.springframework.transaction.annotation.Transactional; 
import java.util.Objects; 

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductSpecification productSpecification;

    /**
     * Chức năng lọc và tìm kiếm sản phẩm nâng cao (cho User và Admin)
     */
    public Page<Product> searchProducts(ProductSearchCriteria criteria, int page, int size) {
        
        // --- SỬA LỖI (Dòng 37): Xử lý null an toàn ---
        String rawSortBy = criteria.getSortBy();
        String rawSortOrder = criteria.getSortOrder();
        
        String sortBy = (rawSortBy != null) ? rawSortBy : "createdAt";
        String sortOrder = (rawSortOrder != null) ? rawSortOrder : "DESC";
        // --- Kết thúc sửa lỗi ---

        Sort sort = Sort.by(Sort.Direction.fromString(sortOrder), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Product> spec = productSpecification.filterByCriteria(criteria);
        return productRepository.findAll(spec, pageable);
    }

    /**
     * Lấy chi tiết sản phẩm bằng Slug (cho User)
     */
    public Product getProductBySlug(String slug) {
        return productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "slug", slug));
    }

    /**
     * Tạo sản phẩm mới (cho Admin)
     */
    @Transactional
    public Product createProduct(ProductCreateRequestDTO createRequest) {
        // (Triển khai logic nghiệp vụ chi tiết ở đây)
        Product newProduct = new Product();
        newProduct.setName(createRequest.getName());
        // ... set các trường khác
        
        return productRepository.save(Objects.requireNonNull(newProduct));
    }

    /**
     * Cập nhật sản phẩm (cho Admin)
     */
    @Transactional
    public Product updateProduct(Long productId, ProductCreateRequestDTO updateRequest) {
        
        // --- SỬA LỖI (Dòng 76): Tạo biến local final ---
        final Long localProductId = productId;
        Product existingProduct = productRepository.findById(localProductId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", localProductId));

        // Cập nhật các trường
        existingProduct.setName(updateRequest.getName());
        // ...
        
        return productRepository.save(existingProduct);
    }

    /**
     * Xóa sản phẩm (cho Admin)
     */
    @Transactional // (Thêm @Transactional cho thao tác xóa)
    public void deleteProduct(Long productId) {
        
        // --- SỬA LỖI (Dòng 95 & 98): Tạo biến local final ---
        final Long localProductId = productId;
        
        if (!productRepository.existsById(localProductId)) {
            throw new ResourceNotFoundException("Product", "id", localProductId);
        }
        productRepository.deleteById(localProductId);
    }
}