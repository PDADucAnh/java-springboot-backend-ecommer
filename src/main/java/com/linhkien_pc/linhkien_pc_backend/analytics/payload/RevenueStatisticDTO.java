package com.linhkien_pc.linhkien_pc_backend.analytics.payload;

// Import các kiểu dữ liệu chính xác
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * SỬA LỖI: Chuyển DTO thành Interface (Projection)
 * Spring Data JPA sẽ tự động tạo các lớp triển khai cho Interface này
 * khi sử dụng Native Query.
 */
public interface RevenueStatisticDTO {

    // Getter cho truy vấn Doanh thu (getRevenueStatisticsByDate)
    LocalDate getDate();
    BigDecimal getRevenue();

    // Getter cho truy vấn Top Sản phẩm (findBestSellingProducts)
    Long getProductId();
    String getProductName();
    Long getTotalSold();
}