
package com.springboot.scm.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.springboot.scm.entities.FinanceTransaction;

public interface FinanceDashboardService {

    BigDecimal getRevenue(LocalDate start, LocalDate end);

    BigDecimal getExpenses(LocalDate start, LocalDate end);

    BigDecimal getPendingPayments(LocalDate start, LocalDate end);

    List<FinanceTransaction> getRecentTransactions();

    Map<String, BigDecimal> getMonthlyIncome();

    Map<String, BigDecimal> getMonthlyExpenses();
}
