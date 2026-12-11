
package com.springboot.scm.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "finance_budgets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinanceBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String budgetName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private FinanceCategory category;

    private String financialYear;

    private LocalDate startDate;
    private LocalDate endDate;

    @NotNull
    @DecimalMin("0.01")
    @Column(precision = 15, scale = 2)
    private BigDecimal allocatedAmount;

    @Column(length = 1500)
    private String remarks;

    @Builder.Default
    private boolean enabled = true;
}
