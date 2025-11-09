package com.linhkien_pc.linhkien_pc_backend.chatbot.payload;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

// Lớp này ánh xạ cấu trúc JSON Response của Gemini
// { "candidates": [ { "content": { "parts": [ { "text": "..." } ] } } ] }
@Data
@JsonIgnoreProperties(ignoreUnknown = true) // Bỏ qua các trường JSON không cần thiết
public class GeminiResponseDTO {
    private List<Candidate> candidates;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Candidate {
        private Content content;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Content {
        private List<Part> parts;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Part {
        private String text;
    }

    // Hàm hỗ trợ (helper) để lấy text an toàn
    public String getFirstCandidateText() {
        try {
            return this.candidates.get(0).getContent().getParts().get(0).getText();
        } catch (Exception e) {
            // Trả về null nếu cấu trúc không như mong đợi
            return null;
        }
    }
}