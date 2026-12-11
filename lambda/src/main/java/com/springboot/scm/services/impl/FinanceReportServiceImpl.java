
package com.springboot.scm.services.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinanceTransaction;
import com.springboot.scm.enums.TransactionStatus;
import com.springboot.scm.enums.TransactionType;
import com.springboot.scm.repositories.FinanceTransactionRepo;
import com.springboot.scm.services.FinanceReportService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinanceReportServiceImpl implements FinanceReportService {

	@Autowired
    private  FinanceTransactionRepo financeTransactionRepo;

    private static final DateTimeFormatter MONTH_FORMATTER =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);


    // ==========================================
    // COMPLETE FINANCE REPORT
    // ==========================================

    @Override
    public Map<String, Object> getFinanceReport() {

        Map<String, Object> report = new LinkedHashMap<>();

        // --------------------------------------
        // TOTAL INCOME
        // --------------------------------------

        BigDecimal totalRevenue =
                getSafeAmount(
                        financeTransactionRepo.getTotalByTypeAndStatus(
                                TransactionType.INCOME,
                                TransactionStatus.COMPLETED
                        )
                );


        // --------------------------------------
        // TOTAL EXPENSES
        // --------------------------------------

        BigDecimal totalExpenses =
                getSafeAmount(
                        financeTransactionRepo.getTotalByTypeAndStatus(
                                TransactionType.EXPENSE,
                                TransactionStatus.COMPLETED
                        )
                );


        // --------------------------------------
        // NET PROFIT
        // --------------------------------------

        BigDecimal netProfit = totalRevenue.subtract(totalExpenses);


        // --------------------------------------
        // PENDING AMOUNT
        // --------------------------------------

        BigDecimal pendingPayments =
                getSafeAmount(
                        financeTransactionRepo.getTotalByStatus(
                                TransactionStatus.PENDING
                        )
                );


        // --------------------------------------
        // LAST SIX MONTHS
        // --------------------------------------

        LocalDate today = LocalDate.now();

        LocalDate startDate = today
                .withDayOfMonth(1)
                .minusMonths(5);

        LocalDate endDate = today;


        Map<String, BigDecimal> monthlyIncome =
                getMonthlyTotals(
                        TransactionType.INCOME,
                        startDate,
                        endDate
                );


        Map<String, BigDecimal> monthlyExpenses =
                getMonthlyTotals(
                        TransactionType.EXPENSE,
                        startDate,
                        endDate
                );


        // --------------------------------------
        // INCOME BY CATEGORY
        // --------------------------------------

        Map<String, BigDecimal> incomeSources =
                getIncomeSources();


        // --------------------------------------
        // ADD REPORT DATA
        // --------------------------------------

        report.put("totalRevenue", totalRevenue);

        report.put("totalExpenses", totalExpenses);

        report.put("netProfit", netProfit);

        report.put("pendingPayments", pendingPayments);

        report.put("monthlyIncome", monthlyIncome);

        report.put("monthlyExpenses", monthlyExpenses);

        report.put("incomeSources", incomeSources);

        return report;
    }


    // ==========================================
    // MONTHLY TOTALS
    // ==========================================

    private Map<String, BigDecimal> getMonthlyTotals(
            TransactionType type,
            LocalDate startDate,
            LocalDate endDate) {

        Map<String, BigDecimal> monthlyTotals =
                new LinkedHashMap<>();

        List<Object[]> results =
                financeTransactionRepo.getMonthlyReport(
                        type,
                        TransactionStatus.COMPLETED,
                        startDate,
                        endDate
                );


        // Initialize all six months with zero.
        // This keeps the chart consistent when a month has no data.

        LocalDate month = startDate.withDayOfMonth(1);

        while (!month.isAfter(endDate)) {

            String monthLabel = month.format(MONTH_FORMATTER);

            monthlyTotals.put(monthLabel, BigDecimal.ZERO);

            month = month.plusMonths(1);
        }


        // Fill actual database values.

        for (Object[] row : results) {

            Number yearValue = (Number) row[0];

            Number monthValue = (Number) row[1];

            BigDecimal amount = getSafeAmount(
                    (BigDecimal) row[2]
            );

            int year = yearValue.intValue();

            int monthNumber = monthValue.intValue();

            LocalDate resultDate =
                    LocalDate.of(year, monthNumber, 1);

            String monthLabel =
                    resultDate.format(MONTH_FORMATTER);

            monthlyTotals.put(monthLabel, amount);
        }

        return monthlyTotals;
    }


    // ==========================================
    // INCOME SOURCES
    // ==========================================

    private Map<String, BigDecimal> getIncomeSources() {

        Map<String, BigDecimal> incomeSources =
                new LinkedHashMap<>();

        List<Object[]> results =
                financeTransactionRepo.getIncomeCategoryReport(
                        TransactionType.INCOME,
                        TransactionStatus.COMPLETED
                );


        for (Object[] row : results) {

            String categoryName =
                    row[0] != null
                            ? row[0].toString()
                            : "Uncategorized";

            BigDecimal amount =
                    getSafeAmount((BigDecimal) row[1]);

            incomeSources.put(categoryName, amount);
        }

        return incomeSources;
    }


    // ==========================================
    // ALL TRANSACTIONS
    // ==========================================

    @Override
    public List<FinanceTransaction> getAllReportTransactions() {

        return financeTransactionRepo
                .findAllByOrderByTransactionDateDesc();
    }


    // ==========================================
    // NULL SAFE BIG DECIMAL
    // ==========================================

    private BigDecimal getSafeAmount(BigDecimal amount) {

        return amount != null
                ? amount
                : BigDecimal.ZERO;
    }

}
