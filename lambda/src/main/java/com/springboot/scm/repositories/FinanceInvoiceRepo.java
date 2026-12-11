
package com.springboot.scm.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.springboot.scm.entities.FinanceInvoice;

@Repository
public interface FinanceInvoiceRepo
        extends JpaRepository<FinanceInvoice, Long> {

    Optional<FinanceInvoice> findByInvoiceNumber(String invoiceNumber);

    List<FinanceInvoice> findTop10ByOrderByInvoiceDateDesc();

    List<FinanceInvoice> findByClientNameContainingIgnoreCase(
            String clientName);
}
