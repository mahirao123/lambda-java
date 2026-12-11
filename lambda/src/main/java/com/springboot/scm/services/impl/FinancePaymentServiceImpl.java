
package com.springboot.scm.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.scm.entities.FinancePayment;
import com.springboot.scm.entities.FinanceInvoice;
import com.springboot.scm.entities.FinanceVendor;

import com.springboot.scm.enums.PaymentType;

import com.springboot.scm.repositories.FinancePaymentRepo;
import com.springboot.scm.repositories.FinanceInvoiceRepo;
import com.springboot.scm.repositories.FinanceVendorRepo;

import com.springboot.scm.services.FinancePaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FinancePaymentServiceImpl  implements FinancePaymentService {
   
	@Autowired
    private  FinancePaymentRepo repo;

	@Autowired
    private  FinanceInvoiceRepo invoiceRepo;

	@Autowired
    private  FinanceVendorRepo vendorRepo;


    @Override
    public FinancePayment save(FinancePayment payment) {

        // 1. Validate payment type
        if (payment.getPaymentType() == null) {
            throw new IllegalArgumentException(
                    "Please select a payment type.");
        }

        // 2. Validate payment date
        if (payment.getPaymentDate() == null) {
            throw new IllegalArgumentException(
                    "Please select payment date.");
        }

        // 3. Validate payment amount
        if (payment.getAmount() == null ||
                payment.getAmount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        // 4. Preserve existing payment reference during editing
        if (payment.getId() == null) {

            payment.setPaymentReference(
                    "PAY-" + UUID.randomUUID()
                            .toString()
                            .substring(0, 8)
                            .toUpperCase()
            );

        } else {

            FinancePayment existing = repo.findById(payment.getId())
                    .orElseThrow(() ->
                            new RuntimeException("Payment not found."));

            payment.setPaymentReference(
                    existing.getPaymentReference());
        }


        // 5. Customer Receipt
        if (payment.getPaymentType() == PaymentType.CUSTOMER_RECEIPT) {

            if (payment.getInvoice() == null ||
                    payment.getInvoice().getId() == null) {

                throw new IllegalArgumentException(
                        "Please select a customer invoice.");
            }

            FinanceInvoice invoice = invoiceRepo
                    .findById(payment.getInvoice().getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Selected invoice not found."));

            payment.setInvoice(invoice);

            // Customer receipt cannot belong to a vendor
            payment.setVendor(null);
        }


        // 6. Vendor Payment
        else if (payment.getPaymentType() == PaymentType.VENDOR_PAYMENT) {

            if (payment.getVendor() == null ||
                    payment.getVendor().getId() == null) {

                throw new IllegalArgumentException(
                        "Please select a vendor.");
            }

            FinanceVendor vendor = vendorRepo
                    .findById(payment.getVendor().getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Selected vendor not found."));

            payment.setVendor(vendor);

            // Vendor payment cannot belong to an invoice
            payment.setInvoice(null);
        }

        return repo.save(payment);
    }


    @Override
    @Transactional(readOnly = true)
    public List<FinancePayment> findAll() {

        return repo.findAll();
    }


    @Override
    @Transactional(readOnly = true)
    public FinancePayment findById(Long id) {

        return repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Payment not found: " + id));
    }


    @Override
    public void deleteById(Long id) {

        throw new UnsupportedOperationException(
                "Financial payments must not be deleted. " +
                "Use cancellation or reversal instead.");
    }
}
