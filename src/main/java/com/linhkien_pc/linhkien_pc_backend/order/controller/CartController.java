package com.linhkien_pc.linhkien_pc_backend.order.controller;

import com.linhkien_pc.linhkien_pc_backend.order.entity.ShoppingCart;
import com.linhkien_pc.linhkien_pc_backend.order.service.CartService;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;


import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

// Import file DTO vừa tạo
import com.linhkien_pc.linhkien_pc_backend.order.payload.CartAddItemDTO; 



@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // Lấy giỏ hàng
    @GetMapping
    public ResponseEntity<ShoppingCart> getCart(@AuthenticationPrincipal User user) {
        ShoppingCart cart = cartService.getOrCreateCart(user);
        return ResponseEntity.ok(cart);
    }

    // Thêm vào giỏ hàng (Ví dụ: Gửi { "productId": 1, "quantity": 2 })
    @PostMapping("/items")
    public ResponseEntity<ShoppingCart> addToCart(
            @AuthenticationPrincipal User user, 
            @RequestBody CartAddItemDTO dto) { // <--- Lỗi trước đó ở đây
        
        ShoppingCart cart = cartService.addToCart(user, dto.getProductId(), dto.getQuantity());
        return ResponseEntity.ok(cart);
    }
    
    // (Triển khai thêm API cho PUT /items/{id} và DELETE /items/{id})
}

// (Chúng ta đã tạo file CartAddItemDTO.java riêng nên không cần khai báo ở đây nữa)