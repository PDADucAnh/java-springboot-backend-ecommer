package com.linhkien_pc.linhkien_pc_backend.user.service;

import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import com.linhkien_pc.linhkien_pc_backend.user.entity.Role;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import com.linhkien_pc.linhkien_pc_backend.user.payload.LoginRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.user.payload.PasswordResetDTO;
import com.linhkien_pc.linhkien_pc_backend.user.payload.RegisterRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.user.repository.UserRepository;
import com.linhkien_pc.linhkien_pc_backend.user.service.security.JWTUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    // (Inject thêm EmailService nếu có)

    @Transactional
    public User registerUser(RegisterRequestDTO registerDTO) {
        if (userRepository.findByEmail(registerDTO.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email đã tồn tại");
        }

        User user = User.builder()
                .email(registerDTO.getEmail())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .fullName(registerDTO.getFullName())
                .phoneNumber(registerDTO.getPhoneNumber())
                .roles(Set.of(Role.ROLE_USER)) // Mặc định là USER
                .build();

        return userRepository.save(user);
    }

    public String loginUser(LoginRequestDTO loginDTO) {
        // Xác thực bằng Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getPassword())
        );

        // --- SỬA LỖI (Dòng 47): Thêm kiểm tra 'instanceof' ---
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User)) {
            // Lỗi này không bao giờ nên xảy ra nếu SecurityConfig đúng
            throw new IllegalStateException("Đối tượng xác thực không phải là User instance!");
        }
        User user = (User) principal;
        // --- Kết thúc sửa lỗi ---

        // Tạo và trả về JWT
        return jwtUtil.generateToken(user);
    }

    @Transactional
    public String forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        String token = UUID.randomUUID().toString();
        user.setResetPasswordToken(token);
        user.setTokenExpiryDate(ZonedDateTime.now().plusMinutes(15)); // Hết hạn sau 15 phút
        userRepository.save(user);
        
        // (TODO: Dòng 78 - Ghi chú này là bình thường)
        // emailService.sendPasswordResetEmail(email, token);

        return "Link reset mật khẩu đã được gửi (Giả lập: token=" + token + ")";
    }

    @Transactional
    public String resetPassword(PasswordResetDTO resetDTO) {
        User user = userRepository.findByResetPasswordToken(resetDTO.getToken())
                 // (Đã sửa lỗi này ở bước trước)
                .orElseThrow(() -> new ResourceNotFoundException("User", "resetPasswordToken", resetDTO.getToken()));

        // Kiểm tra token hết hạn
        if (user.getTokenExpiryDate().isBefore(ZonedDateTime.now())) {
            throw new IllegalArgumentException("Token đã hết hạn");
        }

        user.setPassword(passwordEncoder.encode(resetDTO.getNewPassword()));
        user.setResetPasswordToken(null); // Xóa token sau khi dùng
        user.setTokenExpiryDate(null);
        
        userRepository.save(user);
        
        return "Mật khẩu đã được thay đổi thành công.";
    }
}