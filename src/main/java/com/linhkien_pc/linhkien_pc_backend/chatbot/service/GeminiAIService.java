package com.linhkien_pc.linhkien_pc_backend.chatbot.service;

import com.linhkien_pc.linhkien_pc_backend.chatbot.entity.ChatLog;
import com.linhkien_pc.linhkien_pc_backend.chatbot.repository.ChatLogRepository;
import com.linhkien_pc.linhkien_pc_backend.chatbot.service.intent.IntentProcessor;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.Objects; // <--- THÊM IMPORT NÀY

@Service
@RequiredArgsConstructor
public class GeminiAIService {

    private final GeminiAPIClient geminiAPIClient;
    private final SpamClassifierService spamClassifierService;
    private final IntentProcessor intentProcessor;
    private final ChatLogRepository chatLogRepository;

    @Transactional
    public String handleUserMessage(User user, String message) {
        boolean isSpam = spamClassifierService.isSpam(user, message);

        String botResponse;
        String intent = "NONE";

        if (isSpam) {
            botResponse = "Yêu cầu của bạn đang được xử lý. Vui lòng thử lại sau giây lát.";
        } else {
            // 1. Gọi Gemini API
            Map<String, String> geminiResult = geminiAPIClient.getGeminiResponse(message);
            botResponse = geminiResult.get("response");
            intent = geminiResult.get("intent");

            // 2. Xử lý nghiệp vụ (nếu có)
            // (TODO: Dòng 39 - Cần trích xuất parameters từ Gemini)
            String businessResponse = intentProcessor.processIntent(user, intent, Map.of()); 
            if (businessResponse != null) {
                botResponse = businessResponse; // Ưu tiên phản hồi nghiệp vụ
            }
        }

        // 3. Ghi Log
        ChatLog log = ChatLog.builder()
                .user(user)
                .userMessage(message)
                .botResponse(botResponse)
                .intentDetected(intent)
                .wasFlaggedAsSpam(isSpam)
                .build();
        
        // --- SỬA LỖI (Dòng 53): Thêm Objects.requireNonNull ---
        chatLogRepository.save(Objects.requireNonNull(log));

        return botResponse;
    }
}