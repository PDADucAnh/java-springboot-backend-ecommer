package com.linhkien_pc.linhkien_pc_backend.user.repository;

import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Tìm người dùng bằng email (dùng cho đăng nhập và kiểm tra)
    Optional<User> findByEmail(String email);
    
    // Tìm người dùng bằng token reset mật khẩu
    Optional<User> findByResetPasswordToken(String token);
}