package com.expensetracker.analyticsservice.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardResponse {
    private BigDecimal thisMonthTotal;
    private BigDecimal lastMonthTotal;
    private BigDecimal changePercent;
    private Map<String, BigDecimal> byCategory;
    private List<TrendPoint> monthlyTrend;
    private List<RecentExpense> recent;

    @Data
    @Builder
    public static class TrendPoint {
        private String label;
        private int year;
        private int month;
        private BigDecimal total;
    }

    @Data
    @Builder
    public static class RecentExpense {
        private String description;
        private String category;
        private BigDecimal amount;
        private String date;
    }
}
