package com.springboot.scm.services;

import java.util.List;

import com.springboot.scm.dto.BudgetUtilizationDTO;

public interface FinanceBudgetUtilizationService {

    List<BudgetUtilizationDTO> getDepartmentWiseBudgetUtilization();

}