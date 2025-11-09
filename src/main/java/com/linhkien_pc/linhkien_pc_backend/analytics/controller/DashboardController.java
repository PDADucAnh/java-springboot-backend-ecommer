package com.linhkien_pc.linhkien_pc_backend.analytics.controller;

import com.linhkien_pc.linhkien_pc_backend.analytics.payload.RevenueStatisticDTO;
import com.linhkien_pc.linhkien_pc_backend.analytics.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.util.List;



@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") // Chỉ Admin mới được xem thống kê
public class DashboardController {

    private final AnalyticsService analyticsService;

    /**
     * API cho biểu đồ doanh thu
     * @param period "MONTHLY", "WEEKLY", "YEARLY"
     */
    @GetMapping("/revenue")
    public ResponseEntity<List<RevenueStatisticDTO>> getRevenueStats(
            @RequestParam(defaultValue = "MONTHLY") String period) {
        
        List<RevenueStatisticDTO> stats = analyticsService.getRevenueStatistics(period);
        return ResponseEntity.ok(stats);
    }

    /**
     * API cho Top sản phẩm bán chạy
     * @param period "MONTHLY", "WEEKLY", "YEARLY"
     */
    @GetMapping("/best-sellers")
    public ResponseEntity<List<RevenueStatisticDTO>> getBestSellers(
            @RequestParam(defaultValue = "MONTHLY") String period) {
        
        List<RevenueStatisticDTO> stats = analyticsService.getBestSellingProducts(period);
        return ResponseEntity.ok(stats);
    }
}