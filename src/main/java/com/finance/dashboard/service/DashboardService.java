package com.finance.dashboard.service;

import com.finance.dashboard.dto.response.DashboardResponse;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public DashboardResponse getDashboardSummary(Long userId, LocalDate startDate, LocalDate endDate) {
        BigDecimal totalIncome = recordRepository.sumByTypeAndDateRange(userId, TransactionType.INCOME, startDate, endDate);
        BigDecimal totalExpenses = recordRepository.sumByTypeAndDateRange(userId, TransactionType.EXPENSE, startDate, endDate);

        List<Object[]> categoryIncome = recordRepository.getCategoryTotals(userId, TransactionType.INCOME);
        List<Object[]> categoryExpense = recordRepository.getCategoryTotals(userId, TransactionType.EXPENSE);

        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        categoryIncome.forEach(cat -> categoryTotals.put((String) cat[0], (BigDecimal) cat[1]));
        categoryExpense.forEach(cat -> categoryTotals.merge((String) cat[0], ((BigDecimal) cat[1]).negate(), BigDecimal::add));

        List<DashboardResponse.RecentTransaction> recent = recordRepository
                .findTop10ByUserIdAndIsDeletedFalseOrderByDateDesc(userId)
                .stream()
                .map(record -> DashboardResponse.RecentTransaction.builder()
                        .id(record.getId())
                        .amount(record.getAmount())
                        .type(record.getType().name())
                        .category(record.getCategory())
                        .date(record.getDate())
                        .build())
                .collect(Collectors.toList());

        List<DashboardResponse.MonthlyTrend> trends = new ArrayList<>();
        List<Object[]> monthlyData = recordRepository.getMonthlyTrends(userId);
        for (Object[] data : monthlyData) {
            trends.add(DashboardResponse.MonthlyTrend.builder()
                    .month(data[0] + "-" + String.format("%02d", data[1]))
                    .income((BigDecimal) data[2])
                    .expense((BigDecimal) data[3])
                    .net(((BigDecimal) data[2]).subtract((BigDecimal) data[3]))
                    .build());
        }

        return DashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(totalIncome.subtract(totalExpenses))
                .totalTransactions((long) recent.size())
                .recentTransactions(recent)
                .categoryTotals(categoryTotals)
                .monthlyTrends(trends)
                .build();
    }
}