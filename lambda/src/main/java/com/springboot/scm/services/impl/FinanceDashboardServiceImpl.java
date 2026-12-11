
package com.springboot.scm.services.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinanceTransaction;
import com.springboot.scm.enums.TransactionStatus;
import com.springboot.scm.enums.TransactionType;
import com.springboot.scm.repositories.FinanceTransactionRepo;
import com.springboot.scm.services.FinanceDashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinanceDashboardServiceImpl
        implements FinanceDashboardService {
@Autowired
    private  FinanceTransactionRepo repo;

    @Override
    public BigDecimal getRevenue(LocalDate start, LocalDate end) {
        return total(TransactionType.INCOME, start, end);
    }

    @Override
    public BigDecimal getExpenses(LocalDate start, LocalDate end) {
        return total(TransactionType.EXPENSE, start, end);
    }

    @Override
    public BigDecimal getPendingPayments(LocalDate start, LocalDate end) {
        // Pending income represents outstanding receivables
        return repo.calculateTotal(
                TransactionType.INCOME,
                TransactionStatus.PENDING, start, end);
    }

    private BigDecimal total(
            TransactionType type,
            LocalDate start,
            LocalDate end) {

        BigDecimal value = repo.calculateTotal(
                type, TransactionStatus.COMPLETED, start, end);

        return value == null ? BigDecimal.ZERO : value;
    }

    @Override
    public List<FinanceTransaction> getRecentTransactions() {
        return repo.findTop10ByOrderByTransactionDateDesc();
    }

    @Override
    public Map<String, BigDecimal> getMonthlyIncome() {
        return monthly(TransactionType.INCOME);
    }

    @Override
    public Map<String, BigDecimal> getMonthlyExpenses() {
        return monthly(TransactionType.EXPENSE);
    }

    private Map<String, BigDecimal> monthly(TransactionType type) {

        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1).minusMonths(5);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());

        Map<String, BigDecimal> result = new LinkedHashMap<>();

        for (int i = 0; i < 6; i++) {
            LocalDate month = start.plusMonths(i);
            result.put(
                    month.getMonth().toString().substring(0, 3),
                    BigDecimal.ZERO);
        }

        repo.findByTypeAndTransactionDateBetween(type, start, end)
                .stream()
                .filter(t -> t.getStatus() ==
                        TransactionStatus.COMPLETED)
                .forEach(t -> {
                    String month = t.getTransactionDate()
                            .getMonth().toString().substring(0, 3);

                    result.merge(month, t.getAmount(), BigDecimal::add);
                });

        return result;
    }
}
