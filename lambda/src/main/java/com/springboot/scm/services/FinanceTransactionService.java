
package com.springboot.scm.services;

import java.util.List;
import java.util.Optional;
import com.springboot.scm.entities.FinanceTransaction;

public interface FinanceTransactionService {
    FinanceTransaction save(FinanceTransaction transaction);
    Optional<FinanceTransaction> findById(Long id);
    List<FinanceTransaction> findAll();
    void deleteById(Long id);
}
