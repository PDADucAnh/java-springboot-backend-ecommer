package com.linhkien_pc.linhkien_pc_backend.catalog.repository;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // <--- Import quan trọng
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    // Spring Data JPA sẽ tự động tạo truy vấn tìm theo slug
    Optional<Product> findBySlug(String slug);
    
    // JpaSpecificationExecutor sẽ cung cấp các phương thức như:
    // findAll(Specification<T> spec, Pageable pageable)
    // ... mà chúng ta sẽ dùng trong ProductService để lọc.
}