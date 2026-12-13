
package com.springboot.scm.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.scm.entities.*;
import com.springboot.scm.enums.*;

@Repository
public interface FinanceTransactionRepo
        extends JpaRepository<FinanceTransaction, Long> {

    Optional<FinanceTransaction> findByTransactionId(String transactionId);

    List<FinanceTransaction> findTop10ByOrderByTransactionDateDesc();

    List<FinanceTransaction> findByTypeAndTransactionDateBetween(
            TransactionType type, LocalDate start, LocalDate end);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM FinanceTransaction t
        WHERE t.type = :type
        AND t.status = :status
        AND t.transactionDate BETWEEN :start AND :end
    """)
    BigDecimal calculateTotal(
            @Param("type") TransactionType type,
            @Param("status") TransactionStatus status,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);
    
    // Keep your existing methods here:
    // findByTransactionId(...)
    // findTop10ByOrderByTransactionDateDesc(...)
    // findByTypeAndTransactionDateBetween(...)
    // calculateTotal(...)

    // ==========================================
    // TOTAL INCOME
    // ==========================================

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM FinanceTransaction t
        WHERE t.type = :type
        AND t.status = :status
        """)
    BigDecimal getTotalByTypeAndStatus(
            @Param("type") TransactionType type,
            @Param("status") TransactionStatus status);


    // ==========================================
    // PENDING TRANSACTION AMOUNT
    // ==========================================

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM FinanceTransaction t
        WHERE t.status = :status
        """)
    BigDecimal getTotalByStatus(
            @Param("status") TransactionStatus status);


    // ==========================================
    // MONTHLY INCOME / EXPENSE
    // ==========================================

    @Query("""
        SELECT
            YEAR(t.transactionDate),
            MONTH(t.transactionDate),
            SUM(t.amount)
        FROM FinanceTransaction t
        WHERE t.type = :type
        AND t.status = :status
        AND t.transactionDate BETWEEN :startDate AND :endDate
        GROUP BY YEAR(t.transactionDate), MONTH(t.transactionDate)
        ORDER BY YEAR(t.transactionDate), MONTH(t.transactionDate)
        """)
    List<Object[]> getMonthlyReport(
            @Param("type") TransactionType type,
            @Param("status") TransactionStatus status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);


    // ==========================================
    // INCOME CATEGORY REPORT
    // ==========================================

    @Query("""
        SELECT
            t.category.name,
            SUM(t.amount)
        FROM FinanceTransaction t
        WHERE t.type = :type
        AND t.status = :status
        GROUP BY t.category.name
        ORDER BY SUM(t.amount) DESC
        """)
    List<Object[]> getIncomeCategoryReport(
            @Param("type") TransactionType type,
            @Param("status") TransactionStatus status);


    // ==========================================
    // calculateCompletedExpenseByCategoryAndDate
    // ==========================================
    
    @Query("""
    	    SELECT COALESCE(SUM(t.amount), 0)
    	    FROM FinanceTransaction t
    	    WHERE t.category = :category
    	      AND t.type = :type
    	      AND t.status = :status
    	      AND t.transactionDate BETWEEN :startDate AND :endDate
    	""")
    	BigDecimal calculateCompletedExpenseByCategoryAndDate(
    	        @Param("category") FinanceCategory category,
    	        @Param("type") TransactionType type,
    	        @Param("status") TransactionStatus status,
    	        @Param("startDate") LocalDate startDate,
    	        @Param("endDate") LocalDate endDate
    	);

    List<FinanceTransaction> findAllByOrderByTransactionDateDesc();
}
