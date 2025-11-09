package com.linhkien_pc.linhkien_pc_backend.chatbot.controller;

import com.linhkien_pc.linhkien_pc_backend.chatbot.payload.ChatRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.chatbot.payload.ChatResponseDTO;
import com.linhkien_pc.linhkien_pc_backend.chatbot.service.GeminiAIService;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;


import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final GeminiAIService geminiAIService;

    @PostMapping
    public ResponseEntity<ChatResponseDTO> handleChat(
            @AuthenticationPrincipal User user, // Lấy User đã đăng nhập
            @RequestBody ChatRequestDTO request) {
        
        // (user) có thể null nếu cho phép khách chat
        
        String responseMessage = geminiAIService.handleUserMessage(user, request.getMessage());
        
        ChatResponseDTO response = new ChatResponseDTO();
        response.setResponse(responseMessage);
        
        return ResponseEntity.ok(response);
    }
}