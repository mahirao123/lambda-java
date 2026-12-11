
package com.springboot.scm.services;

import java.util.List;
import com.springboot.scm.entities.FinanceCategory;

public interface FinanceCategoryService {
    FinanceCategory save(FinanceCategory category);
    List<FinanceCategory> findAll();
    FinanceCategory findById(Long id);
    void deleteById(Long id);
}
