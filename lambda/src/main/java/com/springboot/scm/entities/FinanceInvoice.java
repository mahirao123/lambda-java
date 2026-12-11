
package com.springboot.scm.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.springboot.scm.enums.InvoiceStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "finance_invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinanceInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String invoiceNumber;

    @NotBlank
    private String clientName;

    @Email
    private String clientEmail;

    private String clientPhone;

    @Column(length = 1500)
    private String clientAddress;

    private LocalDate invoiceDate;
    private LocalDate dueDate;

    @Column(precision = 15, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 15, scale = 2)
    private BigDecimal taxAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal discount;

    @Column(precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @Column(length = 2000)
    private String notes;
}
