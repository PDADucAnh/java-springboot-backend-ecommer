package com.linhkien_pc.linhkien_pc_backend.order.repository;

import com.linhkien_pc.linhkien_pc_backend.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Tìm đơn hàng của User
    List<Order> findByUserId(Long userId);

    // Dùng cho tra cứu đơn hàng của khách
    Optional<Order> findByOrderCodeAndShippingAddressPhoneNumber(String orderCode, String phoneNumber);
}