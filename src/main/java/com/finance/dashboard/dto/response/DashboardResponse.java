package com.finance.dashboard.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardResponse {
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private Long totalTransactions;
    private List<RecentTransaction> recentTransactions;
    private Map<String, BigDecimal> categoryTotals;
    private List<MonthlyTrend> monthlyTrends;

    @Data
    @Builder
    public static class RecentTransaction {
        private Long id;
        private BigDecimal amount;
        private String type;
        private String category;
        private LocalDate date;
    }

    @Data
    @Builder
    public static class MonthlyTrend {
        private String month;
        private BigDecimal income;
        private BigDecimal expense;
        private BigDecimal net;
    }
}