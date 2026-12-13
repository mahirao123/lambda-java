package com.springboot.scm.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetUtilizationDTO(

        String departmentName,

        String budgetName,

        BigDecimal spentAmount,

        BigDecimal allocatedAmount,

        BigDecimal utilizationPercentage,

        BigDecimal progressWidth,

        LocalDate startDate,

        LocalDate endDate

) {
}