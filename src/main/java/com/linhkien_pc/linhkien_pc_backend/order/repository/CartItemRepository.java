package com.linhkien_pc.linhkien_pc_backend.order.repository;

import com.linhkien_pc.linhkien_pc_backend.order.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    // Chúng ta sẽ dùng JpaRepository để lưu và xóa các CartItem
}