package com.linhkien_pc.linhkien_pc_backend.review.repository;

import com.linhkien_pc.linhkien_pc_backend.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.linhkien_pc.linhkien_pc_backend.review.payload.ReviewStatsDTO; // <--- THÊM DÒNG NÀY

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Tìm các review đã được duyệt của một sản phẩm (phân trang)
    Page<Review> findByProductIdAndIsApprovedTrue(Long productId, Pageable pageable);

    // Tính toán điểm trung bình và tổng số review của một sản phẩm
    // Chúng ta sẽ dùng một DTO để nhận kết quả này
    @Query("SELECT new com.linhkien_pc.linhkien_pc_backend.review.payload.ReviewStatsDTO(AVG(r.rating), COUNT(r)) " +
           "FROM Review r WHERE r.product.id = :productId AND r.isApproved = true")
    ReviewStatsDTO getReviewStats(Long productId);
}