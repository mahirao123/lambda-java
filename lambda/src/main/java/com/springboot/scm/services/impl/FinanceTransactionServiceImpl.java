
package com.springboot.scm.services.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinanceTransaction;
import com.springboot.scm.repositories.FinanceTransactionRepo;
import com.springboot.scm.services.FinanceTransactionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FinanceTransactionServiceImpl
        implements FinanceTransactionService {

	@Autowired
    private  FinanceTransactionRepo repo;

    @Override
    public FinanceTransaction save(FinanceTransaction transaction) {

        if (transaction.getId() == null) {
            transaction.setTransactionId(
                    "TXN-" + UUID.randomUUID()
                            .toString().substring(0, 8).toUpperCase());
            transaction.setCreatedAt(LocalDate.now());
        } else {
            transaction.setUpdatedAt(LocalDate.now());
        }

        return repo.save(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FinanceTransaction> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinanceTransaction> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
