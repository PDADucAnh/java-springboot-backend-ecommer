package com.linhkien_pc.linhkien_pc_backend.review.controller;

import com.linhkien_pc.linhkien_pc_backend.review.service.ReviewService;

import io.swagger.v3.oas.annotations.Hidden;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/v1/admin/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')") // Chỉ Admin hoặc Moderator mới được truy cập
public class AdminReviewController {

    private final ReviewService reviewService;

    // API để duyệt review
    @PutMapping("/{id}/approve")
    public ResponseEntity<Void> approveReview(@PathVariable Long id) {
        reviewService.approveReview(id);
        return ResponseEntity.ok().build();
    }
    
    // (Có thể thêm API GET danh sách review chờ duyệt, hoặc XÓA review ở đây)
}