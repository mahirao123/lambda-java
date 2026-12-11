
package com.springboot.scm.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.springboot.scm.enums.PaymentMethod;
import com.springboot.scm.enums.PaymentType;
import com.springboot.scm.enums.TransactionStatus;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.*;

@Entity
@Table(name = "finance_payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancePayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String paymentReference;

    // CUSTOMER_RECEIPT or VENDOR_PAYMENT
    @NotNull(message = "Please select payment type.")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false, length = 30)
    private PaymentType paymentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private FinanceInvoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id")
    private FinanceVendor vendor;

    @NotNull(message = "Payment amount is required.")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero.")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @NotNull(message = "Payment date is required.")
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private String transactionReference;

    @Column(length = 1500)
    private String remarks;
}
