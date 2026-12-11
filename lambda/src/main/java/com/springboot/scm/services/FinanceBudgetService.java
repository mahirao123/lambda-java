
package com.springboot.scm.services;

import java.util.List;
import com.springboot.scm.entities.FinanceBudget;

public interface FinanceBudgetService {
    FinanceBudget save(FinanceBudget budget);
    List<FinanceBudget> findAll();
    FinanceBudget findById(Long id);
    void deleteById(Long id);
}
