package com.linhkien_pc.linhkien_pc_backend.chatbot.payload;

import lombok.Data;
import java.util.List;

// Lớp này ánh xạ cấu trúc JSON Request của Gemini
// { "contents": [ { "parts": [ { "text": "..." } ] } ] }
@Data
public class GeminiRequestDTO {
    private List<Content> contents;

    @Data
    public static class Content {
        private List<Part> parts;
    }

    @Data
    public static class Part {
        private String text;
    }
    
    // Hàm hỗ trợ (helper) để tạo request nhanh
    public static GeminiRequestDTO fromMessage(String message) {
        Part part = new Part();
        part.setText(message);
        
        Content content = new Content();
        content.setParts(List.of(part));
        
        GeminiRequestDTO request = new GeminiRequestDTO();
        request.setContents(List.of(content));
        
        return request;
    }
}