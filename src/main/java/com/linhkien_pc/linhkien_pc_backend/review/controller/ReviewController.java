package com.linhkien_pc.linhkien_pc_backend.review.controller;

import com.linhkien_pc.linhkien_pc_backend.review.entity.Review;
import com.linhkien_pc.linhkien_pc_backend.review.payload.ReviewCreateDTO;
import com.linhkien_pc.linhkien_pc_backend.review.service.ReviewService;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<Review> createReview(
            @Valid @RequestBody ReviewCreateDTO reviewDTO,
            @AuthenticationPrincipal User currentUser) {
        
        // @AuthenticationPrincipal sẽ tự động lấy User từ Spring Security Context
        Review createdReview = reviewService.createReview(reviewDTO, currentUser);
        return ResponseEntity.status(201).body(createdReview);
    }

    // (Có thể thêm API GET review cho 1 sản phẩm ở đây)
}