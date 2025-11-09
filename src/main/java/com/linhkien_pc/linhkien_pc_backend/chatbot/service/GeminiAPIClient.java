package com.linhkien_pc.linhkien_pc_backend.chatbot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.linhkien_pc.linhkien_pc_backend.chatbot.payload.GeminiRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.chatbot.payload.GeminiResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j // Thêm Logger để debug
public class GeminiAPIClient {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper; // Spring tự động cung cấp Bean này

    /**
     * Gửi request đến Gemini và lấy phản hồi (bao gồm ý định)
     * @param message Tin nhắn của người dùng
     * @return Map chứa "response" (câu trả lời) và "intent" (ý định)
     */
    public Map<String, String> getGeminiResponse(String message) {
        
        // 1. Xây dựng Prompt (System Prompt + User Message)
        // Yêu cầu Gemini trả lời dưới dạng JSON string
        String prompt = "Bạn là trợ lý ảo chuyên về linh kiện PC của cửa hàng 'Linh Kiện PC'. " +
                        "Nhiệm vụ của bạn là trả lời câu hỏi của người dùng một cách thân thiện, chuyên nghiệp. " +
                        "Câu hỏi: '" + message + "'. " +
                        "Đồng thời, phân tích ý định (intent) của người dùng. Các intent hợp lệ là: [CHECK_ORDER, PRODUCT_INQUIRY, ADD_TO_CART, NONE]. " +
                        "Hãy trả về MỘT CHUỖI JSON DUY NHẤT chứa câu trả lời và intent. " +
                        "Ví dụ: {\"response\": \"Chào bạn, tôi có thể giúp gì?\", \"intent\": \"NONE\"}";

        // 2. Tạo Request Body cho Gemini
        GeminiRequestDTO requestBody = GeminiRequestDTO.fromMessage(prompt);

        // 3. Tạo Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // 4. Xây dựng URL (Gemini dùng key làm query param)
        String fullUrl = apiUrl + "?key=" + apiKey;

        // 5. Gói Request
        HttpEntity<GeminiRequestDTO> entity = new HttpEntity<>(requestBody, headers);

        try {
            // 6. GỌI API GEMINI
            ResponseEntity<GeminiResponseDTO> responseEntity = restTemplate.postForEntity(
                fullUrl,
                entity,
                GeminiResponseDTO.class
            );

            // 7. Lấy text trả về (là một JSON string)
            String geminiJsonString = responseEntity.getBody().getFirstCandidateText();

            if (geminiJsonString == null) {
                 log.error("Gemini API trả về cấu trúc không mong đợi.");
                 return Map.of("response", "Lỗi: Không thể phân tích phản hồi từ AI.", "intent", "NONE");
            }
            
            // 8. "Double-Parse": Đọc JSON string bên trong phản hồi của Gemini
            // Bỏ các ký tự ```json và ``` ở đầu/cuối (nếu Gemini trả về)
            geminiJsonString = geminiJsonString.replace("```json", "").replace("```", "").trim();

            Map<String, String> result = objectMapper.readValue(
                geminiJsonString,
                new TypeReference<Map<String, String>>() {}
            );
            
            return result;

        } catch (JsonProcessingException e) {
            log.error("Lỗi parse JSON từ Gemini: {}", e.getMessage());
            return Map.of("response", "Lỗi: AI trả về định dạng không hợp lệ.", "intent", "NONE");
        } catch (Exception e) {
            log.error("Lỗi khi gọi Gemini API: {}", e.getMessage());
            return Map.of("response", "Xin lỗi, tôi đang gặp sự cố kỹ thuật. Vui lòng thử lại sau.", "intent", "NONE");
        }
    }
}