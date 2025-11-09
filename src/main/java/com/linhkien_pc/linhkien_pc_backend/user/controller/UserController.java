package com.linhkien_pc.linhkien_pc_backend.user.controller;

import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import com.linhkien_pc.linhkien_pc_backend.user.service.UserService;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import java.util.List;



@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Lấy hồ sơ cá nhân (User tự lấy)
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<User> getMyProfile(@AuthenticationPrincipal User currentUser) {
        // currentUser được lấy từ JWTFilter/SecurityContext
        return ResponseEntity.ok(currentUser);
    }

    // Lấy hồ sơ người dùng (Admin)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserProfile(id);
        return ResponseEntity.ok(user);
    }

    // Lấy tất cả người dùng (Admin)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}