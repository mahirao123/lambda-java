
package com.springboot.scm.services;

import java.util.List;
import com.springboot.scm.entities.FinancePayment;

public interface FinancePaymentService {
    FinancePayment save(FinancePayment payment);
    List<FinancePayment> findAll();
    FinancePayment findById(Long id);
    void deleteById(Long id);
}
