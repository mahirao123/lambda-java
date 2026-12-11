
package com.springboot.scm.services.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinanceInvoice;
import com.springboot.scm.repositories.FinanceInvoiceRepo;
import com.springboot.scm.services.FinanceInvoiceService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FinanceInvoiceServiceImpl
        implements FinanceInvoiceService {
    @Autowired
    private  FinanceInvoiceRepo repo;

    @Override
    public FinanceInvoice save(FinanceInvoice invoice) {

        BigDecimal subtotal = invoice.getSubtotal() == null
                ? BigDecimal.ZERO : invoice.getSubtotal();

        BigDecimal tax = invoice.getTaxAmount() == null
                ? BigDecimal.ZERO : invoice.getTaxAmount();

        BigDecimal discount = invoice.getDiscount() == null
                ? BigDecimal.ZERO : invoice.getDiscount();

        if (subtotal.signum() < 0 || tax.signum() < 0
                || discount.signum() < 0
                || discount.compareTo(subtotal.add(tax)) > 0) {
            throw new IllegalArgumentException(
                    "Invalid invoice amounts.");
        }

        invoice.setTotalAmount(
                subtotal.add(tax).subtract(discount));

        if (invoice.getId() == null) {
            invoice.setInvoiceNumber("INV-" +
                    UUID.randomUUID().toString()
                            .substring(0, 8).toUpperCase());
        }

        return repo.save(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public FinanceInvoice findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Invoice not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinanceInvoice> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long id) {
        FinanceInvoice invoice = findById(id);

        if (invoice.getStatus() !=
                com.springboot.scm.enums.InvoiceStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only draft invoices can be deleted.");
        }

        repo.delete(invoice);
    }
}
