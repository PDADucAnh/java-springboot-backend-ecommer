package com.linhkien_pc.linhkien_pc_backend.analytics.service.strategy;

import org.springframework.stereotype.Component;
import java.time.ZonedDateTime;

@Component // Đánh dấu là 1 Bean để Spring inject
public class MonthlyStrategy implements TimeAggregationStrategy {

    @Override
    public String getStrategyName() {
        return "MONTHLY";
    }

    @Override
    public ZonedDateTime getStartDate() {
        // Lấy dữ liệu 30 ngày qua
        return ZonedDateTime.now().minusDays(30).withHour(0).withMinute(0).withSecond(0);
    }

    @Override
    public ZonedDateTime getEndDate() {
        return ZonedDateTime.now();
    }
    
    // (Bạn có thể tạo thêm WeeklyStrategy.java, YearlyStrategy.java)
}