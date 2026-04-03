package com.finance.dashboard.repository;

import com.finance.dashboard.model.FinancialRecord;
import com.finance.dashboard.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    Page<FinancialRecord> findByUserIdAndIsDeletedFalse(Long userId, Pageable pageable);

    @Query("SELECT f FROM FinancialRecord f WHERE f.userId = :userId AND f.isDeleted = false " +
            "AND (:type IS NULL OR f.type = :type) " +
            "AND (:category IS NULL OR f.category = :category) " +
            "AND (:startDate IS NULL OR f.date >= :startDate) " +
            "AND (:endDate IS NULL OR f.date <= :endDate)")
    Page<FinancialRecord> findWithFilters(@Param("userId") Long userId,
                                          @Param("type") TransactionType type,
                                          @Param("category") String category,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate,
                                          Pageable pageable);

    @Query("SELECT f FROM FinancialRecord f WHERE f.userId = :userId AND f.isDeleted = false " +
            "AND (LOWER(f.category) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<FinancialRecord> searchByKeyword(@Param("userId") Long userId,
                                          @Param("keyword") String keyword,
                                          Pageable pageable);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FinancialRecord f " +
            "WHERE f.userId = :userId AND f.isDeleted = false AND f.type = :type " +
            "AND (:startDate IS NULL OR f.date >= :startDate) " +
            "AND (:endDate IS NULL OR f.date <= :endDate)")
    BigDecimal sumByTypeAndDateRange(@Param("userId") Long userId,
                                     @Param("type") TransactionType type,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);

    @Query("SELECT f.category, SUM(f.amount) FROM FinancialRecord f " +
            "WHERE f.userId = :userId AND f.isDeleted = false AND f.type = :type " +
            "GROUP BY f.category")
    List<Object[]> getCategoryTotals(@Param("userId") Long userId,
                                     @Param("type") TransactionType type);

    @Query("SELECT YEAR(f.date), MONTH(f.date), " +
            "SUM(CASE WHEN f.type = 'INCOME' THEN f.amount ELSE 0 END), " +
            "SUM(CASE WHEN f.type = 'EXPENSE' THEN f.amount ELSE 0 END) " +
            "FROM FinancialRecord f WHERE f.userId = :userId AND f.isDeleted = false " +
            "GROUP BY YEAR(f.date), MONTH(f.date) " +
            "ORDER BY YEAR(f.date) DESC, MONTH(f.date) DESC")
    List<Object[]> getMonthlyTrends(@Param("userId") Long userId);

    List<FinancialRecord> findTop10ByUserIdAndIsDeletedFalseOrderByDateDesc(Long userId);
}