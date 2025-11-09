package com.linhkien_pc.linhkien_pc_backend.analytics.service;

import com.linhkien_pc.linhkien_pc_backend.analytics.payload.RevenueStatisticDTO;
import com.linhkien_pc.linhkien_pc_backend.analytics.repository.OrderAnalyticsRepository;
import com.linhkien_pc.linhkien_pc_backend.analytics.service.strategy.TimeAggregationStrategy;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final OrderAnalyticsRepository analyticsRepository;
    // Map để lưu trữ tất cả các Strategy (Spring tự động inject)
    private final Map<String, TimeAggregationStrategy> timeStrategies;

    public AnalyticsService(OrderAnalyticsRepository analyticsRepository, List<TimeAggregationStrategy> strategies) {
        this.analyticsRepository = analyticsRepository;
        // Chuyển List thành Map để dễ dàng truy cập bằng tên (VD: "MONTHLY")
        this.timeStrategies = strategies.stream()
                .collect(Collectors.toMap(TimeAggregationStrategy::getStrategyName, Function.identity()));
    }

    // 1. Lấy Strategy
    private TimeAggregationStrategy getStrategy(String period) {
        TimeAggregationStrategy strategy = timeStrategies.get(period.toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Khoảng thời gian không hợp lệ: " + period);
        }
        return strategy;
    }

    // 2. Lấy thống kê Doanh thu
    public List<RevenueStatisticDTO> getRevenueStatistics(String period) {
        TimeAggregationStrategy strategy = getStrategy(period);
        ZonedDateTime startDate = strategy.getStartDate();
        ZonedDateTime endDate = strategy.getEndDate();

        return analyticsRepository.getRevenueStatisticsByDate(startDate, endDate);
    }

    // 3. Lấy Top Sản phẩm bán chạy
    public List<RevenueStatisticDTO> getBestSellingProducts(String period) {
        TimeAggregationStrategy strategy = getStrategy(period);
        ZonedDateTime startDate = strategy.getStartDate();
        ZonedDateTime endDate = strategy.getEndDate();

        return analyticsRepository.findBestSellingProducts(startDate, endDate);
    }
}