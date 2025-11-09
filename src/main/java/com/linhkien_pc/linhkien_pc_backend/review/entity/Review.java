package com.linhkien_pc.linhkien_pc_backend.review.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int rating; // Điểm đánh giá (từ 1 đến 5)

    @Lob
    @Column(columnDefinition = "TEXT")
    private String comment; // Nội dung bình luận

    @Builder.Default
    private boolean isApproved = false; // Mặc định là chưa duyệt

    // --- Mối quan hệ (Relationships) ---

    // Liên kết với User (Nhiều Review cho 1 User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private User user;

    // Liên kết với Product (Nhiều Review cho 1 Product)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonBackReference
    private Product product;

    // --- Metadata ---
    private ZonedDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = ZonedDateTime.now();
    }
}