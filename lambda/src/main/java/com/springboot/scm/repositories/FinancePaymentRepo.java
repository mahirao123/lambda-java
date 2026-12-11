
package com.springboot.scm.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.springboot.scm.entities.FinancePayment;

@Repository
public interface FinancePaymentRepo
        extends JpaRepository<FinancePayment, Long> {

    List<FinancePayment> findByInvoiceId(Long invoiceId);

    List<FinancePayment> findByVendorId(Long vendorId);

    List<FinancePayment> findTop10ByOrderByPaymentDateDesc();
}
