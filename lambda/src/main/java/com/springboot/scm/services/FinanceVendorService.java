
package com.springboot.scm.services;

import java.util.List;
import com.springboot.scm.entities.FinanceVendor;

public interface FinanceVendorService {
    FinanceVendor save(FinanceVendor vendor);
    List<FinanceVendor> findAll();
    FinanceVendor findById(Long id);
    void deleteById(Long id);
}
