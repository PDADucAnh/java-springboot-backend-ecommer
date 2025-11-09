package com.linhkien_pc.linhkien_pc_backend.common.config;

import com.linhkien_pc.linhkien_pc_backend.user.entity.Role;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import com.linhkien_pc.linhkien_pc_backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Lớp này tự động chạy khi khởi động ứng dụng
 * để kiểm tra và tạo tài khoản Admin đầu tiên nếu nó chưa tồn tại.
 */
@Component
@RequiredArgsConstructor
@Slf4j // Logger
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Cấu hình tài khoản Admin mặc định
    private final String ADMIN_EMAIL = "admin@linhkienpc.com";
    private final String ADMIN_PASSWORD = "adminpassword123";

    @Override
    public void run(String... args) throws Exception {
        // Kiểm tra xem admin đã tồn tại chưa
        if (userRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {

            log.info("Không tìm thấy tài khoản Admin. Đang tạo Admin mặc định...");

            User adminUser = User.builder()
                    .email(ADMIN_EMAIL)
                    .password(passwordEncoder.encode(ADMIN_PASSWORD))
                    .fullName("Super Admin")
                    .phoneNumber("0987654321")
                    .roles(Set.of(Role.ROLE_ADMIN, Role.ROLE_USER, Role.ROLE_MANAGER)) // Cấp full quyền
                    .build();

            userRepository.save(adminUser);

            log.info("--- TÀI KHOẢN ADMIN ĐÃ ĐƯỢC TẠO ---");
            log.info("Email: {}", ADMIN_EMAIL);
            log.info("Mật khẩu: {}", ADMIN_PASSWORD);
            log.info("------------------------------------");
        } else {
            log.info("Tài khoản Admin đã tồn tại. Bỏ qua việc tạo mới.");
        }
    }
}