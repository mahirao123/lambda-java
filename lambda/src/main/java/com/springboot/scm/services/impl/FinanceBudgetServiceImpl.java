
package com.springboot.scm.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinanceBudget;
import com.springboot.scm.repositories.FinanceBudgetRepo;
import com.springboot.scm.services.FinanceBudgetService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FinanceBudgetServiceImpl
        implements FinanceBudgetService {
@Autowired
    private  FinanceBudgetRepo repo;

    @Override
    public FinanceBudget save(FinanceBudget budget) {

        if (budget.getStartDate() != null
                && budget.getEndDate() != null
                && budget.getEndDate().isBefore(budget.getStartDate())) {
            throw new IllegalArgumentException(
                    "Budget end date cannot be before start date.");
        }

        return repo.save(budget);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinanceBudget> findAll() {
        return repo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public FinanceBudget findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Budget not found: " + id));
    }

    @Override
    public void deleteById(Long id) {
        FinanceBudget budget = findById(id);
        budget.setEnabled(false);
        repo.save(budget);
    }
}
