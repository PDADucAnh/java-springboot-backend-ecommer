package com.linhkien_pc.linhkien_pc_backend.analytics.repository;

import com.linhkien_pc.linhkien_pc_backend.analytics.payload.RevenueStatisticDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.linhkien_pc.linhkien_pc_backend.order.entity.Order; 

import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface OrderAnalyticsRepository extends JpaRepository<Order, Long> {

    /**
     * SỬA LỖI: Chuyển truy vấn Best Seller sang Native SQL
     * (JPQL 'LIMIT' không được hỗ trợ chuẩn)
     */
    @Query(value = "SELECT oi.product_id AS productId, oi.product_name AS productName, SUM(oi.quantity) AS totalSold " +
                   "FROM order_items oi " +
                   "JOIN orders o ON oi.order_id = o.id " +
                   "WHERE o.order_status = 'DELIVERED' " +
                   "AND o.created_at BETWEEN :startDate AND :endDate " +
                   "GROUP BY oi.product_id, oi.product_name " +
                   "ORDER BY totalSold DESC " +
                   "LIMIT 10",
           nativeQuery = true) // <--- Chuyển sang Native SQL
    List<RevenueStatisticDTO> findBestSellingProducts(
            @Param("startDate") ZonedDateTime startDate,
            @Param("endDate") ZonedDateTime endDate);

    /**
     * SỬA LỖI: Chuyển truy vấn Doanh thu sang Native SQL
     * (Sử dụng hàm DATE() của MySQL thay vì FUNCTION('DATE', ...))
     */
    @Query(value = "SELECT DATE(o.created_at) AS date, SUM(o.total_amount) AS revenue " +
           "FROM orders o " +
           "WHERE o.order_status = 'DELIVERED' " +
           "AND o.created_at BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(o.created_at) " +
           "ORDER BY date ASC",
           nativeQuery = true) // <--- Chuyển sang Native SQL
    List<RevenueStatisticDTO> getRevenueStatisticsByDate(
            @Param("startDate") ZonedDateTime startDate,
            @Param("endDate") ZonedDateTime endDate);
}