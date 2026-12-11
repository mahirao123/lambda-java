
package com.springboot.scm.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinanceVendor;
import com.springboot.scm.repositories.FinanceVendorRepo;
import com.springboot.scm.services.FinanceVendorService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FinanceVendorServiceImpl
        implements FinanceVendorService {
@Autowired
    private  FinanceVendorRepo repo;

    @Override
    public FinanceVendor save(FinanceVendor vendor) {

        if (vendor.getId() == null) {
            vendor.setVendorCode("VEN-" +
                    UUID.randomUUID().toString()
                            .substring(0, 8).toUpperCase());
        }

        return repo.save(vendor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinanceVendor> findAll() {
        return repo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public FinanceVendor findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Vendor not found: " + id));
    }

    @Override
    public void deleteById(Long id) {
        FinanceVendor vendor = findById(id);
        vendor.setEnabled(false);
        repo.save(vendor);
    }
}
