package com.linhkien_pc.linhkien_pc_backend.payment.controller;

import com.linhkien_pc.linhkien_pc_backend.payment.service.PaymentService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/v1/payments/callback")
@RequiredArgsConstructor
public class PaymentCallbackController {

    private final PaymentService paymentService;

    // VNPAY thường gọi lại bằng GET request
    @GetMapping("/vnpay")
    public ResponseEntity<String> handleVnPayCallback(HttpServletRequest request) {
        try {
            paymentService.handlePaymentCallback("VNPAY", request);
            // Sau khi xử lý, redirect người dùng về trang thành công của Frontend
            // String frontendSuccessUrl = "http://your-frontend.com/payment-success";
            // return ResponseEntity.status(302).location(new URI(frontendSuccessUrl)).build();
            return ResponseEntity.ok("VNPAY Callback Handled Successfully");

        } catch (Exception e) {
            // Redirect về trang lỗi của Frontend
            // String frontendFailUrl = "http://your-frontend.com/payment-fail";
            // return ResponseEntity.status(302).location(new URI(frontendFailUrl)).build();
            return ResponseEntity.status(400).body("VNPAY Callback Failed: " + e.getMessage());
        }
    }
    
    // (Thêm @PostMapping("/momo") nếu dùng Momo...)
}