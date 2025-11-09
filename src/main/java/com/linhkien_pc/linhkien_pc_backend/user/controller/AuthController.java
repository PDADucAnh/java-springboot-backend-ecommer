package com.linhkien_pc.linhkien_pc_backend.user.controller;

import com.linhkien_pc.linhkien_pc_backend.user.payload.LoginRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.user.payload.PasswordResetDTO;
import com.linhkien_pc.linhkien_pc_backend.user.payload.RegisterRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.user.payload.UserResponseDTO; // Cần tạo DTO này
import com.linhkien_pc.linhkien_pc_backend.user.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;



@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    // (Inject ModelMapperUtil để chuyển đổi User -> UserResponseDTO)

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequestDTO registerDTO) {
        authService.registerUser(registerDTO);
        return ResponseEntity.status(201).body("Đăng ký thành công.");
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginDTO) {
        String token = authService.loginUser(loginDTO);
        
        UserResponseDTO response = new UserResponseDTO();
        response.setJwtToken(token);
        // (Sử dụng ModelMapper để gán các trường User khác nếu cần)
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String response = authService.forgotPassword(email);
        return ResponseEntity.ok(Map.of("message", response));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody PasswordResetDTO resetDTO) {
        String response = authService.resetPassword(resetDTO);
        return ResponseEntity.ok(Map.of("message", response));
    }
}