package com.linhkien_pc.linhkien_pc_backend.review.service;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import com.linhkien_pc.linhkien_pc_backend.catalog.repository.ProductRepository;
import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import com.linhkien_pc.linhkien_pc_backend.review.entity.Review;
import com.linhkien_pc.linhkien_pc_backend.review.payload.ReviewCreateDTO;
import com.linhkien_pc.linhkien_pc_backend.review.payload.ReviewStatsDTO;
import com.linhkien_pc.linhkien_pc_backend.review.repository.ReviewRepository;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
// import com.linhkien_pc.linhkien_pc_backend.user.service.UserService; // (Cần để lấy User hiện tại)
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    // private final UserService userService; // Sẽ inject khi Module User hoàn thiện

    /**
     * Tạo một đánh giá mới (User)
     */
    @Transactional
    public Review createReview(ReviewCreateDTO reviewDTO, User currentUser) {
        Product product = productRepository.findById(reviewDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", reviewDTO.getProductId()));

        // TODO: Kiểm tra xem User đã mua sản phẩm này chưa (Logic của Module Order)

        Review review = Review.builder()
                .product(product)
                .user(currentUser)
                .rating(reviewDTO.getRating())
                .comment(reviewDTO.getComment())
                .isApproved(false) // Mặc định chờ duyệt
                .build();

        return reviewRepository.save(review);
        // Lưu ý: Chúng ta KHÔNG cập nhật product rating ở đây, chỉ cập nhật khi Admin duyệt
    }

    /**
     * Duyệt một đánh giá (Admin)
     */
    @Transactional
    public void approveReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));

        review.setApproved(true);
        reviewRepository.save(review);

        // Sau khi duyệt, tính toán lại Rating cho sản phẩm
        updateProductRating(review.getProduct().getId());
    }

    /**
     * Tính toán và cập nhật Rating cho Product (Logic quan trọng)
     */
    @Transactional
    public void updateProductRating(Long productId) {
        // Gọi truy vấn tùy chỉnh từ Repository
        ReviewStatsDTO stats = reviewRepository.getReviewStats(productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        product.setAverageRating(stats.getAverageRating() != null ? stats.getAverageRating() : 0.0);
        product.setReviewCount(stats.getReviewCount() != null ? stats.getReviewCount().intValue() : 0);
        
        productRepository.save(product);
    }
}