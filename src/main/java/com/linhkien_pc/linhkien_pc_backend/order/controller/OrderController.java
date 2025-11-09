package com.linhkien_pc.linhkien_pc_backend.order.controller;

import com.linhkien_pc.linhkien_pc_backend.order.entity.Order;
import com.linhkien_pc.linhkien_pc_backend.order.payload.CheckoutRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.order.service.OrderService;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import java.util.List;



@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // API Đặt hàng
    @PostMapping("/checkout")
    @PreAuthorize("hasRole('USER')") // Chỉ User mới được đặt hàng
    public ResponseEntity<Order> placeOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CheckoutRequestDTO checkoutDTO) {
        
        Order order = orderService.placeOrder(user, checkoutDTO);
        return ResponseEntity.status(201).body(order);
    }

    // API Lấy lịch sử đơn hàng
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Order>> getOrderHistory(@AuthenticationPrincipal User user) {
        List<Order> history = orderService.getOrderHistory(user);
        return ResponseEntity.ok(history);
    }

    // API Tra cứu công khai (cho khách vãng lai)
    @GetMapping("/lookup")
    public ResponseEntity<Order> lookupOrder(
            @RequestParam String orderCode,
            @RequestParam String phone) {
        
        Order order = orderService.lookupOrder(orderCode, phone);
        return ResponseEntity.ok(order);
    }
    
    // (Thêm API Admin để cập nhật trạng thái đơn hàng tại đây)
}