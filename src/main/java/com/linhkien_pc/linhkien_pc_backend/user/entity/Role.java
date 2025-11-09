package com.linhkien_pc.linhkien_pc_backend.user.entity;

// Chúng ta sẽ dùng Enum cho Role để đơn giản và hiệu quả
public enum Role {
    ROLE_USER,  // Vai trò người dùng (mua hàng)
    ROLE_ADMIN, // Vai trò quản trị viên cao nhất
    ROLE_MANAGER, // Vai trò quản lý (VD: quản lý sản phẩm, đơn hàng)
    ROLE_MODERATOR // Vai trò kiểm duyệt (VD: duyệt reviews, comments)
}