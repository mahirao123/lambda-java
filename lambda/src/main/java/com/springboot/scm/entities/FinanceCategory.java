
package com.springboot.scm.entities;

import com.springboot.scm.enums.FinanceCategoryType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "finance_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinanceCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FinanceCategoryType categoryType;

    @Column(length = 1000)
    private String description;

    @Builder.Default
    private boolean enabled = true;
}
