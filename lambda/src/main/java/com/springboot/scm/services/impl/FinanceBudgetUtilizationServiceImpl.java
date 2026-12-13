package com.springboot.scm.services.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.dto.BudgetUtilizationDTO;
import com.springboot.scm.entities.FinanceBudget;
import com.springboot.scm.enums.TransactionType;
import com.springboot.scm.enums.TransactionStatus;
import com.springboot.scm.repositories.FinanceBudgetRepo;
import com.springboot.scm.repositories.FinanceTransactionRepo;
import com.springboot.scm.services.FinanceBudgetUtilizationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinanceBudgetUtilizationServiceImpl
        implements FinanceBudgetUtilizationService {

	@Autowired
    private  FinanceBudgetRepo financeBudgetRepo;

	@Autowired
    private  FinanceTransactionRepo financeTransactionRepo;

@Override
public List<BudgetUtilizationDTO> getDepartmentWiseBudgetUtilization() {

    List<FinanceBudget> budgets =
            financeBudgetRepo.findByEnabledTrue();

    return budgets.stream()

            .filter(budget ->
                    budget.getCategory() != null
                    && budget.getStartDate() != null
                    && budget.getEndDate() != null
            )

            .map(budget -> {

                BigDecimal allocatedAmount =
                        budget.getAllocatedAmount() != null
                                ? budget.getAllocatedAmount()
                                : BigDecimal.ZERO;

                BigDecimal spentAmount =
                        financeTransactionRepo
                                .calculateCompletedExpenseByCategoryAndDate(
                                        budget.getCategory(),
                                        TransactionType.EXPENSE,
                                        TransactionStatus.COMPLETED,
                                        budget.getStartDate(),
                                        budget.getEndDate()
                                );

                if (spentAmount == null) {
                    spentAmount = BigDecimal.ZERO;
                }

                BigDecimal percentage = BigDecimal.ZERO;

                if (allocatedAmount.compareTo(BigDecimal.ZERO) > 0) {

                    percentage = spentAmount
                            .multiply(BigDecimal.valueOf(100))
                            .divide(allocatedAmount, 2, RoundingMode.HALF_UP);
                }

                BigDecimal progressWidth = percentage
                        .max(BigDecimal.ZERO)
                        .min(BigDecimal.valueOf(100));

                return new BudgetUtilizationDTO(
                        budget.getCategory().getName(),
                        budget.getBudgetName(),
                        spentAmount,
                        allocatedAmount,
                        percentage,
                        progressWidth,
                        budget.getStartDate(),
                        budget.getEndDate()
                );

            })

            .toList();
}

}