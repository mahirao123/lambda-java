
package com.springboot.scm.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinanceCategory;
import com.springboot.scm.repositories.FinanceCategoryRepo;
import com.springboot.scm.services.FinanceCategoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FinanceCategoryServiceImpl
        implements FinanceCategoryService {
   @Autowired
    private  FinanceCategoryRepo repo;

    @Override
    public FinanceCategory save(FinanceCategory category) {
        return repo.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinanceCategory> findAll() {
        return repo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public FinanceCategory findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Category not found: " + id));
    }

    @Override
    public void deleteById(Long id) {
        // Prefer deactivation so historical transactions remain valid.
        FinanceCategory category = findById(id);
        category.setEnabled(false);
        repo.save(category);
    }
}
