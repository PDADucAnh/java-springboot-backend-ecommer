package com.linhkien_pc.linhkien_pc_backend.user.service;

import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import com.linhkien_pc.linhkien_pc_backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    // Lấy hồ sơ người dùng theo ID
    public User getUserProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    // Lấy tất cả người dùng (Admin)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    // (Thêm logic Admin cập nhật Role, Xóa User...)

    // --- Triển khai UserDetailsService ---
    // (Đây là cách chuẩn để Spring Security tải User khi xác thực)
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng với email: " + email));
    }
}