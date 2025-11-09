package com.linhkien_pc.linhkien_pc_backend.user.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size; // <--- DÒNG SỬA LỖI
import lombok.Data;

@Data
public class PasswordResetDTO {
    @NotBlank
    private String token;
    
    @NotBlank
    @Size(min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự") // <--- Lỗi trước đó ở đây
    private String newPassword;
}