package com.linhkien_pc.linhkien_pc_backend.order.repository;

import com.linhkien_pc.linhkien_pc_backend.order.entity.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<ShoppingCart, Long> {
    
    Optional<ShoppingCart> findByUserId(Long userId);
}