package com.linhkien_pc.linhkien_pc_backend.user.payload;

import lombok.Data;
import java.util.Set;

// DTO trả về thông tin người dùng (Không bao gồm mật khẩu)
@Data
public class UserResponseDTO {
    private Long id;
    private String email;
    private String fullName;
    private String phoneNumber;
    private Set<String> roles;
    private String jwtToken; // Thường trả về token ở đây khi đăng nhập/đăng ký
}