
package com.springboot.scm.services;

import java.util.List;
import com.springboot.scm.entities.FinanceInvoice;

public interface FinanceInvoiceService {
    FinanceInvoice save(FinanceInvoice invoice);
    FinanceInvoice findById(Long id);
    List<FinanceInvoice> findAll();
    void deleteById(Long id);
}
