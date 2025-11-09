package com.linhkien_pc.linhkien_pc_backend.chatbot.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/v1/admin/chatbot")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminChatbotController {

    // (Inject ChatLogRepository, ChatbotConfigRepository...)

    @GetMapping("/logs")
    public ResponseEntity<?> getChatLogs() {
        // TODO: Lấy danh sách logs từ ChatLogRepository (phân trang)
        return ResponseEntity.ok("Đang lấy logs...");
    }

    @PutMapping("/config")
    public ResponseEntity<?> updateConfig() {
        // TODO: Lấy DTO và cập nhật ChatbotConfig
        return ResponseEntity.ok("Cấu hình đã được cập nhật.");
    }
}