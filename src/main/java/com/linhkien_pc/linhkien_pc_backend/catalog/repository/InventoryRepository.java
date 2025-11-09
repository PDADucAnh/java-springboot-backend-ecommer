package com.linhkien_pc.linhkien_pc_backend.catalog.repository;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Inventory;
import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    // Tìm tồn kho dựa trên đối tượng Product
    Optional<Inventory> findByProduct(Product product);

    // Tìm tồn kho dựa trên Product ID
    Optional<Inventory> findByProductId(Long productId);
}