package com.linhkien_pc.linhkien_pc_backend.analytics.service.strategy;

import java.time.ZonedDateTime;

public interface TimeAggregationStrategy {
    
    // Trả về tên của chiến lược (VD: "MONTHLY", "WEEKLY")
    String getStrategyName();

    // Tính toán ngày bắt đầu dựa trên ngày hiện tại
    ZonedDateTime getStartDate();

    // Lấy ngày kết thúc (thường là ZonedDateTime.now())
    ZonedDateTime getEndDate();
}